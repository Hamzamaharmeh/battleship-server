package hamza.maharmeh.gameServer.game.commons;

import hamza.maharmeh.gameServer.game.api.Seat;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.List;

public class TurnOrder {

    private Deque<Seat> queue = new ArrayDeque<>();

    public TurnOrder(List<Seat> initialOrder) {
        if(initialOrder == null || initialOrder.isEmpty()) throw new IllegalArgumentException("Empty order list");
        queue.addAll(initialOrder);
    }

    public Seat getCurrent() {
        return queue.peekFirst();
    }

    public void advance() {
        var seat = queue.pollFirst();
        queue.addLast(seat);
    }

    public void retreat() {
        var seat = queue.pollLast();
        queue.addFirst(seat);
    }

    public void reverse() {
        var seat = queue.pollFirst();
        this.queue = queue.reversed();
        queue.addFirst(seat);
    }

    public void reOrder(Collection<Seat> newOrder) {
        if(newOrder == null || newOrder.isEmpty()) throw new IllegalArgumentException("Empty order list");
        queue.clear();
        queue.addAll(newOrder);
    }

}
