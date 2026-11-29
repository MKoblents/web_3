package org.example.bean;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

import org.example.validation.CoordinateRules;

import java.util.List;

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
}