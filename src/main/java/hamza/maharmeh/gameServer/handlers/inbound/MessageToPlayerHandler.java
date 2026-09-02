package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;
import hamza.maharmeh.gameServer.handlers.ChannelAttributes;
import hamza.maharmeh.util.ThreadPool;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.springframework.stereotype.Component;

@Component
public class MessageToPlayerHandler extends SimpleChannelInboundHandler<Message> {

    private final ThreadPool threadPool;
    public  MessageToPlayerHandler(ThreadPool threadPool) {
        this.threadPool = threadPool;
    }

    @Override
    public void channelRead0(ChannelHandlerContext ctx, Message msg) throws Exception {
        PlayerSession player = ctx.channel().attr(ChannelAttributes.playerSession).get();
        threadPool.execute(() -> player.receiveMessageFromClient(msg));
        ctx.fireChannelRead(msg);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        PlayerSession playerSession = ctx.channel().attr(ChannelAttributes.playerSession).get();
        if(playerSession.isInGame()){
            threadPool.execute(() -> playerSession.receiveMessageFromClient(new Message(MessageType.DISCONNECTED)));
        }
        // what if the player finds the game right after the first if statement
        // then what ?
        if(playerSession.isInMatchMaking()) {
            threadPool.execute(() -> playerSession.receiveMessageFromClient(new Message(MessageType.CANCEL_MATCH_MAKING)));
        }
    }
}
