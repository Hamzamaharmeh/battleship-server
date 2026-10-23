package hamza.maharmeh.gameServer.game.meta.player;

import hamza.maharmeh.dto.messages.*;
import hamza.maharmeh.gameServer.game.GameRoom;
import hamza.maharmeh.gameServer.game.PlayerInfo;
import hamza.maharmeh.gameServer.game.meta.GameRepository;
import hamza.maharmeh.gameServer.game.meta.MatchMakingManager;
import io.netty.channel.Channel;



public class PlayerSession {

    private final Channel channel;
    private final MatchMakingManager matchMakingManager;
    private final PlayerInfo player;
    private final GameRepository gameRepository;

    public PlayerSession(Channel channel,
                         MatchMakingManager matchMakingManager,
                         PlayerInfo player,
                         GameRepository gameRepository) {
        this.channel = channel;
        this.matchMakingManager = matchMakingManager;
        this.player = player;
        this.gameRepository = gameRepository;
    }

    public void receiveMessageFromClient(Message msg){
        if(!(msg instanceof ClientMessage clientMessage)){
            writeNotOkMessage(msg, "Not a client message");
            return;
        }
        switch(clientMessage) {
            case JoinMatchmakingMessage m -> matchMakingManager.submit(this, m);
            case CancelMatchmakingMessage m -> matchMakingManager.submit(this, m);
            case ReconnectedMessage m -> reconnect(m);
            case DisconnectedMessage m -> disconnected(m);
            case HeartBeatMessage _ -> channel.pipeline().writeAndFlush(new HeartBeatMessage());
            case RoomMessage m -> forwardToRoom(m);
            case GameMessage m -> forwardToRoom(m);
        }
    }

    public void receiveMessageFromGame(Message msg) {
        channel.pipeline().writeAndFlush(msg);
    }

    public boolean isInGame() {
        return gameRepository.findRoom(player.id()).isPresent();
    }
    /**
     * Assigns the player to the room and sends the join. The room removes the assignment if it rejects them.
     */
    public void joinRoom(GameRoom room) {
        enterRoom(room.getId());
        room.getInputBox().submit(this,new JoinGameMessage());
    }
    public void enterRoom(String roomId) {
        gameRepository.assignPlayer(player.id(), roomId);
    }
    public void leaveRoom(String roomId) {
        gameRepository.unassignPlayer(player.id(), roomId);
    }

    private void forwardToRoom(ClientMessage msg) {
        gameRepository.findRoom(player.id()).ifPresentOrElse(
                r -> r.getInputBox().submit(this,msg),
                () -> writeNotOkMessage(msg, "Not in a game")
        );
    }
    private void reconnect(ReconnectedMessage msg) {
        gameRepository.findRoom(player.id()).ifPresentOrElse(
                r ->  r.getInputBox().submit(this,msg), ()-> writeNotOkMessage(msg, "No game to connect to")
        );
    }
    private void disconnected(DisconnectedMessage msg) {
        matchMakingManager.submit(this, msg);
        gameRepository.findRoom(player.id()).ifPresent(r -> r.getInputBox().submit(this,msg));
    }

    public String id() {
        return player.id();
    }
    public PlayerInfo playerInfo() {
        return player;
    }

    private void writeNotOkMessage(Message prevMessage,String reason) {
        channel.pipeline().writeAndFlush(new NotOkMessage(prevMessage,reason));
    }
}
