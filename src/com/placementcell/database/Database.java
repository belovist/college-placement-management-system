package com.placementcell.database;

import com.placementcell.config.AppConfig;
import com.placementcell.exception.DataAccessException;
import com.placementcell.exception.PlacementCellException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    private final AppConfig config;

    public Database(AppConfig config) {
        this.config = config;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException(
                    "MySQL JDBC driver was not found. Add mysql-connector-j to the runtime classpath.",
                    exception
            );
        }
    }

    public Connection getConnection() throws DataAccessException {
        try {
            return DriverManager.getConnection(config.dbUrl(), config.dbUser(), config.dbPassword());
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to connect to MySQL. Check your database configuration.", exception);
        }
    }

    public <T> T query(SqlFunction<T> function) throws PlacementCellException {
        try (Connection connection = getConnection()) {
            return function.apply(connection);
        } catch (PlacementCellException exception) {
            throw exception;
        } catch (SQLException exception) {
            throw new DataAccessException("A database error occurred while loading data.", exception);
        } catch (Exception exception) {
            throw new PlacementCellException("Unexpected error while loading data.", exception);
        }
    }

    public void execute(SqlConsumer consumer) throws PlacementCellException {
        try (Connection connection = getConnection()) {
            consumer.accept(connection);
        } catch (PlacementCellException exception) {
            throw exception;
        } catch (SQLException exception) {
            throw new DataAccessException("A database error occurred while saving data.", exception);
        } catch (Exception exception) {
            throw new PlacementCellException("Unexpected error while saving data.", exception);
        }
    }

    @FunctionalInterface
    public interface SqlFunction<T> {
        T apply(Connection connection) throws Exception;
    }

    @FunctionalInterface
    public interface SqlConsumer {
        void accept(Connection connection) throws Exception;
    }
}
