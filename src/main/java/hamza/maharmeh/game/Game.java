package hamza.maharmeh.game;

import hamza.maharmeh.dto.PlayMessage;
import hamza.maharmeh.exceptions.IllegalActionException;
import io.netty.channel.Channel;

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
    // mark for deletion
    public Game(Channel channel1, Channel channel2) {
        grid = new GameSymbol[5][5];
        Arrays.stream(grid).forEach(row -> Arrays.fill(row,GameSymbol.NONE));
    }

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

        if(isWinning(row,col)) {
            gameIsOver = true;
            player.win();
            player.opponent().lose();
            return;
        }

        var msg = new PlayMessage(row,col,symbol);
        player.opponent().playMade(msg);
        this.turn = player.opponent();
    }

    public void quit(Player player) {
        player.lose();
        player.opponent().win();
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
        return checkLine(0,col,1,0,grid[row][col]) ||
                checkLine(row,0,0,1,grid[row][col]) ;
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
