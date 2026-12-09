package validation;

import model.Point;

import java.math.BigDecimal;
import java.util.Set;

/** Checks X, Y, R. The server never trusts the client, even if JS already checked them. */
public class Validator {

    private static final Set<String> VALID_X = Set.of("-4", "-3", "-2", "-1", "0", "1", "2", "3", "4");
    private static final Set<String> VALID_R = Set.of("1", "2", "3", "4", "5");
    private static final BigDecimal Y_MIN = new BigDecimal("-5");
    private static final BigDecimal Y_MAX = new BigDecimal("3");

    public Point validate(String x, String y, String r) {
        return new Point(checkX(x), checkY(y), checkR(r));
    }

    private double checkX(String x) {
        if (x == null || !VALID_X.contains(x)) {
            throw new ValidationException("X must be one of -4 ... 4");
        }
        return Double.parseDouble(x);
    }

    /** Y is in the open interval (-5 ... 3). */
    private double checkY(String y) {
        if (y == null || y.isEmpty() || y.length() > 15) {
            throw new ValidationException("Y is empty or too long");
        }
        BigDecimal value;
        try {
            // BigDecimal, because double makes "2.99999999999999999" equal to 3.0
            value = new BigDecimal(y);
        } catch (NumberFormatException e) {
            throw new ValidationException("Y must be a number");
        }
        if (value.compareTo(Y_MIN) <= 0 || value.compareTo(Y_MAX) >= 0) {
            throw new ValidationException("Y must be in (-5 ... 3)");
        }
        return value.doubleValue();
    }

    private double checkR(String r) {
        if (r == null || !VALID_R.contains(r)) {
            throw new ValidationException("R must be one of 1 ... 5");
        }
        return Double.parseDouble(r);
    }
}
