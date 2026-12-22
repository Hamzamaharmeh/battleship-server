package hamza.maharmeh.gameServer.game.room.events;

@FunctionalInterface
public interface AttachListener {
    void onAttach(String playerId, long roomId);
}
