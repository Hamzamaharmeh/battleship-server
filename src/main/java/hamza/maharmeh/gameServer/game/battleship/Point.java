package hamza.maharmeh.gameServer.game.battleship;

public record Point(int row, int col) {
    public int distance(Point p2) {
        return Math.abs(this.row - p2.row) + Math.abs(this.col - p2.col);
    }

    public boolean between(Point p1, Point p2) {
        if(p1.row != p2.row && p1.col != p2.col) {
            // I think there is no between if we are in the 2d space
            // could be wrong but it doesn't patter for battleship anyways
            return false;
        }

        if(p1.col == p2.col) {
            if(this.col != p1.col) return false;
            return (p1.row >= this.row && this.row >= p2.row)
                    || (p2.row >= this.row && this.row >= p1.row);
        }else {
            if(this.row != p1.row) return false;
            return (p1.col >= this.col && this.col >= p2.col)
                    || (p2.col >= this.col && this.col >= p1.col);
        }
    }
}
