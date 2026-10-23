package hamza.maharmeh.examples.battleship.messages;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import hamza.maharmeh.dto.messages.StateUpdateMessage;
import hamza.maharmeh.examples.rules.Outcome;
import hamza.maharmeh.examples.battleship.ships.Cell;
import hamza.maharmeh.examples.battleship.ships.ShipPlacement;
import hamza.maharmeh.examples.battleship.ships.ShipType;
import lombok.Setter;

import java.util.List;
import java.util.Set;

/**
 * The game as one seat is allowed to see it. Fields that don't apply
 * to the current phase stay null and are left out of the JSON.
 */
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BattleshipStateUpdateMessage implements StateUpdateMessage {

    @JsonProperty("phase")
    private String phase;

    @JsonProperty("opponent_ready")
    private Boolean opponentReady;

    @JsonProperty("your_turn")
    private Boolean yourTurn;
    @JsonProperty("your_ships")
    private List<ShipPlacement> yourShips;
    @JsonProperty("shots_on_you")
    private Set<Cell> shotsOnYou;
    @JsonProperty("hits_on_enemy")
    private List<Cell> hitsOnEnemy;
    @JsonProperty("misses_on_enemy")
    private List<Cell> missesOnEnemy;

    @JsonProperty("last_shot")
    private Cell lastShot;
    @JsonProperty("last_shot_hit")
    private Boolean lastShotHit;
    @JsonProperty("by_you")
    private Boolean byYou;
    @JsonProperty("sunk")
    private ShipType sunk;
    @JsonProperty("your_ship_sunk")
    private Boolean yourShipSunk;

    @JsonProperty("result")
    private Outcome.Result result;

    @JsonProperty("time_left_ms")
    private Long timeLeftMs;
}
