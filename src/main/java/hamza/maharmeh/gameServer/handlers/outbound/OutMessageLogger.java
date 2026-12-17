package hamza.maharmeh.gameServer.handlers.outbound;

import com.google.protobuf.TextFormat;
import hamza.maharmeh.messages.ServerEnvelope;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;

import java.util.logging.Logger;

public class OutMessageLogger extends ChannelOutboundHandlerAdapter {

    Logger logger = Logger.getLogger(OutMessageLogger.class.getName());
    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if((msg instanceof ServerEnvelope m) && !m.hasHeartBeat()) logger.info("Output " + TextFormat.printer().emittingSingleLine(true).printToString(m));
        ctx.write(msg, promise);
    }
}
