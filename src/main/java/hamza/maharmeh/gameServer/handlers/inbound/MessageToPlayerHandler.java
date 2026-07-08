package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.gameServer.game.Player;
import hamza.maharmeh.gameServer.handlers.ChannelAttributes;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class MessageToPlayerHandler extends SimpleChannelInboundHandler<Message> {

    @Override
    public void channelRead0(ChannelHandlerContext ctx, Message msg) throws Exception {
        // Should I just give the player object the message and let it make the calls
        // because after all this is just the network layer. it shouldn't care about the game
        MessageType type = msg.type();
        Channel channel = ctx.channel();
        Player player = channel.attr(ChannelAttributes.player).get();
        player.receiveMessage(msg);
        ctx.fireChannelRead(msg);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        Player player = ctx.channel().attr(ChannelAttributes.player).get();
        if(player.isInGame())player.quitGame();
        if(player.isInMatchMaking())player.cancelMatchMaking();
    }
}
