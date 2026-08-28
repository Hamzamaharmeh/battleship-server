package hamza.maharmeh.gameServer.game.meta;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.gameServer.game.meta.player.Player;

/**
 * The main point of the mail box is to allow the game manager to
 * monitor the messages output of the game so it can delete it from it's map
 * to not leak memory
 */
public interface MailBox {

    void submit(Player player, Message message);
}
