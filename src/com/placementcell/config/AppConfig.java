package com.placementcell.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Properties;

public record AppConfig(
        String dbUrl,
        String dbUser,
        String dbPassword,
        Path projectRoot,
        Path schemaPath
) {
    public static AppConfig load() {
    Path projectRoot = resolveProjectRoot();
        Path configPath = projectRoot.resolve("config").resolve("db.properties");
        Properties properties = new Properties();

        if (Files.exists(configPath)) {
            try (Reader reader = Files.newBufferedReader(configPath)) {
                properties.load(reader);
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to read " + configPath, exception);
            }
        }

        String defaultUrl = "jdbc:mysql://localhost:3306/college_placement_cell"
                + "?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

        String dbUrl = choose(
                System.getProperty("db.url"),
                System.getenv("DB_URL"),
                properties.getProperty("db.url"),
                defaultUrl
        );
        String dbUser = choose(
                System.getProperty("db.user"),
                System.getenv("DB_USER"),
                properties.getProperty("db.user"),
                "root"
        );
        String dbPassword = choose(
                System.getProperty("db.password"),
                System.getenv("DB_PASSWORD"),
                properties.getProperty("db.password"),
                ""
        );

        return new AppConfig(
                dbUrl,
                dbUser,
                dbPassword,
                projectRoot,
                projectRoot.resolve("database").resolve("schema.sql")
        );
    }

    private static Path resolveProjectRoot() {
        String explicitProjectRoot = System.getProperty("cpms.projectRoot");
        if (hasText(explicitProjectRoot)) {
            return Paths.get(explicitProjectRoot.trim()).toAbsolutePath().normalize();
        }
        return Paths.get("").toAbsolutePath().normalize();
    }

    private static String choose(String first, String second, String third, String fallback) {
        if (hasText(first)) {
            return first.trim();
        }
        if (hasText(second)) {
            return second.trim();
        }
        if (hasText(third)) {
            return third.trim();
        }
        return Objects.requireNonNull(fallback);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
