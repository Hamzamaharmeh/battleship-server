package hamza.maharmeh.gameServer.game.room;

import com.google.protobuf.Message;
import hamza.maharmeh.messages.ClientEnvelope;
import hamza.maharmeh.messages.GameMessage;
import hamza.maharmeh.messages.ServerEnvelope;
import hamza.maharmeh.gameServer.game.api.GameHooks;
import hamza.maharmeh.gameServer.game.api.RoomHooks;
import hamza.maharmeh.gameServer.game.api.Seat;
import hamza.maharmeh.gameServer.game.room.events.GameEvents;
import hamza.maharmeh.gameServer.game.room.mailbox.MailBox;
import hamza.maharmeh.gameServer.game.room.mailbox.PolledMailBox;
import hamza.maharmeh.gameServer.game.session.PlayerSession;
import hamza.maharmeh.util.ThreadPool;
import lombok.Getter;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * A rejected join removes the player's room assignment.
 */
public class GameRoom implements RoomHooks {

    private static final AtomicLong idGenerator = new AtomicLong();
    private static final GameEvents gameEvents = GameEvents.getInstance();

    private final ThreadPool threadPool;
    private final ScheduledFuture<?> future;
    private final TaskQueue taskQueue = new TaskQueue();
    private final GameHooks gameHooks;
    @Getter
    private final long tickRateMilli;
    @Getter
    private final long id;
    private int seatIndex = 0;
    private boolean started = false;

    private static final Logger logger = Logger.getLogger(GameRoom.class.getName());
    private final PolledMailBox inputBox;
    private final Map<PlayerSession,Seat> playerSeats;
    private final Map<Seat, PlayerSession> seatPlayers;
    private final Consumer<Long> onClose;
    private boolean closed = false;

    public GameRoom(Function<RoomHooks, GameHooks> gameFactory, PolledMailBox inputBox, Consumer<Long> onClose, long tickRateMilli, ThreadPool threadPool) {
        this.tickRateMilli = tickRateMilli;
        this.threadPool = threadPool;
        this.inputBox = inputBox;
        this.playerSeats = new HashMap<>();
        this.seatPlayers = new HashMap<>();
        this.onClose = onClose;
        this.id = idGenerator.getAndIncrement();
        this.gameHooks = gameFactory.apply(this);
        gameHooks.onRoomCreation();
        this.future = threadPool.execute(this);
    }

    // hook methods

    public void send(Seat seat, Message message) {
        if(!seatPlayers.containsKey(seat)) return;
        seatPlayers.get(seat).receiveMessageFromGame(toEnvelope(message));
    }

    public void broadcast(Message message) {
        ServerEnvelope envelope = toEnvelope(message);
        for(PlayerSession session : playerSeats.keySet()) {
            session.receiveMessageFromGame(envelope);
        }
    }

    private ServerEnvelope toEnvelope(Message message) {
        return ServerEnvelope.newBuilder()
                .setGame(GameMessage.newBuilder().setPayload(message.toByteString()))
                .build();
    }

    public void kick(Seat seat) {
        // might need a kick message now
        detach(seat);
    }

    public void runParallel(Runnable task,Consumer<Exception> errorCallback) {
        threadPool.executeVirtualOnce(() -> {
            try {
                task.run();
            }catch(Exception e) {
                errorCallback.accept(e);
            }
        });
    }

    public void runParallel(Runnable task) {
        runParallel(task, _ -> {});
    }

    public int runAfter(Runnable runnable,Consumer<Exception> errorHanlder, Duration delay) {
        return taskQueue.add(runnable,errorHanlder, delay);
    }

    public int runAfter(Runnable runnable, Duration delay) {
        return runAfter(runnable, _ -> {}, delay);
    }

    public boolean cancel(int id) {
        return taskQueue.cancel(id);
    }

    public void start() {
        started = true;
    }

    public void close() {
        if(closed) return;
        closed = true;
        try {
            gameHooks.onRoomShutdown();
        }catch(Exception e) {
            logger.log(Level.SEVERE, "Exception in room " + id + " while closing", e);
        }
        List.copyOf(seatPlayers.keySet()).forEach(this::detach);
        future.cancel(true);
        onClose.accept(id);
    }

