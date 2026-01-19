import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.regex.PatternSyntaxException;

/**
 * Helper class for creating components for ResultsPanel 
 */
public class ResultsPanelComponents {
    /**
     * Create a styled button with consistent look and feel
     * @param text Button text
     * @param bgColor Background color
     * @return Styled JButton
     */
    public static JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(ResultsPanelStyles.BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(140, 30));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }

    /**
     * Create a table scroll pane with enhanced styling
     * @param model The table model
     * @return JScrollPane with styled table
     */
    public static JScrollPane createTablePanel(DefaultTableModel model) {
        JTable resultsTable = new JTable(model);
        resultsTable.setFont(ResultsPanelStyles.REGULAR_FONT);
        resultsTable.setRowHeight(25);
        resultsTable.setGridColor(new Color(189, 195, 199));
        resultsTable.setSelectionBackground(new Color(52, 152, 219, 100));
        resultsTable.setSelectionForeground(Color.BLACK);
        resultsTable.setShowGrid(true);
        resultsTable.setIntercellSpacing(new Dimension(5, 5));
        
        // Center-align the Score column
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        resultsTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        
        // Make table header stand out
        resultsTable.getTableHeader().setFont(ResultsPanelStyles.HEADER_FONT);
        resultsTable.getTableHeader().setBackground(ResultsPanelStyles.HEADER_COLOR);
        resultsTable.getTableHeader().setForeground(Color.BLACK);
        resultsTable.getTableHeader().setPreferredSize(new Dimension(0, 30));
        
        // Add row sorter
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        resultsTable.setRowSorter(sorter);
        
        // Custom comparator for score column to sort numerically
        sorter.setComparator(2, new Comparator<Object>() {
            @Override
            public int compare(Object o1, Object o2) {
                Double d1 = Double.parseDouble(o1.toString());
                Double d2 = Double.parseDouble(o2.toString());
                return d1.compareTo(d2);
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 0, 10, 0),
                BorderFactory.createLineBorder(ResultsPanelStyles.HEADER_COLOR)));
        
        return scrollPane;
    }

    /**
     * Create a context menu for the results table
     * @param resultsTable The table to add context menu to
     * @param resultsModel The table model
     * @param panel The parent panel
     * @return JPopupMenu for the table
     */
    public static JPopupMenu createContextMenu(JTable resultsTable, DefaultTableModel resultsModel, JPanel panel) {
        JPopupMenu contextMenu = new JPopupMenu();
        
        JMenuItem viewItem = new JMenuItem("View Details");
        viewItem.setFont(ResultsPanelStyles.REGULAR_FONT);
        viewItem.addActionListener(e -> {
            int selectedRow = resultsTable.getSelectedRow();
            if (selectedRow != -1) {
                selectedRow = resultsTable.convertRowIndexToModel(selectedRow);
                String username = resultsModel.getValueAt(selectedRow, 0).toString();
                String quizTitle = resultsModel.getValueAt(selectedRow, 1).toString();
                String score = resultsModel.getValueAt(selectedRow, 2).toString();
                String date = resultsModel.getValueAt(selectedRow, 3).toString();
                
                showResultDetails(username, quizTitle, score, date);
            }
        });
        
        JMenuItem deleteItem = new JMenuItem("Delete Result");
        deleteItem.setFont(ResultsPanelStyles.REGULAR_FONT);
        deleteItem.addActionListener(e -> {
            int selectedRow = resultsTable.getSelectedRow();
            if (selectedRow != -1) {
                selectedRow = resultsTable.convertRowIndexToModel(selectedRow);
                String username = resultsModel.getValueAt(selectedRow, 0).toString();
                String quizTitle = resultsModel.getValueAt(selectedRow, 1).toString();
                
                int confirm = JOptionPane.showConfirmDialog(panel,
                    "Are you sure you want to delete the result for '" + username + 
                    "' on quiz '" + quizTitle + "'?",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                    
                if (confirm == JOptionPane.YES_OPTION) {
                    boolean deleted = ResultsDatabaseHelper.deleteResult(username, quizTitle);
                    if (deleted) {
                        resultsModel.removeRow(selectedRow);
                        JOptionPane.showMessageDialog(panel,
                            "Result deleted successfully",
                            "Delete Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(panel,
                            "Failed to delete result",
                            "Delete Failed",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
        
        // New menu item - Find similar results
        JMenuItem findSimilarItem = new JMenuItem("Find Similar Results");
        findSimilarItem.setFont(ResultsPanelStyles.REGULAR_FONT);
        findSimilarItem.addActionListener(e -> {
            int selectedRow = resultsTable.getSelectedRow();
            if (selectedRow != -1) {
                selectedRow = resultsTable.convertRowIndexToModel(selectedRow);
                String username = resultsModel.getValueAt(selectedRow, 0).toString();
                
                // TODO: Implement this method in ResultsPanel
                // This would require a method like applyUsernameFilter(username)
                // that can be called from outside the current context
            }
        });
        
        contextMenu.add(viewItem);
        contextMenu.add(deleteItem);
        contextMenu.add(new JSeparator());
        contextMenu.add(findSimilarItem);
        
        return contextMenu;
    }

    /**
     * Show detailed view of a result
     */
    private static void showResultDetails(String username, String quizTitle, String score, String date) {
        JDialog detailsDialog = new JDialog((Frame) null, "Result Details", true);
        detailsDialog.setLayout(new BorderLayout());
        detailsDialog.setSize(400, 300);
        detailsDialog.setLocationRelativeTo(null);
        
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        detailsPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Quiz Result Details");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel infoPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        infoPanel.setBackground(Color.WHITE);
        
        infoPanel.add(createBoldLabel("Username:"));
        infoPanel.add(new JLabel(username));
        
        infoPanel.add(createBoldLabel("Quiz:"));
        infoPanel.add(new JLabel(quizTitle));
        
        infoPanel.add(createBoldLabel("Score:"));
        infoPanel.add(new JLabel(score));
        
        infoPanel.add(createBoldLabel("Date:"));
        infoPanel.add(new JLabel(date));
        
        JButton closeButton = createStyledButton("Close", ResultsPanelStyles.BUTTON_COLOR);
        closeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        closeButton.addActionListener(e -> detailsDialog.dispose());
        
        detailsPanel.add(titleLabel);
        detailsPanel.add(Box.createVerticalStrut(20));
        detailsPanel.add(infoPanel);
        detailsPanel.add(Box.createVerticalStrut(20));
        detailsPanel.add(closeButton);
        
        detailsDialog.add(detailsPanel);
        detailsDialog.setVisible(true);
    }

    /**
     * Create a bold label
     */
    private static JLabel createBoldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }
}