package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.gameServer.game.meta.mailbox.MailBox;
import hamza.maharmeh.gameServer.game.meta.player.Player;


public interface Game {
    void start();
    void sendMessageToPlayer(Player player,Message message);
    String getId();
    boolean isGameOver();
    MailBox getInputMailBox();
}
