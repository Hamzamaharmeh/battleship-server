package hamza.maharmeh.gameServer.game.js;

import hamza.maharmeh.gameServer.game.api.RoomHooks;
import hamza.maharmeh.gameServer.game.api.Seat;
import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Value;

import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

public class JsRoom {

    private static final Logger logger = Logger.getLogger(JsRoom.class.getName());
    private final RoomHooks room;

    public JsRoom(RoomHooks room) {
        this.room = room;
    }

    @HostAccess.Export
    public int runAfter(Value fn, long ms) {
        if (!fn.canExecute()) {
            throw new IllegalArgumentException("runAfter expects a function");
        }
        return room.runAfter(
                () -> fn.executeVoid(),
                e -> logger.log(Level.SEVERE, "JS task failed", e),
                Duration.ofMillis(ms));
    }

    @HostAccess.Export
    public boolean cancel(int id) {
        return room.cancel(id);
    }

    @HostAccess.Export
    public void kick(Seat seat) {
        room.kick(seat);
    }

    @HostAccess.Export
    public void start() {
        room.start();
    }

    @HostAccess.Export
    public void close() {
        room.close();
    }
}
