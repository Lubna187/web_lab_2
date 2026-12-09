package model;

/** One row of the results table. */
public class Result {

    private final Point point;
    private final boolean hit;
    private final long timestamp;      // milliseconds since 1970: the same moment in any time zone
    private final long executionTime; // microseconds

    public Result(Point point, boolean hit, long executionTime) {
        this.point = point;
        this.hit = hit;
        this.executionTime = executionTime;
        this.timestamp = System.currentTimeMillis(); // client shows it in its own time zone
    }

    public String toJson() {
        return "{\"x\":" + point.getX()
                + ",\"y\":" + point.getY()
                + ",\"r\":" + point.getR()
                + ",\"hit\":" + hit
                + ",\"timestamp\":" + timestamp
                + ",\"executionTime\":" + executionTime + "}";
    }
}
