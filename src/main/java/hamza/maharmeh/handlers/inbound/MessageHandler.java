package hamza.maharmeh.handlers.inbound;

import hamza.maharmeh.dto.Message;
import hamza.maharmeh.dto.MessageType;
import hamza.maharmeh.dto.PlayMessage;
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
        Player player = channel.attr(ChannelAttributes.player).get();
        switch(type) {
            case JOIN -> {
                if(!player.isInMatchMaking() && !player.isInGame()){
                    player.joinMatchMaking();
                }
            }
            case QUIT -> player.leaveGame();
            case PLAY ->
                player.play((PlayMessage) msg);

            case CANCEL_JOIN -> {
                if(player.isInMatchMaking()) {
                    player.leaveMatchMaking();
                }
                channel.writeAndFlush(msg);
            }

        }
        ctx.fireChannelRead(msg);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        Player player = ctx.channel().attr(ChannelAttributes.player).get();
        if(player.isInGame())player.leaveGame();
        if(player.isInMatchMaking())player.leaveMatchMaking();
    }
}
