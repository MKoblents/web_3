package org.example.dto;

public enum HistorySortField {

    X("c.x"),
    Y("c.y"),
    R("c.r"),
    HIT("c.hit"),
    AREA_VERSION("c.areaVersion.versionNumber"),
    CHECKED_AT("c.checkedAt"),
    EXECUTION_TIME("c.executionTimeNs");

    private final String expression;

    HistorySortField(String expression) {
        this.expression = expression;
    }

    public String getExpression() {
        return expression;
    }
}