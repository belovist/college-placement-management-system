package com.placementcell.repository;

import com.placementcell.database.Database;
import com.placementcell.exception.DataAccessException;
import com.placementcell.exception.DuplicateRecordException;
import com.placementcell.exception.EligibilityException;
import com.placementcell.exception.NotFoundException;
import com.placementcell.exception.PlacementCellException;
import com.placementcell.model.ApplicationForm;
import com.placementcell.model.ApplicationRecord;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ApplicationRepository {
    private final Database database;

    public ApplicationRepository(Database database) {
        this.database = database;
    }

    public List<ApplicationRecord> findAll() throws PlacementCellException {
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

    public void create(ApplicationForm form) throws PlacementCellException {
        database.execute(connection -> {
            connection.setAutoCommit(false);
            try {
                EligibilitySnapshot snapshot = fetchEligibilitySnapshot(connection, form.studentId(), form.driveId());
                ensureEligible(snapshot);
                ensureNotDuplicate(connection, form.studentId(), form.driveId(), null);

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

                recalculateStudentStatus(connection, form.studentId());
                connection.commit();
            } catch (PlacementCellException exception) {
                connection.rollback();
                throw exception;
            } catch (SQLException exception) {
                connection.rollback();
                throw new DataAccessException("Unable to create application record.", exception);
            } finally {
                connection.setAutoCommit(true);
            }
        });
    }

    public void update(long applicationId, ApplicationForm form) throws PlacementCellException {
        database.execute(connection -> {
            connection.setAutoCommit(false);
            try {
                long oldStudentId = fetchExistingStudentId(connection, applicationId);
                EligibilitySnapshot snapshot = fetchEligibilitySnapshot(connection, form.studentId(), form.driveId());
                ensureEligible(snapshot);
                ensureNotDuplicate(connection, form.studentId(), form.driveId(), applicationId);

                String sql = """
                        UPDATE applications
                        SET student_id = ?,
                            drive_id = ?,
                            status = ?,
                            interview_round = ?,
                            result_notes = ?
                        WHERE id = ?
                        """;

                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setLong(1, form.studentId());
                    statement.setLong(2, form.driveId());
                    statement.setString(3, clean(form.status(), "Applied"));
                    statement.setString(4, clean(form.interviewRound(), "Screening"));
                    statement.setString(5, form.resultNotes() == null ? "" : form.resultNotes().trim());
                    statement.setLong(6, applicationId);

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated == 0) {
                        throw new NotFoundException("Application record was not found.");
                    }
                }

                recalculateStudentStatus(connection, oldStudentId);
                recalculateStudentStatus(connection, form.studentId());
                connection.commit();
            } catch (PlacementCellException exception) {
                connection.rollback();
                throw exception;
            } catch (SQLException exception) {
                connection.rollback();
                throw new DataAccessException("Unable to update application record.", exception);
            } finally {
                connection.setAutoCommit(true);
            }
        });
    }

    private EligibilitySnapshot fetchEligibilitySnapshot(Connection connection, long studentId, long driveId) throws PlacementCellException {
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
                    throw new NotFoundException("Student or placement drive was not found.");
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
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to load eligibility details.", exception);
        }
    }

    private void ensureEligible(EligibilitySnapshot snapshot) throws EligibilityException {
        if (snapshot.cgpa() < snapshot.minCgpa()) {
            throw new EligibilityException(snapshot.studentName() + " does not meet the CGPA requirement for " + snapshot.driveTitle() + ".");
        }

        if (snapshot.backlogs() > snapshot.maxBacklogs()) {
            throw new EligibilityException(snapshot.studentName() + " exceeds the backlog limit for " + snapshot.driveTitle() + ".");
        }

        String allowedGender = clean(snapshot.allowedGender(), "Any");
        if (!"ANY".equalsIgnoreCase(allowedGender) && !allowedGender.equalsIgnoreCase(snapshot.gender())) {
            throw new EligibilityException(snapshot.studentName() + " does not match the gender eligibility for " + snapshot.companyName() + ".");
        }
    }

    private void ensureNotDuplicate(Connection connection, long studentId, long driveId, Long excludedApplicationId) throws PlacementCellException {
        String sql = excludedApplicationId == null
                ? "SELECT COUNT(*) FROM applications WHERE student_id = ? AND drive_id = ?"
                : "SELECT COUNT(*) FROM applications WHERE student_id = ? AND drive_id = ? AND id <> ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);
            statement.setLong(2, driveId);
            if (excludedApplicationId != null) {
                statement.setLong(3, excludedApplicationId);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                if (resultSet.getInt(1) > 0) {
                    throw new DuplicateRecordException("This student has already applied for the selected drive.");
                }
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to validate duplicate applications.", exception);
        }
    }

    private long fetchExistingStudentId(Connection connection, long applicationId) throws PlacementCellException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT student_id FROM applications WHERE id = ?"
        )) {
            statement.setLong(1, applicationId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new NotFoundException("Application record was not found.");
                }
                return resultSet.getLong(1);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to load current application details.", exception);
        }
    }

    private void recalculateStudentStatus(Connection connection, long studentId) throws PlacementCellException {
        String status = "AVAILABLE";

        try (PreparedStatement statusQuery = connection.prepareStatement(
                "SELECT status FROM applications WHERE student_id = ?"
        )) {
            statusQuery.setLong(1, studentId);

            boolean inProcess = false;
            try (ResultSet resultSet = statusQuery.executeQuery()) {
                while (resultSet.next()) {
                    String applicationStatus = clean(resultSet.getString("status"), "");
                    if ("SELECTED".equalsIgnoreCase(applicationStatus)) {
                        status = "PLACED";
                        break;
                    }
                    if ("APPLIED".equalsIgnoreCase(applicationStatus) || "SHORTLISTED".equalsIgnoreCase(applicationStatus)) {
                        inProcess = true;
                    }
                }
            }

            if (!"PLACED".equals(status) && inProcess) {
                status = "IN PROCESS";
            }

            try (PreparedStatement updateStatement = connection.prepareStatement(
                    "UPDATE students SET placement_status = ? WHERE id = ?"
            )) {
                updateStatement.setString(1, status);
                updateStatement.setLong(2, studentId);
                updateStatement.executeUpdate();
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to refresh student placement status.", exception);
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
