package org.example.dto;

import org.example.models.Point;

public record TwiceCheckedPoint(Point point,
                                boolean hitA,
                                boolean hitB) {
}
