package com.sms.util;

import javax.swing.JTable;
import javax.swing.table.TableModel;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * Utility for exporting Swing JTable data to UTF-8 CSV files.
 */
public class CsvExporter {

    private CsvExporter() {
    }

    public static void exportTableToCsv(JTable table, File targetFile) throws IOException {
        TableModel model = table.getModel();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8))) {

            // Header row
            for (int col = 0; col < model.getColumnCount(); col++) {
                if (col > 0) writer.write(',');
                writer.write(escapeCsv(model.getColumnName(col)));
            }
            writer.newLine();

            // Data rows
            for (int row = 0; row < model.getRowCount(); row++) {
                for (int col = 0; col < model.getColumnCount(); col++) {
                    if (col > 0) writer.write(',');
                    Object val = model.getValueAt(row, col);
                    writer.write(escapeCsv(val == null ? "" : val.toString()));
                }
                writer.newLine();
            }
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        boolean needsQuotes = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        if (!needsQuotes) return value;
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
