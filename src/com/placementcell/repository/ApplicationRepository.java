package com.placementcell.repository;

import com.placementcell.database.Database;
import com.placementcell.model.ApplicationForm;
import com.placementcell.model.ApplicationRecord;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ApplicationRepository {
    private final Database database;

    public ApplicationRepository(Database database) {
        this.database = database;
    }

    public List<ApplicationRecord> findAll() throws Exception {
        return database.query(connection -> {
            List<ApplicationRecord> applications = new ArrayList<>();
            String sql = """
                    SELECT a.id,
                           a.student_id,
                           s.full_name,
                           a.drive_id,
                           d.title,
                           c.company_name,
                           DATE_FORMAT(a.applied_on, '%Y-%m-%d') AS applied_on,
                           a.status,
                           a.interview_round,
                           COALESCE(a.result_notes, '') AS result_notes
                    FROM applications a
                    JOIN students s ON s.id = a.student_id
                    JOIN placement_drives d ON d.id = a.drive_id
                    JOIN companies c ON c.id = d.company_id
                    ORDER BY a.created_at DESC, a.id DESC
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    applications.add(new ApplicationRecord(
                            resultSet.getLong("id"),
                            resultSet.getLong("student_id"),
                            resultSet.getString("full_name"),
                            resultSet.getLong("drive_id"),
                            resultSet.getString("title"),
                            resultSet.getString("company_name"),
                            resultSet.getString("applied_on"),
                            resultSet.getString("status"),
                            resultSet.getString("interview_round"),
                            resultSet.getString("result_notes")
                    ));
                }
            }

            return applications;
        });
    }

    public void create(ApplicationForm form) throws Exception {
        database.execute(connection -> {
            connection.setAutoCommit(false);
            try {
                EligibilitySnapshot snapshot = fetchEligibilitySnapshot(connection, form.studentId(), form.driveId());
                ensureEligible(snapshot);
                ensureNotDuplicate(connection, form.studentId(), form.driveId());

                String insertSql = """
                        INSERT INTO applications (student_id, drive_id, applied_on, status, interview_round, result_notes)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """;

                try (PreparedStatement statement = connection.prepareStatement(insertSql)) {
                    statement.setLong(1, form.studentId());
                    statement.setLong(2, form.driveId());
                    statement.setDate(3, Date.valueOf(LocalDate.now()));
                    statement.setString(4, clean(form.status(), "Applied"));
                    statement.setString(5, clean(form.interviewRound(), "Screening"));
                    statement.setString(6, form.resultNotes() == null ? "" : form.resultNotes().trim());
                    statement.executeUpdate();
                }

                updateStudentStatus(connection, form.studentId(), clean(form.status(), "Applied"));
                connection.commit();
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        });
    }

    private EligibilitySnapshot fetchEligibilitySnapshot(Connection connection, long studentId, long driveId) throws Exception {
        String sql = """
                SELECT s.full_name,
                       s.cgpa,
                       s.backlogs,
                       s.gender,
                       d.title,
                       c.company_name,
                       c.min_cgpa,
                       c.max_backlogs,
                       c.allowed_gender
                FROM students s
                JOIN placement_drives d ON d.id = ?
                JOIN companies c ON c.id = d.company_id
                WHERE s.id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, driveId);
            statement.setLong(2, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("Student or placement drive was not found.");
                }

                return new EligibilitySnapshot(
                        resultSet.getString("full_name"),
                        resultSet.getDouble("cgpa"),
                        resultSet.getInt("backlogs"),
                        resultSet.getString("gender"),
                        resultSet.getString("title"),
                        resultSet.getString("company_name"),
                        resultSet.getDouble("min_cgpa"),
                        resultSet.getInt("max_backlogs"),
                        resultSet.getString("allowed_gender")
                );
            }
        }
    }

    private void ensureEligible(EligibilitySnapshot snapshot) {
        if (snapshot.cgpa() < snapshot.minCgpa()) {
            throw new IllegalArgumentException(snapshot.studentName() + " does not meet the CGPA requirement for " + snapshot.driveTitle() + ".");
        }

        if (snapshot.backlogs() > snapshot.maxBacklogs()) {
            throw new IllegalArgumentException(snapshot.studentName() + " exceeds the backlog limit for " + snapshot.driveTitle() + ".");
        }

        String allowedGender = clean(snapshot.allowedGender(), "Any");
        if (!"ANY".equalsIgnoreCase(allowedGender) && !allowedGender.equalsIgnoreCase(snapshot.gender())) {
            throw new IllegalArgumentException(snapshot.studentName() + " does not match the gender eligibility for " + snapshot.companyName() + ".");
        }
    }

    private void ensureNotDuplicate(Connection connection, long studentId, long driveId) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM applications WHERE student_id = ? AND drive_id = ?"
        )) {
            statement.setLong(1, studentId);
            statement.setLong(2, driveId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                if (resultSet.getInt(1) > 0) {
                    throw new IllegalArgumentException("This student has already applied for the selected drive.");
                }
            }
        }
    }

    private void updateStudentStatus(Connection connection, long studentId, String applicationStatus) throws Exception {
        String status = switch (applicationStatus.toUpperCase()) {
            case "SELECTED" -> "PLACED";
            case "SHORTLISTED", "APPLIED" -> "IN PROCESS";
            default -> "AVAILABLE";
        };

        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE students SET placement_status = ? WHERE id = ?"
        )) {
            statement.setString(1, status);
            statement.setLong(2, studentId);
            statement.executeUpdate();
        }
    }

    private String clean(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private record EligibilitySnapshot(
            String studentName,
            double cgpa,
            int backlogs,
            String gender,
            String driveTitle,
            String companyName,
            double minCgpa,
            int maxBacklogs,
            String allowedGender
    ) {
    }
}