    public void gameTick() {
        try {

            gameHooks.onGameTick();
            if(closed) return;
            taskQueue.runUntil(Instant.now());
            inputBox.drain()
                    .drainIfOrDrop((_, msg) -> msg.hasJoinGame() || msg.hasReconnected())
                        .or((session,_) -> playerSeats.containsKey(session))
                        .and((_,msg) ->
                                switch(msg.getPayloadCase()) {
                                    case GAME -> started;
                                    case JOIN_MATCHMAKING, CANCEL_MATCHMAKING, HEART_BEAT, QUIT,
                                         DISCONNECTED, RECONNECTED, JOIN_GAME, PAYLOAD_NOT_SET -> true;
                                }
                        )
                    .limit(10)
                    .until((_,_) -> closed)
                    .consume(this::safeHandler);
        }catch(Exception e) {

            logger.log(Level.SEVERE, "Room " + id + " crashed", e);
            close();
        }
    }

    public MailBox getInputBox() {
        return inputBox;
    }

    private void safeHandler(PlayerSession session, ClientEnvelope message) {
        try {
            messageHandler(session,message);
        }catch (RuntimeException e) {
            logger.log(Level.SEVERE, "Room " + id + " failed to handle " + message, e);
            session.writeNotOkMessage(message, "Server error");
        }
    }

    private void messageHandler(PlayerSession session, ClientEnvelope message) {
        switch (message.getPayloadCase()) {
            case QUIT, DISCONNECTED, RECONNECTED, JOIN_GAME ->
                roomMessageHandler(session,message);
            case GAME ->
                gameHooks.onMessage(playerSeats.get(session), message.getGame().getPayload());
            case JOIN_MATCHMAKING, CANCEL_MATCHMAKING, HEART_BEAT, PAYLOAD_NOT_SET ->
                throw new IllegalArgumentException("Session messages are not allowed in game room");
            case null -> throw new NullPointerException();
        }
    }

    private void roomMessageHandler(PlayerSession session,ClientEnvelope msg){
        switch(msg.getPayloadCase()) {
            case DISCONNECTED ->
                gameHooks.onDisconnect(playerSeats.get(session));
                //game.disconnectTime().ifPresentOrElse(t -> scheduleDisconnect(playerSeats.get(session),t),
                        //() -> playerLeft(playerSeats.get(session)));

            case RECONNECTED -> {
                PlayerSession oldSession = null;
                Seat oldSeat = null;

                for(PlayerSession sess : playerSeats.keySet()){
                    if(sess.id().equals(session.id())) {
                        oldSession = sess;
                        oldSeat =  playerSeats.get(sess);
                    }
                }

                if(oldSession == session) {
                    session.writeNotOkMessage(msg, "Already connected");
                    break;
                }
                if(oldSeat == null) {
                    session.writeNotOkMessage(msg,"Could not reconnect to game");
                    break;
                }

                boolean res = gameHooks.canReconnect(playerSeats.get(oldSession));
                if(!res) {
                    session.writeNotOkMessage(msg,"Could not reconnect to game");
                }else {

                    // this is doing a lot of shit that you need to know without being very explicet

                    // 15-Dec-2026 I don't know what the message above means I will check it later
                    // 22-Dec-2026 probably this shit
                    //detach(oldSeat);
                    //attach(session,oldSeat);
                    //  it was used to switch the keys in the map

                    session.writeOkMessage(msg);
                    switchSeat(oldSeat, oldSession, session);
                    gameHooks.onReconnect(oldSeat);
                }
            }
            case JOIN_GAME -> {
                if(gameHooks.canJoin(session.playerInfo())) {
                    Seat seat = new Seat(seatIndex++);
                    attach(session,seat);
                    gameHooks.onJoin(seat,session.playerInfo());
                }else {
                    session.leaveRoom(this.id);
                    session.writeNotOkMessage(msg,"Join request rejected");
                }
            }
            case QUIT -> {
                var seat = playerSeats.get(session);
                gameHooks.onQuit(seat);
                detach(seat);
            }
            case JOIN_MATCHMAKING, CANCEL_MATCHMAKING, HEART_BEAT, GAME, PAYLOAD_NOT_SET ->
                throw new IllegalArgumentException("Not a room message");
            case null -> throw new NullPointerException();
        }
    }
    private void attach(PlayerSession session, Seat seat) {
        playerSeats.put(session,seat);
        seatPlayers.put(seat,session);


        GameEvents.getInstance().emitAttachEvent(session.id(), this.id);
    }
    private void switchSeat(Seat seat, PlayerSession oldSession, PlayerSession newSession) {
        playerSeats.remove(oldSession);
        playerSeats.put(newSession, seat);
        seatPlayers.put(seat, newSession);
    }
    private void detach(Seat seat) {
        if(!seatPlayers.containsKey(seat)) return;
        var sess = seatPlayers.get(seat);
        seatPlayers.remove(seat);
        playerSeats.remove(sess);

        GameEvents.getInstance().emitDetachEvent(sess.id(), this.id);
    }
}
