package area;

import model.Point;

/**
 * Area of the variant (border counts as hit):
 *   I   quarter: quarter circle, radius R
 *   II  quarter: triangle (-R,0), (0,R), (0,0)
 *   III quarter: square from -R to 0
 *   IV  quarter: empty
 */
public class AreaChecker {

    public boolean isHit(Point p) {
        return inCircle(p) || inTriangle(p) || inSquare(p);
    }

    private boolean inCircle(Point p) {
        return p.getX() >= 0 && p.getY() >= 0
                && p.getX() * p.getX() + p.getY() * p.getY() <= p.getR() * p.getR();
    }

    private boolean inTriangle(Point p) {
        return p.getX() <= 0 && p.getY() >= 0
                && p.getY() <= p.getX() + p.getR();
    }

    private boolean inSquare(Point p) {
        return p.getX() <= 0 && p.getY() <= 0
                && p.getX() >= -p.getR() && p.getY() >= -p.getR();
    }
}
