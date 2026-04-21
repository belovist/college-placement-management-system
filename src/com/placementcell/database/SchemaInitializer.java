package com.placementcell.database;
 
import com.placementcell.exception.DataAccessException;
import com.placementcell.exception.PlacementCellException;
 
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
 
public final class SchemaInitializer {
    private SchemaInitializer() {
    }
 
    public static void initialize(Database database, Path schemaPath) throws PlacementCellException {
        if (!Files.exists(schemaPath)) {
            throw new PlacementCellException("Missing schema file: " + schemaPath);
        }
 
        String script;
        try {
            script = Files.readString(schemaPath);
        } catch (IOException exception) {
            throw new PlacementCellException("Unable to read schema file.", exception);
        }
 
        List<String> statements = parseStatements(script);
        database.execute(connection -> runStatements(connection, statements));
    }
 
    private static void runStatements(Connection connection, List<String> statements) throws PlacementCellException {
        try (Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                if (!sql.isBlank()) {
                    statement.execute(sql);
                }
            }
        } catch (Exception exception) {
            throw new DataAccessException("Unable to initialize database schema.", exception);
        }
    }
 
    /**
     * Parses the SQL script into individual executable statements.
     *
     * Rules:
     *   - Lines starting with "--" are comments and are stripped.
     *   - "DELIMITER //" switches the statement terminator to "//".
     *   - "DELIMITER ;"  switches it back to ";".
     *   - Inside a // block, the full body (CREATE TRIGGER / PROCEDURE / FUNCTION)
     *     is collected as one statement and the trailing "//" is removed.
     *   - Outside a // block, statements are split on ";".
     */
    private static List<String> parseStatements(String script) {
        List<String> statements = new ArrayList<>();
        String delimiter = ";";
        StringBuilder current = new StringBuilder();
 
        for (String rawLine : script.split("\\R", -1)) {
            String trimmed = rawLine.trim();
 
            // Skip pure comment lines
            if (trimmed.startsWith("--")) {
                continue;
            }
 
            // Handle DELIMITER directive
            if (trimmed.toUpperCase().startsWith("DELIMITER")) {
                // Flush whatever was accumulated before the DELIMITER switch
                String pending = current.toString().trim();
                if (!pending.isEmpty()) {
                    statements.add(pending);
                    current.setLength(0);
                }
                // Extract the new delimiter token
                String[] parts = trimmed.split("\\s+", 2);
                if (parts.length == 2) {
                    delimiter = parts[1].trim();
                }
                continue;
            }
 
            // Normal line — append to current buffer
            if (current.length() > 0) {
                current.append('\n');
            }
            current.append(rawLine);
 
            // Check whether the current buffer ends with the active delimiter
            String accumulated = current.toString();
            String accTrimmed  = accumulated.stripTrailing();
 
            if (accTrimmed.endsWith(delimiter)) {
                // Remove the trailing delimiter
                String statement = accTrimmed
                        .substring(0, accTrimmed.length() - delimiter.length())
                        .trim();
                if (!statement.isEmpty()) {
                    statements.add(statement);
                }
                current.setLength(0);
            }
        }
 
        // Flush any remaining content (e.g. a final statement without trailing ;)
        String trailing = current.toString().trim();
        if (!trailing.isEmpty()) {
            statements.add(trailing);
        }
 
        return statements;
    }
}