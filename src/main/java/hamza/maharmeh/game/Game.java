package hamza.maharmeh.game;

import hamza.maharmeh.model.messages.PlayMessage;
import hamza.maharmeh.exceptions.IllegalActionException;

import java.util.Arrays;


public class Game {

    private final GameSymbol[][] grid;
    private Player player1;
    private Player player2;
    private Player turn;
    private final int width = 5;
    private final int height = 5;
    private final int winCount = 3;
    private boolean gameIsOver = false;
    private boolean gameStarted = false; // might not need it;

    public Game() {
        grid = new GameSymbol[5][5];
        Arrays.stream(grid).forEach(row -> Arrays.fill(row,GameSymbol.NONE));
    }

    public void start() {
        GameData p1Data = new GameData(player2,this,GameSymbol.X);
        GameData p2Data = new GameData(player1,this,GameSymbol.O);
        this.player1.gameStarted(p1Data);
        this.player2.gameStarted(p2Data);
        this.turn = player1;
    }
    public void play(Player player,int row, int col) {

        if(gameIsOver ||
           !turn.equals(player) ||
           grid[row][col] != GameSymbol.NONE) {

            throw new IllegalActionException();
        }

        GameSymbol symbol = player.symbol();
        grid[row][col] =  symbol;


        var msg = new PlayMessage(row,col,symbol);
        player.opponent().playMade(msg);
        this.turn = player.opponent();

        if(isWinning(row,col)) {
            gameIsOver = true;
            win(player);
            return;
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
    public synchronized void join(Player player) {
        if(this.player1 == null) {
            this.player1 = player;
        }else {
            this.player2 = player;
        }
    }
    // add the diagonal support later
    private boolean isWinning(int row, int col) {
        int diag1 = Math.min(row,col);
        int diag2 = Math.min(row,width - col);
        return checkLine(0,col,1,0,grid[row][col]) ||
                checkLine(row,0,0,1,grid[row][col]) ||
                checkLine(row - diag1, col - diag1,1,1,grid[row][col]) ||
                checkLine(row - diag2, col + diag2, 1,-1,grid[row][col]);
    }
    private boolean checkLine(int startRow, int startCol, int dRow,int dCol,GameSymbol symbol) {
        int count = 0;
        while(count < this.winCount
                && startRow < this.width && startRow >= 0
                && startCol < this.height && startCol >= 0) {

            if(grid[startRow][startCol].equals(symbol)) {
                count++;
            }else {
                count = 0;
            }
            startRow += dRow;
            startCol += dCol;
        }
        return count == this.winCount;
    }
}
