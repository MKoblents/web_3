package org.example.dto;

import java.util.List;

public record ComparisonResult(int bothHit,
                               int bothMiss,
                               int gainedHits,
                               int lostHits,
                               List<TwiceCheckedPoint> changedPoints){
}
