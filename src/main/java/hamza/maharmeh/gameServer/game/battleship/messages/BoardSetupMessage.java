package hamza.maharmeh.gameServer.game.battleship.messages;

import com.fasterxml.jackson.annotation.JsonProperty;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.gameServer.game.battleship.ships.ShipPlacement;

import java.util.List;

public record BoardSetupMessage(@JsonProperty("ship_placements") List<ShipPlacement> shipPlacements) implements BattleshipMessage {

    @Override
    public MessageType type() {
        return MessageType.BOARD_SETUP;
    }
}
