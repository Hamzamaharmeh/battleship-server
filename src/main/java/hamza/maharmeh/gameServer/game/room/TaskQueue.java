package hamza.maharmeh.gameServer.game.room;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class TaskQueue {

    record Task(int id,Runnable task, Consumer<Exception> errorHandler, Instant deadline) {}
    private final PriorityQueue<Task> taskQueue = new PriorityQueue<>(Comparator.comparing(a -> a.deadline));
    private final Map<Integer,Task> taskLookup = new HashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger();
    private final Semaphore mutex = new Semaphore(1);


    public int add(Runnable task,Consumer<Exception> errorHandler, Duration duration) {
        int id = idGenerator.getAndIncrement();
        var t = new Task(id,task, errorHandler,Instant.now().plus(duration));
        mutex.acquireUninterruptibly();
        taskQueue.add(t);
        taskLookup.put(id, t);
        mutex.release();
        return id;
    }
    public boolean cancel(int id) {
        boolean found = false;
        mutex.acquireUninterruptibly();
        if(taskLookup.containsKey(id)) {
            var task = taskLookup.remove(id);
            taskQueue.remove(task);
            found = true;
        }
        mutex.release();
        return found;
    }
    public void runUntil(Instant instant) {
        List<Task> due = new ArrayList<>();
        mutex.acquireUninterruptibly();
        try {
            while(!taskQueue.isEmpty() && taskQueue.peek().deadline.isBefore(instant)) {
                var task = taskQueue.poll();
                due.add(task);
                taskLookup.remove(task.id);
            }
        }finally {
            mutex.release();
        }

        for(Task task : due) {
            try {
                task.task.run();
            }catch(Exception e) {
                task.errorHandler.accept(e);
            }
        }
    }
}
