package hamza.maharmeh.gameServer.game.meta.mailbox;

import hamza.maharmeh.messages.ClientEnvelope;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;

import java.util.Iterator;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
public class DrainPipeline {

    private int limit = Integer.MAX_VALUE;
    private ConditionalPipeline keepCondition = new ConditionalPipeline(this, (p, m) -> true);
    private ConditionalPipeline dropCondition = new ConditionalPipeline(this, (p, m) -> true);
    private BiPredicate<PlayerSession,ClientEnvelope> drainUntilInclusive =  (p, m) -> false;
    private BiPredicate<PlayerSession,ClientEnvelope> drainUntil = (p, m) -> false;
    Iterable<StandardMailBox.Envelope> iterable;

    public DrainPipeline(Iterable<StandardMailBox.Envelope> it) {
        this.iterable = it;
    }
    public DrainPipeline limit(int limit) {
        this.limit = limit;
        return this;
    }

    /**
     *
     * @param predicate decides whether to drain or keep it in the mailbox
     * @return
     */
    public ConditionalPipeline drainIfOrKeep(BiPredicate<PlayerSession,ClientEnvelope> predicate) {
        this.keepCondition = new ConditionalPipeline(this, predicate);
        return keepCondition;
    }

    public ConditionalPipeline drainIfOrDrop(BiPredicate<PlayerSession,ClientEnvelope> predicate) {
        this.dropCondition = new ConditionalPipeline(this, predicate);
        return dropCondition;
    }
    public DrainPipeline untilInclusive(BiPredicate<PlayerSession,ClientEnvelope> predicate) {
        this.drainUntilInclusive = predicate;
        return this;
    }

    public DrainPipeline until(BiPredicate<PlayerSession,ClientEnvelope> predicate) {
        this.drainUntil = predicate;
        return this;
    }

    public void consume(BiConsumer<PlayerSession, ClientEnvelope> consumer){
        int count = 0;
        Iterator<MailBox.Envelope> iterator = iterable.iterator();
        while(iterator.hasNext() && count < limit){
            var e = iterator.next();

            if(!dropCondition.test(e.sender(),e.message())) {
                iterator.remove();
                continue;
            }
            if(!keepCondition.test(e.sender(),e.message())) {
                continue;
            }
            if(drainUntil.test(e.sender(),e.message())) {
                break;
            }
            iterator.remove();
            consumer.accept(e.sender(),e.message());
            count++;
            if(drainUntilInclusive.test(e.sender(),e.message())) {
                break;
            }
        }
    }
}
