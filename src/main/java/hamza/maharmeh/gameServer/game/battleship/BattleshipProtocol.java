package hamza.maharmeh.gameServer.game.battleship;

import hamza.maharmeh.dto.messages.GameMessage;
import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.gameServer.game.GameEvent;
import hamza.maharmeh.gameServer.game.GameProtocol;
import hamza.maharmeh.gameServer.game.Seat;
import hamza.maharmeh.gameServer.game.battleship.events.BattleshipEvent;
import hamza.maharmeh.gameServer.game.battleship.events.ShipSunk;
import hamza.maharmeh.gameServer.game.battleship.events.ShotFired;
import hamza.maharmeh.gameServer.game.battleship.messages.BattleshipMessage;
import hamza.maharmeh.gameServer.game.battleship.messages.BattleshipRematchMessage;
import hamza.maharmeh.gameServer.game.battleship.messages.BattleshipStateUpdateMessage;
import hamza.maharmeh.gameServer.game.battleship.messages.BoardSetupMessage;
import hamza.maharmeh.gameServer.game.battleship.messages.FireTorpedoMessage;
import hamza.maharmeh.gameServer.game.battleship.moves.BattleshipMove;
import hamza.maharmeh.gameServer.game.battleship.moves.BoardSetup;
import hamza.maharmeh.gameServer.game.battleship.moves.FireTorpedo;
import hamza.maharmeh.gameServer.game.battleship.moves.RequestRematch;
import hamza.maharmeh.gameServer.game.battleship.phases.ActionPhase;
import hamza.maharmeh.gameServer.game.battleship.phases.BattleshipPhase;
import hamza.maharmeh.gameServer.game.battleship.phases.FinishedPhase;
import hamza.maharmeh.gameServer.game.battleship.phases.SetupPhase;
import hamza.maharmeh.gameServer.game.battleship.ships.Board;
import hamza.maharmeh.gameServer.game.battleship.ships.Cell;
import hamza.maharmeh.gameServer.game.meta.InvalidMessageException;

import java.util.List;

public class BattleshipProtocol implements GameProtocol<BattleshipPhase, BattleshipMove> {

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

    public Message toMessage(BattleshipPhase phase, List<GameEvent> events, Seat seat) {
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
