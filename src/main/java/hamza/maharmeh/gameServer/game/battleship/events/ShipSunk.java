package hamza.maharmeh.gameServer.game.battleship.events;

import hamza.maharmeh.gameServer.game.Seat;
import hamza.maharmeh.gameServer.game.battleship.ships.ShipType;

public record ShipSunk(Seat owner, ShipType type) implements BattleshipEvent {
}
