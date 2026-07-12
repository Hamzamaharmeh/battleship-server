package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.gameServer.game.Player;
import hamza.maharmeh.gameServer.handlers.ChannelAttributes;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class MessageToPlayerHandler extends SimpleChannelInboundHandler<Message> {

    @Override
    public void channelRead0(ChannelHandlerContext ctx, Message msg) throws Exception {
        Player player = ctx.channel().attr(ChannelAttributes.player).get();
        player.receiveMessageFromClient(msg);
        ctx.fireChannelRead(msg);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        Player player = ctx.channel().attr(ChannelAttributes.player).get();
        if(player.isInGame())player.receiveMessageFromClient(new Message(MessageType.QUIT));
        if(player.isInMatchMaking())player.receiveMessageFromClient(new Message(MessageType.CANCEL_JOIN));
    }
}
