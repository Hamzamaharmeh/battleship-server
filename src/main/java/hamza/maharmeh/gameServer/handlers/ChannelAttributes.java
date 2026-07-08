package hamza.maharmeh.gameServer.handlers;

import hamza.maharmeh.gameServer.game.Player;
import io.netty.util.AttributeKey;

public class ChannelAttributes {
    public static final AttributeKey<Player> player = AttributeKey.valueOf("player");
}
