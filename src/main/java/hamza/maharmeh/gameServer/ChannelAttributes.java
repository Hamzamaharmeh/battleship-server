package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;
import io.netty.util.AttributeKey;

public class ChannelAttributes {
    public static final AttributeKey<PlayerSession> playerSession = AttributeKey.valueOf("playerSession");
    public static final AttributeKey<Boolean> firstChannel = AttributeKey.valueOf("firstChannel");
}
