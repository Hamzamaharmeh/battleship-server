package hamza.maharmeh.gameServer.handlers;

import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;
import io.netty.util.AttributeKey;

public class ChannelAttributes {
    public static final AttributeKey<PlayerSession> playerSession = AttributeKey.valueOf("playerSession");
}
