package com.placementcell.repository;

import com.placementcell.database.Database;
import com.placementcell.exception.PlacementCellException;
import com.placementcell.model.DashboardSummary;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardRepository {
    private final Database database;

    public DashboardRepository(Database database) {
        this.database = database;
    }

    public DashboardSummary fetchSummary() throws PlacementCellException {
        return database.query(connection -> {
            String sql = """
                    SELECT
                        (SELECT COUNT(*) FROM students) AS total_students,
                        (SELECT COUNT(*) FROM companies) AS total_companies,
                        (SELECT COUNT(*) FROM placement_drives WHERE UPPER(status) IN ('OPEN', 'SCHEDULED', 'ACTIVE')) AS active_drives,
                        (SELECT COUNT(*) FROM applications) AS total_applications,
                        (SELECT COUNT(*) FROM students WHERE UPPER(placement_status) = 'PLACED') AS placed_students
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return new DashboardSummary(
                        resultSet.getLong("total_students"),
                        resultSet.getLong("total_companies"),
                        resultSet.getLong("active_drives"),
                        resultSet.getLong("total_applications"),
                        resultSet.getLong("placed_students")
                );
            }
        });
    }
}
