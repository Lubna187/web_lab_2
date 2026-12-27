package model;

/** One row of the results table. */
public class Result {

    private final Point point;
    private final boolean hit;
    private final long timestamp;      // milliseconds since 1970: the same moment in any time zone
    private final long executionTime; // microseconds

    /** New result: the time is "now". */
    public Result(Point point, boolean hit, long executionTime) {
        this(point, hit, System.currentTimeMillis(), executionTime);
    }

    /** Result with a known time (used when it is loaded from the file). */
    public Result(Point point, boolean hit, long timestamp, long executionTime) {
        this.point = point;
        this.hit = hit;
        this.timestamp = timestamp;
        this.executionTime = executionTime;
    }

    public String toJson() {
        return "{\"x\":" + point.getX()
                + ",\"y\":" + point.getY()
                + ",\"r\":" + point.getR()
                + ",\"hit\":" + hit
                + ",\"timestamp\":" + timestamp
                + ",\"executionTime\":" + executionTime + "}";
    }

    /** One line of the history file: "x y r hit timestamp executionTime" */
    public String toLine() {
        return point.getX() + " " + point.getY() + " " + point.getR() + " "
                + hit + " " + timestamp + " " + executionTime;
    }

    /** Builds a result back from a line written by toLine(). */
    public static Result fromLine(String line) {
        String[] parts = line.trim().split(" ");
        Point point = new Point(
                Double.parseDouble(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2]));
        return new Result(point, Boolean.parseBoolean(parts[3]),
                Long.parseLong(parts[4]), Long.parseLong(parts[5]));
    }
}
