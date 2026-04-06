# Implementation README

## 1. Purpose

This file explains:

- how the project is structured
- how the program starts and moves through the layers
- where each feature is implemented
- how validation and exception handling work
- where interface, inheritance, and polymorphism are used
- how student update/delete and application tracking/update are implemented

This is meant to help you understand the whole codebase, not just run it.

## 2. Tech Stack

### Frontend

- Java Swing

### Backend / Logic

- Core Java
- JDBC

### Database

- MySQL
- MySQL Connector/J from `lib/mysql-connector-j-9.6.0.jar`

## 3. Folder Structure

```text
college_placement_cell/
|-- src/
|   |-- Main.java
|   `-- com/placementcell/
|       |-- config/
|       |-- database/
|       |-- exception/
|       |-- model/
|       |-- repository/
|       |-- service/
|       |-- ui/
|       |-- util/
|       `-- validation/
|-- config/
|   |-- db.properties
|   `-- db.properties.example
|-- database/
|   `-- schema.sql
|-- lib/
|   `-- mysql-connector-j-9.6.0.jar
|-- .vscode/
|-- build.ps1
|-- run.ps1
|-- build.bat
|-- run.bat
|-- README.md
`-- IMPLEMENTATION_README.md
```

## 4. High-Level Workflow

When the application starts:

1. `Main.java` starts the project
2. `AppConfig` loads DB settings
3. `Database` prepares JDBC access
4. `SchemaInitializer` runs `database/schema.sql`
5. `SeedService` inserts demo data if the tables are empty
6. `UiTheme` sets Swing styling
7. `PlacementManagementFrame` opens the main desktop UI
8. the UI loads data through `PlacementDataService`
9. repositories talk to MySQL and return records back to the UI

## 5. Entry Point

### `src/Main.java`

This is the startup file.

Responsibilities:

- load DB config
- create the database helper
- initialize schema
- seed demo data
- apply Swing theme
- create the service layer
- launch the main frame

### Startup code

```java
AppConfig config = AppConfig.load();
Database database = new Database(config);

SchemaInitializer.initialize(database, config.schemaPath());
SeedService.seedDemoData(database);
UiTheme.applyLookAndFeel();

PlacementDataService dataService = new PlacementDataService(database);
SwingUtilities.invokeLater(() -> {
    PlacementManagementFrame frame = new PlacementManagementFrame(dataService);
    frame.setVisible(true);
});
```

If startup fails, the program prints the stack trace in terminal and shows a Swing dialog box.

## 6. Configuration Layer

### `src/com/placementcell/config/AppConfig.java`

This file loads:

- database URL
- database username
- database password
- schema file path

It checks values in this order:

1. Java system properties
2. environment variables
3. `config/db.properties`
4. default values

That means you can run it from terminal, IntelliJ, or VS Code without changing Java code.

## 7. Database Layer

### `src/com/placementcell/database/Database.java`

This class is the common JDBC helper.

Responsibilities:

- load the MySQL driver
- create database connections
- expose `query(...)` for read operations
- expose `execute(...)` for write operations
- wrap SQL issues in custom exceptions

### Core connection code

```java
public Connection getConnection() throws DataAccessException {
    try {
        return DriverManager.getConnection(config.dbUrl(), config.dbUser(), config.dbPassword());
    } catch (SQLException exception) {
        throw new DataAccessException("Unable to connect to MySQL. Check your database configuration.", exception);
    }
}
```

Why this class matters:

- repositories stay cleaner
- connection logic is not duplicated
- error handling becomes consistent

## 8. Schema Initialization

### `src/com/placementcell/database/SchemaInitializer.java`

This class:

- reads `database/schema.sql`
- removes comment lines
- splits the SQL file into statements
- executes each statement

### `database/schema.sql`

This file creates the core tables:

- `students`
- `companies`
- `placement_drives`
- `applications`

## 9. Seed Data

### `src/com/placementcell/service/SeedService.java`

This class adds demo records when the database is empty.

It inserts:

- sample students
- sample companies
- sample drives
- sample applications

This makes the UI useful immediately for testing, screenshots, and viva/demo usage.

## 10. Custom Exception Handling

Custom exceptions are inside:

### `src/com/placementcell/exception/`

Files:

- `PlacementCellException.java`
- `ValidationException.java`
- `InvalidPhoneNumberException.java`
- `DuplicateRecordException.java`
- `EligibilityException.java`
- `NotFoundException.java`
- `DataAccessException.java`

### Why custom exceptions were added

