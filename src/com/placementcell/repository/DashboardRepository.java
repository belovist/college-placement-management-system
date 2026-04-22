package com.placementcell.repository;

import com.placementcell.database.Database;
import com.placementcell.exception.DataAccessException;
import com.placementcell.exception.PlacementCellException;
import com.placementcell.model.DashboardSummary;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardRepository {
    private final Database database;

    public DashboardRepository(Database database) {
        this.database = database;
    }

    /**
     * Calls the stored procedure getDashboardSummary().
     * Uses CallableStatement with the JDBC {CALL ...} escape syntax.
     * The procedure returns a single-row result set with all key metrics.
     */
    public DashboardSummary fetchSummary() throws PlacementCellException {
        return database.query(connection -> {
            try (CallableStatement statement = connection.prepareCall("{CALL getDashboardSummary()}");
                 ResultSet resultSet = statement.executeQuery()) {

                if (!resultSet.next()) {
                    throw new DataAccessException("getDashboardSummary() returned no rows.", null);
                }

                return new DashboardSummary(
                        resultSet.getLong("total_students"),
                        resultSet.getLong("total_companies"),
                        resultSet.getLong("active_drives"),
                        resultSet.getLong("total_applications"),
                        resultSet.getLong("placed_students")
                );
            } catch (SQLException exception) {
                throw new DataAccessException("Unable to load dashboard summary.", exception);
            }
        });
    }

    /**
     * Calls the scalar DB function getPlacementRate().
     *
     * MySQL scalar functions are called with a regular SELECT — they are NOT
     * called with CallableStatement.  A PreparedStatement is used here so the
     * call is still parameterised and safe.
     *
     * Returns the overall placement percentage (e.g. 33.33 for 1-in-3).
     */
    public double fetchPlacementRate() throws PlacementCellException {
        return database.query(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT getPlacementRate() AS placement_rate"
            );
                 ResultSet resultSet = statement.executeQuery()) {

                if (!resultSet.next()) {
                    return 0.0;
                }
                return resultSet.getDouble("placement_rate");
            } catch (SQLException exception) {
                throw new DataAccessException("Unable to fetch placement rate from DB function.", exception);
            }
        });
    }

    /**
     * Calls the scalar DB function getEligibleCount(driveId).
     *
     * Returns the number of students who satisfy all three eligibility criteria
     * (min CGPA, max backlogs, allowed gender) for the given placement drive.
     *
     * Uses a PreparedStatement with a parameter so the drive ID is passed
     * safely — demonstrates parameterised DB function calls from Java.
     */
    public int fetchEligibleCount(long driveId) throws PlacementCellException {
        return database.query(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT getEligibleCount(?) AS eligible_count"
            )) {
                statement.setLong(1, driveId);

                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        return 0;
                    }
                    return resultSet.getInt("eligible_count");
                }
            } catch (SQLException exception) {
                throw new DataAccessException("Unable to fetch eligible count from DB function.", exception);
            }
        });
    }
}
