# College Placement Management System

## 1. Overview

This project is a **Java-only desktop application** for a **College Placement Management System (CPMS)**.

It is built strictly with:

- **Java Swing** for the user interface
- **JDBC** for database connectivity
- **MySQL** for data storage

No HTML, CSS, JavaScript, Node.js, or browser-based frontend is used in the final version.

The application is meant for a DBMS mini-project where the main focus is:

- database design
- Java-based frontend
- Java backend logic
- CRUD operations
- placement workflow handling
- eligibility checks

---

## 2. Tech Stack Used

### Frontend

- Java Swing
- Nimbus Look and Feel with custom UI styling

### Backend Logic

- Core Java
- JDBC

### Database

- MySQL
- MySQL Connector/J 9.6.0

### IDE / Runtime

- IntelliJ IDEA
- OpenJDK 22

---

## 3. Final Architecture

This project now follows a desktop-application structure.

```text
Java Swing UI
    ->
PlacementDataService
    ->
Repository Layer
    ->
JDBC / Database helper
    ->
MySQL
```

### Layer Explanation

- **UI Layer**
  Built with Swing. Handles windows, forms, tables, filters, dashboard cards, and user actions.

- **Service Layer**
  Coordinates multiple repositories and prepares combined data snapshots for the UI.

- **Repository Layer**
  Performs SQL operations for students, companies, drives, applications, and dashboard counts.

- **Database Layer**
  Opens MySQL connections and runs the schema file.

---

## 4. Main Features Implemented

The final Swing application includes:

- dashboard with live summary cards
- student management
- company management
- placement drive management
- application tracking
- eligibility preview for drives
- best-candidate suggestion for applications
- table search
- status filters
- CSV export
- auto schema creation
- auto demo-data seeding

---

## 5. Java-Only Frontend Features

The desktop UI is implemented in **Swing**, not in browser technologies.

### Screens / Modules

1. **Dashboard**
   - total students
   - total companies
   - active drives
   - total applications
   - placed students
   - operational insight box
   - recent applications table
   - drive eligibility explorer

2. **Students Module**
   - add student form
   - searchable student table
   - placement-status filter
   - export to CSV

3. **Companies Module**
   - add company form
   - recruiter requirement storage
   - searchable company table
   - status filter
   - export to CSV

4. **Placement Drives Module**
   - create drive form
   - company rule preview
   - searchable drive table
   - status filter
   - export to CSV

5. **Applications Module**
   - record application
   - drive eligibility preview
   - best-match student suggestion
   - searchable application table
   - status filter
   - export to CSV

---

## 6. Folder Structure

```text
college_placement_cell/
├── config/
│   ├── db.properties
│   └── db.properties.example
├── database/
│   └── schema.sql
├── src/
│   ├── Main.java
│   └── com/placementcell/
│       ├── config/
│       ├── database/
│       ├── model/
│       ├── repository/
│       ├── service/
│       ├── ui/
│       └── util/
└── README.md
```

---

## 7. Important Files and Their Work

## 7.1 Entry Point

### `src/Main.java`

This is the application startup file.

It performs the following sequence:

1. loads DB configuration
2. creates database helper
3. initializes schema from SQL file
4. inserts seed data if tables are empty
5. applies Swing look and feel
6. launches the main Swing window

---

## 7.2 Configuration

### `src/com/placementcell/config/AppConfig.java`

Purpose:

- reads `config/db.properties`
- supports fallback from system properties and environment variables
- stores:
  - DB URL
  - DB user
  - DB password
  - schema path

---

## 7.3 Database Helper

### `src/com/placementcell/database/Database.java`

Purpose:

- loads MySQL driver
- opens JDBC connections
- provides helper methods for query and execute calls

This file centralizes all connection logic so repositories stay clean.

---

## 7.4 Schema Initialization

### `src/com/placementcell/database/SchemaInitializer.java`

Purpose:

- reads the SQL file
- removes comment lines
- splits SQL statements
- executes them one by one

This allows automatic DB setup on application start.

### `database/schema.sql`

Contains the SQL schema for:

- `students`
- `companies`
- `placement_drives`
- `applications`

---

## 7.5 Seed Data

### `src/com/placementcell/service/SeedService.java`

Purpose:

