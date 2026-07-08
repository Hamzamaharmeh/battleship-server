package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.game.Player;
import hamza.maharmeh.gameServer.handlers.ChannelAttributes;
import hamza.maharmeh.model.PlayerData;
import hamza.maharmeh.repository.PlayerDataRepository;
import hamza.maharmeh.service.JwtService;
import hamza.maharmeh.service.PlayerDataService;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import io.netty.util.AttributeKey;
import org.springframework.stereotype.Component;

@Component
public class HttpRequestHandler extends SimpleChannelInboundHandler<FullHttpRequest> {
    private final String wsUri = "/websocket";
    private final PlayerDataService playerDataService;
    public HttpRequestHandler(PlayerDataService playerDataService) {
        this.playerDataService = playerDataService;
    }
    @Override
    public void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) throws Exception {
        if(wsUri.equalsIgnoreCase(request.uri())) {
            ctx.fireChannelRead(request.retain());
        }
    }
}
