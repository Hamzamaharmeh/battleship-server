package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.dto.messages.PlayMessage;
import hamza.maharmeh.exceptions.IllegalActionException;

public abstract class TurnBasedTwoPlayersGame<G extends GameData<G,P>, P extends Player<G,P>> {
    private P player1;
    private P player2;
    private P turn;
    private boolean gameIsOver = false;
    private boolean gameStarted = false; // might not need it;


    protected abstract  void changeGameState(P player, PlayMessage playMessage);
    protected abstract boolean isMoveLegal(P player, PlayMessage playMessage);
    protected abstract boolean isWinning(P player,PlayMessage playMessage);
    protected abstract G createGameData(P player,P opponent);
    protected abstract void initialSetup(P player1, P player2);
    protected abstract void sendMessagesAfterPlay(P player1, P opponent);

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
    public synchronized void join(P player) {
        if(this.player1 == null) {
            this.player1 = player;
        }else {
            this.player2 = player;
        }
    }

    public void play(P player,PlayMessage playMessage) {

        if(gameIsOver ||
                !turn.equals(player) ||
                !isMoveLegal(player, playMessage)) {
            throw new IllegalActionException();
        }

        changeGameState(player, playMessage);
        // should the messages be sent from the change game state method
        // or should they have their own message like sendPlayersMessages
        // to inform them of the result of the play
        // for now I'm going to go with a seperate method
        sendMessagesAfterPlay(player,player.equals(player1) ? player2 : player1);
        this.turn = player.equals(player1) ? player2 : player1;

        if(isWinning(player,playMessage)) {
            gameIsOver = true;
            win(player);
        }

    }
    public void quit(P player) {
        lose(player);
    }


    protected P getPlayer1() {
        return this.player1;
    }
    protected P getPlayer2() {
        return this.player2;
    }


    private void lose(P player) {
        sendMessageToPlayer(player,MessageType.LOSE);
        if(player.equals(player1)) {
            sendMessageToPlayer(player2,MessageType.WIN);
        }else {
            sendMessageToPlayer(player1,MessageType.WIN);
        }
    }

    private void win(P player) {
        sendMessageToPlayer(player,MessageType.WIN);
        if(player.equals(player1)) {
            sendMessageToPlayer(player2,MessageType.LOSE);
        }else {
            sendMessageToPlayer(player1,MessageType.LOSE);
        }
    }
    protected void sendMessageToPlayer(P player, Message message) {
        player.receiveMessageFromGame(message);
    }
    protected void sendMessageToPlayer(P player, MessageType type) {
        player.receiveMessageFromGame(new Message(type));
    }
}
