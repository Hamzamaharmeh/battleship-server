package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.Message;

import java.time.Duration;
import java.util.function.Consumer;

/**
 * Room hooks for the games to use.
 */
public interface RoomHooks {

    void send(Seat player, Message message);
    void broadcast(Message message);
    void kick(Seat player);

    /**
     * Runs the task off the main room thread.
     *
     * <p>Hooks that are safe to call from your task:
     * <ol>
     *     <li>{@link #runAfter}</li>
     *     <li>{@link #cancel}</li>
     *     <li>{@link #runParallel}</li>
     * </ol>
     *
     * @param runnable     the task to be run in parallel.
     * @param errorHandler an error handler that runs in case of exceptions.
     *                     Use {@link #runParallel(Runnable)} to ignore exceptions.
     */
    void runParallel(Runnable runnable, Consumer<Exception> errorHandler);

    /**
     * Same as {@link #runParallel(Runnable, Consumer)} without an error handler, so exceptions are ignored.
     *
     * @param runnable the task to be run in parallel.
     */
    void runParallel(Runnable runnable);

    // maybe it should not return an int but I will see what happens
    /**
     * @param task
     * @param errorHandler an error handler for exceptions.
     *                     Use {@link #runAfter(Runnable, Duration)} to ignore exceptions.
     * @param delay
     * @return the id of the task that can be cancelled with the {@link #cancel} method.
     */
    int runAfter(Runnable task, Consumer<Exception> errorHandler, Duration delay);

    /**
     * Same as {@link #runAfter(Runnable, Consumer, Duration)} without an error handler, so exceptions are ignored.
     *
     * @return the id of the task that can be cancelled with the {@link #cancel} method.
     */
    int runAfter(Runnable task, Duration delay);

    /**
     *
     * @param id the id of the task
     * @return false if the task has already run or is scheduled to run on the current tick.
     */
    boolean cancel(int id);

    /**
     * Starts accepting GameMessage from players
     */
    void start();
    void close();
}
