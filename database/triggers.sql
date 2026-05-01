-- View all patients
SELECT * FROM PATIENT;

-- Join example
SELECT d.doctor_name, d.specialization, dep.department_name
FROM DOCTOR d
JOIN DEPARTMENT dep ON d.department_id = dep.department_id;

-- Risk stats
SELECT AVG(score_value) FROM RISK_SCORE;

-- Failure count
SELECT severity, COUNT(*) FROM FAILURE GROUP BY severity;

-- High risk patients
SELECT name
FROM PATIENT
WHERE patient_id IN (
    SELECT patient_id
    FROM CARE_ACTION
    WHERE action_id IN (
        SELECT action_id
        FROM ASSUMPTION
        WHERE risk_level='HIGH'
    )
);