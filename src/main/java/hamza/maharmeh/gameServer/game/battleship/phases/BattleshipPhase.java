package hamza.maharmeh.gameServer.game.battleship.phases;

import hamza.maharmeh.gameServer.game.GamePhase;

public sealed interface BattleshipPhase extends GamePhase permits SetupPhase, ActionPhase, FinishedPhase {
}
