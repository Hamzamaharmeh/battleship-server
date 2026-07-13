package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.gameServer.game.battleship.BattleshipGameData;

// should I also add G and P parameters
public interface GameData<G extends GameData<G,P>,P extends Player<G,P>> {
    P opponent();
    TurnBasedTwoPlayersGame<G,P> currentGame();
}
