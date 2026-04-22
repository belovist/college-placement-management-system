package com.placementcell.repository;

import com.placementcell.database.Database;
import com.placementcell.exception.DataAccessException;
import com.placementcell.exception.DuplicateRecordException;
import com.placementcell.exception.NotFoundException;
import com.placementcell.exception.PlacementCellException;
import com.placementcell.model.Company;
import com.placementcell.model.CompanyForm;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class CompanyRepository {
    private final Database database;

    public CompanyRepository(Database database) {
        this.database = database;
    }

    public List<Company> findAll() throws PlacementCellException {
        return database.query(connection -> {
            List<Company> companies = new ArrayList<>();
            String sql = """
                    SELECT id,
                           company_name,
                           location,
                           branch,
                           job_role,
                           package_lpa,
                           min_cgpa,
                           max_backlogs,
                           allowed_gender,
                           status
                    FROM companies
                    ORDER BY created_at DESC, id DESC
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    companies.add(new Company(
                            resultSet.getLong("id"),
                            resultSet.getString("company_name"),
                            resultSet.getString("location"),
                            resultSet.getString("branch"),
                            resultSet.getString("job_role"),
                            resultSet.getDouble("package_lpa"),
                            resultSet.getDouble("min_cgpa"),
                            resultSet.getInt("max_backlogs"),
                            resultSet.getString("allowed_gender"),
                            resultSet.getString("status")
                    ));
                }
            }

            return companies;
        });
    }

    public void create(CompanyForm form) throws PlacementCellException {
        database.execute(connection -> {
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

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, form.companyName());
                statement.setString(2, form.location());
                statement.setString(3, form.branch());
                statement.setString(4, form.jobRole());
                statement.setDouble(5, form.packageLpa());
                statement.setDouble(6, form.minCgpa());
                statement.setInt(7, form.maxBacklogs());
                statement.setString(8, form.allowedGender());
                statement.setString(9, form.status());
                statement.executeUpdate();
            } catch (SQLException exception) {
                throw new DataAccessException("Unable to create company record.", exception);
            }
        });
    }

    // ── NEW: update ────────────────────────────────────────────────────────
    public void update(long companyId, CompanyForm form) throws PlacementCellException {
        database.execute(connection -> {
            String sql = """
                    UPDATE companies
                    SET company_name   = ?,
                        location       = ?,
                        branch         = ?,
                        job_role       = ?,
                        package_lpa    = ?,
                        min_cgpa       = ?,
                        max_backlogs   = ?,
                        allowed_gender = ?,
                        status         = ?
                    WHERE id = ?
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, form.companyName());
                statement.setString(2, form.location());
                statement.setString(3, form.branch());
                statement.setString(4, form.jobRole());
                statement.setDouble(5, form.packageLpa());
                statement.setDouble(6, form.minCgpa());
                statement.setInt(7, form.maxBacklogs());
                statement.setString(8, form.allowedGender());
                statement.setString(9, form.status());
                statement.setLong(10, companyId);

                int rowsUpdated = statement.executeUpdate();
                if (rowsUpdated == 0) {
                    throw new NotFoundException("Company record was not found.");
                }
            } catch (SQLIntegrityConstraintViolationException exception) {
                throw new DuplicateRecordException("Updated company details conflict with an existing record.");
            } catch (SQLException exception) {
                throw new DataAccessException("Unable to update company record.", exception);
            }
        });
    }

    // ── NEW: deleteById ────────────────────────────────────────────────────
    // Deleting a company cascades and removes all its placement drives
    // and their associated applications (defined in schema FK ON DELETE CASCADE).
    public void deleteById(long companyId) throws PlacementCellException {
        database.execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM companies WHERE id = ?"
            )) {
                statement.setLong(1, companyId);
                int rowsDeleted = statement.executeUpdate();
                if (rowsDeleted == 0) {
                    throw new NotFoundException("Company record was not found.");
                }
            } catch (SQLException exception) {
                throw new DataAccessException("Unable to delete company record.", exception);
            }
        });
    }
}
