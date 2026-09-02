package hamza.maharmeh.gameServer.game.meta.mailbox;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.gameServer.game.meta.player.Player;

import java.util.Iterator;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
public class DrainPipeline {

    private int limit = Integer.MAX_VALUE;
    private BiPredicate<Player, Message> drainIf = (p,m) -> true;
    private BiPredicate<Player,Message> drainUntilInclusive =  (p, m) -> false;
    private BiPredicate<Player,Message> drainUntil = (p,m) -> false;
    Iterable<StandardMailBox.Envelope> iterable;

    public DrainPipeline(Iterable<StandardMailBox.Envelope> it) {
        this.iterable = it;
    }
    public DrainPipeline limit(int limit) {
        this.limit = limit;
        return this;
    }
    public DrainPipeline drainIf(BiPredicate<Player,Message> predicate) {
        this.drainIf = predicate;
        return this;
    }
    public DrainPipeline drainUntilInclusive(BiPredicate<Player,Message> predicate) {
        this.drainUntilInclusive = predicate;
        return this;
    }

    public DrainPipeline drainUntil(BiPredicate<Player,Message> predicate) {
        this.drainUntil = predicate;
        return this;
    }

    public void consume(BiConsumer<Player,Message> consumer){
        int count = 0;
        Iterator<StandardMailBox.Envelope> iterator = iterable.iterator();
        while(iterator.hasNext() && count < limit){
            var e = iterator.next();

            if(drainIf.test(e.sender(),e.message())) {
                if(drainUntil.test(e.sender(),e.message())) {
                    break;
                }
                consumer.accept(e.sender(),e.message());
                iterator.remove();
                count++;
                if(drainUntilInclusive.test(e.sender(),e.message())) {
                    break;
                }
            }
        }
    }
}
