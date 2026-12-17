package hamza.maharmeh.gameServer.handlers.inbound;

import com.google.protobuf.TextFormat;
import hamza.maharmeh.messages.ClientEnvelope;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

import java.util.logging.Logger;

public class InMessageLogger extends SimpleChannelInboundHandler<ClientEnvelope> {

    private final Logger logger = Logger.getLogger(InMessageLogger.class.getName());

    @Override
    public void channelRead0(ChannelHandlerContext ctx, ClientEnvelope msg) throws Exception {
        if(!msg.hasHeartBeat())logger.info("Input " + TextFormat.printer().emittingSingleLine(true).printToString(msg));
        ctx.fireChannelRead(msg);
    }
}