- checks whether the `students` table already contains data
- if empty, inserts demo students, companies, drives, and applications

This makes the project immediately demo-ready after startup.

---

## 7.6 Data Coordination Layer

### `src/com/placementcell/service/PlacementDataService.java`

Purpose:

- loads a complete application snapshot
- coordinates repository calls
- creates students, companies, drives, and applications
- calculates drive eligibility preview
- creates dashboard insight text

This is the bridge between Swing UI and repository/database code.

---

## 7.7 Swing UI Layer

### `src/com/placementcell/ui/PlacementManagementFrame.java`

This is the main Swing desktop window.

It contains:

- left sidebar navigation
- top header section
- dashboard screen
- students screen
- companies screen
- drives screen
- applications screen

### UI Features Inside This File

- custom dashboard cards
- search bars
- status filtering
- form cards
- split-pane layouts
- table rendering
- refresh actions
- CSV export triggers

### `src/com/placementcell/ui/UiTheme.java`

Purpose:

- centralizes colors
- centralizes fonts
- styles buttons, fields, combos, and surfaces
- applies Nimbus look and feel

### `src/com/placementcell/ui/SimpleDocumentListener.java`

Purpose:

- simplifies text-change listening for search filters

---

## 7.8 Utility

### `src/com/placementcell/util/CsvExporter.java`

Purpose:

- exports the visible Swing table data into CSV files
- uses `JFileChooser` for save location

---

## 8. Model Classes

The model package is used for structured data flow.

### Forms

- `StudentForm`
- `CompanyForm`
- `DriveForm`
- `ApplicationForm`

These are used when data is entered through the UI.

### Data Objects

- `Student`
- `Company`
- `PlacementDrive`
- `ApplicationRecord`
- `DashboardSummary`
- `PlacementSnapshot`
- `StudentEligibility`

These are used to hold database data and UI snapshot data.

---

## 9. Repository Layer

The repository layer contains SQL operations.

### `StudentRepository`

Functions:

- insert student
- load all students

### `CompanyRepository`

Functions:

- insert company
- load all companies

### `DriveRepository`

Functions:

- create placement drive
- load all drives
- check if selected company exists

### `ApplicationRepository`

Functions:

- insert application
- load all applications
- validate student eligibility
- prevent duplicate applications
- update student placement status

### `DashboardRepository`

Functions:

- compute summary counts used by dashboard

---

## 10. Database Design

The current database has 4 main tables.

## 10.1 Students

Stores:

- registration number
- full name
- email
- phone
- department
- CGPA
- backlogs
- gender
- skills
- resume URL
- placement status

## 10.2 Companies

Stores:

- company name
- location
- branch
- job role
- package in LPA
- minimum CGPA
- maximum backlogs
- allowed gender
- status

## 10.3 Placement Drives

Stores:

- company ID
- title
- drive date
- duration
- mode
- venue
- status

## 10.4 Applications

Stores:

- student ID
- drive ID
- application date
- status
- interview round
- result notes

---

## 11. Table Relationships

The relationships are:

- one company can have many drives
- one student can have many applications
- one placement drive can have many applications

### Constraints Used

- primary keys
- foreign keys
- unique registration number
- unique email
- unique `(student_id, drive_id)` in applications

---

## 12. Business Logic Implemented

This project is not only CRUD. It also includes logic required for a placement system.

### Eligibility Rules

Before recording an application, the backend checks:

- student CGPA must satisfy company minimum CGPA
- student backlogs must be within company limit
- gender requirement must match, unless company allows `Any`
- same student cannot apply twice for the same drive

### Placement Status Update

After an application is stored:

- `Selected` -> student becomes `PLACED`
- `Applied` or `Shortlisted` -> student becomes `IN PROCESS`
- other status -> student becomes `AVAILABLE`

### Drive Eligibility Preview

In the Swing UI, the selected drive can display:

- eligible students
- blocked students
- reason for rejection

### Best Match Suggestion

In the application module, the system can auto-pick the best eligible student using highest CGPA.

---

## 13. UI Design and Styling Choices

Even though it is a Swing app, the interface has been designed to look more polished than a default form-based app.

### Design Choices

- sidebar-style navigation
- dashboard cards with color themes
- split panel layouts
- consistent fonts and colors
- compact form cards
- searchable data tables
- filtered status views

