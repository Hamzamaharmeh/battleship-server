package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.JoinMessage;
import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.model.PlayerData;
import io.netty.channel.Channel;

import java.util.HashMap;

public class PlayerSession {

    private final Channel channel;
    private final MatchMaking matchMaking;
    private final PlayerData playerData;
    private GameType curGame;
    private Player player;

    public PlayerSession(Channel channel,  MatchMaking matchMaking, PlayerData playerData) {
        this.channel = channel;
        this.matchMaking = matchMaking;
        this.playerData = playerData;
        this.player = new Player(this);
    }

    // TODO Maybe I should find a  better way to eliminate the switch statements
    public void receiveMessageFromClient(Message msg){
        switch(msg.type()) {
            case MessageType.JOIN -> joinMatchMaking((JoinMessage) msg);
            case MessageType.CANCEL_JOIN -> cancelMatchMaking();
            default -> player.messageReceived(msg);
        }
    }

    // Player as in the object above it interacting with the game

    public void receiveMessageFromPlayer(Message msg) {
        switch(msg.type()) {
            case MessageType.WIN: {
                win();
                break;
            }
            case MessageType.LOSE: {
                lose();
                break;
            }
        }
        channel.pipeline().writeAndFlush(msg);
    }

    // Does this get called from more than one thread ?
    // if so it will result in ghost players in the match making

    // I think the session should hold the inMatchmaking variable
    // but the player also uses it
    private void joinMatchMaking(JoinMessage msg) {
        if(!player.isInMatchMaking()){
            player.setInMatchMaking(true);
            GameType gameType = msg.gameType();
            this.curGame = gameType;
            matchMaking.join(player,gameType);
        }
    }
    private void cancelMatchMaking() {
        if(player.isInMatchMaking() && !player.inGame()){
            matchMaking.leave(this.player,this.curGame);
            player.setInMatchMaking(false);
            this.player = null;
            this.curGame = null;
        }
    }

    private void win() {
        playerData.incrementWins(curGame);
    }
    private void lose() {
        playerData.incrementLosses(curGame);
    }

    // I heared that delegation methods stink but idk
    public boolean isInGame() {
        return player.isInGame();
    }
    public boolean isInMatchMaking() {
        return player.isInMatchMaking();
    }
}
