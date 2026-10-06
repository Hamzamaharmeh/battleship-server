package hamza.maharmeh.gameServer.game.battleship.ships;

import java.util.ArrayList;
import java.util.List;

public record ShipPlacement(ShipType type, int startX, int startY, boolean isHorizontal) {

    public List<Cell> cells() {
        List<Cell> list = new ArrayList<>();
        int dy = 0;
        int dx = 0;
        if (isHorizontal())
            dx = 1;
        else
            dy = 1;
        for (int i = 0; i < type.getLength(); i++) {
            list.add(new Cell(startX + (i * dx), startY + (i * dy)));
        }
        return list;
    }
}
