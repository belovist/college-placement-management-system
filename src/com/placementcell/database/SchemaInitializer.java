package com.placementcell.database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class SchemaInitializer {
    private SchemaInitializer() {
    }

    public static void initialize(Database database, Path schemaPath) throws Exception {
        if (!Files.exists(schemaPath)) {
            throw new IllegalStateException("Missing schema file: " + schemaPath);
        }

        String script = Files.readString(schemaPath);
        List<String> statements = splitStatements(removeCommentLines(script));

        database.execute(connection -> runStatements(connection, statements));
    }

    private static void runStatements(Connection connection, List<String> statements) throws Exception {
        try (Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                if (!sql.isBlank()) {
                    statement.execute(sql);
                }
            }
        }
    }

    private static String removeCommentLines(String script) {
        StringBuilder builder = new StringBuilder();
        for (String line : script.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("--")) {
                builder.append(line).append(System.lineSeparator());
            }
        }
        return builder.toString();
    }

    private static List<String> splitStatements(String script) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean insideString = false;

        for (int index = 0; index < script.length(); index++) {
            char currentChar = script.charAt(index);

            if (currentChar == '\'') {
                insideString = !insideString;
            }

            if (currentChar == ';' && !insideString) {
                String statement = current.toString().trim();
                if (!statement.isEmpty()) {
                    statements.add(statement);
                }
                current.setLength(0);
                continue;
            }

            current.append(currentChar);
        }

        String trailing = current.toString().trim();
        if (!trailing.isEmpty()) {
            statements.add(trailing);
        }

        return statements;
    }
}
