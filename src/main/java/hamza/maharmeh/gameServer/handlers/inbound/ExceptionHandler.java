package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.messages.NotOk;
import hamza.maharmeh.messages.ServerEnvelope;
import hamza.maharmeh.gameServer.handlers.events.AuthSuccessEvent;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleStateEvent;

public class ExceptionHandler extends ChannelInboundHandlerAdapter {

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        ctx.channel().writeAndFlush(ServerEnvelope.newBuilder()
                .setNotOk(NotOk.newBuilder().setInfo(String.valueOf(cause.getMessage())))
                .build());
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if(evt instanceof IdleStateEvent) {
            ctx.close();
        }
    }

}
