package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.gameServer.auth.Authenticator;
import hamza.maharmeh.gameServer.game.PlayerInfo;
import hamza.maharmeh.gameServer.game.meta.GameManager;
import hamza.maharmeh.gameServer.game.meta.MatchMakingManager;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;
import hamza.maharmeh.gameServer.ChannelAttributes;
import hamza.maharmeh.gameServer.handlers.OnlinePlayers;
import hamza.maharmeh.gameServer.handlers.events.AuthSuccessEvent;
import hamza.maharmeh.util.ThreadPool;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.DefaultFullHttpResponse;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.HttpVersion;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.util.ReferenceCountUtil;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Identifies the player on a new connection by asking the configured Authenticator,
 * then removes itself from the pipeline (see ExceptionHandler).
 */
@ChannelHandler.Sharable
@Component
public class AuthenticationHandler extends ChannelInboundHandlerAdapter {

    private static final Logger logger = Logger.getLogger(AuthenticationHandler.class.getName());
    private final OnlinePlayers onlinePlayers;
    private final Authenticator authenticator;
    private final MatchMakingManager matchMakingManager;
    private final ThreadPool threadPool;
    private final GameManager gameManager;

    public AuthenticationHandler(Authenticator authenticator,
                                 MatchMakingManager matchMakingManager,
                                 ThreadPool threadPool,
                                 GameManager gameManager,
                                 OnlinePlayers onlinePlayers) {
        this.authenticator = authenticator;
        this.matchMakingManager = matchMakingManager;
        this.threadPool = threadPool;
        this.gameManager = gameManager;
        this.onlinePlayers = onlinePlayers;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (!(msg instanceof FullHttpRequest request)) {
            ReferenceCountUtil.release(msg);
            return;
        }
        // potential db call
        threadPool.executeVirtualOnce(() -> {
            Optional<PlayerInfo> player;
            try {
                player = authenticator.authenticate(request);
            } catch (RuntimeException e) {
                logger.log(Level.INFO, "Authentication failed", e);
                player = Optional.empty();
            }
            if (player.isEmpty()) {
                closeChannel(ctx,request);
                return;
            }

            final PlayerInfo info = player.get();
            request.setUri(new QueryStringDecoder(request.uri()).path());

            ctx.executor().execute(() -> {

                if(!ctx.channel().isActive()) {
                    request.release();
                    return;
                }

                ctx.pipeline().remove(AuthenticationHandler.class);
                boolean owner = onlinePlayers.connect(info.id());
                ctx.channel().attr(ChannelAttributes.firstChannel)
                        .set(owner);
                if(!owner) {
                    closeChannel(ctx,request);
                    return;
                }
                ctx.channel().attr(ChannelAttributes.playerSession)
                        .set(new PlayerSession(ctx.channel(), matchMakingManager, info, gameManager));

                ctx.fireChannelRead(request);
            });
        });
    }
    private void closeChannel(ChannelHandlerContext ctx,FullHttpRequest request) {
        request.release();
        ctx.writeAndFlush(new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.UNAUTHORIZED))
                .addListener(ChannelFutureListener.CLOSE);
    }

}
