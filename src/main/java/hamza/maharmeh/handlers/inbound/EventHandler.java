package hamza.maharmeh.handlers.inbound;

import hamza.maharmeh.dto.Message;

import hamza.maharmeh.handlers.ChannelAttributes;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleUserEventChannelHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import tools.jackson.databind.ObjectMapper;

public class EventHandler extends SimpleUserEventChannelHandler<Message> {

    @Override
    public void eventReceived(ChannelHandlerContext ctx, Message msg) {
        Channel channel = ctx.channel();
        switch(msg.type()) {
            case LOSE, WIN ->
                channel.attr(ChannelAttributes.currentGame).set(null);

            case GAME_STARTED ->
                channel.attr(ChannelAttributes.inMatchMaking).set(false);
        }
        ctx.writeAndFlush(msg);
    }
}
