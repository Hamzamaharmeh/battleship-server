package hamza.maharmeh.gameServer.game.battleship.messages;

import hamza.maharmeh.dto.messages.MessageType;

public record BattleshipRematchMessage() implements BattleshipMessage {

    @Override
    public MessageType type() {
        return MessageType.BATTLESHIP_REMATCH;
    }
}
