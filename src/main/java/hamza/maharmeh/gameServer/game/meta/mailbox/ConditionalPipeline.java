package hamza.maharmeh.gameServer.game.meta.mailbox;

import hamza.maharmeh.messages.ClientEnvelope;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;

import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

public class ConditionalPipeline {

    private final DrainPipeline parent;
    private BiPredicate<PlayerSession,ClientEnvelope> predicate;

    ConditionalPipeline(DrainPipeline parent, BiPredicate<PlayerSession,ClientEnvelope> predicate) {
        this.parent = parent;
        this.predicate = predicate;
    }

    public ConditionalPipeline and(BiPredicate<PlayerSession,ClientEnvelope> other) {
        predicate = predicate.and(other);
        return this;
    }
    public ConditionalPipeline or(BiPredicate<PlayerSession,ClientEnvelope> other) {
        predicate = predicate.or(other);
        return this;
    }

    boolean test(PlayerSession session, ClientEnvelope message) {
        return predicate.test(session, message);
    }

    public DrainPipeline limit(int limit) {
        return parent.limit(limit);
    }
    public DrainPipeline until(BiPredicate<PlayerSession,ClientEnvelope> predicate) {
        return parent.until(predicate);
    }
    public DrainPipeline untilInclusive(BiPredicate<PlayerSession,ClientEnvelope> predicate) {
        return parent.untilInclusive(predicate);
    }
    public ConditionalPipeline drainIfOrKeep(BiPredicate<PlayerSession,ClientEnvelope> predicate) {
        return parent.drainIfOrKeep(predicate);
    }
    public ConditionalPipeline drainIfOrDrop(BiPredicate<PlayerSession,ClientEnvelope> predicate) {
        return parent.drainIfOrDrop(predicate);
    }
    public void consume(BiConsumer<PlayerSession,ClientEnvelope> consumer) {
        parent.consume(consumer);
    }
}
