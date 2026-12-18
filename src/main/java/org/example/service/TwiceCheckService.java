package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.dto.ComparisonResult;
import org.example.dto.TwiceCheckedPoint;
import org.example.logic.AreaChecker;
import org.example.logic.PointsGenerator;
import org.example.models.AreaTransform;
import org.example.models.Point;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class TwiceCheckService {

    @Inject
    private AreaChecker areaChecker;

    public List<TwiceCheckedPoint> checkPoints(AreaTransform a, AreaTransform b, double r) {
        var points = PointsGenerator.generate();
        List<TwiceCheckedPoint> result = new ArrayList<>();
        for (Point point : points) {
            boolean isHitA = areaChecker.isHit(point, r, a);
            boolean isHitB = areaChecker.isHit(point, r, b);
            result.add(new TwiceCheckedPoint(point, isHitA, isHitB));
        }
        return result;
    }

    public ComparisonResult compare(AreaTransform a, AreaTransform b, double r){
        var points = checkPoints(a,b,r);
        int twiceHit = 0, twiceMiss=0, hitB=0, hitA = 0;
        for (TwiceCheckedPoint point: points){
            if(point.hitA()&& point.hitB()){
                twiceHit++;
            } else if (!point.hitA()&& !point.hitB()){
                twiceMiss++;
            } else if (point.hitB()) {
                hitB++;
            }else {
                hitA++;
            }
        }
        return new ComparisonResult(twiceHit,twiceMiss,hitB, hitA);
    }

}
