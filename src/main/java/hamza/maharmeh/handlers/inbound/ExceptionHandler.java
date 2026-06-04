package hamza.maharmeh.handlers.inbound;

import hamza.maharmeh.model.messages.AuthenticationMessage;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public class ExceptionHandler extends ChannelInboundHandlerAdapter {

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        // don't do anything for now
        IO.println(cause.getMessage());
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if(evt instanceof AuthenticationMessage) {
            ctx.pipeline().remove(AuthenticationHandler.class);
        }
    }
}
