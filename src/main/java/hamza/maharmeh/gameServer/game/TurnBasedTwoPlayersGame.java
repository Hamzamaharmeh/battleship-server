package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.dto.messages.PlayMessage;
import hamza.maharmeh.exceptions.IllegalActionException;

public abstract class TurnBasedTwoPlayersGame {
    private Player player1;
    private Player player2;
    private Player turn;
    private boolean gameIsOver = false;
    private boolean gameStarted = false; // might not need it;


    protected abstract  Message changeGameState(Player player, PlayMessage playMessage);
    protected abstract boolean isMoveLegal(Player player, PlayMessage playMessage);
    protected abstract boolean isWinning(Player player,PlayMessage playMessage);
    protected abstract GameData createGameData(Player player,Player opponent);
    protected abstract void initialSetup(Player player1, Player player2);
    protected abstract void sendMessagesAfterPlay(Player player1, Player opponent,Message msg);
    protected abstract void receiveMessageFromPlayer(Player player,Message msg);

    public void start() {
        var p1Data = createGameData(player1,player2);
        var p2Data = createGameData(player2,player1);
        this.player1.receiveMessageFromGame(new Message(MessageType.GAME_STARTED));
        this.player1.setGameData(p1Data);
        this.player2.setGameData(p2Data);
        this.player2.receiveMessageFromGame(new Message(MessageType.GAME_STARTED));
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

       var msg = changeGameState(player, playMessage);
        sendMessagesAfterPlay(player,player.equals(player1) ? player2 : player1,msg);
        this.turn = player.equals(player1) ? player2 : player1;

        if(isWinning(player,playMessage)) {
            gameIsOver = true;
            win(player);
        }

    }
    public void quit(Player player) {
        lose(player);
    }


    protected Player getPlayer1() {
        return this.player1;
    }
    protected Player getPlayer2() {
        return this.player2;
    }


    private void lose(Player player) {
        sendMessageToPlayer(player,MessageType.LOSE);
        if(player.equals(player1)) {
            sendMessageToPlayer(player2,MessageType.WIN);
        }else {
            sendMessageToPlayer(player1,MessageType.WIN);
        }
    }

    private void win(Player player) {
        sendMessageToPlayer(player,MessageType.WIN);
        if(player.equals(player1)) {
            sendMessageToPlayer(player2,MessageType.LOSE);
        }else {
            sendMessageToPlayer(player1,MessageType.LOSE);
        }
    }
    protected void sendMessageToPlayer(Player player, Message message) {
        player.receiveMessageFromGame(message);
    }
    protected void sendMessageToPlayer(Player player, MessageType type) {
        player.receiveMessageFromGame(new Message(type));
    }
}