Instead of using generic exceptions everywhere, the code now tells you what actually failed.

Examples:

- invalid mobile number -> `InvalidPhoneNumberException`
- duplicate student/application -> `DuplicateRecordException`
- ineligible student for drive -> `EligibilityException`
- missing record -> `NotFoundException`
- database or connection issue -> `DataAccessException`

### Where they are handled

- validators throw validation exceptions
- repositories throw data and record exceptions
- services pass meaningful failures upward
- `PlacementManagementFrame.showError(...)` maps exception types to readable dialog titles

Examples of UI titles:

- Validation Error
- Duplicate Record
- Eligibility Check Failed
- Record Not Found
- Database Error

## 11. Validation Layer

Validation classes are inside:

### `src/com/placementcell/validation/`

Files:

- `Validator.java`
- `AbstractValidator.java`
- `StudentValidator.java`
- `CompanyValidator.java`
- `DriveValidator.java`
- `ApplicationValidator.java`

## 11.1 What the validators check

### Student validation

- registration number is required
- full name is required
- email must be valid
- phone number must be a valid Indian mobile number
- department is required
- CGPA must be between `0.0` and `10.0`
- backlogs cannot be negative
- gender is required
- skills are required

### Company validation

- company name is required
- location is required
- role is required
- package must be positive
- minimum CGPA must be between `0.0` and `10.0`
- max backlogs cannot be negative
- status must be valid

### Drive validation

- company ID must be valid
- title is required
- drive date cannot be in the past
- duration must be positive
- mode must be valid
- venue is required
- drive status must be valid

### Application validation

- student ID must be valid
- drive ID must be valid
- application status must be valid
- interview round is required

## 11.2 Phone validation code

Phone validation is shared in `AbstractValidator.java` so all validators can reuse common helper logic.

```java
protected void validatePhoneNumber(String phoneNumber) throws ValidationException {
    String normalized = phoneNumber == null ? "" : phoneNumber.replace(" ", "").replace("-", "");
    if (normalized.startsWith("+91")) {
        normalized = normalized.substring(3);
    }
    if (!normalized.matches("^[6-9]\\d{9}$")) {
        throw new InvalidPhoneNumberException("Enter a valid Indian mobile number.");
    }
}
```

This handles:

- `9876543210`
- `+919876543210`

This rejects:

- letters
- too few digits
- too many digits
- invalid starting digit

## 12. Interface, Inheritance, and Polymorphism

These were added clearly because your project criteria specifically asked for them.

## 12.1 Interface

### `Validator<T>`

```java
public interface Validator<T> {
    void validate(T value) throws ValidationException;
}
```

This gives one common validation contract for multiple types of forms.

## 12.2 Inheritance

### `AbstractValidator<T>`

This abstract class contains shared helper methods:

- required text checks
- email validation
- phone validation
- number range checks
- allowed value checks

These concrete validators inherit from it:

- `StudentValidator`
- `CompanyValidator`
- `DriveValidator`
- `ApplicationValidator`

## 12.3 Polymorphism

In `PlacementDataService`, validators are stored as interface references:

```java
private final Validator<StudentForm> studentValidator = new StudentValidator();
private final Validator<CompanyForm> companyValidator = new CompanyValidator();
private final Validator<DriveForm> driveValidator = new DriveValidator();
private final Validator<ApplicationForm> applicationValidator = new ApplicationValidator();
```

This is polymorphism because:

- the service works with the `Validator<T>` interface
- the actual runtime object can be different validator classes

## 13. Model Layer

### `src/com/placementcell/model/`

These classes represent the data used by the application.

### Form models

- `StudentForm`
- `CompanyForm`
- `DriveForm`
- `ApplicationForm`

These are used when creating or updating records.

### Data/result models

- `Student`
- `Company`
- `PlacementDrive`
- `ApplicationRecord`
- `DashboardSummary`
- `PlacementSnapshot`
- `StudentEligibility`

These are used for:

- reading table data
- passing structured values to the UI
- building dashboard and eligibility previews

## 14. Repository Layer

Repositories are inside:

### `src/com/placementcell/repository/`

Each repository talks directly to MySQL.

### `StudentRepository`

Important methods:

- `findAll()`
- `create(StudentForm form)`
- `update(long studentId, StudentForm form)`
- `deleteById(long studentId)`

Special behavior:

- duplicate registration number or email becomes `DuplicateRecordException`
- missing ID during update becomes `NotFoundException`

### `CompanyRepository`

Important methods:

- `findAll()`
- `create(CompanyForm form)`

### `DriveRepository`

