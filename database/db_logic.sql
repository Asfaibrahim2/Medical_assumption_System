-- =========================================================================
-- PL/SQL LOGIC FOR MEDICAL ASSUMPTION FAILURE DETECTION
-- =========================================================================

-- 1. PROCEDURE: Evaluate overdue assumptions
-- This procedure scans all 'Pending' assumptions. If the expected_time
-- (in hours) has elapsed since the action_time, the assumption is marked
-- as 'FAILED' and a new FAILURE and RISK_SCORE record is created.
CREATE OR REPLACE PROCEDURE Evaluate_Assumptions AS
    CURSOR c_assumptions IS
        SELECT a.assumption_id, a.risk_level, c.action_time, a.expected_time, c.department_id
        FROM ASSUMPTION a
        JOIN ASSUMPTION_STATUS s ON a.assumption_id = s.assumption_id
        JOIN CARE_ACTION c ON a.action_id = c.action_id
        WHERE UPPER(s.status_value) = 'PENDING';
        
    v_elapsed_hours NUMBER;
    v_failure_id NUMBER;
    v_score NUMBER;
BEGIN
    FOR r IN c_assumptions LOOP
        -- Calculate elapsed hours since the action time
        v_elapsed_hours := (SYSDATE - r.action_time) * 24;
        
        -- If elapsed time exceeds expected time, assumption has failed
        IF v_elapsed_hours > r.expected_time THEN
            
            -- Update assumption status
            UPDATE ASSUMPTION_STATUS
            SET status_value = 'FAILED'
            WHERE assumption_id = r.assumption_id;
            
            -- Generate a unique failure ID
            SELECT NVL(MAX(failure_id), 0) + 1 INTO v_failure_id FROM FAILURE;
            
            -- Log the failure
            INSERT INTO FAILURE (failure_id, failure_time, severity)
            VALUES (v_failure_id, SYSDATE, r.risk_level);
            
            -- Assign risk score based on severity
            IF UPPER(r.risk_level) = 'HIGH' THEN
                v_score := 90;
            ELSIF UPPER(r.risk_level) = 'MEDIUM' THEN
                v_score := 50;
            ELSE
                v_score := 20;
            END IF;
            
            -- Insert risk score mapping
            INSERT INTO RISK_SCORE (risk_id, score_value, calculated_date, failure_id)
            VALUES ((SELECT NVL(MAX(risk_id), 0) + 1 FROM RISK_SCORE), v_score, SYSDATE, v_failure_id);
            
            -- Log failure cause explicitly
            INSERT INTO FAILURE_CAUSE (cause_id, description, failure_id)
            VALUES ((SELECT NVL(MAX(cause_id), 0) + 1 FROM FAILURE_CAUSE), 'Assumption exceeded expected time window without verification.', v_failure_id);
            
            -- Log the event for auditing
            INSERT INTO AUDIT_LOG (log_id, action_description, log_time, failure_id)
            VALUES ((SELECT NVL(MAX(log_id), 0) + 1 FROM AUDIT_LOG), 'Assumption automatically marked as FAILED by system evaluation.', SYSDATE, v_failure_id);
            
        END IF;
    END LOOP;
    COMMIT;
END;
/

-- 2. TRIGGER: Auto-initialize assumption status when a new assumption is created
-- This trigger automatically inserts a 'Pending' status whenever a care provider logs a new assumption.
CREATE OR REPLACE TRIGGER trg_init_assumption
AFTER INSERT ON ASSUMPTION
FOR EACH ROW
BEGIN
    INSERT INTO ASSUMPTION_STATUS (assumption_id, status_value)
    VALUES (:NEW.assumption_id, 'PENDING');
END;
/

-- 3. SCHEDULE JOB: Run evaluate_assumptions every hour
-- Uncomment the following block if Oracle Scheduler is enabled
/*
BEGIN
    DBMS_SCHEDULER.CREATE_JOB (
            job_name        => 'JOB_EVALUATE_ASSUMPTIONS',
            job_type        => 'PLSQL_BLOCK',
            job_action      => 'BEGIN Evaluate_Assumptions; END;',
            start_date      => SYSTIMESTAMP,
            repeat_interval => 'FREQ=HOURLY; INTERVAL=1',
            enabled         => TRUE
    );
END;
/
*/
