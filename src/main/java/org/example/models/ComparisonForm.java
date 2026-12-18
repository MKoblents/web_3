package org.example.models;

import jakarta.validation.constraints.NotNull;
import org.example.validation.CoordinateType;
import org.example.validation.ValidCoordinate;

public class ComparisonForm {

    @NotNull(message = "Выберите версию A")
    private Long areaAId;

    @NotNull(message = "Выберите версию B")
    private Long areaBId;

    @NotNull(message = "Выберите R")
    @ValidCoordinate(value = CoordinateType.R, message = "Выберите допустимое значение R")
    private Double r;

    public Long getAreaAId() {
        return areaAId;
    }

    public void setAreaAId(Long areaAId) {
        this.areaAId = areaAId;
    }

    public Long getAreaBId() {
        return areaBId;
    }

    public void setAreaBId(Long areaBId) {
        this.areaBId = areaBId;
    }

    public Double getR() {
        return r;
    }

    public void setR(Double r) {
        this.r = r;
    }
}
