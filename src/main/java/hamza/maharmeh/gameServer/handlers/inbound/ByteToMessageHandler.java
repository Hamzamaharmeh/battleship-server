package hamza.maharmeh.gameServer.handlers.inbound;

import hamza.maharmeh.messages.ClientEnvelope;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.BinaryWebSocketFrame;

public class ByteToMessageHandler extends SimpleChannelInboundHandler<BinaryWebSocketFrame> {

    @Override
    public void channelRead0(ChannelHandlerContext ctx, BinaryWebSocketFrame msg) throws Exception {
        ClientEnvelope envelope = ClientEnvelope.parseFrom(msg.content().nioBuffer());

        switch (envelope.getPayloadCase()) {
            case JOIN_MATCHMAKING, CANCEL_MATCHMAKING, QUIT, HEART_BEAT, GAME, PAYLOAD_NOT_SET ->
                ctx.fireChannelRead(envelope);
            case DISCONNECTED, RECONNECTED, JOIN_GAME ->
                throw new IllegalArgumentException("Clients can not send " + envelope.getPayloadCase());
            case null -> throw new NullPointerException();
        }
    }

}
