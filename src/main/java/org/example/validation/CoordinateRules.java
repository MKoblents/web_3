package org.example.validation;

import java.util.Set;

public final class CoordinateRules {

    private static final Set<Double> Y_VALUES = Set.of(
            -5.0, -4.0, -3.0, -2.0, -1.0,
            0.0, 1.0, 2.0, 3.0
    );

    private static final Set<Double> R_VALUES = Set.of(
            1.0, 1.5, 2.0, 2.5, 3.0
    );

    private CoordinateRules() {
    }

    public static boolean isValidX(Double x) {
        return x != null
                && Double.isFinite(x)
                && x >= -3
                && x <= 3;
    }

    public static boolean isValidY(Double y) {
        return y != null
                && Double.isFinite(y)
                && Y_VALUES.contains(y == 0.0 ? 0.0 : y);
    }

    public static boolean isValidR(Double r) {
        return r != null
                && Double.isFinite(r)
                && R_VALUES.contains(r);
    }
}