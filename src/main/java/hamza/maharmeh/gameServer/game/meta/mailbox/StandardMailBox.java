package hamza.maharmeh.gameServer.game.meta.mailbox;

import hamza.maharmeh.messages.ClientEnvelope;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class StandardMailBox implements PolledMailBox {

    private final Queue<Envelope> envelopes = new ConcurrentLinkedQueue<>();

    public void submit(PlayerSession player, ClientEnvelope message){
        envelopes.add(new Envelope(player,message));
    }

    public DrainPipeline drain() {
        return new DrainPipeline(envelopes);
    }
    public void clear() {
        envelopes.clear();
    }
}
