package hamza.maharmeh.handlers;

import hamza.maharmeh.game.Game;
import hamza.maharmeh.game.Player;
import io.netty.util.AttributeKey;

public class ChannelAttributes {
    public static final AttributeKey<Boolean> inMatchMaking = AttributeKey.valueOf("inMatchMaking");
    public static final AttributeKey<Game> currentGame =  AttributeKey.valueOf("currentGame");
    public static final AttributeKey<Player> player = AttributeKey.valueOf("player");
}
