package com.placementcell.database;

import com.placementcell.config.AppConfig;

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

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    public <T> T query(SqlFunction<T> function) throws Exception {
        try (Connection connection = getConnection()) {
            return function.apply(connection);
        }
    }

    public void execute(SqlConsumer consumer) throws Exception {
        try (Connection connection = getConnection()) {
            consumer.accept(connection);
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
