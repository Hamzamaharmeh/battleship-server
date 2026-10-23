package hamza.maharmeh.examples.battleship;

import hamza.maharmeh.dto.messages.GameMessage;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.dto.messages.NotOkMessage;
import hamza.maharmeh.dto.messages.OkMessage;
import hamza.maharmeh.dto.messages.SimpleMessage;
import hamza.maharmeh.dto.messages.WaitMessage;
import hamza.maharmeh.gameServer.game.GameHooks;
import hamza.maharmeh.gameServer.game.RoomHooks;
import hamza.maharmeh.examples.rules.GameEvent;
import hamza.maharmeh.examples.rules.MoveResult;
import hamza.maharmeh.examples.rules.Outcome;
import hamza.maharmeh.examples.battleship.messages.BattleshipStateUpdateMessage;
import hamza.maharmeh.examples.battleship.phases.ActionPhase;
import hamza.maharmeh.examples.battleship.phases.FinishedPhase;
import hamza.maharmeh.examples.battleship.phases.SetupPhase;
import hamza.maharmeh.gameServer.game.PlayerInfo;
import hamza.maharmeh.gameServer.game.Seat;
import hamza.maharmeh.examples.battleship.phases.BattleshipPhase;
import hamza.maharmeh.gameServer.game.meta.InvalidMessageException;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BattleshipHooks implements GameHooks {

    private static final int PLAYER_COUNT = 2;
    private static final int RECONNECT_SECONDS = 20;
    private static final int SETUP_SECONDS = 30;
    private static final int TURN_SECONDS = 30;
    private static final int REMATCH_SECONDS = 10;

    private final RoomHooks room;
    private final BattleshipRules battleshipRules = new BattleshipRules();
    private final BattleshipProtocol battleshipProtocol = new BattleshipProtocol();
    private final Map<Seat,PlayerInfo> players = new HashMap<>();
    private final Map<Seat,Integer> reconnectTimers = new HashMap<>();
    private BattleshipPhase phase;
    private int phaseTimer = -1;
    private Instant phaseDeadline;

    public BattleshipHooks(RoomHooks room) {
        this.room = room;
    }

    public void onMessage(Seat seat, GameMessage msg) {
        MoveResult<BattleshipPhase> result;
        try {
            result = battleshipRules.apply(phase, seat, battleshipProtocol.toMove(msg));
        } catch (InvalidMessageException | IllegalArgumentException e) {
            room.send(seat, new NotOkMessage(msg, e.getMessage()));
            return;
        }
        switch (result) {
            case MoveResult.Accepted<BattleshipPhase> a -> {
                room.send(seat, new OkMessage(msg));
                updatePhase(a.next(), a.events());
            }
            case MoveResult.Rejected<BattleshipPhase> r ->
                    room.send(seat, new NotOkMessage(msg, r.reason()));
        }
    }
    public void onRoomCreation() {

    }
    public void onRoomShutdown() {

    }
    public void onGameTick(){

    }
    public boolean canJoin(PlayerInfo playerInfo) {
        return players.size() < PLAYER_COUNT;
    }
    public void onJoin(Seat seat, PlayerInfo playerInfo) {
        players.put(seat, playerInfo);
        if (players.size() == PLAYER_COUNT) {
            phase = battleshipRules.initialPhase(PLAYER_COUNT);
            restartTimer();
            room.start();
            room.broadcast(new SimpleMessage(MessageType.GAME_STARTED));
            sendState(List.of());
        }
    }
    public void onQuit(Seat seat) {
        playerLeft(seat);
    }
    public void onDisconnect(Seat seat) {
        if (phase == null) {
            playerLeft(seat);
            return;
        }
        if (reconnectTimers.containsKey(seat)) return;
        int timer = room.runAfter(() -> playerLeft(seat), Duration.ofSeconds(RECONNECT_SECONDS));
        reconnectTimers.put(seat, timer);
        room.send(opponentOf(seat), new WaitMessage(RECONNECT_SECONDS, "Opponent disconnected"));
    }
    public boolean canReconnect(Seat seat) {
        return reconnectTimers.containsKey(seat);
    }
    public void onReconnect(Seat seat) {
        room.cancel(reconnectTimers.remove(seat));
        room.send(seat, stateFor(seat, List.of()));
        room.send(opponentOf(seat), new SimpleMessage(MessageType.INFO, "Opponent reconnected"));
    }

    private void updatePhase(BattleshipPhase next, List<GameEvent> events) {
        var previous = phase;
        phase = next;
        if (needsNewTimer(previous)) {
            restartTimer();
        }
        announce(previous, events);
    }
    private void announce(BattleshipPhase previous, List<GameEvent> events) {
        sendState(events);
        if (!(previous instanceof FinishedPhase) && phase instanceof FinishedPhase f) {
            sendResults(f.outcome());
        }
    }
    private boolean needsNewTimer(BattleshipPhase previous) {
        return switch (phase) {
            case SetupPhase _ -> !(previous instanceof SetupPhase);
            case ActionPhase _ -> true;
            case FinishedPhase _ -> !(previous instanceof FinishedPhase);
        };
    }
    private void restartTimer() {
        room.cancel(phaseTimer);
        var limit = Duration.ofSeconds(switch (phase) {
            case SetupPhase _ -> SETUP_SECONDS;
            case ActionPhase _ -> TURN_SECONDS;
            case FinishedPhase _ -> REMATCH_SECONDS;
        });
        Runnable onExpire = phase instanceof FinishedPhase ? this::rematchExpired : this::timedOut;
        phaseDeadline = Instant.now().plus(limit);
        phaseTimer = room.runAfter(onExpire, limit);
    }
    private void timedOut() {
        updatePhase(battleshipRules.timeOut(phase), List.of());
    }
    private void rematchExpired() {
        room.broadcast(new SimpleMessage(MessageType.INFO, "Rematch window closed"));
        room.close();
    }
    private void sendState(List<GameEvent> events) {
        for (Seat seat : players.keySet()) {
            room.send(seat, stateFor(seat, events));
        }
    }
    private BattleshipStateUpdateMessage stateFor(Seat seat, List<GameEvent> events) {
        var msg = battleshipProtocol.toMessage(phase, events, seat);
        if (phaseDeadline != null) {
            msg.setTimeLeftMs(Math.max(0, Duration.between(Instant.now(), phaseDeadline).toMillis()));
        }
        return msg;
    }
    private void sendResults(Map<Seat, Outcome> outcomes) {
        outcomes.forEach((seat, outcome) -> {
            var type = switch (outcome.result()) {
                case WIN -> MessageType.WIN;
                case LOSS -> MessageType.LOSE;
                case DRAW -> MessageType.DRAW;
            };
            room.send(seat, new SimpleMessage(type));
        });
    }
    private void playerLeft(Seat seat) {
        room.cancel(phaseTimer);
        phaseDeadline = null;
        if (phase != null) {
            var previous = phase;
            phase = battleshipRules.leave(phase, seat);
            announce(previous, List.of());
        }
        room.close();
    }
    private Seat opponentOf(Seat seat) {
        return new Seat(1 - seat.index());
    }
}
