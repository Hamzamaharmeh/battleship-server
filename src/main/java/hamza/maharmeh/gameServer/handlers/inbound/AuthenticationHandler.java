package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.gameServer.game.meta.GameManager;
import hamza.maharmeh.gameServer.game.meta.mailbox.MatchMaking;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;
import hamza.maharmeh.gameServer.handlers.ChannelAttributes;
import hamza.maharmeh.gameServer.handlers.events.AuthSuccessEvent;
import hamza.maharmeh.model.PlayerData;
import hamza.maharmeh.service.PlayerDataService;
import hamza.maharmeh.util.ThreadPool;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpHeaderNames;
import org.springframework.stereotype.Component;

@ChannelHandler.Sharable
@Component
public class AuthenticationHandler extends ChannelInboundHandlerAdapter {

    // I think these should be removed somewhere else
    private final PlayerDataService playerDataService;
    private final MatchMaking matchMaking;
    private final ThreadPool threadPool;
    private final GameManager gameManager;
    public AuthenticationHandler(PlayerDataService playerDataService,
                                 MatchMaking matchMaking,
                                 ThreadPool threadPool,
                                 GameManager gameManager) {
        this.playerDataService = playerDataService;
        this.matchMaking = matchMaking;
        this.threadPool = threadPool;
        this.gameManager = gameManager;
    }
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if((msg instanceof FullHttpRequest request)){
            if(request.headers().contains(HttpHeaderNames.AUTHORIZATION)){
                String token = request.headers().get(HttpHeaderNames.AUTHORIZATION).substring("Bearer ".length());

                // Because of the database query
                threadPool.execute(() -> {
                    PlayerData data = playerDataService.getDataFromToken(token);
                    ctx.channel().attr(ChannelAttributes.playerSession).set(new PlayerSession(ctx.channel(),matchMaking, data,gameManager));
                    ctx.fireUserEventTriggered(new AuthSuccessEvent());
                    ctx.fireChannelRead(request);
                });

            }else {
                // send an error
            }
        }else {
          // throw an error or something
        }
    }

    // probably should have an exceptoin handler here or something
}
