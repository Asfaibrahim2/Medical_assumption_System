package model;

import java.sql.Timestamp;

public class RiskScore {
    private final int riskId;
    private final double scoreValue;
    private final Timestamp calculatedDate;
    private final int failureId;

    public RiskScore(int riskId, double scoreValue, Timestamp calculatedDate, int failureId) {
        this.riskId = riskId;
        this.scoreValue = scoreValue;
        this.calculatedDate = calculatedDate;
        this.failureId = failureId;
    }

    public int getRiskId() {
        return riskId;
    }

    public double getScoreValue() {
        return scoreValue;
    }

    public Timestamp getCalculatedDate() {
        return calculatedDate;
    }

    public int getFailureId() {
        return failureId;
    }
}
