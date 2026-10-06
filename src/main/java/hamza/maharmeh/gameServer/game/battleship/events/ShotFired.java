package hamza.maharmeh.gameServer.game.battleship.events;

import hamza.maharmeh.gameServer.game.Seat;
import hamza.maharmeh.gameServer.game.battleship.ships.Cell;

public record ShotFired(Seat shooter, Cell cell, boolean hit) implements BattleshipEvent {
}
