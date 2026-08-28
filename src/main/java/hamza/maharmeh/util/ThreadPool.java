package hamza.maharmeh.util;

import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class ThreadPool {

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    public void execute(Runnable task) {
        executor.execute(task);
    }
}
