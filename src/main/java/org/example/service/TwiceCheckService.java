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
        int bothHit = 0;
        int bothMiss = 0;
        int gainedHits= 0;
        int lostHits= 0;
        List<TwiceCheckedPoint> res = new ArrayList<>();
        for (TwiceCheckedPoint point: points){
            if(point.hitA()&& point.hitB()){
                bothHit++;
            } else if (!point.hitA()&& !point.hitB()){
                bothMiss++;
            } else if (point.hitB()) {
                gainedHits++;
                res.add(point);
            }else {
                lostHits++;
                res.add(point);
            }
        }
        return new ComparisonResult(bothHit, bothMiss, gainedHits, lostHits, res);
    }

}
