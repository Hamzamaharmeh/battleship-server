package hamza.maharmeh.gameServer.game.commons;

import hamza.maharmeh.gameServer.game.api.RoomHooks;
import hamza.maharmeh.gameServer.game.api.Seat;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class DisconnectGracePeriod {

    private final RoomHooks roomHooks;
    private final Consumer<Exception> exceptionHandler;
    private final Map<Seat, Integer> countdowns = new HashMap<>();

    public DisconnectGracePeriod(RoomHooks roomHooks, Consumer<Exception> exceptionHandler) {
        this.roomHooks = roomHooks;
        this.exceptionHandler = exceptionHandler;
    }

    public DisconnectGracePeriod(RoomHooks roomHooks) {
        this(roomHooks, _ -> {});
    }

    public void disconnected(Seat seat, int timeInSeconds, Runnable onTimeEnd) {
        if (timeInSeconds < 0) throw new IllegalArgumentException("Grace period is negative");
        if (countdowns.containsKey(seat)) return;

        int id = roomHooks.runAfter(() -> {
            countdowns.remove(seat);
            onTimeEnd.run();
        }, exceptionHandler, Duration.ofSeconds(timeInSeconds));
        countdowns.put(seat, id);
    }

    public boolean reconnected(Seat seat) {
        Integer id = countdowns.remove(seat);
        if (id == null) return false;
        return roomHooks.cancel(id);
    }

}
