package hamza.maharmeh.handlers.inbound;

import hamza.maharmeh.model.messages.AuthenticationMessage;
import hamza.maharmeh.model.messages.Message;
import hamza.maharmeh.service.JwtService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.SimpleChannelInboundHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@ChannelHandler.Sharable
@Component
public class AuthenticationHandler extends ChannelInboundHandlerAdapter {

    private final JwtService jwtService;
    public AuthenticationHandler(JwtService jwtService) {
        this.jwtService = jwtService;
    }
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if((msg instanceof AuthenticationMessage auth)){
            String token = auth.getToken();
            if(jwtService.isTokenValid(token)) {
                ctx.pipeline().fireUserEventTriggered(auth);
            }else {
                // send some error message
            }
        }else {
          // throw an error or something
        }
    }
}
