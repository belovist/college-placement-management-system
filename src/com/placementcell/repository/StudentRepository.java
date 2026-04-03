package com.placementcell.repository;

import com.placementcell.database.Database;
import com.placementcell.model.Student;
import com.placementcell.model.StudentForm;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository {
    private final Database database;

    public StudentRepository(Database database) {
        this.database = database;
    }

    public List<Student> findAll() throws Exception {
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

    public void create(StudentForm form) throws Exception {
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
            }
        });
    }
}
