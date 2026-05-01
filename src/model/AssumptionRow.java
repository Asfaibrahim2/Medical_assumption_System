package model;

/**
 * A convenience model for showing ASSUMPTION joined with ASSUMPTION_STATUS.
 */
public class AssumptionRow {
    private final int assumptionId;
    private final String assumptionType;
    private final int expectedTime;
    private final String riskLevel;
    private final int actionId;
    private final String statusValue;

    public AssumptionRow(int assumptionId, String assumptionType, int expectedTime, String riskLevel, int actionId, String statusValue) {
        this.assumptionId = assumptionId;
        this.assumptionType = assumptionType;
        this.expectedTime = expectedTime;
        this.riskLevel = riskLevel;
        this.actionId = actionId;
        this.statusValue = statusValue;
    }

    public int getAssumptionId() {
        return assumptionId;
    }

    public String getAssumptionType() {
        return assumptionType;
    }

    public int getExpectedTime() {
        return expectedTime;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public int getActionId() {
        return actionId;
    }

    public String getStatusValue() {
        return statusValue;
    }
}
