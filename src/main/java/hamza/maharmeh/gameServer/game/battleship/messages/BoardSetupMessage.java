package hamza.maharmeh.gameServer.game.battleship.messages;

import com.fasterxml.jackson.annotation.JsonProperty;
import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.gameServer.game.battleship.ships.ShipPlacement;

import java.util.List;

public class BoardSetupMessage extends Message {
    private List<ShipPlacement> shipPlacements;
    public BoardSetupMessage(@JsonProperty("ship_placements") List<ShipPlacement> shipPlacements) {
        super(MessageType.BOARD_SETUP);
        this.shipPlacements = shipPlacements;
    }

    @JsonProperty("ship_placements")
    public List<ShipPlacement> getShipPlacements() {
        return  shipPlacements;
    }
}
