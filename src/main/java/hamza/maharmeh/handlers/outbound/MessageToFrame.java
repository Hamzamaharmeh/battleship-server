package hamza.maharmeh.handlers.outbound;

import hamza.maharmeh.dto.Message;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import tools.jackson.databind.ObjectMapper;

public class MessageToFrame extends ChannelOutboundHandlerAdapter {

    private ObjectMapper mapper = new ObjectMapper();
    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if((msg instanceof Message)){
            String text = mapper.writeValueAsString(msg);
            msg = new TextWebSocketFrame(text);
        }
        ctx.write(msg, promise);
    }
}
