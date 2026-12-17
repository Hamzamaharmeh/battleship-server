package hamza.maharmeh.gameServer.handlers.outbound;

import hamza.maharmeh.messages.ServerEnvelope;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.http.websocketx.BinaryWebSocketFrame;

public class MessageToFrame extends ChannelOutboundHandlerAdapter {

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if(msg instanceof ServerEnvelope envelope){
            msg = new BinaryWebSocketFrame(Unpooled.wrappedBuffer(envelope.toByteArray()));
        }
        ctx.write(msg, promise);
    }
}
