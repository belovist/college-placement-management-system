package com.placementcell.service;

import com.placementcell.database.Database;
import com.placementcell.exception.NotFoundException;
import com.placementcell.exception.PlacementCellException;
import com.placementcell.model.ApplicationForm;
import com.placementcell.model.ApplicationRecord;
import com.placementcell.model.Company;
import com.placementcell.model.CompanyForm;
import com.placementcell.model.DriveForm;
import com.placementcell.model.PlacementDrive;
import com.placementcell.model.PlacementSnapshot;
import com.placementcell.model.Student;
import com.placementcell.model.StudentEligibility;
import com.placementcell.model.StudentForm;
import com.placementcell.repository.ApplicationRepository;
import com.placementcell.repository.CompanyRepository;
import com.placementcell.repository.DashboardRepository;
import com.placementcell.repository.DriveRepository;
import com.placementcell.repository.StudentRepository;
import com.placementcell.validation.ApplicationValidator;
import com.placementcell.validation.CompanyValidator;
import com.placementcell.validation.DriveValidator;
import com.placementcell.validation.StudentValidator;
import com.placementcell.validation.Validator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PlacementDataService {

    // ── Repositories ───────────────────────────────────────────────────────
    private final StudentRepository     studentRepository;
    private final CompanyRepository     companyRepository;
    private final DriveRepository       driveRepository;
    private final ApplicationRepository applicationRepository;
    private final DashboardRepository   dashboardRepository;

    // ── Validators (polymorphism via Validator<T> interface) ───────────────
    private final Validator<StudentForm>     studentValidator     = new StudentValidator();
    private final Validator<CompanyForm>     companyValidator     = new CompanyValidator();
    private final Validator<DriveForm>       driveValidator       = new DriveValidator();
    private final Validator<ApplicationForm> applicationValidator = new ApplicationValidator();

    public PlacementDataService(Database database) {
        this.studentRepository     = new StudentRepository(database);
        this.companyRepository     = new CompanyRepository(database);
        this.driveRepository       = new DriveRepository(database);
        this.applicationRepository = new ApplicationRepository(database);
        this.dashboardRepository   = new DashboardRepository(database);
    }

    // ── Snapshot ───────────────────────────────────────────────────────────

    public PlacementSnapshot loadSnapshot() throws PlacementCellException {
        return new PlacementSnapshot(
                dashboardRepository.fetchSummary(),
                studentRepository.findAll(),
                companyRepository.findAll(),
                driveRepository.findAll(),
                applicationRepository.findAll()
        );
    }

    // ── Students ───────────────────────────────────────────────────────────

    public void createStudent(StudentForm form) throws PlacementCellException {
        studentValidator.validate(form);
        studentRepository.create(form);
    }

    public void updateStudent(long studentId, StudentForm form) throws PlacementCellException {
        studentValidator.validate(form);
        studentRepository.update(studentId, form);
    }

    public void deleteStudent(long studentId) throws PlacementCellException {
        studentRepository.deleteById(studentId);
    }

    // ── Companies ──────────────────────────────────────────────────────────

    public void createCompany(CompanyForm form) throws PlacementCellException {
        companyValidator.validate(form);
        companyRepository.create(form);
    }

    /** NEW — update an existing company record. */
    public void updateCompany(long companyId, CompanyForm form) throws PlacementCellException {
        companyValidator.validate(form);
        companyRepository.update(companyId, form);
    }

    /**
     * NEW — delete a company by ID.
     * The FK ON DELETE CASCADE in schema.sql automatically removes all
     * placement drives and applications linked to this company.
     */
    public void deleteCompany(long companyId) throws PlacementCellException {
        companyRepository.deleteById(companyId);
    }

    // ── Placement Drives ───────────────────────────────────────────────────

    public void createDrive(DriveForm form) throws PlacementCellException {
        driveValidator.validate(form);
        driveRepository.create(form);
    }

    /** NEW — update an existing placement drive. */
    public void updateDrive(long driveId, DriveForm form) throws PlacementCellException {
        driveValidator.validate(form);
        driveRepository.update(driveId, form);
    }

    /**
     * NEW — delete a placement drive by ID.
     * The FK ON DELETE CASCADE in schema.sql automatically removes all
     * applications linked to this drive.
     */
    public void deleteDrive(long driveId) throws PlacementCellException {
        driveRepository.deleteById(driveId);
    }

    // ── Applications ───────────────────────────────────────────────────────

    public void createApplication(ApplicationForm form) throws PlacementCellException {
        applicationValidator.validate(form);
        applicationRepository.create(form);
    }

    public void updateApplication(long applicationId, ApplicationForm form) throws PlacementCellException {
        applicationValidator.validate(form);
        applicationRepository.update(applicationId, form);
    }

    // ── DB Function: Placement Rate ────────────────────────────────────────

    /**
     * NEW — calls the MySQL scalar function getPlacementRate() via Java.
     * Returns the overall placement percentage as a double (e.g. 33.33).
     * This is fetched directly from the DB function — not computed in Java.
     */
    public double fetchPlacementRateFromDb() throws PlacementCellException {
        return dashboardRepository.fetchPlacementRate();
    }

    /**
     * NEW — calls the MySQL scalar function getEligibleCount(driveId) via Java.
     * Returns how many students satisfy all eligibility criteria for a drive.
     * This uses a parameterised PreparedStatement to pass the drive ID safely.
     */
    public int fetchEligibleCountFromDb(long driveId) throws PlacementCellException {
        return dashboardRepository.fetchEligibleCount(driveId);
    }

    // ── Eligibility Preview (Java-side, for UI) ────────────────────────────

    public List<StudentEligibility> buildEligibilityPreview(PlacementSnapshot snapshot, long driveId)
            throws PlacementCellException {

        PlacementDrive drive = snapshot.drives().stream()
                .filter(item -> item.id() == driveId)
                .findFirst()
                .orElse(null);
        if (drive == null) {
            throw new NotFoundException("Drive was not found.");
        }

        Map<Long, Company> companiesById = snapshot.companies().stream()
                .collect(Collectors.toMap(Company::id, Function.identity()));
        Company company = companiesById.get(drive.companyId());
        if (company == null) {
            throw new NotFoundException("Company was not found for the selected drive.");
        }

        List<StudentEligibility> preview = new ArrayList<>();
        for (Student student : snapshot.students()) {
            preview.add(evaluateStudent(student, company));
        }

        return preview.stream()
                .sorted(Comparator
                        .comparing(StudentEligibility::eligible).reversed()
                        .thenComparing(item -> item.student().fullName(), String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    // ── Operational Summary ────────────────────────────────────────────────

    /**
     * Builds the dashboard insight text.
     * Placement rate is now fetched from the DB function getPlacementRate()
     * rather than being recalculated in Java — shows the two sources agree.
     */
    public String buildOperationalSummary(PlacementSnapshot snapshot) {
        // Fetch live rate from the DB function; fall back to Java calculation
        // if the DB call fails (defensive — avoids crashing the dashboard).
        double placementRate;
        try {
            placementRate = dashboardRepository.fetchPlacementRate();
        } catch (PlacementCellException e) {
            // Fallback: compute in Java from the snapshot
            placementRate = snapshot.summary().totalStudents() == 0 ? 0.0
                    : (snapshot.summary().placedStudents() * 100.0) / snapshot.summary().totalStudents();
        }

        Company highestPackageCompany = snapshot.companies().stream()
                .max(Comparator.comparingDouble(Company::packageLpa))
                .orElse(null);

        Student strongestStudent = snapshot.students().stream()
                .max(Comparator.comparingDouble(Student::cgpa))
                .orElse(null);

        ApplicationRecord latestApplication = snapshot.applications().stream()
                .findFirst().orElse(null);

        StringBuilder summary = new StringBuilder();
        summary.append("Placement rate (DB function): ")
                .append(String.format(Locale.US, "%.1f%%", placementRate))
                .append('\n');

        if (highestPackageCompany != null) {
            summary.append("Top package: ")
                    .append(highestPackageCompany.companyName())
                    .append(" - ")
                    .append(String.format(Locale.US, "%.2f LPA", highestPackageCompany.packageLpa()))
                    .append('\n');
        }

        if (strongestStudent != null) {
            summary.append("Highest CGPA: ")
                    .append(strongestStudent.fullName())
                    .append(" - ")
                    .append(String.format(Locale.US, "%.2f", strongestStudent.cgpa()))
                    .append('\n');
        }

        if (latestApplication != null) {
            summary.append("Latest application: ")
                    .append(latestApplication.studentName())
                    .append(" -> ")
                    .append(latestApplication.companyName())
                    .append(" (")
                    .append(latestApplication.status())
                    .append(')');
        } else {
            summary.append("No applications recorded yet.");
        }

        return summary.toString();
    }

    // ── Private helpers ────────────────────────────────────────────────────

    private StudentEligibility evaluateStudent(Student student, Company company) {
        if (student.cgpa() < company.minCgpa()) {
            return new StudentEligibility(student, false, "Below CGPA requirement");
        }
        if (student.backlogs() > company.maxBacklogs()) {
            return new StudentEligibility(student, false, "Backlog limit exceeded");
        }
        if (!"ANY".equalsIgnoreCase(company.allowedGender())
                && !company.allowedGender().equalsIgnoreCase(student.gender())) {
            return new StudentEligibility(student, false, "Gender criteria mismatch");
        }
        return new StudentEligibility(student, true, "Eligible");
    }
}
