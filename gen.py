import random
from datetime import datetime, timedelta

def get_date(days_ago):
    return f"SYSDATE - {days_ago}"

patients = []
for i in range(1, 51):
    name = f'Patient_{i}'
    age = random.randint(10, 80)
    gender = random.choice(['Male', 'Female'])
    patients.append((i, name, age, gender))

phones = []
for i in range(1, 51):
    phone = f'9{random.randint(100000000, 999999999)}'
    phones.append((i, phone))

departments = [
    (10, 'Cardiology', 85),
    (20, 'Orthopedics', 90),
    (30, 'Neurology', 88),
    (40, 'Emergency', 70),
    (50, 'Pediatrics', 92),
    (60, 'Radiology', 80),
    (70, 'Oncology', 82),
    (80, 'Pharmacy', 95)
]

doctors = []
for i in range(1, 21):
    dept = random.choice(departments)[0]
    doctors.append((100+i, f'Dr_{i}', 'Specialist', dept))

workflows = [
    (1, 'Routine Checkup'),
    (2, 'Surgical Procedure'),
    (3, 'Emergency Trauma'),
    (4, 'Diagnostic Imaging'),
    (5, 'Chemotherapy Session'),
    (6, 'Post-Op Rehab')
]

actions = []
assumptions = []
assumption_status = []
failures = []
failure_causes = []
risk_scores = []
resource_fails = []
time_delays = []
comm_fails = []

status_choices = ['PENDING', 'COMPLETED', 'FAILED']

f_id = 5001
c_id = 6001
r_id = 7001

for i in range(1, 51):
    act_id = 1000 + i
    doc = random.choice(doctors)
    dept_id = doc[3]
    pat_id = random.choice(patients)[0]
    wf_id = random.choice(workflows)[0]
    
    days_ago = random.randint(0, 30)
    actions.append((act_id, 'Action Type', f"SYSDATE - {days_ago}", pat_id, doc[0], dept_id, wf_id))
    
    assump_id = 4000 + i
    risk_level = random.choice(['HIGH', 'MEDIUM', 'LOW'])
    exp_time = random.choice([2, 24, 48, 72, 168])
    assumptions.append((assump_id, f'Assumption Detail {i}', exp_time, risk_level, act_id))
    
    status = random.choices(status_choices, weights=[20, 40, 40])[0]
    assumption_status.append((assump_id, status))
    
    if status == 'FAILED':
        fail_days = max(0, days_ago - 1)
        failures.append((f_id, f"SYSDATE - {fail_days}", risk_level))
        
        failure_causes.append((c_id, f'Cause description {i}', f_id))
        
        cause_type = random.choice(['RES', 'TIME', 'COMM', 'GEN'])
        if cause_type == 'RES':
            resource_fails.append((c_id, 'Missing Resource'))
        elif cause_type == 'TIME':
            time_delays.append((c_id, random.randint(12, 48)))
        elif cause_type == 'COMM':
            comm_fails.append((c_id, 'Communication Gap'))
            
        score = 90 if risk_level == 'HIGH' else (50 if risk_level == 'MEDIUM' else 20)
        risk_scores.append((r_id, score, f"SYSDATE - {fail_days}", f_id))
        
        f_id += 1
        c_id += 1
        r_id += 1

sql = "-- DEMO DATA START\n"
sql += "DELETE FROM AUDIT_LOG;\nDELETE FROM RISK_SCORE;\nDELETE FROM CORRECTIVE_ACTION;\nDELETE FROM TIME_DELAY;\nDELETE FROM COMMUNICATION_FAILURE;\nDELETE FROM RESOURCE_FAILURE;\nDELETE FROM FAILURE_CAUSE;\nDELETE FROM FAILURE;\nDELETE FROM ASSUMPTION_STATUS;\nDELETE FROM ASSUMPTION;\nDELETE FROM PRESCRIPTION;\nDELETE FROM LAB_TEST;\nDELETE FROM CARE_ACTION;\nDELETE FROM WORK_FLOW;\nDELETE FROM DOCTOR;\nDELETE FROM DEPARTMENT;\nDELETE FROM PATIENT_PHONE;\nDELETE FROM PATIENT;\n\n"

for d in departments: sql += f"INSERT INTO DEPARTMENT VALUES ({d[0]}, '{d[1]}', {d[2]});\n"
for d in doctors: sql += f"INSERT INTO DOCTOR VALUES ({d[0]}, '{d[1]}', '{d[2]}', {d[3]});\n"
for w in workflows: sql += f"INSERT INTO WORK_FLOW VALUES ({w[0]}, '{w[1]}');\n"
for p in patients: sql += f"INSERT INTO PATIENT VALUES ({p[0]}, '{p[1]}', {p[2]}, '{p[3]}');\n"
for ph in phones: sql += f"INSERT INTO PATIENT_PHONE VALUES ({ph[0]}, '{ph[1]}');\n"
for a in actions: sql += f"INSERT INTO CARE_ACTION VALUES ({a[0]}, '{a[1]}', {a[2]}, {a[3]}, {a[4]}, {a[5]}, {a[6]});\n"
for a in assumptions: sql += f"INSERT INTO ASSUMPTION VALUES ({a[0]}, '{a[1]}', {a[2]}, '{a[3]}', {a[4]});\n"
for ast in assumption_status: sql += f"INSERT INTO ASSUMPTION_STATUS VALUES ({ast[0]}, '{ast[1]}');\n"
for f in failures: sql += f"INSERT INTO FAILURE VALUES ({f[0]}, {f[1]}, '{f[2]}');\n"
for fc in failure_causes: sql += f"INSERT INTO FAILURE_CAUSE VALUES ({fc[0]}, '{fc[1]}', {fc[2]});\n"
for rf in resource_fails: sql += f"INSERT INTO RESOURCE_FAILURE VALUES ({rf[0]}, '{rf[1]}');\n"
for td in time_delays: sql += f"INSERT INTO TIME_DELAY VALUES ({td[0]}, {td[1]});\n"
for cm in comm_fails: sql += f"INSERT INTO COMMUNICATION_FAILURE VALUES ({cm[0]}, '{cm[1]}');\n"
for rs in risk_scores: sql += f"INSERT INTO RISK_SCORE VALUES ({rs[0]}, {rs[1]}, {rs[2]}, {rs[3]});\n"
sql += "COMMIT;\n"

with open('c:/Medical-Assumption-System/database/data.sql', 'w') as f:
    f.write(sql)
