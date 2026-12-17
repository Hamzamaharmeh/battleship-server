package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.messages.ClientEnvelope;
import hamza.maharmeh.messages.Disconnected;
import hamza.maharmeh.messages.Reconnected;
import hamza.maharmeh.gameServer.game.meta.GameRepository;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;
import hamza.maharmeh.gameServer.ChannelAttributes;
import hamza.maharmeh.gameServer.handlers.OnlinePlayers;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;

@ChannelHandler.Sharable
public class MessageToPlayerHandler extends SimpleChannelInboundHandler<ClientEnvelope> {

    private final GameRepository gameRepository;
    private final OnlinePlayers onlinePlayers;
    public  MessageToPlayerHandler(
                                   GameRepository gameRepository,
                                   OnlinePlayers onlinePlayers) {
        this.gameRepository = gameRepository;
        this.onlinePlayers = onlinePlayers;
    }

    @Override
    public void channelRead0(ChannelHandlerContext ctx, ClientEnvelope msg) throws Exception {
        PlayerSession player = ctx.channel().attr(ChannelAttributes.playerSession).get();
        player.receiveMessageFromClient(msg);
        ctx.fireChannelRead(msg);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        PlayerSession playerSession = ctx.channel().attr(ChannelAttributes.playerSession).get();
        if(playerSession != null) {
            playerSession.receiveMessageFromClient(ClientEnvelope.newBuilder()
                    .setDisconnected(Disconnected.getDefaultInstance())
                    .build());
            
            if(ctx.channel().attr(ChannelAttributes.firstChannel).get())
                onlinePlayers.disconnect(playerSession.id());

        }
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if(evt instanceof WebSocketServerProtocolHandler.HandshakeComplete) {
            PlayerSession player = ctx.channel().attr(ChannelAttributes.playerSession).get();
            gameRepository.findRoom(player.id()).ifPresent(room -> room.getInputBox().submit(player, ClientEnvelope.newBuilder()
                    .setReconnected(Reconnected.getDefaultInstance())
                    .build()));
        }

        ctx.fireUserEventTriggered(evt);
    }
}
