package com.placementcell.repository;

import com.placementcell.database.Database;
import com.placementcell.exception.DataAccessException;
import com.placementcell.exception.NotFoundException;
import com.placementcell.exception.PlacementCellException;
import com.placementcell.model.DriveForm;
import com.placementcell.model.PlacementDrive;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DriveRepository {
    private final Database database;

    public DriveRepository(Database database) {
        this.database = database;
    }

    public List<PlacementDrive> findAll() throws PlacementCellException {
        return database.query(connection -> {
            List<PlacementDrive> drives = new ArrayList<>();
            String sql = """
                    SELECT d.id,
                           d.company_id,
                           c.company_name,
                           d.title,
                           DATE_FORMAT(d.drive_date, '%Y-%m-%d') AS drive_date,
                           d.duration_days,
                           d.mode,
                           d.venue,
                           d.status
                    FROM placement_drives d
                    JOIN companies c ON c.id = d.company_id
                    ORDER BY d.drive_date DESC, d.id DESC
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    drives.add(new PlacementDrive(
                            resultSet.getLong("id"),
                            resultSet.getLong("company_id"),
                            resultSet.getString("company_name"),
                            resultSet.getString("title"),
                            resultSet.getString("drive_date"),
                            resultSet.getInt("duration_days"),
                            resultSet.getString("mode"),
                            resultSet.getString("venue"),
                            resultSet.getString("status")
                    ));
                }
            }

            return drives;
        });
    }

    public void create(DriveForm form) throws PlacementCellException {
        database.execute(connection -> {
            ensureCompanyExists(connection, form.companyId());

            String sql = """
                    INSERT INTO placement_drives (company_id, title, drive_date, duration_days, mode, venue, status)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, form.companyId());
                statement.setString(2, form.title());
                statement.setDate(3, Date.valueOf(form.driveDate()));
                statement.setInt(4, form.durationDays());
                statement.setString(5, form.mode());
                statement.setString(6, form.venue());
                statement.setString(7, form.status());
                statement.executeUpdate();
            } catch (SQLException exception) {
                throw new DataAccessException("Unable to create placement drive.", exception);
            }
        });
    }

    // ── NEW: update ────────────────────────────────────────────────────────
    public void update(long driveId, DriveForm form) throws PlacementCellException {
        database.execute(connection -> {
            ensureCompanyExists(connection, form.companyId());

            String sql = """
                    UPDATE placement_drives
                    SET company_id    = ?,
                        title         = ?,
                        drive_date    = ?,
                        duration_days = ?,
                        mode          = ?,
                        venue         = ?,
                        status        = ?
                    WHERE id = ?
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, form.companyId());
                statement.setString(2, form.title());
                statement.setDate(3, Date.valueOf(form.driveDate()));
                statement.setInt(4, form.durationDays());
                statement.setString(5, form.mode());
                statement.setString(6, form.venue());
                statement.setString(7, form.status());
                statement.setLong(8, driveId);

                int rowsUpdated = statement.executeUpdate();
                if (rowsUpdated == 0) {
                    throw new NotFoundException("Placement drive record was not found.");
                }
            } catch (SQLException exception) {
                throw new DataAccessException("Unable to update placement drive.", exception);
            }
        });
    }

    // ── NEW: deleteById ────────────────────────────────────────────────────
    // Deleting a drive cascades and removes all applications linked to it
    // (defined in schema FK ON DELETE CASCADE).
    public void deleteById(long driveId) throws PlacementCellException {
        database.execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM placement_drives WHERE id = ?"
            )) {
                statement.setLong(1, driveId);
                int rowsDeleted = statement.executeUpdate();
                if (rowsDeleted == 0) {
                    throw new NotFoundException("Placement drive record was not found.");
                }
            } catch (SQLException exception) {
                throw new DataAccessException("Unable to delete placement drive.", exception);
            }
        });
    }

    // ── Private helper ─────────────────────────────────────────────────────
    private void ensureCompanyExists(java.sql.Connection connection, long companyId) throws PlacementCellException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM companies WHERE id = ?"
        )) {
            statement.setLong(1, companyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                if (resultSet.getInt(1) == 0) {
                    throw new NotFoundException("Select a valid company before creating or updating a drive.");
                }
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to validate the selected company.", exception);
        }
    }
}
