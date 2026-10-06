package hamza.maharmeh.gameServer.game.battleship.ships;

public enum ShipType {
    CARRIER(5), BATTLESHIP(4), DESTROYER(3), SUBMARINE(3), PATROL_BOAT(2);

    private final int length;

    ShipType(int length) {
        this.length = length;
    }

    public int getLength() {
        return this.length;
    }
}
