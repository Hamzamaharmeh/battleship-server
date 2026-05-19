package hamza.maharmeh.game;

import hamza.maharmeh.dto.PlayMessage;
import io.netty.channel.Channel;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


public class Game {

    private final GameSymbol[][] grid;
    private Map<Channel,Player> playerLookup = new HashMap<>();
    private Player currentPlayer;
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
        this.currentPlayer.gameStarted();
        this.currentPlayer.opponent().gameStarted();
    }
    public void play(Player player,int row, int col) {

        if(gameIsOver ||
           !currentPlayer.equals(player) ||
           grid[row][col] != GameSymbol.NONE) return;

        GameSymbol symbol = player.symbol();
        grid[row][col] =  symbol;

        if(isWinning(row,col)) {
            gameIsOver = true;
            player.win();
            player.opponent().lose();
            return;
        }

        var msg = new PlayMessage(row,col);
        player.playMade(msg);
        player.opponent().playMade(msg);
        this.currentPlayer = player.opponent();
    }

    public void quit(Player player) {
        player.lose();
        player.opponent().win();
    }
    public synchronized void join(Player player) {
        if(this.currentPlayer == null) {
            this.currentPlayer = player;
            player.setSymbol(GameSymbol.X);
        }else {
            this.currentPlayer.setOpponent(player);
            player.setOpponent(this.currentPlayer);
            player.setSymbol(GameSymbol.O);
        }
    }
    // add the diagonal support later
    private boolean isWinning(int row, int col) {
        return checkLine(row,col,1,0,grid[row][col]) ||
                checkLine(row,col,0,1,grid[row][col]) ;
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
