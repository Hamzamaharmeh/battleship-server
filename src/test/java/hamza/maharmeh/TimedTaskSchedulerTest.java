package hamza.maharmeh;

import hamza.maharmeh.gameServer.util.TimedTaskScheduler;
import jakarta.validation.constraints.AssertFalse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TimedTaskSchedulerTest {
    private TimedTaskScheduler timedTaskScheduler;

    @BeforeEach
    public void setup() {
        timedTaskScheduler = new TimedTaskScheduler();
    }

    @Test
    public void testTaskExecutesAndCleansUp() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean taskRan = new AtomicBoolean(false);

        long id = timedTaskScheduler.schedule(1,() -> {
            taskRan.set(true);
            latch.countDown();
        });

        boolean result = latch.await(2, TimeUnit.SECONDS);

        assertTrue(result, "Task did not run in time ");
        assertTrue(taskRan.get(), "Task did not run at all");

        assertFalse(timedTaskScheduler.cancel(id));
    }

    @Test
    public void cancelPreventExecution() {
        AtomicBoolean taskRan = new AtomicBoolean(false);

        long id = timedTaskScheduler.schedule(5, () -> {
            taskRan.set(true);
        });
        boolean cancelResult = timedTaskScheduler.cancel(id);
        assertTrue(cancelResult, "Task did not cancel");
        assertFalse(taskRan.get(), "Task ran after cancelation");
    }

    @Test
    public void hundredMilliSecondCancellation() throws InterruptedException {
        AtomicBoolean taskRan = new AtomicBoolean(false);

        long id = timedTaskScheduler.schedule(5, () -> {
            taskRan.set(true);
        });
        Thread.sleep(4900);
        boolean cancelResult = timedTaskScheduler.cancel(id);
        assertTrue(cancelResult, "Task did not cancel");
        assertFalse(taskRan.get(), "Task ran after cancelation");
    }

    @Test
    public void cancellationFailsOnInvalidIds() {
        boolean result = timedTaskScheduler.cancel(5);
        assertFalse(result, "Canceled a non existant task");
    }
}
