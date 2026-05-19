package hamza.maharmeh;

import hamza.maharmeh.game.Player;
import hamza.maharmeh.handlers.*;
import hamza.maharmeh.handlers.inbound.*;
import hamza.maharmeh.handlers.outbound.MessageToFrame;
import hamza.maharmeh.handlers.outbound.OutMessageLogger;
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

public class WebSocketServerInitilizer extends ChannelInitializer<Channel> {

    private final EventExecutorGroup eventExecutorGroup = new DefaultEventExecutorGroup(1);
    @Override
    protected void initChannel(Channel ch) throws Exception {
        ch.attr(ChannelAttributes.inMatchMaking).set(false);
        ch.attr(ChannelAttributes.currentGame).set(null);
        ch.attr(ChannelAttributes.player).set(new Player(ch));
        CorsConfig corsConfig = CorsConfigBuilder.forAnyOrigin()
                .allowedRequestMethods(HttpMethod.GET,HttpMethod.POST,HttpMethod.OPTIONS)
                .allowedRequestHeaders("*")
                .build();
        ch.pipeline().addLast(
                new HttpServerCodec(),
                new HttpObjectAggregator(65536),
                new CorsHandler(corsConfig),
                new HttpRequestHandler("/websocket"),
                new WebSocketServerProtocolHandler("/websocket"),
                new TextFrameHandler(),
                new InMessageLogger(),
                new EventHandler(),
                new MessageHandler(),
                new ExceptionHandler(),
                // outbound
                new MessageToFrame(),
                new OutMessageLogger()
        );
    }



}
