package hamza.maharmeh.examples.battleship.events;

import hamza.maharmeh.gameServer.game.Seat;
import hamza.maharmeh.examples.battleship.ships.ShipType;

public record ShipSunk(Seat owner, ShipType type) implements BattleshipEvent {
}
