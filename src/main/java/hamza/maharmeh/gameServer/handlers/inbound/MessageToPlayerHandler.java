package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.dto.messages.CancelMatchmakingMessage;
import hamza.maharmeh.dto.messages.DisconnectedMessage;
import hamza.maharmeh.dto.messages.Message;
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
        // Coule maybe use the thread pool in the future;
        //threadPool.execute(() -> player.receiveMessageFromClient(msg));
        player.receiveMessageFromClient(msg);
        ctx.fireChannelRead(msg);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        PlayerSession playerSession = ctx.channel().attr(ChannelAttributes.playerSession).get();
        if(playerSession != null) {
            playerSession.receiveMessageFromClient(new DisconnectedMessage());
        }
    }
}