Important methods:

- `findAll()`
- `create(DriveForm form)`

Special behavior:

- checks that the selected company exists

### `ApplicationRepository`

Important methods:

- `findAll()`
- `create(ApplicationForm form)`
- `update(long applicationId, ApplicationForm form)`
- `fetchEligibilitySnapshot(...)`
- `recalculateStudentStatus(...)`

Special behavior:

- prevents duplicate applications for the same student and drive
- validates drive eligibility before inserting or updating
- recalculates student placement status after application changes

This repository contains the most business logic because applications affect both tracking and final placement state.

## 15. Service Layer

### `src/com/placementcell/service/PlacementDataService.java`

This is the main bridge between Swing UI and the repositories.

Responsibilities:

- load all module data into one snapshot
- validate forms before saving
- create student
- update student
- delete student
- create company
- create drive
- create application
- update application
- build eligibility preview
- build dashboard summary text

Why this layer matters:

- UI code stays simpler
- validation is centralized before DB writes
- the UI talks to one service instead of many repositories

## 16. Swing UI Layer

### `src/com/placementcell/ui/PlacementManagementFrame.java`

This is the main application window.

Layout:

- sidebar navigation
- top header
- central content area

Panels inside the frame:

- `DashboardPanel`
- `StudentsPanel`
- `CompaniesPanel`
- `DrivesPanel`
- `ApplicationsPanel`

## 16.1 DashboardPanel

Features:

- summary cards
- recent application table
- operational insights text
- eligibility preview for a selected drive

## 16.2 StudentsPanel

Features:

- add student
- update student
- delete student
- search by text
- filter by placement status
- export to CSV
- select a row and load data back into the form

How update/delete work:

- a selected table row stores `selectedStudentId`
- the form switches into edit mode
- `Update Selected` saves changes
- `Delete Selected` removes the student after confirmation

## 16.3 CompaniesPanel

Features:

- add company
- search
- status filter
- export to CSV

## 16.4 DrivesPanel

Features:

- create placement drive
- preview company criteria
- search
- filter
- export to CSV

## 16.5 ApplicationsPanel

Features:

- create application
- update application
- track status changes
- show eligible students preview
- suggest best candidate using CGPA
- search
- filter
- export to CSV

How tracking update works:

- a selected application row stores `selectedApplicationId`
- form values are loaded back into the fields
- the user changes status, round, or notes
- `Update Selected` saves the new tracking state

## 17. UI Styling

### `src/com/placementcell/ui/UiTheme.java`

This file contains the shared Swing look-and-feel setup:

- color palette
- fonts
- base component styling
- Nimbus configuration

### `src/com/placementcell/ui/SimpleDocumentListener.java`

This helper simplifies live search logic in text fields.

## 18. Utility Layer

### `src/com/placementcell/util/CsvExporter.java`

This utility exports `JTable` data to CSV files using `JFileChooser`.

## 19. Data Flow Examples

### Example A: Update Student Information

1. user opens the Students panel
2. user selects a row in the students table
3. the form loads that student data
4. user edits the values
5. user clicks `Update Selected`
6. UI creates a `StudentForm`
7. `PlacementDataService.updateStudent(...)` is called
8. `StudentValidator` validates the form
9. `StudentRepository.update(...)` runs SQL update
10. the snapshot is reloaded
11. the UI table refreshes

### Example B: Delete Student Information

1. user selects a student row
2. UI stores the selected student ID
3. user clicks `Delete Selected`
4. confirmation dialog appears
5. `PlacementDataService.deleteStudent(...)` is called
6. `StudentRepository.deleteById(...)` removes the record
7. the UI reloads and updates the table

### Example C: Create Application

1. user opens the Applications panel
2. selects a student and drive
3. fills status and round
4. clicks `Save Application`
5. `ApplicationValidator` validates the form
6. `ApplicationRepository.create(...)` checks:
   - eligibility
   - duplicate application rules
7. record is inserted
8. student placement status is recalculated
9. dashboard and tables refresh

### Example D: Update Application Tracking

1. user selects an application row
2. form fields load existing data
3. user changes status, round, or notes
4. user clicks `Update Selected`
5. `PlacementDataService.updateApplication(...)` validates the form
6. `ApplicationRepository.update(...)` rechecks eligibility and duplicates
7. student status is recalculated again
8. the UI refreshes the application table and dashboard

## 20. Placement Status Logic

Student placement status is derived from application records.

Rules:

