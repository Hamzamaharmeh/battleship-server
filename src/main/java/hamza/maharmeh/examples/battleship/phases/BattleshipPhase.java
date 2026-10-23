package hamza.maharmeh.examples.battleship.phases;

import hamza.maharmeh.examples.rules.GamePhase;

public sealed interface BattleshipPhase extends GamePhase permits SetupPhase, ActionPhase, FinishedPhase {
}
