package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.messages.ClientEnvelope;
import hamza.maharmeh.messages.Disconnected;
import hamza.maharmeh.messages.ReconnectToken;
import hamza.maharmeh.messages.ServerEnvelope;
import hamza.maharmeh.gameServer.game.session.GameRepository;
import hamza.maharmeh.gameServer.game.session.PlayerSession;
import hamza.maharmeh.gameServer.ChannelAttributes;
import hamza.maharmeh.gameServer.handlers.OnlinePlayers;
import hamza.maharmeh.util.ReconnectTokens;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;

@ChannelHandler.Sharable
public class MessageToPlayerHandler extends SimpleChannelInboundHandler<ClientEnvelope> {

    private final GameRepository gameRepository;
    private final OnlinePlayers onlinePlayers;
    private final ReconnectTokens reconnectTokens;
    public  MessageToPlayerHandler(
                                   GameRepository gameRepository,
                                   OnlinePlayers onlinePlayers,
                                   ReconnectTokens reconnectTokens) {
        this.gameRepository = gameRepository;
        this.onlinePlayers = onlinePlayers;
        this.reconnectTokens = reconnectTokens;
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

            String token = ctx.channel().attr(ChannelAttributes.reconnectToken).get();
            if(token != null)
                reconnectTokens.startExpiration(token);

            if(ctx.channel().attr(ChannelAttributes.firstChannel).get())
                onlinePlayers.disconnect(playerSession.id());

        }
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if(evt instanceof WebSocketServerProtocolHandler.HandshakeComplete) {
            PlayerSession player = ctx.channel().attr(ChannelAttributes.playerSession).get();
            String token = ctx.channel().attr(ChannelAttributes.reconnectToken).get();
            if(token != null) {
                player.receiveMessageFromGame(ServerEnvelope.newBuilder()
                        .setReconnectToken(ReconnectToken.newBuilder().setToken(token))
                        .build());
            }
        }

        ctx.fireUserEventTriggered(evt);
    }
}
