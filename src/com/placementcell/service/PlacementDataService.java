package com.placementcell.service;

import com.placementcell.database.Database;
import com.placementcell.model.ApplicationForm;
import com.placementcell.model.ApplicationRecord;
import com.placementcell.model.Company;
import com.placementcell.model.CompanyForm;
import com.placementcell.model.PlacementDrive;
import com.placementcell.model.PlacementSnapshot;
import com.placementcell.model.Student;
import com.placementcell.model.StudentEligibility;
import com.placementcell.model.StudentForm;
import com.placementcell.model.DriveForm;
import com.placementcell.repository.ApplicationRepository;
import com.placementcell.repository.CompanyRepository;
import com.placementcell.repository.DashboardRepository;
import com.placementcell.repository.DriveRepository;
import com.placementcell.repository.StudentRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PlacementDataService {
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final DriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final DashboardRepository dashboardRepository;

    public PlacementDataService(Database database) {
        this.studentRepository = new StudentRepository(database);
        this.companyRepository = new CompanyRepository(database);
        this.driveRepository = new DriveRepository(database);
        this.applicationRepository = new ApplicationRepository(database);
        this.dashboardRepository = new DashboardRepository(database);
    }

    public PlacementSnapshot loadSnapshot() throws Exception {
        return new PlacementSnapshot(
                dashboardRepository.fetchSummary(),
                studentRepository.findAll(),
                companyRepository.findAll(),
                driveRepository.findAll(),
                applicationRepository.findAll()
        );
    }

    public void createStudent(StudentForm form) throws Exception {
        studentRepository.create(form);
    }

    public void createCompany(CompanyForm form) throws Exception {
        companyRepository.create(form);
    }

    public void createDrive(DriveForm form) throws Exception {
        driveRepository.create(form);
    }

    public void createApplication(ApplicationForm form) throws Exception {
        applicationRepository.create(form);
    }

    public List<StudentEligibility> buildEligibilityPreview(PlacementSnapshot snapshot, long driveId) {
        PlacementDrive drive = snapshot.drives().stream()
                .filter(item -> item.id() == driveId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Drive was not found."));

        Map<Long, Company> companiesById = snapshot.companies().stream()
                .collect(Collectors.toMap(Company::id, Function.identity()));
        Company company = companiesById.get(drive.companyId());
        if (company == null) {
            throw new IllegalArgumentException("Company was not found for the selected drive.");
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

    public String buildOperationalSummary(PlacementSnapshot snapshot) {
        double placementRate = snapshot.summary().totalStudents() == 0
                ? 0.0
                : (snapshot.summary().placedStudents() * 100.0) / snapshot.summary().totalStudents();

        Company highestPackageCompany = snapshot.companies().stream()
                .max(Comparator.comparingDouble(Company::packageLpa))
                .orElse(null);

        Student strongestStudent = snapshot.students().stream()
                .max(Comparator.comparingDouble(Student::cgpa))
                .orElse(null);

        ApplicationRecord latestApplication = snapshot.applications().stream().findFirst().orElse(null);

        StringBuilder summary = new StringBuilder();
        summary.append("Placement rate: ")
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
