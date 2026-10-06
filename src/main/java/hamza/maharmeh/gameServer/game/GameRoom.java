package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.*;
import hamza.maharmeh.gameServer.game.meta.mailbox.MailBox;
import hamza.maharmeh.gameServer.game.meta.mailbox.PolledMailBox;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;
import lombok.Getter;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class GameRoom<P extends GamePhase, M extends GameMove> {
    private static final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private final Game<P,M> game;
    private final GameProtocol<P,M> gameProtocol;
    private PolledMailBox inputBox;
    private final Map<PlayerSession,Seat> playerSeats;
    private final Map<Seat, PlayerSession> seatPlayers;
    private final Map<Seat, Instant> disconnectedPlayers;
    private final Consumer<String> onClose;
    private final List<PlayerSession> members;
    private boolean gameStarted;
    @Getter
    private String id;
    private ScheduledFuture<?> tickTask;
    private boolean closed = false;
    public GameRoom(Game<P,M> game, GameProtocol<P,M> gameProtocol, PolledMailBox inputBox, Consumer<String> onClose) {
        this.game = game;
        this.gameProtocol = gameProtocol;
        this.inputBox = inputBox;
        this.playerSeats = new HashMap<>();
        this.seatPlayers = new HashMap<>();
        this.disconnectedPlayers = new HashMap<>();
        this.onClose = onClose;
        members = new ArrayList<>();
        gameStarted = false;
        this.id = UUID.randomUUID().toString();
        tickTask = executor.scheduleAtFixedRate(this::gameTick,0,game.tickIntervalInSeconds(), TimeUnit.SECONDS);
    }

    public void gameTick() {
        checkReconnectDeadlines();
        inputBox.drain()
                .limit(10)
                .consume(this::messageHandler);
    }

    public MailBox getInputBox() {
        return inputBox;
    }

    private void messageHandler(PlayerSession session, ClientMessage message) {
        switch (message) {
            case RoomMessage m -> roomMessageHandler(session,m);
            case GameMessage m -> {
                try {
                    var move = gameProtocol.toMove(m);
                    game.processMove(playerSeats.get(session),move);
                } catch(IllegalArgumentException e) {
                    session.receiveMessageFromGame(new NotOkMessage(m,e.getMessage()));
                }
            }
            case SessionMessage _ ->
                throw new IllegalArgumentException("Session messages are not allowed in game room");

        }
    }
    private void roomMessageHandler(PlayerSession session,RoomMessage msg){
        switch(msg) {
            case DisconnectedMessage _ ->
                game.disconnectTime().ifPresentOrElse(t -> scheduleDisconnect(playerSeats.get(session),t),
                        () -> game.leave(playerSeats.get(session)));
            case ReconnectedMessage _ -> {
                var res = disconnectedPlayers.remove(playerSeats.get(session));
                if(res == null) {
                    session.receiveMessageFromGame(new NotOkMessage(msg,"Timed out and could not reconnect"));
                }else {
                    session.receiveMessageFromGame(new OkMessage(msg));
                }
            }
            case JoinGameMessage _ -> playerJoin(session);
            case QuitMessage _ -> game.leave(playerSeats.get(session));
        }
    }
    private void scheduleDisconnect(Seat seat, int seconds) {
        disconnectedPlayers.put(seat, Instant.now().plusSeconds(seconds));
    }
    private void checkReconnectDeadlines() {
        Instant now = Instant.now();
        Iterator<Map.Entry<Seat,Instant>> it = disconnectedPlayers.entrySet().iterator();
        while(it.hasNext()) {
            var entry = it.next();
            if(entry.getValue().isBefore(now)) {
                game.leave(entry.getKey());
                it.remove();
            }
        }
    }
    private void start() {
        int indx = 0;
        for(PlayerSession session : members) {
            playerSeats.put(session,new Seat(indx));
            seatPlayers.put(new Seat(indx),session);
            session.receiveMessageFromGame(new SimpleMessage(MessageType.GAME_STARTED));
            indx++;
        }
        game.start(indx);
    }
    private void close() {
        if(closed) return;
        closed = true;
        members.forEach(PlayerSession::leaveRoom);
        tickTask.cancel(false);
        onClose.accept(id);

    }
    private void playerJoin(PlayerSession session) {
        if(members.size() < game.maxPlayerCount() && !members.contains(session)) {
            members.add(session);
            if(members.size() == game.maxPlayerCount()) {
                start();
            }
        }
    }
}
