package org.example.bean;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

import org.example.logic.AreaOutline;
import org.example.validation.CoordinateRules;

import java.util.List;
import java.util.stream.Collectors;

@Named
@ApplicationScoped
public class CoordinateOptionsBean {

    public double getMinY() {
        return CoordinateRules.MIN_Y;
    }

    public double getMaxY() {
        return CoordinateRules.MAX_Y;
    }

    public List<Double> getXValues() {
        return CoordinateRules.X_VALUES;
    }

    public List<Double> getRValues() {
        return CoordinateRules.R_VALUES;
    }

    public String getAllowedXText() {
        return CoordinateRules.X_VALUES.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }

    public String getAllowedRText() {
        return CoordinateRules.R_VALUES.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }

    public String getAreaOutline() {
        return AreaOutline.UNIT_SVG_PATH;
    }
}
