package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.PlayMessage;
import hamza.maharmeh.exceptions.IllegalActionException;

public abstract class TurnBasedTwoPlayersGame {
    private Player player1;
    private Player player2;
    private Player turn;
    private boolean gameIsOver = false;
    private boolean gameStarted = false; // might not need it;


    protected abstract  void changeGameState(Player player, PlayMessage playMessage);
    protected abstract boolean isMoveLegal(Player player, PlayMessage playMessage);
    protected abstract boolean isWinning(Player player,PlayMessage playMessage);
    protected abstract GameData createGameData(Player player);
    protected abstract void initialSetup(Player player1, Player player2);

    public void start() {
        GameData p1Data = createGameData(player1);
        GameData p2Data = createGameData(player2);
        this.player1.gameStarted(p1Data);
        this.player2.gameStarted(p2Data);
        this.turn = player1;
        initialSetup(player1, player2);
    }
    public synchronized void join(Player player) {
        if(this.player1 == null) {
            this.player1 = player;
        }else {
            this.player2 = player;
        }
    }

    public void play(Player player,PlayMessage playMessage) {

        if(gameIsOver ||
                !turn.equals(player) ||
                !isMoveLegal(player, playMessage)) {
            throw new IllegalActionException();
        }

        changeGameState(player, playMessage);

        player.opponent().playMade(playMessage);
        this.turn = player.opponent();

        if(isWinning(player,playMessage)) {
            gameIsOver = true;
            win(player);
        }

    }
    public void quit(Player player) {
        lose(player);
    }

    private void lose(Player player) {
        player.lose();
        if(player.equals(player1)) {
            player2.win();
        }else {
            player1.win();
        }
    }

    private void win(Player player) {
        player.win();
        if(player.equals(player1)) {
            player2.lose();
        }else {
            player1.lose();
        }
    }
}
