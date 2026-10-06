package hamza.maharmeh.gameServer.game.battleship;

import hamza.maharmeh.gameServer.game.GameEvent;
import hamza.maharmeh.gameServer.game.GameRules;
import hamza.maharmeh.gameServer.game.MoveResult;
import hamza.maharmeh.gameServer.game.Outcome;
import hamza.maharmeh.gameServer.game.Seat;
import hamza.maharmeh.gameServer.game.battleship.events.ShipSunk;
import hamza.maharmeh.gameServer.game.battleship.events.ShotFired;
import hamza.maharmeh.gameServer.game.battleship.moves.BattleshipMove;
import hamza.maharmeh.gameServer.game.battleship.moves.BoardSetup;
import hamza.maharmeh.gameServer.game.battleship.moves.FireTorpedo;
import hamza.maharmeh.gameServer.game.battleship.moves.RequestRematch;
import hamza.maharmeh.gameServer.game.battleship.phases.ActionPhase;
import hamza.maharmeh.gameServer.game.battleship.phases.BattleshipPhase;
import hamza.maharmeh.gameServer.game.battleship.phases.FinishedPhase;
import hamza.maharmeh.gameServer.game.battleship.phases.SetupPhase;
import hamza.maharmeh.gameServer.game.battleship.ships.Board;
import hamza.maharmeh.gameServer.game.battleship.ships.Fleet;

import static hamza.maharmeh.gameServer.game.Outcome.Result.LOSS;
import static hamza.maharmeh.gameServer.game.Outcome.Result.WIN;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BattleshipRules implements GameRules<BattleshipPhase, BattleshipMove> {

    public BattleshipPhase initialPhase(int seatCount) {
        return SetupPhase.start(new Seat(0));
    }

    public MoveResult<BattleshipPhase> apply(BattleshipPhase phase, Seat actor, BattleshipMove move) {
        return switch(phase) {
            case SetupPhase s -> handleSetupPhaseMoves(s, actor, move);
            case ActionPhase a -> handleActionPhaseMoves(a, actor, move);
            case FinishedPhase f -> handleFinishedPhaseMoves(f, actor, move);
        };
    }

    private MoveResult<BattleshipPhase> handleFinishedPhaseMoves(FinishedPhase phase, Seat actor, BattleshipMove move) {
        return switch (move) {
            case FireTorpedo _,BoardSetup _ -> MoveResult.reject("Game is over");
            case RequestRematch _ -> {
                var voted = phase.withVote(actor);
                if (!voted.rematchAgreed()) {
                    yield MoveResult.accept(voted);
                }

                Seat first = voted.outcome().entrySet().stream()
                        .filter(e -> e.getValue().result() == LOSS)
                        .map(Map.Entry::getKey)
                        .findFirst()
                        .orElse(new Seat(0));
                yield MoveResult.accept(SetupPhase.start(first));
            }
        };
    }

    private MoveResult<BattleshipPhase> handleSetupPhaseMoves(SetupPhase phase, Seat actor, BattleshipMove move) {
        return switch(move) {
            case BoardSetup b ->  {
                Optional<String> invalidShips = Fleet.validate(b.ships());
                if(invalidShips.isPresent()) {
                    yield MoveResult.reject(invalidShips.get());
                }
                var newPhase = phase.withFleet(actor, new Fleet(b.ships()));
                if(newPhase.isComplete()) {
                    var actionPhase = ActionPhase.start(newPhase.fleets(),newPhase.firstTurn());
                    yield MoveResult.accept(actionPhase);
                }else {
                    yield MoveResult.accept(newPhase);
                }
            }
            case FireTorpedo _, RequestRematch _ -> MoveResult.reject("Game is in setup phase");
        };
    }
    private MoveResult<BattleshipPhase> handleActionPhaseMoves(ActionPhase phase, Seat actor, BattleshipMove move) {
        return switch(move) {
            case FireTorpedo f -> {
                if(!actor.equals(phase.turn())) {
                    yield MoveResult.reject("Not your turn");
                }
                Seat opponent = phase.opponentOf(actor);
                Board oppBoard = phase.boardOf(opponent);
                if(oppBoard.isShotAt(f.cell())) {
                    yield MoveResult.reject("Cell already shot");
                }
                Board hitBoard = oppBoard.withShot(f.cell());

                List<GameEvent> events = new ArrayList<>();
                events.add(new ShotFired(actor, f.cell(), hitBoard.isHit(f.cell())));
                hitBoard.fleet().shipAt(f.cell())
                        .filter(hitBoard::isSunk)
                        .ifPresent(ship -> events.add(new ShipSunk(opponent, ship.type())));

                if(hitBoard.allSunk()) {
                    yield MoveResult.accept(FinishedPhase.won(actor), events);
                }else {
                    yield MoveResult.accept(phase.afterShot(opponent,hitBoard), events);
                }
            }
            case BoardSetup _, RequestRematch _ -> MoveResult.reject("The battle has already started");
        };
    }

    public Optional<Map<Seat, Outcome>> outcome(BattleshipPhase phase) {
        return switch(phase) {
            case SetupPhase _ , ActionPhase _ -> Optional.empty();
            case FinishedPhase f -> Optional.of(f.outcome());
        };
    }

    public BattleshipPhase leave(BattleshipPhase phase, Seat leaver) {
        return switch(phase) {
            case SetupPhase _ -> FinishedPhase.draw();
            case ActionPhase a -> FinishedPhase.won(a.opponentOf(leaver));
            case FinishedPhase f ->  f;
        };
    }
}
