package hamza.maharmeh.handlers.inbound;

import hamza.maharmeh.dto.Message;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import tools.jackson.databind.ObjectMapper;

public class ExceptionHandler extends ChannelInboundHandlerAdapter {

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt)throws Exception {
        if(evt instanceof Message m) {
            ObjectMapper mapper = new  ObjectMapper();
            String messageAsText = mapper.writeValueAsString(m);
            ctx.writeAndFlush(new TextWebSocketFrame(messageAsText));
        }
    }
}