- if any application is `SELECTED`, student status becomes `PLACED`
- else if any application is `APPLIED` or `SHORTLISTED`, status becomes `IN PROCESS`
- otherwise, status becomes `AVAILABLE`

This logic is implemented in:

- `ApplicationRepository.recalculateStudentStatus(...)`

## 21. Input Validation Summary

### Phone number

- accepts 10-digit Indian mobile numbers
- accepts optional `+91`
- rejects letters, invalid lengths, and wrong starting digits

### Email

- must match a basic email pattern

### CGPA

- must be between `0.0` and `10.0`

### Backlogs

- cannot be negative

### Status values

- company, drive, and application statuses must be from allowed values

## 22. Build and Run Workflow

### `build.ps1`

This script:

- scans `src/` for `.java` files
- compiles into `bin/`
- uses UTF-8 source encoding
- prefers the JDK 22 path first

Important detail:

- the MySQL connector jar is not needed during compilation
- the driver is loaded at runtime

### `run.ps1`

This script:

- checks whether `bin/Main.class` exists
- runs `build.ps1` automatically if needed
- checks that `lib/mysql-connector-j-9.6.0.jar` exists
- launches the app with the correct runtime classpath

### `build.bat` and `run.bat`

These are simple CMD wrappers for the PowerShell scripts.

## 23. VS Code Support

Local VS Code setup is placed in:

- `.vscode/settings.json`
- `.vscode/launch.json`
- `.vscode/tasks.json`

These configure:

- source path -> `src`
- output path -> `bin`
- referenced libraries -> `lib/**/*.jar`
- launch entry -> `Main`
- terminal tasks for build and run

## 24. Database Tables

### `students`

- id
- registration_no
- full_name
- email
- phone
- department
- cgpa
- backlogs
- gender
- skills
- resume_url
- placement_status

### `companies`

- id
- company_name
- location
- branch
- job_role
- package_lpa
- min_cgpa
- max_backlogs
- allowed_gender
- status

### `placement_drives`

- id
- company_id
- title
- drive_date
- duration_days
- mode
- venue
- status

### `applications`

- id
- student_id
- drive_id
- applied_on
- status
- interview_round
- result_notes

## 25. File-by-File Responsibility Map

### Root files

- `README.md`: quick setup and run guide
- `IMPLEMENTATION_README.md`: detailed project explanation
- `build.ps1`: PowerShell compiler script
- `run.ps1`: PowerShell runtime script
- `build.bat`: CMD wrapper for build
- `run.bat`: CMD wrapper for run

### `src/com/placementcell/config`

- `AppConfig.java`: loads DB settings and schema path

### `src/com/placementcell/database`

- `Database.java`: shared JDBC helper
- `SchemaInitializer.java`: runs `schema.sql`

### `src/com/placementcell/exception`

- base exception and all custom exception types

### `src/com/placementcell/model`

- form objects and data records

### `src/com/placementcell/repository`

- SQL queries and updates

### `src/com/placementcell/service`

- orchestration and business flow

### `src/com/placementcell/ui`

- full Swing interface

### `src/com/placementcell/util`

- reusable helpers like CSV export

### `src/com/placementcell/validation`

- validation contract and validators

## 26. What Was Fixed

This version was cleaned up to meet the project requirements better.

Changes made:

- removed the browser-based frontend idea
- moved fully to Java Swing
- cleaned the source structure so `src/` contains only Java code
- standardized compiled output into `bin/`
- used the MySQL connector from `lib/`
- added terminal-friendly build and run scripts
- added VS Code Java configuration
- added custom exception classes
- added input validation including phone validation
- added student update and delete support
- added application tracking and update support
- added explicit interface, inheritance, and polymorphism usage
- added full project documentation

## 27. Suggested Reading Order

If you want to understand the code quickly, read these files in this order:

1. `src/Main.java`
2. `src/com/placementcell/config/AppConfig.java`
3. `src/com/placementcell/database/Database.java`
4. `src/com/placementcell/service/PlacementDataService.java`
5. `src/com/placementcell/ui/PlacementManagementFrame.java`
6. `src/com/placementcell/repository/ApplicationRepository.java`
7. `src/com/placementcell/validation/AbstractValidator.java`
8. `database/schema.sql`

## 28. Final Result

This project now satisfies the core requirements you listed:

- Java-only frontend and backend flow
- Swing UI
- MySQL + JDBC integration
- terminal and VS Code friendly project structure
- update/delete student information
- application tracking and updating
- input validation
- custom exception handling
- interface
- inheritance
- polymorphism

It is now structured to both run properly and be understandable during submission, demo, and viva.
