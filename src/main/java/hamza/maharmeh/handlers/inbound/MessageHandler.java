package hamza.maharmeh.handlers.inbound;

import hamza.maharmeh.dto.Message;
import hamza.maharmeh.dto.MessageType;
import hamza.maharmeh.game.Game;
import hamza.maharmeh.game.MatchMaking;
import hamza.maharmeh.game.Player;
import hamza.maharmeh.handlers.ChannelAttributes;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class MessageHandler extends SimpleChannelInboundHandler<Message> {

    @Override
    public void channelRead0(ChannelHandlerContext ctx, Message msg) throws Exception {
        MessageType type = msg.type();
        Channel channel = ctx.channel();
        boolean inMatchMaking = channel.attr(ChannelAttributes.inMatchMaking).get();
        Game currentGame = channel.attr(ChannelAttributes.currentGame).get();
        Player player = channel.attr(ChannelAttributes.player).get();
        switch(type) {
            case JOIN -> {
                if(!inMatchMaking && currentGame == null){
                    MatchMaking.join(player);
                    channel.attr(ChannelAttributes.inMatchMaking).set(true);
                }
            }
            case QUIT -> quit(channel);
            case PLAY ->
                    player.play(msg);
                currentGame.play(channel,(int)msg.get("row"),(int)msg.get("col"));

            case CANCEL_JOIN -> {
                if(inMatchMaking) {
                    MatchMaking.leave(channel);
                }
                channel.attr(ChannelAttributes.inMatchMaking).set(false);
                channel.writeAndFlush(msg);
            }

        }
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        var channel = ctx.channel();
        quit(channel);
        MatchMaking.leave(ctx.channel());
    }

    private void quit(Channel channel) {
        if(channel.attr(ChannelAttributes.currentGame).get() != null) {
            var game = channel.attr(ChannelAttributes.currentGame).getAndSet(null);
            game.quit(channel);
        }
    }
}
