package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.dto.messages.HeartBeatMessage;
import hamza.maharmeh.dto.messages.Message;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

import java.util.logging.Logger;

public class InMessageLogger extends SimpleChannelInboundHandler<Message> {

    private final Logger logger = Logger.getLogger(InMessageLogger.class.getName());

    @Override
    public void channelRead0(ChannelHandlerContext ctx, Message msg) throws Exception {
        if(!(msg instanceof HeartBeatMessage))logger.info("Input " + msg.toString());
        ctx.fireChannelRead(msg);
    }
}
