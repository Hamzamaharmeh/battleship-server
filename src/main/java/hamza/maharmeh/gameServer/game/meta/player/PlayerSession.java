package hamza.maharmeh.gameServer.game.meta.player;

import hamza.maharmeh.dto.messages.*;
import hamza.maharmeh.gameServer.game.GameRoom;
import hamza.maharmeh.gameServer.game.GameType;
import hamza.maharmeh.gameServer.game.Outcome;
import hamza.maharmeh.gameServer.game.meta.GameRepository;
import hamza.maharmeh.gameServer.game.meta.mailbox.MatchMaking;
import hamza.maharmeh.model.PlayerData;
import io.netty.channel.Channel;
import lombok.Getter;

import java.util.Optional;


public class PlayerSession {

    private final Channel channel;
    private final MatchMaking matchMaking;
    private final PlayerData playerData;
    private final GameRepository gameRepository;
    private volatile GameType curGame;
    @Getter
    private volatile boolean inMatchMaking;
    @Getter
    private boolean disconnected;
    private volatile String roomId;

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
        if(!(msg instanceof ClientMessage clientMessage)){
            writeNotOkMessage(msg, "Not a client message");
            return;
        }
        switch(clientMessage) {
            case JoinMatchmakingMessage m -> joinMatchMaking(m);
            case CancelMatchmakingMessage m -> cancelMatchMaking(m);
            case ReconnectedMessage m -> reconnect(m);
            case DisconnectedMessage m -> disconnected(m);
            case RoomMessage m -> forwardToRoom(m);
            case GameMessage m -> forwardToRoom(m);
        }
    }

    // Player as in the object above it interacting with the game
    public void receiveMessageFromGame(Message msg) {
        channel.pipeline().writeAndFlush(msg);
    }

    public boolean isInGame() {
        return this.roomId != null && this.gameRepository.find(roomId).isPresent();
    }
    public void joinRoom(GameRoom<?,?> room) {
        roomId = room.getId();
        inMatchMaking = false;
        gameRepository.assignPlayer(playerData.getId(), roomId);
        room.getInputBox().submit(this,new JoinGameMessage());
    }
    public void leaveRoom() {
        this.roomId = null;
    }

    private void forwardToRoom(ClientMessage msg) {
        Optional<GameRoom<?,?>> room = roomId == null ? Optional.empty() : gameRepository.find(roomId);

        room.ifPresentOrElse(
                r -> r.getInputBox().submit(this,msg),
                () -> writeNotOkMessage(msg, "Not in a game")
        );
    }
    private void joinMatchMaking(JoinMatchmakingMessage msg) {
        if(!inMatchMaking && !this.isInGame()){
            this.inMatchMaking = true;
            GameType gameType = msg.gameType();
            this.curGame = gameType;
            matchMaking.join(this,gameType);
            writeOkMessage(msg);
        }else if(inMatchMaking){
            writeNotOkMessage(msg,"Can't cancel matchmaking because player is already in matchmaking");
        }else {
            writeNotOkMessage(msg,"Can't cancel matchmaking because player is already in a game");
        }
    }

    private void cancelMatchMaking(Message msg) {
        if(this.inMatchMaking && !this.isInGame()){
            matchMaking.leave(this,this.curGame);
            inMatchMaking = false;
            this.curGame = null;
            writeOkMessage(msg);
        }else if(!this.isInGame()){
            writeNotOkMessage(msg, "Can't cancel matchmaking because player in a game");
        }else {
            writeNotOkMessage(msg, "Can't cancel matchmaking because player is not in a game");
        }
    }

    private void reconnect(ReconnectedMessage msg) {
        if(!this.isInGame()){
            gameRepository.findRoom(this.playerData.getId()).ifPresentOrElse(
                    r ->  r.getInputBox().submit(this,msg), ()-> writeNotOkMessage(msg, "No game to connect to")
            );
        }
    }
    private void disconnected(DisconnectedMessage msg) {
        this.disconnected = true;
        if(this.inMatchMaking) {
            matchMaking.leave(this,this.curGame);
            this.inMatchMaking = false;
        }
        if(this.roomId != null) {
            forwardToRoom(msg);
        }
    }

    // Called by the room when a game ends; the session stays in the room for a possible rematch
    public void recordResult(Outcome.Result result) {
        switch(result) {
            case WIN -> playerData.incrementWins(curGame);
            case LOSS -> playerData.incrementLosses(curGame);
            case DRAW -> { } // PlayerData doesn't track draws yet
        }
    }
    public String id() {
        return playerData.getId();
    }

    private void writeOkMessage(Message prevMessage) {
        channel.pipeline().writeAndFlush(new OkMessage(prevMessage));
    }
    private void writeNotOkMessage(Message prevMessage,String reason) {
        channel.pipeline().writeAndFlush(new NotOkMessage(prevMessage,reason));
    }
}
