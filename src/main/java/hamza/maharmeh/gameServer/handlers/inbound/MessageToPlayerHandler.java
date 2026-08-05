package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.gameServer.game.Player;
import hamza.maharmeh.gameServer.game.PlayerSession;
import hamza.maharmeh.gameServer.handlers.ChannelAttributes;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class MessageToPlayerHandler extends SimpleChannelInboundHandler<Message> {

    @Override
    public void channelRead0(ChannelHandlerContext ctx, Message msg) throws Exception {
        PlayerSession player = ctx.channel().attr(ChannelAttributes.playerSession).get();
        player.receiveMessageFromClient(msg);
        ctx.fireChannelRead(msg);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        PlayerSession playerSession = ctx.channel().attr(ChannelAttributes.playerSession).get();
        if(playerSession.isInGame())playerSession.receiveMessageFromClient(new Message(MessageType.QUIT));
        if(playerSession.isInMatchMaking())playerSession.receiveMessageFromClient(new Message(MessageType.CANCEL_JOIN));
    }
}