The color palette is handled in `UiTheme.java`.

---

## 14. How the App Works Internally

### Startup Flow

1. `Main.java` starts
2. configuration is loaded
3. MySQL connection helper is created
4. schema is initialized from `schema.sql`
5. seed data is inserted if needed
6. Swing frame opens
7. UI requests a full `PlacementSnapshot`
8. all tables/cards/forms are populated from snapshot data

### Example: Add Application Flow

1. user opens **Applications**
2. selects student and drive
3. enters status, round, notes
4. clicks **Save Application**
5. Swing form creates `ApplicationForm`
6. `PlacementDataService` calls `ApplicationRepository`
7. repository validates eligibility
8. record is inserted into MySQL
9. student status is updated
10. UI reloads snapshot and refreshes all modules

---

## 15. Search, Filter, and Export Features

Each table screen includes:

- search by text
- status filter
- refresh button
- CSV export

Filtering is handled with:

- `TableRowSorter`
- `RowFilter`
- document listeners on search fields

---

## 16. How to Configure the Database

Create `config/db.properties` like this:

```properties
db.url=jdbc:mysql://localhost:3306/college_placement_cell?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=root
db.password=your_password_here
```

An example template is available in:

- `config/db.properties.example`

The project also supports:

- `db.url`
- `db.user`
- `db.password`
- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`

---

## 17. How to Run the Project

## 17.1 Using IntelliJ

1. Open the project in IntelliJ
2. Make sure MySQL Connector/J jar is attached
3. Ensure `config/db.properties` exists
4. Use **JDK 22**
5. Run `Main`

The Swing desktop window should open directly.

## 17.2 Using Terminal

Compile with JDK 22:

```powershell
& "C:\Program Files\OpenJDK\jdk-22.0.2\bin\javac.exe" -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
```

Run:

```powershell
& "C:\Program Files\OpenJDK\jdk-22.0.2\bin\java.exe" -classpath "out;C:\Users\vinee\OneDrive\Desktop\mysql-connector-j-9.6.0\mysql-connector-j-9.6.0.jar" Main
```

---

## 18. Testing and Verification Done

The project was verified with:

- source compilation using JDK 22
- desktop application startup test
- MySQL connection using local config
- schema initialization
- seeded demo data loading

Startup verification result:

- application compiled successfully with `javac 22.0.2`
- desktop app launched successfully and stayed running

---

## 19. Sample Data Included

The seed service inserts:

- Vidhi Gupta
- Vineet Kumar
- Yash Samtani
- TechVista Labs
- FinAxis Analytics
- sample drives
- sample applications

This is useful for project demo and screenshots.

---

## 20. Key Source Files Summary

| File | Purpose |
|---|---|
| `src/Main.java` | App startup |
| `src/com/placementcell/config/AppConfig.java` | DB configuration |
| `src/com/placementcell/database/Database.java` | JDBC helper |
| `src/com/placementcell/database/SchemaInitializer.java` | SQL initialization |
| `src/com/placementcell/service/SeedService.java` | demo data insertion |
| `src/com/placementcell/service/PlacementDataService.java` | UI-to-repository coordination |
| `src/com/placementcell/ui/PlacementManagementFrame.java` | full Swing UI |
| `src/com/placementcell/ui/UiTheme.java` | colors and component styling |
| `src/com/placementcell/ui/SimpleDocumentListener.java` | search field listener |
| `src/com/placementcell/repository/*.java` | SQL access layer |
| `src/com/placementcell/util/CsvExporter.java` | table export |
| `database/schema.sql` | table structure |

---

## 21. Future Improvements

Possible next upgrades:

- login system with roles
- edit and delete operations
- interview scheduling table
- company-wise report generation
- shortlist generation screen
- PDF export
- charts using Java-only libraries
- resume upload handling

---

## 22. Conclusion

This project now fully follows a **Java-only implementation approach**.

It uses:

- **Swing** for frontend
- **JDBC** for backend database operations
- **MySQL** for storage

It is no longer a browser project.  
It is a proper desktop-based DBMS mini-project with:

- rich Swing UI
- database-backed functionality
- validation logic
- dashboard insights
- search/filter/export features

This makes it suitable for a Java + DBMS academic project submission and demo.
