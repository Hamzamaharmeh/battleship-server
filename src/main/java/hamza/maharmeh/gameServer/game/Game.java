package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.gameServer.game.meta.player.Player;


public interface Game {
    void start();
    void join(Player player);
    void sendMessageToPlayer(Player player,Message message);
    void receiveFromPlayer(Player player, Message message);
    String getId();
}
