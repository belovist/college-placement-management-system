package com.placementcell.service;

import com.placementcell.database.Database;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;

public final class SeedService {
    private SeedService() {
    }

    public static void seedDemoData(Database database) throws Exception {
        database.execute(connection -> {
            if (tableHasRows(connection, "students")) {
                return;
            }

            connection.setAutoCommit(false);
            try {
                long vidhiId = insertStudent(
                        connection,
                        "24070122231",
                        "Vidhi Gupta",
                        "vidhi.gupta@sitpune.edu.in",
                        "9876543210",
                        "Computer Science",
                        9.10,
                        0,
                        "Female",
                        "Java, SQL, DSA, Communication",
                        "https://example.com/resume/vidhi"
                );
                long vineetId = insertStudent(
                        connection,
                        "24070122234",
                        "Vineet Kumar",
                        "vineet.kumar@sitpune.edu.in",
                        "9876501234",
                        "Computer Science",
                        8.70,
                        0,
                        "Male",
                        "Java, JDBC, MySQL, Swing, DSA",
                        "https://example.com/resume/vineet"
                );
                long yashId = insertStudent(
                        connection,
                        "24070122237",
                        "Yash Samtani",
                        "yash.samtani@sitpune.edu.in",
                        "9876509999",
                        "Computer Science",
                        7.90,
                        1,
                        "Male",
                        "Python, SQL, Power BI, Excel",
                        "https://example.com/resume/yash"
                );

                long techVistaId = insertCompany(
                        connection,
                        "TechVista Labs",
                        "Pune",
                        "Engineering",
                        "Backend Developer Intern",
                        8.50,
                        8.50,
                        0,
                        "Any",
                        "ACTIVE"
                );
                long finAxisId = insertCompany(
                        connection,
                        "FinAxis Analytics",
                        "Bengaluru",
                        "Analytics",
                        "Data Analyst Trainee",
                        7.50,
                        7.50,
                        1,
                        "Any",
                        "ACTIVE"
                );

                long techVistaDriveId = insertDrive(
                        connection,
                        techVistaId,
                        "TechVista April Hiring Drive",
                        LocalDate.now().plusDays(10),
                        2,
                        "On Campus",
                        "Seminar Hall A",
                        "OPEN"
                );
                long finAxisDriveId = insertDrive(
                        connection,
                        finAxisId,
                        "FinAxis Screening Day",
                        LocalDate.now().plusDays(14),
                        1,
                        "Hybrid",
                        "Placement Cell Lab",
                        "SCHEDULED"
                );

                insertApplication(
                        connection,
                        vidhiId,
                        techVistaDriveId,
                        LocalDate.now().minusDays(2),
                        "Selected",
                        "Final HR",
                        "Offer released at 8.5 LPA."
                );
                insertApplication(
                        connection,
                        vineetId,
                        techVistaDriveId,
                        LocalDate.now().minusDays(1),
                        "Shortlisted",
                        "Technical Round 1",
                        "Cleared online screening test."
                );
                insertApplication(
                        connection,
                        yashId,
                        finAxisDriveId,
                        LocalDate.now(),
                        "Applied",
                        "Aptitude Test",
                        "Waiting for test slot confirmation."
                );

                updateStudentStatus(connection, vidhiId, "PLACED");
                updateStudentStatus(connection, vineetId, "IN PROCESS");
                updateStudentStatus(connection, yashId, "IN PROCESS");

                connection.commit();
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        });
    }

    private static boolean tableHasRows(Connection connection, String tableName) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM " + tableName);
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return resultSet.getInt(1) > 0;
        }
    }

    private static long insertStudent(
            Connection connection,
            String registrationNo,
            String fullName,
            String email,
            String phone,
            String department,
            double cgpa,
            int backlogs,
            String gender,
            String skills,
            String resumeUrl
    ) throws Exception {
        String sql = """
                INSERT INTO students (
                    registration_no,
                    full_name,
                    email,
                    phone,
                    department,
                    cgpa,
                    backlogs,
                    gender,
                    skills,
                    resume_url,
                    placement_status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, registrationNo);
            statement.setString(2, fullName);
            statement.setString(3, email);
            statement.setString(4, phone);
            statement.setString(5, department);
            statement.setDouble(6, cgpa);
            statement.setInt(7, backlogs);
            statement.setString(8, gender);
            statement.setString(9, skills);
            statement.setString(10, resumeUrl);
            statement.setString(11, "AVAILABLE");
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    private static long insertCompany(
            Connection connection,
            String companyName,
            String location,
            String branch,
            String jobRole,
            double packageLpa,
            double minCgpa,
            int maxBacklogs,
            String allowedGender,
            String status
    ) throws Exception {
        String sql = """
                INSERT INTO companies (
                    company_name,
                    location,
                    branch,
                    job_role,
                    package_lpa,
                    min_cgpa,
                    max_backlogs,
                    allowed_gender,
                    status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, companyName);
            statement.setString(2, location);
            statement.setString(3, branch);
            statement.setString(4, jobRole);
            statement.setDouble(5, packageLpa);
            statement.setDouble(6, minCgpa);
            statement.setInt(7, maxBacklogs);
            statement.setString(8, allowedGender);
            statement.setString(9, status);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    private static long insertDrive(
            Connection connection,
            long companyId,
            String title,
            LocalDate driveDate,
            int durationDays,
            String mode,
            String venue,
            String status
    ) throws Exception {
        String sql = """
                INSERT INTO placement_drives (company_id, title, drive_date, duration_days, mode, venue, status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, companyId);
            statement.setString(2, title);
            statement.setDate(3, Date.valueOf(driveDate));
            statement.setInt(4, durationDays);
            statement.setString(5, mode);
            statement.setString(6, venue);
            statement.setString(7, status);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    private static void insertApplication(
            Connection connection,
            long studentId,
            long driveId,
            LocalDate appliedOn,
            String status,
            String interviewRound,
            String resultNotes
    ) throws Exception {
        String sql = """
                INSERT INTO applications (student_id, drive_id, applied_on, status, interview_round, result_notes)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);
            statement.setLong(2, driveId);
            statement.setDate(3, Date.valueOf(appliedOn));
            statement.setString(4, status);
            statement.setString(5, interviewRound);
            statement.setString(6, resultNotes);
            statement.executeUpdate();
        }
    }

    private static void updateStudentStatus(Connection connection, long studentId, String status) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE students SET placement_status = ? WHERE id = ?"
        )) {
            statement.setString(1, status);
            statement.setLong(2, studentId);
            statement.executeUpdate();
        }
    }
}
