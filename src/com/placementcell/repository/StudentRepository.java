package com.placementcell.repository;

import com.placementcell.database.Database;
import com.placementcell.exception.DataAccessException;
import com.placementcell.exception.DuplicateRecordException;
import com.placementcell.exception.NotFoundException;
import com.placementcell.exception.PlacementCellException;
import com.placementcell.model.Student;
import com.placementcell.model.StudentForm;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository {
    private final Database database;

    public StudentRepository(Database database) {
        this.database = database;
    }

    public List<Student> findAll() throws PlacementCellException {
        return database.query(connection -> {
            List<Student> students = new ArrayList<>();
            String sql = """
                    SELECT id,
                           registration_no,
                           full_name,
                           email,
                           phone,
                           department,
                           cgpa,
                           backlogs,
                           gender,
                           skills,
                           COALESCE(resume_url, '') AS resume_url,
                           placement_status
                    FROM students
                    ORDER BY created_at DESC, id DESC
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    students.add(new Student(
                            resultSet.getLong("id"),
                            resultSet.getString("registration_no"),
                            resultSet.getString("full_name"),
                            resultSet.getString("email"),
                            resultSet.getString("phone"),
                            resultSet.getString("department"),
                            resultSet.getDouble("cgpa"),
                            resultSet.getInt("backlogs"),
                            resultSet.getString("gender"),
                            resultSet.getString("skills"),
                            resultSet.getString("resume_url"),
                            resultSet.getString("placement_status")
                    ));
                }
            }

            return students;
        });
    }

    public void create(StudentForm form) throws PlacementCellException {
        database.execute(connection -> {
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

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, form.registrationNo());
                statement.setString(2, form.fullName());
                statement.setString(3, form.email());
                statement.setString(4, form.phone());
                statement.setString(5, form.department());
                statement.setDouble(6, form.cgpa());
                statement.setInt(7, form.backlogs());
                statement.setString(8, form.gender());
                statement.setString(9, form.skills());
                statement.setString(10, form.resumeUrl());
                statement.setString(11, "AVAILABLE");
                statement.executeUpdate();
            } catch (SQLIntegrityConstraintViolationException exception) {
                throw new DuplicateRecordException("Student registration number or email already exists.");
            } catch (SQLException exception) {
                throw new DataAccessException("Unable to create student record.", exception);
            }
        });
    }

    public void update(long studentId, StudentForm form) throws PlacementCellException {
        database.execute(connection -> {
            String sql = """
                    UPDATE students
                    SET registration_no = ?,
                        full_name = ?,
                        email = ?,
                        phone = ?,
                        department = ?,
                        cgpa = ?,
                        backlogs = ?,
                        gender = ?,
                        skills = ?,
                        resume_url = ?
                    WHERE id = ?
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, form.registrationNo());
                statement.setString(2, form.fullName());
                statement.setString(3, form.email());
                statement.setString(4, form.phone());
                statement.setString(5, form.department());
                statement.setDouble(6, form.cgpa());
                statement.setInt(7, form.backlogs());
                statement.setString(8, form.gender());
                statement.setString(9, form.skills());
                statement.setString(10, form.resumeUrl());
                statement.setLong(11, studentId);

                int rowsUpdated = statement.executeUpdate();
                if (rowsUpdated == 0) {
                    throw new NotFoundException("Student record was not found.");
                }
            } catch (SQLIntegrityConstraintViolationException exception) {
                throw new DuplicateRecordException("Updated student details conflict with an existing registration number or email.");
            } catch (SQLException exception) {
                throw new DataAccessException("Unable to update student record.", exception);
            }
        });
    }

    public void deleteById(long studentId) throws PlacementCellException {
        database.execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM students WHERE id = ?")) {
                statement.setLong(1, studentId);
                int rowsDeleted = statement.executeUpdate();
                if (rowsDeleted == 0) {
                    throw new NotFoundException("Student record was not found.");
                }
            } catch (SQLException exception) {
                throw new DataAccessException("Unable to delete student record.", exception);
            }
        });
    }
}
