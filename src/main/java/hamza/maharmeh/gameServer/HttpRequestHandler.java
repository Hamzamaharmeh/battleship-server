package hamza.maharmeh.gameServer;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import org.springframework.stereotype.Component;

// One instance (Spring bean) is shared by every connection; safe because it keeps no per-connection state
@ChannelHandler.Sharable
@Component
public class HttpRequestHandler extends SimpleChannelInboundHandler<FullHttpRequest> {
    private final String wsUri = "/websocket";
    @Override
    public void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) throws Exception {
        if(wsUri.equalsIgnoreCase(request.uri())) {
            ctx.fireChannelRead(request.retain());
        }
    }
}
