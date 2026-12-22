package hamza.maharmeh.gameServer.game.session;

import hamza.maharmeh.messages.*;
import hamza.maharmeh.gameServer.game.room.GameRoom;
import hamza.maharmeh.gameServer.game.api.PlayerInfo;
import hamza.maharmeh.gameServer.game.session.GameRepository;
import hamza.maharmeh.gameServer.game.matchmaking.MatchMakingManager;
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

    public void receiveMessageFromClient(ClientEnvelope msg){
        switch(msg.getPayloadCase()) {
            case JOIN_MATCHMAKING, CANCEL_MATCHMAKING -> matchMakingManager.submit(this, msg);
            case RECONNECTED -> reconnect(msg);
            case DISCONNECTED -> disconnected(msg);
            case HEART_BEAT -> receiveMessageFromGame(ServerEnvelope.newBuilder()
                    .setHeartBeat(HeartBeat.getDefaultInstance())
                    .build());
            case QUIT, JOIN_GAME, GAME -> forwardToRoom(msg);
            case PAYLOAD_NOT_SET -> writeNotOkMessage(msg, "Empty message");
            case null -> throw new NullPointerException();
        }
    }

    public void receiveMessageFromGame(ServerEnvelope msg) {
        channel.pipeline().writeAndFlush(msg);
    }

    public void writeOkMessage(ClientEnvelope prevMessage) {
        receiveMessageFromGame(ServerEnvelope.newBuilder()
                .setOk(Ok.newBuilder().setPreviousType(prevMessage.getPayloadCase().getNumber()))
                .build());
    }

    public void writeNotOkMessage(ClientEnvelope prevMessage, String reason) {
        receiveMessageFromGame(ServerEnvelope.newBuilder()
                .setNotOk(NotOk.newBuilder()
                        .setPreviousType(prevMessage.getPayloadCase().getNumber())
                        .setInfo(reason))
                .build());
    }

    public boolean isInGame() {
        return gameRepository.findRoom(player.id()).isPresent();
    }
    /**
     * Assigns the player to the room and sends the join. The room removes the assignment if it rejects them.
     */
    public void joinRoom(GameRoom room) {
        // TODO: pre-assignment writes GameManager.playerRooms directly, bypassing room events.
        //  It exists so matchmaking's isInGame() can't accept a second request before the room handles JOIN_GAME.
        //  The rejected join in GameRoom undoes it with leaveRoom, also bypassing events.
        enterRoom(room.getId());
        room.getInputBox().submit(this, ClientEnvelope.newBuilder()
                .setJoinGame(JoinGame.getDefaultInstance())
                .build());
    }
    public void enterRoom(long roomId) {
        gameRepository.assignPlayer(player.id(), roomId);
    }
    public void leaveRoom(long roomId) {
        gameRepository.unassignPlayer(player.id(), roomId);
    }

    private void forwardToRoom(ClientEnvelope msg) {
        gameRepository.findRoom(player.id()).ifPresentOrElse(
                r -> r.getInputBox().submit(this,msg),
                () -> writeNotOkMessage(msg, "Not in a game")
        );
    }
    private void reconnect(ClientEnvelope msg) {
        gameRepository.findRoom(player.id()).ifPresentOrElse(
                r ->  r.getInputBox().submit(this,msg), ()-> writeNotOkMessage(msg, "No game to connect to")
        );
    }
    private void disconnected(ClientEnvelope msg) {
        matchMakingManager.submit(this, msg);
        gameRepository.findRoom(player.id()).ifPresent(r -> r.getInputBox().submit(this,msg));
    }

    public String id() {
        return player.id();
    }
    public PlayerInfo playerInfo() {
        return player;
    }
}
