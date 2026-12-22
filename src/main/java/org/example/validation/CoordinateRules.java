package org.example.validation;

import java.util.List;

public final class CoordinateRules {

    public static final double MIN_Y = -5.0;
    public static final double MAX_Y = 3.0;

    public static final List<Double> X_VALUES = List.of(
            -2.0, -1.5, -1.0, -0.5, 0.0, 0.5, 1.0, 1.5, 2.0
    );

    public static final List<Double> R_VALUES = List.of(
            1.0, 1.5, 2.0, 2.5, 3.0
    );

    private CoordinateRules() {
    }

    public static boolean isValidX(Double x) {
        return x != null && Double.isFinite(x) && X_VALUES.contains(x == 0.0 ? 0.0 : x);
    }

    public static boolean isValidY(Double y) {
        return y != null && Double.isFinite(y) && y > MIN_Y && y < MAX_Y;
    }

    public static boolean isValidR(Double r) {
        return r != null && Double.isFinite(r) && R_VALUES.contains(r);
    }
}
