import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Vector;

/**
 * Helper class for exporting quiz results to CSV
 */
public class ResultsExportHelper {
    /**
     * Export results from a table model to a CSV file
     * @param tableModel The table model containing results
     * @param parentComponent The parent component for dialogs
     * @return true if export was successful, false otherwise
     */
    public static boolean exportResultsToCSV(DefaultTableModel tableModel, JComponent parentComponent) {
        // Check if there are any results to export
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parentComponent,
                "No results to export",
                "Export Error",
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        // Open file chooser dialog
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Results to CSV");
        fileChooser.setSelectedFile(new File("quiz_results_export.csv"));
        
        // Set CSV file filter
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "CSV Files (*.csv)", "csv"));
        
        int userSelection = fileChooser.showSaveDialog(parentComponent);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            // Ensure file has .csv extension
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
            }
            
            try (FileWriter writer = new FileWriter(fileToSave)) {
                // Write header
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    writer.write(escapeCSVField(tableModel.getColumnName(i)));
                    if (i < tableModel.getColumnCount() - 1) {
                        writer.write(",");
                    }
                }
                writer.write("\n");
                
                // Write data rows
                for (int row = 0; row < tableModel.getRowCount(); row++) {
                    for (int col = 0; col < tableModel.getColumnCount(); col++) {
                        Object value = tableModel.getValueAt(row, col);
                        writer.write(escapeCSVField(value != null ? value.toString() : ""));
                        
                        if (col < tableModel.getColumnCount() - 1) {
                            writer.write(",");
                        }
                    }
                    writer.write("\n");
                }
                
                // Show success message
                JOptionPane.showMessageDialog(parentComponent,
                    "Results exported successfully to:\n" + fileToSave.getAbsolutePath(),
                    "Export Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                return true;
                
            } catch (IOException e) {
                // Show error message if export fails
                JOptionPane.showMessageDialog(parentComponent,
                    "Error exporting results:\n" + e.getMessage(),
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
                return false;
            }
        }
        
        return false;
    }

    /**
     * Escape CSV field to handle special characters
     * @param field The field to escape
     * @return Escaped field
     */
    private static String escapeCSVField(String field) {
        // If field contains comma, quote, or newline, wrap in quotes and escape existing quotes
        if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }
}