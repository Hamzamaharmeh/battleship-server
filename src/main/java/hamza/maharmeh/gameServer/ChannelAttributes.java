package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.game.session.PlayerSession;
import io.netty.util.AttributeKey;

public class ChannelAttributes {
    public static final AttributeKey<PlayerSession> playerSession = AttributeKey.valueOf("playerSession");
    public static final AttributeKey<String> reconnectToken = AttributeKey.valueOf("reconnectToken");
    public static final AttributeKey<Boolean> firstChannel = AttributeKey.valueOf("firstChannel");
}
