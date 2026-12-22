package hamza.maharmeh.gameServer.game.room.events;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameEvents {

    private static final GameEvents INSTANCE = new GameEvents();
    private final List<AttachListener> attachListeners = new CopyOnWriteArrayList<>();
    private final List<DetachListener> detachListeners = new CopyOnWriteArrayList<>();
    private GameEvents(){}


    public void addAttachListener(AttachListener listener) {
        attachListeners.add(listener);
    }
    public void addDetachListener(DetachListener listener) {
        detachListeners.add(listener);
    }

    public void emitAttachEvent(String playerId, long roomId) {
        for (AttachListener listener : attachListeners) {
            listener.onAttach(playerId, roomId);
        }
    }

    public void emitDetachEvent(String playerId, long roomId) {
        for (DetachListener listener : detachListeners) {
            listener.onDetach(playerId, roomId);
        }
    }

    public static GameEvents getInstance() {
        return INSTANCE;
    }
}
