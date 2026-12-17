package hamza.maharmeh.gameServer.game.meta.mailbox;

import hamza.maharmeh.messages.ClientEnvelope;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;

public interface MailBox {
    void submit(PlayerSession player, ClientEnvelope message);
    public record Envelope(PlayerSession sender, ClientEnvelope message){}
}
