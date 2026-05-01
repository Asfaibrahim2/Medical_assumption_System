package model;

import java.sql.Timestamp;

public class CareAction {
    private final int actionId;
    private final String actionType;
    private final Timestamp actionTime;
    private final int patientId;
    private final int doctorId;
    private final int departmentId;
    private final int workflowId;

    public CareAction(int actionId, String actionType, Timestamp actionTime, int patientId, int doctorId, int departmentId, int workflowId) {
        this.actionId = actionId;
        this.actionType = actionType;
        this.actionTime = actionTime;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.departmentId = departmentId;
        this.workflowId = workflowId;
    }

    public int getActionId() {
        return actionId;
    }

    public String getActionType() {
        return actionType;
    }

    public Timestamp getActionTime() {
        return actionTime;
    }

    public int getPatientId() {
        return patientId;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public int getWorkflowId() {
        return workflowId;
    }
}
