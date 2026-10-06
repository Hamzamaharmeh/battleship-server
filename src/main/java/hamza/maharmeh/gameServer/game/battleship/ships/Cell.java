package hamza.maharmeh.gameServer.game.battleship.ships;

public record Cell(int x, int y) {
    private final static int SIZE = 10;

    public Cell {
        if (x < 0 || x >= SIZE || y < 0 || y >= SIZE)
            throw new IllegalArgumentException("Coordinates out of bounds");
    }
}
