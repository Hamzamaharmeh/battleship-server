package hamza.maharmeh.gameServer.game.meta.mailbox;

import hamza.maharmeh.dto.messages.ClientMessage;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;

public interface MailBox {
    void submit(PlayerSession player, ClientMessage message);
    public record Envelope(PlayerSession sender, ClientMessage message){}
}
