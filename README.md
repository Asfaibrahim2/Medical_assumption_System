# Medical Assumption Failure Detection System (Java Swing + Oracle)

## Folder Structure

- `src/db` : JDBC connection (singleton)
- `src/model` : simple data classes
- `src/service` : database/business logic (PreparedStatement)
- `src/ui` : Swing screens (JFrame/JPanel/JTable)
- `lib/ojdbc8.jar` : Oracle JDBC driver
- `database/` : your SQL schema and sample data

## Database Configuration

You can configure DB credentials in **any one** of these ways:

1) **Recommended (without code changes):**
- Set env vars: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`

2) **Runtime JVM args:**
- `-Ddb.url=... -Ddb.username=... -Ddb.password=...`

3) **Direct code edit in** `src/db/DBConnection.java`

Default values are:
- URL: `jdbc:oracle:thin:@localhost:1521:xe`
- Username: `asfa`
- Password placeholder: `YOUR_PASSWORD_HERE` (must be replaced or overridden)

## How the Project Works (End-to-End)

- **Add Care Action** inserts into `CARE_ACTION`.
- Optionally, it also creates an **Assumption** (`ASSUMPTION`) + initial **status** (`ASSUMPTION_STATUS = Pending`).
- **Manage Assumptions** lets you update status:
  - **Pending → Completed**: only updates `ASSUMPTION_STATUS`.
  - **Pending → Failed**: updates `ASSUMPTION_STATUS` and automatically inserts:
    - a row into `FAILURE`
    - a row into `RISK_SCORE` (simple severity→score mapping)
- Dashboard shows:
  - total patients (`PATIENT`)
  - total failures (`FAILURE`)
  - average risk score (`RISK_SCORE`)

## Compile & Run (Windows / PowerShell)

From the project root (`c:\Medical-Assumption-System`):

### 1) Compile

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$files = Get-ChildItem -Recurse -Filter *.java -Path .\src | Select-Object -ExpandProperty FullName
javac -cp ".;.\lib\ojdbc8.jar" -d out $files
```

### 2) Run

```powershell
java -cp ".;.\lib\ojdbc8.jar;.\out" ui.MainApp
```

Example using JVM properties:

```powershell
java -Ddb.password=your_real_password -cp ".;.\lib\ojdbc8.jar;.\out" ui.MainApp
```

## Notes

- If you get “table or view does not exist”, make sure your Oracle schema is created under the same user (`asfa`) and you ran `database/schema.sql` (and optional `database/data.sql`).
- This is kept **framework-free** and **beginner-friendly** for DBMS projects.
