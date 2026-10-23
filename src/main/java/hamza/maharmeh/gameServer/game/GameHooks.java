package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.GameMessage;

/**
 * Game hooks implemented by the game classes that will be called by the game room
 */
public interface GameHooks {
    void onMessage(Seat sender, GameMessage message);
    void onRoomCreation();
    void onRoomShutdown();

    /**
     * Always gets called first in a tick
     */
    void onGameTick();
    boolean canJoin(PlayerInfo player);
    void onJoin(Seat seat,PlayerInfo player);
    void onQuit(Seat player);
    void onDisconnect(Seat player);
    boolean canReconnect(Seat player);
    void onReconnect(Seat player);
}
