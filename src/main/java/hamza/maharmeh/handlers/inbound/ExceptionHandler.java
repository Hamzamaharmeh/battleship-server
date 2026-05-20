package hamza.maharmeh.handlers.inbound;

import hamza.maharmeh.dto.Message;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import tools.jackson.databind.ObjectMapper;

public class ExceptionHandler extends ChannelInboundHandlerAdapter {

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        // don't do anything for now
        IO.println(cause.getMessage());
    }

}
