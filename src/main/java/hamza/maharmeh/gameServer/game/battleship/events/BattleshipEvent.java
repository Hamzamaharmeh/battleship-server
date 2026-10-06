package hamza.maharmeh.gameServer.game.battleship.events;

import hamza.maharmeh.gameServer.game.GameEvent;

public sealed interface BattleshipEvent extends GameEvent permits ShotFired, ShipSunk {
}
