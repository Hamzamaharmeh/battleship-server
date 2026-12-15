package hamza.maharmeh.gameServer.game.meta.mailbox;

import hamza.maharmeh.dto.messages.ClientMessage;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class DrainPipelineTest {

    @Test
    public void messageRemovedAfterThrowingAnException() {
        List<MailBox.Envelope> messages = new ArrayList<>();
        var drainPipeline = new DrainPipeline(messages);
        final AtomicInteger counter = new AtomicInteger(0);
        messages.add(new MailBox.Envelope(null,null));
        try {
            drainPipeline.consume((s,m) -> {
                counter.incrementAndGet();
                throw new RuntimeException("test");
            });
        } catch (Exception e) {
        }
        assertEquals(1,counter.get());
        drainPipeline.consume((s,m) -> counter.incrementAndGet());
        assertEquals(1, counter.get());
    }

    @Test
    public void messageRemovedDoesNotAffectOthers() {

        List<MailBox.Envelope> messages = new ArrayList<>();
        var drainPipeline = new DrainPipeline(messages);
        final AtomicInteger counter = new AtomicInteger(0);
        messages.add(new MailBox.Envelope(null,null));
        messages.add(new MailBox.Envelope(null,null));
        try {
            drainPipeline.consume((s,m) -> {
                throw new RuntimeException("test");
            });
        } catch (Exception e) {
        }

        assertEquals(0,counter.get());
        drainPipeline.consume((s,m) -> counter.incrementAndGet());
        assertEquals(1, counter.get());
    }
}