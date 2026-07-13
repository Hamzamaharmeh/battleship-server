package hamza.maharmeh.gameServer.game.battleship.ships;

import java.util.*;

public class BattleshipBoard {

    private final LiveShip[][] shipGrid;
    private final boolean [][]hitGrid;
    private Optional<LiveShip> lastHitShip;
    private boolean filled;
    private int shipCount;
    public BattleshipBoard() {
        shipGrid = new LiveShip[10][10];
        hitGrid = new boolean[10][10];
        shipCount = 5;
    }

    public boolean isReady() {
        return filled;
    }
    public void fill(List<ShipPlacement> placements) {
        validate(placements);
        for(ShipPlacement p :  placements){
            placeShip(p);
        }
        filled = true;
    }
    public boolean isTileHit(int row, int col) {
        return hitGrid[row][col];
    }
    public boolean hitTile(int row, int col) {
        if(hitGrid[row][col] || shipGrid[row][col] == null){
            lastHitShip = Optional.empty();
            return false;
        }
        hitGrid[row][col] = true;
        shipGrid[row][col].hit();
        lastHitShip = Optional.of(shipGrid[row][col]);
        if(lastHitShip.get().isSunk())shipCount--;
        return true;
    }
    public boolean wasPrevSunk() {
        return lastHitShip.map(LiveShip::isSunk).orElse(false);
    }
    public int getShipCount() {
        return shipCount;
    }
    private void validate(List<ShipPlacement> shipPlacements) {
        Set<ShipType> shipsSeen = new HashSet<>();

        for(ShipPlacement s: shipPlacements){
            if(s.startX() < 0 || s.startY() < 0) {
                throw new IllegalArgumentException("Invalid ship placement coordinates");
            }

            if((s.isHorizontal() && s.startX() + s.type().getLength() >= 10)
            || (s.startY() + s.type().getLength() >= 10)){
                throw new IllegalArgumentException("Invalid ship placement coordinates");
            }

            if(shipsSeen.contains(s.type())) {
                throw new IllegalArgumentException("Ship " + s.type() + " already used");
            }
            shipsSeen.add(s.type());
        }
    }
    private void placeShip(ShipPlacement placement){
        int dy = 0;
        int dx = 0;
        int x = placement.startX();
        int y = placement.startY();
        if(placement.isHorizontal()) dx++;
        else dy++;
        LiveShip ship = new LiveShip(placement.type());
        for(int i = 0; i < placement.type().getLength(); i++){
            shipGrid[y][x] = ship;
            x += dx;
            y += dy;
        }
    }
}
