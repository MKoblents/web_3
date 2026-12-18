package org.example.logic;

import org.example.models.Point;
import org.example.validation.CoordinateRules;

import java.util.ArrayList;
import java.util.List;

public class PointsGenerator {
    public static List<Point> generate(){
        List<Point> points = new ArrayList<>();
        int count = 21;
        for (int i=0; i<count; i++){
            double x = CoordinateRules.MIN_X + (CoordinateRules.MAX_X - CoordinateRules.MIN_X)*i/(count-1);
            for (double y: CoordinateRules.Y_VALUES){
                points.add(new Point(x, y));
            }
        }
        return points;
    }
}
