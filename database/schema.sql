
-- =========================
-- TABLE CREATION
-- =========================

CREATE TABLE PATIENT(
    patient_id NUMBER PRIMARY KEY,
    name VARCHAR2(50),
    age NUMBER,
    gender VARCHAR2(10)
);

CREATE TABLE PATIENT_PHONE(
    patient_id NUMBER,
    phone_number VARCHAR2(15),
    PRIMARY KEY(patient_id, phone_number),
    FOREIGN KEY(patient_id) REFERENCES PATIENT(patient_id)
);

CREATE TABLE DEPARTMENT(
    department_id NUMBER PRIMARY KEY,
    department_name VARCHAR2(50),
    reliability_score NUMBER
);

CREATE TABLE DOCTOR(
    doctor_id NUMBER PRIMARY KEY,
    doctor_name VARCHAR2(50),
    specialization VARCHAR2(50),
    department_id NUMBER,
    FOREIGN KEY(department_id) REFERENCES DEPARTMENT(department_id)
);

CREATE TABLE WORK_FLOW(
    workflow_id NUMBER PRIMARY KEY,
    workflow_name VARCHAR2(50)
);

CREATE TABLE CARE_ACTION (
    action_id NUMBER PRIMARY KEY,
    action_type VARCHAR2(50),
    action_time DATE,
    patient_id NUMBER REFERENCES PATIENT(patient_id),
    doctor_id NUMBER REFERENCES DOCTOR(doctor_id),
    department_id NUMBER REFERENCES DEPARTMENT(department_id),
    workflow_id NUMBER REFERENCES WORK_FLOW(workflow_id)
);

CREATE TABLE LAB_TEST(
    test_id NUMBER PRIMARY KEY,
    test_name VARCHAR2(50),
    expected_duration NUMBER,
    action_id NUMBER REFERENCES CARE_ACTION(action_id)
);

CREATE TABLE PRESCRIPTION(
    prescription_id NUMBER PRIMARY KEY,
    dosage VARCHAR2(50),
    action_id NUMBER UNIQUE,
    FOREIGN KEY(action_id) REFERENCES CARE_ACTION(action_id)
);

CREATE TABLE ASSUMPTION(
    assumption_id NUMBER PRIMARY KEY,
    assumption_type VARCHAR2(50),
    expected_time NUMBER,
    risk_level VARCHAR2(20),
    action_id NUMBER REFERENCES CARE_ACTION(action_id)
);

CREATE TABLE ASSUMPTION_STATUS(
    assumption_id NUMBER PRIMARY KEY,
    status_value VARCHAR2(20),
    FOREIGN KEY(assumption_id) REFERENCES ASSUMPTION(assumption_id)
);

CREATE TABLE FAILURE(
    failure_id NUMBER PRIMARY KEY,
    failure_time DATE,
    severity VARCHAR2(20)
);

CREATE TABLE FAILURE_CAUSE(
    cause_id NUMBER PRIMARY KEY,
    description VARCHAR2(100),
    failure_id NUMBER UNIQUE,
    FOREIGN KEY(failure_id) REFERENCES FAILURE(failure_id)
);

CREATE TABLE COMMUNICATION_FAILURE(
    cause_id NUMBER PRIMARY KEY,
    communication_issue VARCHAR2(100),
    FOREIGN KEY(cause_id) REFERENCES FAILURE_CAUSE(cause_id)
);

CREATE TABLE RESOURCE_FAILURE(
    cause_id NUMBER PRIMARY KEY,
    resource_type VARCHAR2(50),
    FOREIGN KEY(cause_id) REFERENCES FAILURE_CAUSE(cause_id)
);

CREATE TABLE TIME_DELAY(
    cause_id NUMBER PRIMARY KEY,
    delay_duration NUMBER,
    FOREIGN KEY(cause_id) REFERENCES FAILURE_CAUSE(cause_id)
);

CREATE TABLE CORRECTIVE_ACTION(
    corrective_id NUMBER PRIMARY KEY,
    action_taken VARCHAR2(100),
    resolution_time DATE,
    failure_id NUMBER,
    FOREIGN KEY(failure_id) REFERENCES FAILURE(failure_id)
);

CREATE TABLE RISK_SCORE(
    risk_id NUMBER PRIMARY KEY,
    score_value NUMBER,
    calculated_date DATE,
    failure_id NUMBER,
    FOREIGN KEY(failure_id) REFERENCES FAILURE(failure_id)
);

CREATE TABLE AUDIT_LOG(
    log_id NUMBER PRIMARY KEY,
    action_description VARCHAR2(100),
    log_time DATE,
    failure_id NUMBER,
    FOREIGN KEY(failure_id) REFERENCES FAILURE(failure_id)
);