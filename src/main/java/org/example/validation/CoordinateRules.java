package org.example.validation;

import java.util.List;

public final class CoordinateRules {

    public static final double MIN_X = -3.0;
    public static final double MAX_X = 3.0;

    public static final List<Double> Y_VALUES = List.of(
            -5.0, -4.0, -3.0, -2.0, -1.0, 0.0, 1.0, 2.0, 3.0
    );

    public static final List<Double> R_VALUES = List.of(
            1.0, 1.5, 2.0, 2.5, 3.0
    );

    private CoordinateRules() {
    }

    public static boolean isValidX(Double x) {
        return x != null && Double.isFinite(x) && x >= MIN_X && x <= MAX_X;
    }

    public static boolean isValidY(Double y) {
        return y != null && Double.isFinite(y) && Y_VALUES.contains(y == 0.0 ? 0.0 : y);
    }

    public static boolean isValidR(Double r) {
        return r != null && Double.isFinite(r) && R_VALUES.contains(r);
    }
}