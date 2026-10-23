package hamza.maharmeh.gameServer.game.meta.mailbox;

import hamza.maharmeh.dto.messages.ClientMessage;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;

import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

public class ConditionalPipeline {

    private final DrainPipeline parent;
    private BiPredicate<PlayerSession,ClientMessage> predicate;

    ConditionalPipeline(DrainPipeline parent, BiPredicate<PlayerSession,ClientMessage> predicate) {
        this.parent = parent;
        this.predicate = predicate;
    }

    public ConditionalPipeline and(BiPredicate<PlayerSession,ClientMessage> other) {
        predicate = predicate.and(other);
        return this;
    }
    public ConditionalPipeline or(BiPredicate<PlayerSession,ClientMessage> other) {
        predicate = predicate.or(other);
        return this;
    }

    boolean test(PlayerSession session, ClientMessage message) {
        return predicate.test(session, message);
    }

    public DrainPipeline limit(int limit) {
        return parent.limit(limit);
    }
    public DrainPipeline until(BiPredicate<PlayerSession,ClientMessage> predicate) {
        return parent.until(predicate);
    }
    public DrainPipeline untilInclusive(BiPredicate<PlayerSession,ClientMessage> predicate) {
        return parent.untilInclusive(predicate);
    }
    public ConditionalPipeline drainIfOrKeep(BiPredicate<PlayerSession,ClientMessage> predicate) {
        return parent.drainIfOrKeep(predicate);
    }
    public ConditionalPipeline drainIfOrDrop(BiPredicate<PlayerSession,ClientMessage> predicate) {
        return parent.drainIfOrDrop(predicate);
    }
    public void consume(BiConsumer<PlayerSession,ClientMessage> consumer) {
        parent.consume(consumer);
    }
}
