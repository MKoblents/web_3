package org.example.bean;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

import org.example.validation.CoordinateRules;

import java.util.List;
import java.util.stream.Collectors;

@Named
@ApplicationScoped
public class CoordinateOptionsBean {

    public double getMinX() {
        return CoordinateRules.MIN_X;
    }

    public double getMaxX() {
        return CoordinateRules.MAX_X;
    }

    public List<Double> getYValues() {
        return CoordinateRules.Y_VALUES;
    }

    public List<Double> getRValues() {
        return CoordinateRules.R_VALUES;
    }

    public String getAllowedYText() {
        return CoordinateRules.Y_VALUES.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }

    public String getAllowedRText() {
        return CoordinateRules.R_VALUES.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }
}