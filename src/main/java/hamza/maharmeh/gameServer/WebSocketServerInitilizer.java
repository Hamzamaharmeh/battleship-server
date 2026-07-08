package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.handlers.inbound.*;
import hamza.maharmeh.gameServer.handlers.outbound.MessageToFrame;
import hamza.maharmeh.gameServer.handlers.outbound.OutMessageLogger;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.cors.CorsConfig;
import io.netty.handler.codec.http.cors.CorsConfigBuilder;
import io.netty.handler.codec.http.cors.CorsHandler;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.util.concurrent.DefaultEventExecutorGroup;
import io.netty.util.concurrent.EventExecutorGroup;
import org.springframework.stereotype.Component;

@Component
public class WebSocketServerInitilizer extends ChannelInitializer<Channel> {

    // SHould I make all the handlers as components ?
    private final EventExecutorGroup eventExecutorGroup = new DefaultEventExecutorGroup(1);
    private final AuthenticationHandler authHandler;
    private final HttpRequestHandler httpRequestHandler;

    public WebSocketServerInitilizer(AuthenticationHandler authHandler,
                                     HttpRequestHandler httpRequestHandler) {
        this.authHandler = authHandler;
        this.httpRequestHandler = httpRequestHandler;
    }
    @Override
    protected void initChannel(Channel ch) throws Exception {
        CorsConfig corsConfig = CorsConfigBuilder.forAnyOrigin()
                .allowedRequestMethods(HttpMethod.GET,HttpMethod.POST,HttpMethod.OPTIONS)
                .allowedRequestHeaders("*")
                .build();
        ch.pipeline().addLast(
                new HttpServerCodec(),
                new HttpObjectAggregator(65536),
                new CorsHandler(corsConfig),
                authHandler,
                httpRequestHandler,
                new WebSocketServerProtocolHandler("/websocket"),
                new TextFrameHandler(),
                new InMessageLogger(),
                new MessageToPlayerHandler(),
                // Not sure about this one
                // Should I let the game object handle all the message calls
                new MessageEchoHandler(),
                new ExceptionHandler(),
                // outbound
                new MessageToFrame(),
                new OutMessageLogger()
        );
    }



}
