package hamza.maharmeh.gameServer.game.battleship.moves;

import hamza.maharmeh.gameServer.game.GameMove;

public sealed interface BattleshipMove extends GameMove permits BoardSetup, FireTorpedo, RequestRematch {
}
