package hamza.maharmeh.gameServer.game.room.mailbox;

import hamza.maharmeh.messages.ClientEnvelope;
import hamza.maharmeh.gameServer.game.session.PlayerSession;

public interface MailBox {
    void submit(PlayerSession player, ClientEnvelope message);
    public record Envelope(PlayerSession sender, ClientEnvelope message){}
}
