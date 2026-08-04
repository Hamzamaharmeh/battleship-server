package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.exceptions.IllegalActionException;
import hamza.maharmeh.gameServer.handlers.events.AuthSuccessEvent;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.springframework.security.authentication.BadCredentialsException;

public class ExceptionHandler extends ChannelInboundHandlerAdapter {

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        // don't do anything for now

        if(cause instanceof BadCredentialsException) {
            ctx.channel().write();
        }else if(cause instanceof IllegalActionException) {
            ctx.channel().writeAndFlush(new Message(MessageType.NOT_OK));
        }else {
            ctx.channel().write(new Message(MessageType.NOT_OK, cause.getMessage()));
        }
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if(evt instanceof AuthSuccessEvent) {
            ctx.pipeline().remove(AuthenticationHandler.class);
        }
    }
}
