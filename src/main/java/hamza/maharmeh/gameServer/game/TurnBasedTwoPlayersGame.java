package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.dto.messages.PlayMessage;
import hamza.maharmeh.exceptions.IllegalActionException;
import hamza.maharmeh.gameServer.game.meta.MailBox;
import hamza.maharmeh.gameServer.game.meta.player.Player;
import hamza.maharmeh.gameServer.util.TimedTaskScheduler;
import lombok.Getter;
import lombok.Setter;

public abstract class TurnBasedTwoPlayersGame implements Game {
    private Player player1;
    private Player player2;
    private Player turn;
    @Getter
    @Setter
    private boolean isGameOver = false;
    private boolean gameStarted = false; // might not need it;
    @Getter
    private final String id;
    private final MailBox mailBox;
    private final TimedTaskScheduler timedTaskScheduler = new TimedTaskScheduler();
    private long waitingTickedId;
    public TurnBasedTwoPlayersGame(String id, MailBox mailBox) {
        this.id = id;
        this.mailBox = mailBox;
    }

    protected abstract  Message changeGameState(Player player, PlayMessage playMessage);
    protected abstract boolean isMoveLegal(Player player, PlayMessage playMessage);
    protected abstract boolean isWinning(Player player,PlayMessage playMessage);
    protected abstract GameData createGameData(Player player, Player opponent);
    protected abstract void initialSetup(Player player1, Player player2);
    protected abstract void sendMessagesAfterPlay(Player player1, Player opponent,Message msg);


    public void start() {
        var p1Data = createGameData(player1,player2);
        var p2Data = createGameData(player2,player1);
        sendMessageToPlayer(this.player1,new Message(MessageType.GAME_STARTED));
        this.player1.setGameData(p1Data);
        this.player2.setGameData(p2Data);
        sendMessageToPlayer(this.player1,new Message(MessageType.GAME_STARTED));
        this.turn = player1;
        initialSetup(player1, player2);
    }

    public synchronized void join(Player player) {
        if(this.player1 == null) {
            this.player1 = player;
            waitingTickedId = timedTaskScheduler.schedule(10, () -> {
                sendMessageToPlayer(player1, new Message(MessageType.WIN, "Waiting for opponent to connect"));
            });
        }else {
            this.player2 = player;
            timedTaskScheduler.cancel(waitingTickedId);
            start();
        }
    }

    public void receiveFromPlayer(Player player, Message msg) {
        switch(msg.type()) {
            case MessageType.PLAY -> play(player, (PlayMessage) msg);
            case MessageType.QUIT -> quit(player);
        }
    }

    // not sure if I need these methods now that I have the mail box setup
    public void sendMessageToPlayer(Player player, Message message) {
        mailBox.submit(player,message);
        // Old code
        //player.receiveMessageFromGame(message);
    }
    public void sendMessageToPlayer(Player player, MessageType type) {
        this.sendMessageToPlayer(player, new Message(type));
    }

    private void play(Player player,PlayMessage playMessage) {

        if(isGameOver ||
                !turn.equals(player) ||
                !isMoveLegal(player, playMessage)) {
            throw new IllegalActionException();
        }

       var msg = changeGameState(player, playMessage);
        sendMessagesAfterPlay(player,player.equals(player1) ? player2 : player1,msg);
        this.turn = player.equals(player1) ? player2 : player1;

        if(isWinning(player,playMessage)) {
            isGameOver = true;
            win(player);
        }

    }

    private void quit(Player player) {
        lose(player);
    }
    protected Player getPlayer1() {
        return this.player1;
    }
    protected Player getPlayer2() {
        return this.player2;
    }

    protected void setPlayer1(Player player) {
        this.player1 = player;
    }
    protected void setPlayer2(Player player) {
        this.player2 = player;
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

}
