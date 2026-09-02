package hamza.maharmeh.gameServer.game.meta.mailbox;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.gameServer.game.meta.player.Player;

import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

public interface PolledMailBox extends MailBox {
    DrainPipeline drain();
    void clear();
}
