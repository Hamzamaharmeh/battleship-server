package hamza.maharmeh.gameServer.util;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class TimedTaskScheduler {

    private final AtomicLong counter =  new AtomicLong(0);
    private final Map<Long,CompletableFuture<Void>> tasksMap = new ConcurrentHashMap<>();

    public long schedule(int timeInSeconds, Runnable task) {
        long id = counter.getAndIncrement();
        tasksMap.put(id,CompletableFuture.runAsync(task,
                CompletableFuture.delayedExecutor(timeInSeconds, TimeUnit.SECONDS))
                .whenComplete((result, casue) -> {
                    tasksMap.remove(id);
                }));
        return id;
    }

    public boolean cancel(long id) {
        var future = tasksMap.remove(id);
        if(future != null) {
            return future.cancel(false);
        }
        return false;
    }
}
