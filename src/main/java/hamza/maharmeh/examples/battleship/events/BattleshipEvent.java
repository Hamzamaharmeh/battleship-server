package hamza.maharmeh.examples.battleship.events;

import hamza.maharmeh.examples.rules.GameEvent;

public sealed interface BattleshipEvent extends GameEvent permits ShotFired, ShipSunk {
}
