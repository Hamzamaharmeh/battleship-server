package hamza.maharmeh.gameServer.handlers.outbound;

import hamza.maharmeh.dto.messages.HeartBeatMessage;
import hamza.maharmeh.dto.messages.Message;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;

import java.util.logging.Logger;

public class OutMessageLogger extends ChannelOutboundHandlerAdapter {

    Logger logger = Logger.getLogger(OutMessageLogger.class.getName());
    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if((msg instanceof Message m) && !(m instanceof HeartBeatMessage)) logger.info("Output " + m.toString());
        ctx.write(msg, promise);
    }
}
