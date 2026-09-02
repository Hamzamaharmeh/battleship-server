package hamza.maharmeh.gameServer.game.meta.mailbox;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.gameServer.game.meta.player.Player;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class StandardMailBox implements PolledMailBox {

    public record Envelope(Player sender, Message message){}
    private final Queue<Envelope> envelopes = new ConcurrentLinkedQueue<>();

    public void submit(Player player, Message message){
        envelopes.add(new Envelope(player,message));
    }

    public DrainPipeline drain() {
        return new DrainPipeline(envelopes);
    }
    public void clear() {
        envelopes.clear();
    }
}
