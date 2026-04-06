# College Placement Management System

This project is a Java-only desktop application.

- Frontend: Java Swing
- Backend logic: Core Java
- Database: MySQL
- Database access: JDBC
- Runtime library: `lib/mysql-connector-j-9.6.0.jar`

There is no HTML, CSS, JavaScript, Node.js, or browser frontend in the final version.

## Project Layout

```text
college_placement_cell/
|-- src/                         Java source files
|-- lib/                         mysql-connector-j-9.6.0.jar
|-- config/                      database properties
|-- database/                    schema.sql
|-- bin/                         compiled classes after build
|-- .vscode/                     VS Code Java config
|-- build.ps1 / run.ps1          PowerShell scripts
|-- build.bat / run.bat          CMD wrappers
|-- README.md
`-- IMPLEMENTATION_README.md
```

## Main Features

- dashboard with summary cards and operational insights
- add, update, search, filter, and delete student information
- add companies and create placement drives
- create and update application tracking records
- eligibility preview before applying to a drive
- automatic placement status recalculation
- CSV export from tables
- input validation including phone number validation
- custom exception handling
- use of interface, inheritance, and polymorphism

## OOP Concepts Used

- Interface: `Validator<T>`
- Inheritance: `StudentValidator`, `CompanyValidator`, `DriveValidator`, and `ApplicationValidator` extend `AbstractValidator<T>`
- Polymorphism: validators are used through the `Validator<T>` interface inside `PlacementDataService`
- Exception handling: custom exceptions are used across validation, database, repository, service, and UI layers

## Database Configuration

Create or edit `config/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/college_placement_cell?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=root
db.password=your_password_here
```

Template file:

- `config/db.properties.example`

## Run from Terminal

### PowerShell

Build:

```powershell
.\build.ps1
```

Run:

```powershell
.\run.ps1
```

### CMD

Build:

```cmd
build.bat
```

Run:

```cmd
run.bat
```

### Direct Java Commands

```powershell
"C:\Program Files\OpenJDK\jdk-22.0.2\bin\javac.exe" -encoding UTF-8 -d bin (Get-ChildItem -Path .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
"C:\Program Files\OpenJDK\jdk-22.0.2\bin\java.exe" -cp "bin;lib/mysql-connector-j-9.6.0.jar" Main
```

## Build vs Run

- `build.ps1` compiles Java source from `src/` into `bin/`
- the MySQL connector jar is used only at runtime
- `run.ps1` checks for `bin/Main.class` and builds automatically if needed
- `run.ps1` launches with `bin` and `lib/mysql-connector-j-9.6.0.jar`

This split keeps terminal and VS Code builds cleaner and avoids the jar-related compiler noise.

## VS Code Notes

The project includes local Java settings in `.vscode/`:

- `settings.json` uses `src` as source path
- output goes to `bin`
- `lib/**/*.jar` is added as a referenced library
- `launch.json` runs `Main`
- `tasks.json` gives build and run tasks

If VS Code still shows stale errors once:

1. reopen the project folder
2. run `.\build.ps1`
3. run `.\run.ps1`

## Important Notes

- Keep only `.java` files inside `src/`
- compiled `.class` files should stay in `bin/`
- keep the MySQL connector jar inside `lib/`
- make sure MySQL is running before launching the application

## Full Documentation

For the full workflow, file-by-file explanation, validation rules, exception structure, and code walkthrough, read:

- `IMPLEMENTATION_README.md`
