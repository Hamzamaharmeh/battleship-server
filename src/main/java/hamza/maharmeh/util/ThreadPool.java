package hamza.maharmeh.util;

import hamza.maharmeh.gameServer.game.GameRoom;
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

    public ScheduledFuture<?> execute(Runnable task, long tickRateMillie, long executor) {
        return executors[(int)(executor % executors.length)].scheduleAtFixedRate(task, 0, tickRateMillie, TimeUnit.MILLISECONDS);
    }

    public ScheduledFuture<?> execute(GameRoom gameRoom) {
        return execute(gameRoom::gameTick, gameRoom.getTickRateMilli(), gameRoom.getId());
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
