package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.*;
import hamza.maharmeh.gameServer.game.meta.mailbox.MailBox;
import hamza.maharmeh.gameServer.game.meta.player.Player;
import hamza.maharmeh.gameServer.game.meta.mailbox.PolledMailBox;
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
    private final MailBox outputMailBox;
    @Getter
    private final PolledMailBox inputMailBox;
    private final TimedTaskScheduler timedTaskScheduler = new TimedTaskScheduler();
    private long waitingTickedId;
    public TurnBasedTwoPlayersGame(String id, MailBox mailBox, PolledMailBox inputBox) {
        this.id = id;
        this.outputMailBox = mailBox;
        this.inputMailBox = inputBox;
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

    private void join(Player player) {
        if((this.player1 != null && this.player1.equals(player)) ||
                (this.player2 != null && this.player2.equals(player))) return;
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

    protected void messageHandler(Player player, Message msg) {
        switch(msg.type()) {
            case MessageType.PLAY -> {
                PlayMessage m = (PlayMessage) msg;
                if(canPlay(player,m)) {
                    play(player, (PlayMessage) msg);
                    sendMessageToPlayer(player, new OkMessage(msg));
                }else {
                    sendMessageToPlayer(player,new NotOkMessage(msg));
                }
            }
            case MessageType.QUIT -> {
                quit(player);
                sendMessageToPlayer(player,new OkMessage(msg));
            }
            case MessageType.JOIN_GAME -> this.join(player);

        }
    }
    public void gameTick() {
        if(isGameOver()) return;
        inputMailBox.drain().consume(this::messageHandler);
    }
    // not sure if I need these methods now that I have the mail box setup
    public void sendMessageToPlayer(Player player, Message message) {
        outputMailBox.submit(player,message);
        // Old code
        //player.receiveMessageFromGame(message);
    }
    public void sendMessageToPlayer(Player player, MessageType type) {
        this.sendMessageToPlayer(player, new Message(type));
    }
    private boolean canPlay(Player player,PlayMessage message) {
        return !isGameOver && turn.equals(player) && isMoveLegal(player,message);
    }
    private void play(Player player,PlayMessage playMessage) {

       var msg = changeGameState(player, playMessage);
        sendMessagesAfterPlay(player,player.opponent(),msg);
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

    protected void lose(Player player) {
        setGameOver(true);
        sendMessageToPlayer(player,MessageType.LOSE);
        sendMessageToPlayer(player.opponent(),MessageType.WIN);
    }

    protected void win(Player player) {
        setGameOver(true);
        sendMessageToPlayer(player,MessageType.WIN);
        sendMessageToPlayer(player.opponent(),MessageType.LOSE);
    }
}
