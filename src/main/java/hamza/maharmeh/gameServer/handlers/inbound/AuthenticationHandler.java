package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.gameServer.game.MatchMaking;
import hamza.maharmeh.gameServer.game.Player;
import hamza.maharmeh.gameServer.game.PlayerSession;
import hamza.maharmeh.gameServer.handlers.ChannelAttributes;
import hamza.maharmeh.gameServer.handlers.events.AuthSuccessEvent;
import hamza.maharmeh.model.PlayerData;
import hamza.maharmeh.service.PlayerDataService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpHeaderNames;
import org.springframework.stereotype.Component;

@ChannelHandler.Sharable
@Component
public class AuthenticationHandler extends ChannelInboundHandlerAdapter {

    private final PlayerDataService playerDataService;
    private final MatchMaking matchMaking;
    public AuthenticationHandler(PlayerDataService playerDataService,
                                 MatchMaking matchMaking) {
        this.playerDataService = playerDataService;
        this.matchMaking = matchMaking;
    }
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if((msg instanceof FullHttpRequest request)){
            if(request.headers().contains(HttpHeaderNames.AUTHORIZATION)){
                String token = request.headers().get(HttpHeaderNames.AUTHORIZATION).substring("Bearer ".length());

                // TODO a database request is running in that method
                PlayerData data = playerDataService.getDataFromToken(token);

                ctx.channel().attr(ChannelAttributes.playerSession).set(new PlayerSession(ctx.channel(),matchMaking, data));
                ctx.fireUserEventTriggered(new AuthSuccessEvent());
                ctx.fireChannelRead(request);
            }else {
                // send an error
            }
        }else {
          // throw an error or something
        }
    }

    // probably should have an exceptoin handler here or something
}
