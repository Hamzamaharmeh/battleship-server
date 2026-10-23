package hamza.maharmeh.examples.battleship.moves;

import hamza.maharmeh.examples.rules.GameMove;

public sealed interface BattleshipMove extends GameMove permits BoardSetup, FireTorpedo, RequestRematch {
}
