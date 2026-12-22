package hamza.maharmeh.gameServer.game.js;

import com.google.protobuf.Message;
import hamza.maharmeh.gameServer.game.api.GameHooks;
import hamza.maharmeh.gameServer.game.api.PlayerInfo;
import hamza.maharmeh.gameServer.game.api.RoomHooks;
import hamza.maharmeh.gameServer.game.api.Seat;
import hamza.maharmeh.gameServer.game.room.TaskQueue;
import org.graalvm.polyglot.Source;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class JsGameHooksTest {

    static class FakeRoom implements RoomHooks {
        final TaskQueue tasks = new TaskQueue();
        final List<Seat> kicked = new ArrayList<>();
        GameHooks hooks;
        boolean started;
        boolean closed;

        void tick() {
            hooks.onGameTick();
            tasks.runUntil(Instant.now().plus(Duration.ofHours(1)));
        }

        public void send(Seat player, Message message) {}
        public void broadcast(Message message) {}
        public void kick(Seat player) { kicked.add(player); }
        public void runParallel(Runnable runnable, Consumer<Exception> errorHandler) { throw new AssertionError(); }
        public void runParallel(Runnable runnable) { throw new AssertionError(); }
        public int runAfter(Runnable task, Consumer<Exception> errorHandler, Duration delay) { return tasks.add(task, errorHandler, delay); }
        public int runAfter(Runnable task, Duration delay) { return runAfter(task, e -> {}, delay); }
        public boolean cancel(int id) { return tasks.cancel(id); }
        public void start() { started = true; }
        public void close() {
            closed = true;
            hooks.onRoomShutdown();
        }
    }

    private final FakeRoom room = new FakeRoom();
    private final PlayerInfo alice = new PlayerInfo("1", "alice");
    private final PlayerInfo mallory = new PlayerInfo("2", "mallory");
    private final Seat seat0 = new Seat(0);
    private final Seat seat1 = new Seat(1);

    private JsGameHooks load(String code) {
        var hooks = new JsGameHooks(room, Source.newBuilder("js", code, "game.mjs").buildLiteral());
        room.hooks = hooks;
        return hooks;
    }

    @AfterEach
    void closeRoom() {
        if (room.hooks != null && !room.closed) room.close();
    }

    @Test
    void hooksRunAndMissingOnesUseDefaults() {
        var hooks = load("""
                export default function (room) {
                    const seats = [];
                    return {
                        canJoin(player) { return player.name() !== "mallory"; },
                        onJoin(seat) {
                            seats.push(seat);
                            if (seats.length === 2) room.start();
                        },
                        onQuit(seat) { room.kick(seat); }
                    };
                }
                """);

        assertTrue(hooks.canJoin(alice));
        assertFalse(hooks.canJoin(mallory));

        hooks.onJoin(seat0, alice);
        assertFalse(room.started);
        hooks.onJoin(seat1, alice);
        assertTrue(room.started);

        assertTrue(hooks.canReconnect(seat0));
        hooks.onDisconnect(seat0);

        hooks.onQuit(seat1);
        assertEquals(List.of(seat1), room.kicked);
    }

    @Test
    void runAfterRunsOnTickAndCanBeCancelled() {
        var hooks = load("""
                export default function (room) {
                    return {
                        onJoin(seat) {
                            const id = room.runAfter(() => room.kick(seat), 30000);
                            if (seat.index() === 0) room.cancel(id);
                        }
                    };
                }
                """);

        hooks.onJoin(seat0, alice);
        hooks.onJoin(seat1, alice);
        assertTrue(room.kicked.isEmpty());

        room.tick();
        assertEquals(List.of(seat1), room.kicked);
    }

    @Test
    void closeFromJsShutsDownTheRoom() {
        var hooks = load("""
                export default function (room) {
                    let joined;
                    return {
                        onJoin(seat) { joined = seat; },
                        onGameTick() { room.close(); },
                        onRoomShutdown() { room.kick(joined); }
                    };
                }
                """);

        hooks.onJoin(seat0, alice);
        room.tick();

        assertTrue(room.closed);
        assertEquals(List.of(seat0), room.kicked);
        assertThrows(IllegalStateException.class, hooks::onGameTick);
    }

    @Test
    void jsCannotSeeRunParallel() {
        var hooks = load("""
                export default function (room) {
                    return { canJoin() { return typeof room.runParallel === "undefined"; } };
                }
                """);

        assertTrue(hooks.canJoin(alice));
    }

    @Test
    void scriptWithoutDefaultExportIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> load("export const x = 1;"));
    }
}
