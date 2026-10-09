package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.*;
import hamza.maharmeh.gameServer.game.meta.InvalidMessageException;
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
import java.util.logging.Level;
import java.util.logging.Logger;

public class GameRoom<P extends GamePhase, M extends GameMove> {
    private static final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private static final Logger logger = Logger.getLogger(GameRoom.class.getName());
    private final Game<P,M> game;
    private final GameProtocol<P,M> gameProtocol;
    private final PolledMailBox inputBox;
    private final Map<PlayerSession,Seat> playerSeats;
    private final Map<Seat, PlayerSession> seatPlayers;
    private final Map<Seat, Instant> disconnectedPlayers;
    private final Consumer<String> onClose;
    private final List<PlayerSession> members;
    private boolean resultSent;
    @Getter
    private String id;
    private final ScheduledFuture<?> tickTask;
    private boolean closed = false;
    private boolean someoneLeft = false;
    public GameRoom(Game<P,M> game, GameProtocol<P,M> gameProtocol, PolledMailBox inputBox, Consumer<String> onClose) {
        this.game = game;
        this.gameProtocol = gameProtocol;
        this.inputBox = inputBox;
        this.playerSeats = new HashMap<>();
        this.seatPlayers = new HashMap<>();
        this.disconnectedPlayers = new HashMap<>();
        this.onClose = onClose;
        members = new ArrayList<>();
        this.id = UUID.randomUUID().toString();
        tickTask = executor.scheduleAtFixedRate(this::gameTick,0,game.tickIntervalInMillis(), TimeUnit.MILLISECONDS);
    }

    public void gameTick() {
        try {
            checkReconnectDeadlines();
        }catch(RuntimeException e){
            logger.log(Level.SEVERE, "Room " + id + " failed checking reconnect deadlines", e);
        }
        inputBox.drain()
                .limit(10)
                .consume(this::safeHandler);
    }

    public MailBox getInputBox() {
        return inputBox;
    }

    private void safeHandler(PlayerSession session, ClientMessage message) {
        try {
            messageHandler(session,message);
        }catch (RuntimeException e) {
            logger.log(Level.SEVERE, "Room " + id + " failed to handle " + message, e);
            session.receiveMessageFromGame(new NotOkMessage(message, "Server error"));
        }
    }
    private void messageHandler(PlayerSession session, ClientMessage message) {
        switch (message) {
            case RoomMessage m ->
                roomMessageHandler(session,m);
            case GameMessage m -> {
                if(!game.isStarted()){
                    session.receiveMessageFromGame(new NotOkMessage(message, "Game has not started"));
                    break;
                }
                try {
                    M move;
                    try {
                        move = gameProtocol.toMove(m);
                    }catch(InvalidMessageException e){
                        session.receiveMessageFromGame(new NotOkMessage(message,e.getMessage()));
                        return;
                    }
                    MoveResult<P> moveResult = game.processMove(playerSeats.get(session),move);
                    switch(moveResult) {
                        case MoveResult.Accepted<P> (P _, List<GameEvent> events)  ->  {
                            session.receiveMessageFromGame(new OkMessage(message));
                            stateChanged(events);
                        }
                        case MoveResult.Rejected<P> r ->
                                session.receiveMessageFromGame(new NotOkMessage(message,r.reason()));
                    }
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
            case DisconnectedMessage _ , QuitMessage _ when !game.isStarted() -> leaveLobby(session);
            case DisconnectedMessage _ ->
                game.disconnectTime().ifPresentOrElse(t -> scheduleDisconnect(playerSeats.get(session),t),
                        () -> playerLeft(playerSeats.get(session)));
            case ReconnectedMessage _ -> {
                PlayerSession oldSession = null;
                Seat oldSeat = null;
                for(PlayerSession sess : playerSeats.keySet()){
                    if(sess.id().equals(session.id())) {
                        oldSession = sess;
                        oldSeat =  playerSeats.get(sess);
                    }
                }
                var res = disconnectedPlayers.remove(playerSeats.get(oldSession));
                if(res == null) {
                    session.receiveMessageFromGame(new NotOkMessage(msg,"Timed out and could not reconnect"));
                }else {
                    session.receiveMessageFromGame(new OkMessage(msg));
                    seatPlayers.put(oldSeat,session);
                    playerSeats.remove(oldSession);
                    playerSeats.put(session,oldSeat);
                    members.remove(oldSession);
                    members.add(session);
                }
            }
            case JoinGameMessage _ -> playerJoin(session);
            case QuitMessage _ -> playerLeft(playerSeats.get(session));
        }
    }
    private void stateChanged(List<GameEvent> events) {
        P phase = game.getCurrentPhase();

        seatPlayers.forEach((seat,session) -> session.receiveMessageFromGame(
                gameProtocol.toMessage(phase,events,seat)
        ));

        Optional<Map<Seat,Outcome>> outcome = game.getOutcome();
        if(outcome.isPresent() && !resultSent) {
            resultSent = true;
            sendResults(outcome.get());
        }else if(outcome.isEmpty()){
            resultSent = false;
        }
        if(outcome.isPresent() && someoneLeft) {
            close();
        }
    }
    private void sendResults(Map<Seat,Outcome> outcomes) {

        outcomes.forEach((seat, outcome) ->{
            var session = seatPlayers.get(seat);
            var messageType = switch(outcome.result()) {
                case WIN -> MessageType.WIN;
                case LOSS -> MessageType.LOSE;
                case DRAW -> MessageType.DRAW;
            };
            session.receiveMessageFromGame(new SimpleMessage(messageType));
            session.recordResult(outcome.result());
        });
    }
    private void playerLeft(Seat seat) {
        someoneLeft=true;
        game.leave(seat);
        stateChanged(List.of());
    }
    private void scheduleDisconnect(Seat seat, int seconds) {
        disconnectedPlayers.put(seat, Instant.now().plusSeconds(seconds));
        // tell everyone else that the game is paused until this seat comes back or runs out of time
        seatPlayers.forEach((other, player) -> {
            if (!other.equals(seat)) {
                player.receiveMessageFromGame(new WaitMessage(seconds, "Opponent disconnected"));
            }
        });
    }
    private void checkReconnectDeadlines() {
        Instant now = Instant.now();
        Iterator<Map.Entry<Seat,Instant>> it = disconnectedPlayers.entrySet().iterator();
        while(it.hasNext()) {
            var entry = it.next();
            if(entry.getValue().isBefore(now)) {
                it.remove();
                members.remove(seatPlayers.get(entry.getKey()));
                playerLeft(entry.getKey());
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
        stateChanged(List.of());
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
    private void leaveLobby(PlayerSession playerSession) {
        members.remove(playerSession);
        playerSession.leaveRoom();
        if(members.isEmpty()) this.close();

        members.forEach(m -> m.receiveMessageFromGame(
                new SimpleMessage(MessageType.INFO, "A player has left the lobby")
        ));
    }
}
