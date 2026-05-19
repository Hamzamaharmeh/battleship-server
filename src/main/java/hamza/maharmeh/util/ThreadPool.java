package hamza.maharmeh.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadPool {
    private static ExecutorService executor = Executors.newFixedThreadPool(4);

    public void execute(Runnable task) {
        executor.execute(task);
    }
}
