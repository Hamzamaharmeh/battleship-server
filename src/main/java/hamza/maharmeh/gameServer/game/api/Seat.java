package hamza.maharmeh.gameServer.game.api;

public record Seat(int index) {
    public Seat {
        if (index < 0) {
            throw new IllegalArgumentException("Seat index must be non-negative: " + index);
        }
    }
}
