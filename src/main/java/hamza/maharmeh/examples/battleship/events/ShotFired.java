package hamza.maharmeh.examples.battleship.events;

import hamza.maharmeh.gameServer.game.Seat;
import hamza.maharmeh.examples.battleship.ships.Cell;

public record ShotFired(Seat shooter, Cell cell, boolean hit) implements BattleshipEvent {
}
