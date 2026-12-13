package hamza.maharmeh.util;

import org.springframework.stereotype.Component;

import java.io.Closeable;
import java.util.concurrent.*;

@Component
public class ThreadPool implements Closeable {

    private final ScheduledExecutorService[] executors;

    private final ThreadFactory threadFactory = Thread.ofVirtual().factory();
    private final ExecutorService virtualPool = Executors.newThreadPerTaskExecutor(threadFactory);

    public ThreadPool() {
        executors = new ScheduledExecutorService[Runtime.getRuntime().availableProcessors()];
        for(int i = 0; i < executors.length; i++) {
            executors[i] = Executors.newSingleThreadScheduledExecutor();
        }
    }

    // I could make it less general and just take the game room which I think is better
    // I will do that after making room's id into an integer
    public ScheduledFuture<?> execute(Runnable task, int tickRateMillie, int executor) {
        return executors[executor % executors.length].scheduleAtFixedRate(task, 0, tickRateMillie, TimeUnit.MILLISECONDS);
    }

    public void executeVirtualOnce(Runnable task) {
        virtualPool.execute(task);
    }

    public void close() {
        for (ScheduledExecutorService scheduledExecutorService : executors) {
            scheduledExecutorService.close();
        }
        virtualPool.close();
    }
}
