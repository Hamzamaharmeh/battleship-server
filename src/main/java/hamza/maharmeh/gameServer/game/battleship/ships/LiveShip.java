package hamza.maharmeh.gameServer.game.battleship.ships;

public class LiveShip {

    private final ShipType  shipType;
    private int hitCount;

    public LiveShip(ShipType shipType) {
        this.shipType = shipType;
        hitCount = 0;
    }

    public void hit() {
        hitCount++;
    }

    public boolean isSunk() {
        return hitCount >= shipType.getLength();
    }
}
