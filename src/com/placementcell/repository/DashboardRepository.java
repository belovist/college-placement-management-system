package com.placementcell.repository;

import com.placementcell.database.Database;
import com.placementcell.exception.DataAccessException;
import com.placementcell.exception.PlacementCellException;
import com.placementcell.model.DashboardSummary;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardRepository {
    private final Database database;

    public DashboardRepository(Database database) {
        this.database = database;
    }

    /**
     * Calls the stored procedure getDashboardSummary() which returns a single-row
     * result set with all key metrics.  Stored procedures are called with
     * CallableStatement using the {CALL ...} escape syntax.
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
}