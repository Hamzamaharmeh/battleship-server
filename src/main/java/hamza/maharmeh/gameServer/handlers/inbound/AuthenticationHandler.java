package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.gameServer.game.GameType;
import hamza.maharmeh.gameServer.game.meta.GameManager;
import hamza.maharmeh.gameServer.game.meta.mailbox.MatchMaking;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;
import hamza.maharmeh.gameServer.handlers.ChannelAttributes;
import hamza.maharmeh.gameServer.handlers.events.AuthSuccessEvent;
import hamza.maharmeh.model.PlayerData;
import hamza.maharmeh.service.PlayerDataService;
import hamza.maharmeh.util.ThreadPool;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.DefaultFullHttpResponse;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.HttpVersion;
import io.netty.handler.codec.http.QueryStringDecoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;

@ChannelHandler.Sharable
@Component
public class AuthenticationHandler extends ChannelInboundHandlerAdapter {

    // I think these should be removed somewhere else
    private final PlayerDataService playerDataService;
    private final MatchMaking matchMaking;
    private final ThreadPool threadPool;
    private final GameManager gameManager;
    // Testing only: lets a client log in as ws://.../websocket?player=<name> without a token.
    // Anyone can then play as any name, so this must stay off outside local testing.
    private final boolean devMode;
    public AuthenticationHandler(PlayerDataService playerDataService,
                                 MatchMaking matchMaking,
                                 ThreadPool threadPool,
                                 GameManager gameManager,
                                 @Value("${game.auth.dev-mode:false}") boolean devMode) {
        this.playerDataService = playerDataService;
        this.matchMaking = matchMaking;
        this.threadPool = threadPool;
        this.gameManager = gameManager;
        this.devMode = devMode;
    }
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if((msg instanceof FullHttpRequest request)){
            if(devMode) {
                devLogin(ctx, request);
            }else if(request.headers().contains(HttpHeaderNames.AUTHORIZATION)){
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

    private void devLogin(ChannelHandlerContext ctx, FullHttpRequest request) {
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        String name = query.parameters().getOrDefault("player", List.of()).stream().findFirst().orElse("");
        if(name.isBlank()) {
            request.release();
            ctx.writeAndFlush(new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.UNAUTHORIZED))
                    .addListener(ChannelFutureListener.CLOSE);
            return;
        }
        // The later handlers only accept the exact path "/websocket", so drop the query string
        request.setUri(query.path());
        PlayerData data = new PlayerData(name, new EnumMap<>(GameType.class), new EnumMap<>(GameType.class), null, null);
        ctx.channel().attr(ChannelAttributes.playerSession).set(new PlayerSession(ctx.channel(), matchMaking, data, gameManager));
        ctx.fireUserEventTriggered(new AuthSuccessEvent());
        ctx.fireChannelRead(request);
    }

    // probably should have an exceptoin handler here or something
}
