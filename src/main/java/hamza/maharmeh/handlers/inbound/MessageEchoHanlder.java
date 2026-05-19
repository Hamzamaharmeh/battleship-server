package hamza.maharmeh.handlers.inbound;

import hamza.maharmeh.dto.Message;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class MessageEchoHanlder extends SimpleChannelInboundHandler<Message> {

    @Override
    public void channelRead0(ChannelHandlerContext ctx, Message msg) throws Exception {
        ctx.write(msg);
    }
}
