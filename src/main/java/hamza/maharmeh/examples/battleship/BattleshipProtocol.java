package hamza.maharmeh.examples.battleship;

import hamza.maharmeh.dto.messages.GameMessage;
import hamza.maharmeh.examples.rules.GameEvent;
import hamza.maharmeh.gameServer.game.Seat;
import hamza.maharmeh.examples.battleship.events.BattleshipEvent;
import hamza.maharmeh.examples.battleship.events.ShipSunk;
import hamza.maharmeh.examples.battleship.events.ShotFired;
import hamza.maharmeh.examples.battleship.messages.BattleshipMessage;
import hamza.maharmeh.examples.battleship.messages.BattleshipRematchMessage;
import hamza.maharmeh.examples.battleship.messages.BattleshipStateUpdateMessage;
import hamza.maharmeh.examples.battleship.messages.BoardSetupMessage;
import hamza.maharmeh.examples.battleship.messages.FireTorpedoMessage;
import hamza.maharmeh.examples.battleship.moves.BattleshipMove;
import hamza.maharmeh.examples.battleship.moves.BoardSetup;
import hamza.maharmeh.examples.battleship.moves.FireTorpedo;
import hamza.maharmeh.examples.battleship.moves.RequestRematch;
import hamza.maharmeh.examples.battleship.phases.ActionPhase;
import hamza.maharmeh.examples.battleship.phases.BattleshipPhase;
import hamza.maharmeh.examples.battleship.phases.FinishedPhase;
import hamza.maharmeh.examples.battleship.phases.SetupPhase;
import hamza.maharmeh.examples.battleship.ships.Board;
import hamza.maharmeh.examples.battleship.ships.Cell;
import hamza.maharmeh.gameServer.game.meta.InvalidMessageException;

import java.util.List;

public class BattleshipProtocol {

    public BattleshipMove toMove(GameMessage message) throws InvalidMessageException {
        if (!(message instanceof BattleshipMessage battleshipMessage)) {
            throw new InvalidMessageException("Not a Battleship message: " + message.type());
        }
        return switch (battleshipMessage) {
            case FireTorpedoMessage m -> new FireTorpedo(new Cell(m.x(), m.y()));
            case BoardSetupMessage m -> {
                if (m.shipPlacements() == null) {
                    throw new InvalidMessageException("Board setup has no ship placements");
                }
                yield new BoardSetup(m.shipPlacements());
            }
            case BattleshipRematchMessage _ -> new RequestRematch();
        };
    }

    public BattleshipStateUpdateMessage toMessage(BattleshipPhase phase, List<GameEvent> events, Seat seat) {
        Seat other = new Seat(1 - seat.index());
        var msg = new BattleshipStateUpdateMessage();

        for (GameEvent e : events) {
            if (!(e instanceof BattleshipEvent event)) {
                throw new IllegalStateException("Not a Battleship event: " + e);
            }
            switch (event) {
                case ShotFired s -> {
                    msg.setLastShot(s.cell());
                    msg.setLastShotHit(s.hit());
                    msg.setByYou(s.shooter().equals(seat));
                }
                case ShipSunk s -> {
                    msg.setSunk(s.type());
                    msg.setYourShipSunk(s.owner().equals(seat));
                }
            }
        }

        switch (phase) {
            case SetupPhase s -> {
                msg.setPhase("SETUP");
                msg.setOpponentReady(s.hasPlaced(other));
            }
            case ActionPhase a -> {
                Board mine = a.boardOf(seat);
                Board enemy = a.boardOf(other);
                msg.setPhase("ACTION");
                msg.setYourTurn(a.turn().equals(seat));
                msg.setYourShips(mine.fleet().ships());
                msg.setShotsOnYou(mine.shots());
                msg.setHitsOnEnemy(enemy.shots().stream().filter(enemy::isHit).toList());
                msg.setMissesOnEnemy(enemy.shots().stream().filter(c -> !enemy.isHit(c)).toList());
            }
            case FinishedPhase f -> {
                msg.setPhase("FINISHED");
                msg.setResult(f.outcome().get(seat).result());
            }
        }
        return msg;
    }
}
