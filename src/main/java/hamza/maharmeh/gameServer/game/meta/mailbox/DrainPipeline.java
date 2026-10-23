package hamza.maharmeh.gameServer.game.meta.mailbox;

import hamza.maharmeh.dto.messages.ClientMessage;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;

import java.util.Iterator;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
public class DrainPipeline {

    private int limit = Integer.MAX_VALUE;
    private ConditionalPipeline keepCondition = new ConditionalPipeline(this, (p, m) -> true);
    private ConditionalPipeline dropCondition = new ConditionalPipeline(this, (p, m) -> true);
    private BiPredicate<PlayerSession,ClientMessage> drainUntilInclusive =  (p, m) -> false;
    private BiPredicate<PlayerSession,ClientMessage> drainUntil = (p, m) -> false;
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
    public ConditionalPipeline drainIfOrKeep(BiPredicate<PlayerSession,ClientMessage> predicate) {
        this.keepCondition = new ConditionalPipeline(this, predicate);
        return keepCondition;
    }

    public ConditionalPipeline drainIfOrDrop(BiPredicate<PlayerSession,ClientMessage> predicate) {
        this.dropCondition = new ConditionalPipeline(this, predicate);
        return dropCondition;
    }
    public DrainPipeline untilInclusive(BiPredicate<PlayerSession,ClientMessage> predicate) {
        this.drainUntilInclusive = predicate;
        return this;
    }

    public DrainPipeline until(BiPredicate<PlayerSession,ClientMessage> predicate) {
        this.drainUntil = predicate;
        return this;
    }

    public void consume(BiConsumer<PlayerSession, ClientMessage> consumer){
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
            consumer.accept(e.sender(),e.message());
            iterator.remove();
            count++;
            if(drainUntilInclusive.test(e.sender(),e.message())) {
                break;
            }
        }
    }
}
