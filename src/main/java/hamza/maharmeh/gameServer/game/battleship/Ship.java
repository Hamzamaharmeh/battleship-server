package hamza.maharmeh.gameServer.game.battleship;

import java.util.HashSet;
import java.util.Set;

public class Ship {
    public static Ship noShip = new Ship(0,new Point(0,0), new Point(0,0),Set.of(new Point(0,0)));
    private final int length;
    private final Point startPoint;
    private final Point endPoint;
    Set<Point> hitPoints; // find a better name

    public Ship(int length,Point startPoint, Point endPoint,Set<Point> hitPoints) {
        this.length = length;
        this.startPoint = startPoint;
        this.endPoint = endPoint;
        if(startPoint.distance(endPoint) != length){
            throw new IllegalArgumentException("starting and ending points are not equal to length");
        }
        this.hitPoints = hitPoints;
    }
    public Ship(int length, Point startPoint, Point endPoint) {
        this(length,startPoint,endPoint,new HashSet<>());
    }

    public boolean hit(Point point) {
        if(hitPoints.contains(point))return false;
        if(!point.between(startPoint, endPoint)) return false;
        hitPoints.add(point);
        return true;
    }
}
