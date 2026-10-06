package hamza.maharmeh.gameServer.game.battleship.phases;

import java.util.HashMap;
import java.util.Map;

import hamza.maharmeh.gameServer.game.Seat;
import hamza.maharmeh.gameServer.game.battleship.ships.Board;
import hamza.maharmeh.gameServer.game.battleship.ships.Fleet;

public record ActionPhase(Map<Seat, Board> boards, Seat turn) implements BattleshipPhase {

    public ActionPhase {
        boards = Map.copyOf(boards);

        if (boards.size() != 2) {
            throw new IllegalArgumentException("Battleship needs exactly 2 boards");
        }
        if (!boards.containsKey(new Seat(0)) || !boards.containsKey(new Seat(1))) {
            throw new IllegalArgumentException("Battleship needs boards for seats 0 and 1");
        }
        if (!boards.containsKey(turn)) {
            throw new IllegalArgumentException("Current player has no board");
        }
    }

    public Board boardOf(Seat seat) {
        return boards().get(seat);
    }

    public Seat opponentOf(Seat seat) {
        return  new Seat(1 - seat.index() );
    }
    public ActionPhase afterShot(Seat target, Board board) {
        Map<Seat, Board> newMap = new HashMap<>(boards);
        newMap.put(target, board);
        return new ActionPhase(newMap, target);
    }
    public static ActionPhase start(Map<Seat, Fleet> fleets, Seat firstTurn) {
        Map<Seat,Board> boards = new HashMap<>();
        for(Map.Entry<Seat,Fleet> entry : fleets.entrySet()) {
            boards.put(entry.getKey(),  Board.of(entry.getValue()));
        }
        return new ActionPhase(boards, firstTurn);
    }
}
