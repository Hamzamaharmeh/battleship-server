package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.dto.messages.Message;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class MessageEchoHandler extends SimpleChannelInboundHandler<Message> {

    @Override
    public void channelRead0(ChannelHandlerContext ctx,  Message msg) throws Exception {
        ctx.pipeline().writeAndFlush(msg);
    }
}
