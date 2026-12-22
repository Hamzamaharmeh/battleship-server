package hamza.maharmeh.gameServer.game.room.events;

@FunctionalInterface
public interface DetachListener {
    void onDetach(String playerId, long roomId);
}
