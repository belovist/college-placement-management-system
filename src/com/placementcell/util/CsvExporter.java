package com.placementcell.util;

import javax.swing.JFileChooser;
import javax.swing.JTable;
import java.awt.Component;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CsvExporter {
    private CsvExporter() {
    }

    public static void exportTable(Component parent, JTable table, String defaultFileName) throws IOException {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(defaultFileName));

        int result = chooser.showSaveDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path file = chooser.getSelectedFile().toPath();
        StringBuilder builder = new StringBuilder();

        for (int column = 0; column < table.getColumnCount(); column++) {
            builder.append(escape(table.getColumnName(column)));
            if (column < table.getColumnCount() - 1) {
                builder.append(',');
            }
        }
        builder.append(System.lineSeparator());

        for (int row = 0; row < table.getRowCount(); row++) {
            for (int column = 0; column < table.getColumnCount(); column++) {
                Object value = table.getValueAt(row, column);
                builder.append(escape(value == null ? "" : value.toString()));
                if (column < table.getColumnCount() - 1) {
                    builder.append(',');
                }
            }
            builder.append(System.lineSeparator());
        }

        Files.writeString(file, builder.toString(), StandardCharsets.UTF_8);
    }

    private static String escape(String value) {
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
