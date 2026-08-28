package hamza.maharmeh.gameServer.game.meta.player;

import hamza.maharmeh.dto.messages.JoinMessage;
import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.gameServer.game.GameType;
import hamza.maharmeh.gameServer.game.meta.GameRepository;
import hamza.maharmeh.gameServer.game.meta.MatchMaking;
import hamza.maharmeh.model.PlayerData;
import io.netty.channel.Channel;
import lombok.Getter;


public class PlayerSession {

    private final Channel channel;
    private final MatchMaking matchMaking;
    private final PlayerData playerData;
    private final GameRepository gameRepository;
    private GameType curGame;
    private Player player;
    @Getter
    private boolean inMatchMaking;
    @Getter
    private boolean disconnected;

    public PlayerSession(Channel channel,
                         MatchMaking matchMaking,
                         PlayerData playerData,
                         GameRepository gameRepository) {
        this.channel = channel;
        this.matchMaking = matchMaking;
        this.playerData = playerData;
        this.gameRepository = gameRepository;
        this.inMatchMaking = false;
    }

    // TODO Maybe I should find a  better way to eliminate the switch statements
    public void receiveMessageFromClient(Message msg){
        switch(msg.type()) {
            case MessageType.JOIN -> joinMatchMaking((JoinMessage) msg);
            case MessageType.CANCEL_JOIN -> cancelMatchMaking();
            case MessageType.RE_CONNECTED -> reconnect(msg);
            case MessageType.DISCONNECTED -> disconnected(msg);
            default -> player.getCurrentGame().receiveFromPlayer(player,msg);
        }
    }

    // Player as in the object above it interacting with the game
    public void receiveMessageFromGame(Message msg) {
        switch(msg.type()) {
            case MessageType.WIN -> win();
            case MessageType.LOSE -> lose();
        }
        channel.pipeline().writeAndFlush(msg);
    }

    public boolean isInGame() {
        return this.player != null && this.player.isInGame();
    }

    // Does this get called from more than one thread ?
    // if so it will result in ghost players in the match making

    private void joinMatchMaking(JoinMessage msg) {
        if(!inMatchMaking && this.player == null){
            this.inMatchMaking = true;
            GameType gameType = msg.gameType();
            this.curGame = gameType;
            this.player = new Player(this,this.playerData.getId());
            matchMaking.join(this.player,gameType);
        }
    }

    private void cancelMatchMaking() {
        if(this.inMatchMaking && !this.isInGame()){
            matchMaking.leave(this.player,this.curGame);
            inMatchMaking = false;
            this.curGame = null;
        }
    }

    private void reconnect(Message msg) {
        if(!this.isInGame()){
            String gameId = playerData.getPrevGameId();
            if(gameId != null && !gameId.isEmpty() && gameRepository.hasGame(gameId)) {
                var game = gameRepository.get(gameId);
                this.player = new Player(this,this.playerData.getId());
                game.receiveFromPlayer(this.player,msg);
            }
        }
    }
    private void disconnected(Message msg) {
        this.disconnected = true;
        if(this.isInGame()) {
            this.player.getCurrentGame().receiveFromPlayer(this.player,msg);
        }
    }

    private void win() {
        this.player = null;
        playerData.incrementWins(curGame);
    }

    private void lose() {
        this.player = null;
        playerData.incrementLosses(curGame);
    }
}
