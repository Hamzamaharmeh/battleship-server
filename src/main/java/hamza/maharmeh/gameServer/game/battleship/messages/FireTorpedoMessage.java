package hamza.maharmeh.gameServer.game.battleship.messages;

import hamza.maharmeh.dto.messages.MessageType;

public record FireTorpedoMessage(int x, int y) implements BattleshipMessage {

    @Override
    public MessageType type() {
        return MessageType.FIRE_TORPEDO;
    }
}
