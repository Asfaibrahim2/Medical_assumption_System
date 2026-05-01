package model;

import java.sql.Timestamp;

public class Failure {
    private final int failureId;
    private final Timestamp failureTime;
    private final String severity;

    public Failure(int failureId, Timestamp failureTime, String severity) {
        this.failureId = failureId;
        this.failureTime = failureTime;
        this.severity = severity;
    }

    public int getFailureId() {
        return failureId;
    }

    public Timestamp getFailureTime() {
        return failureTime;
    }

    public String getSeverity() {
        return severity;
    }
}
