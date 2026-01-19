import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.regex.PatternSyntaxException;
import javax.swing.RowFilter;

/**
 * Enhanced Panel for viewing and managing quiz results
 * Improved UI with modern look and additional functionality
 * Added advanced search capabilities
 */
public class ResultsPanel extends JPanel {
    private DefaultTableModel resultsModel;
    private JTable resultsTable;
    private JTextField searchField;
    private JComboBox<String> searchTypeComboBox;  // New: for selecting search field
    private TableRowSorter<DefaultTableModel> sorter;  // Made into class field for filtering
    
    private final Color HEADER_COLOR = new Color(44, 62, 80);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private final Color BUTTON_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(41, 128, 185);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private final Font REGULAR_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 12);
    
    // Constants for search types
    private static final String SEARCH_ALL = "All Fields";
    private static final String SEARCH_USERNAME = "Username";
    private static final String SEARCH_QUIZ = "Quiz Title";
    private static final String SEARCH_SCORE = "Score";
    private static final String SEARCH_DATE = "Date";
    
    public ResultsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(BACKGROUND_COLOR);
        
        // Create table model for results with non-editable cells
        resultsModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make all cells non-editable
            }
        };
        
        resultsModel.addColumn("Username");
        resultsModel.addColumn("Quiz");
        resultsModel.addColumn("Score");
        resultsModel.addColumn("Date");
        
        setupPanelComponents();
        
        // Load results in a separate thread to avoid blocking UI
        SwingUtilities.invokeLater(() -> {
            try {
                loadAllResults();
            } catch (Exception ex) {
                showErrorDialog("Error loading quiz results", ex);
            }
        });
    }
    
    /**
     * Set up all panel components with improved UI
     */
    private void setupPanelComponents() {
        // Create header panel with title
        JPanel headerPanel = createHeaderPanel();
        
        // Create search panel
        JPanel searchPanel = createSearchPanel();
        
        // Create table with styling
        JScrollPane tableScrollPane = createTablePanel();
        
        // Create button panel at the bottom
        JPanel buttonPanel = createButtonPanel();
        
        // Add all components to the main panel
        add(headerPanel, BorderLayout.NORTH);
        add(searchPanel, BorderLayout.PAGE_START);  // Changed to PAGE_START for proper ordering
        add(tableScrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Create a styled header panel with title
     */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_COLOR);
        headerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("Quiz Results Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        return headerPanel;
    }
    
    /**
     * Create search panel with improved styling and advanced search capabilities
     */
    private JPanel createSearchPanel() {
        JPanel outerSearchPanel = new JPanel(new BorderLayout(5, 0));
        outerSearchPanel.setBackground(BACKGROUND_COLOR);
        outerSearchPanel.setBorder(new EmptyBorder(10, 0, 10, 0));
        
        // Create a panel with a more sophisticated layout for search components
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(BACKGROUND_COLOR);
        
        // Create search type dropdown (new component)
        JLabel searchTypeLabel = new JLabel("Search by:");
        searchTypeLabel.setFont(REGULAR_FONT);
        
        searchTypeComboBox = new JComboBox<>(new String[]{
                SEARCH_ALL, SEARCH_USERNAME, SEARCH_QUIZ, SEARCH_SCORE, SEARCH_DATE
        });
        searchTypeComboBox.setFont(REGULAR_FONT);
        searchTypeComboBox.setBackground(Color.WHITE);
        searchTypeComboBox.setPreferredSize(new Dimension(120, 30));
        searchTypeComboBox.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR));
        
        // When search type changes, focus the search field
        searchTypeComboBox.addActionListener(e -> {
            searchField.requestFocus();
            applySearchFilter(); // Reapply the filter with new criteria
        });
        
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(REGULAR_FONT);
        
        searchField = new JTextField(15);
        searchField.setFont(REGULAR_FONT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        searchField.setPreferredSize(new Dimension(150, 30));
        
        // Add key listener for real-time filtering
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                applySearchFilter();
            }
        });
        
        JButton searchBtn = createStyledButton("Search", BUTTON_COLOR);
        searchBtn.setIcon(UIManager.getIcon("FileView.directoryIcon"));
        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String searchText = searchField.getText().trim();
                String searchType = (String) searchTypeComboBox.getSelectedItem();
                
                // If searching by username and doing a database search
                if (searchType.equals(SEARCH_USERNAME) && !searchText.isEmpty()) {
                    try {
                        // Get user ID for the username
                        int userId = getUserIdByUsername(searchText);
                        if (userId > 0) {
                            // Clear current data
                            resultsModel.setRowCount(0);
                            // Load results for this user
                            loadResultsForUser(userId);
                        } else {
                            JOptionPane.showMessageDialog(ResultsPanel.this, 
                                "No user found with username: " + searchText,
                                "User Not Found", JOptionPane.WARNING_MESSAGE);
                        }
                    } catch (Exception ex) {
                        showErrorDialog("Error searching for user", ex);
                    }
                } else {
                    // Just apply the filter for other search types
                    applySearchFilter();
                }
            }
        });
        
        JButton clearSearchBtn = createStyledButton("Clear", new Color(149, 165, 166));
        clearSearchBtn.setPreferredSize(new Dimension(100, 30));
        clearSearchBtn.addActionListener(e -> {
            searchField.setText("");
            searchTypeComboBox.setSelectedItem(SEARCH_ALL);
            applySearchFilter(); // Clear filters
        });
        
        JButton refreshBtn = createStyledButton("Refresh All", new Color(46, 204, 113));
        refreshBtn.setIcon(UIManager.getIcon("FileView.refreshIcon"));
        refreshBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                searchTypeComboBox.setSelectedItem(SEARCH_ALL);
                try {
                    resultsModel.setRowCount(0);
                    loadAllResults();
                } catch (Exception ex) {
                    showErrorDialog("Error refreshing results", ex);
                }
            }
        });
        
        // Add components to search panel
        searchPanel.add(searchTypeLabel);
        searchPanel.add(searchTypeComboBox);
        searchPanel.add(Box.createHorizontalStrut(10)); // Spacer
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(clearSearchBtn);
        searchPanel.add(refreshBtn);
        
        outerSearchPanel.add(searchPanel, BorderLayout.WEST);
        
        // Statistics Panel on the right
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statsPanel.setBackground(BACKGROUND_COLOR);
        
        JLabel totalLabel = new JLabel("Total Results: 0");
        totalLabel.setFont(REGULAR_FONT);
        totalLabel.setForeground(HEADER_COLOR);
        
        JLabel filteredLabel = new JLabel("Filtered Results: 0");
        filteredLabel.setFont(REGULAR_FONT);
        filteredLabel.setForeground(HEADER_COLOR);
        
        statsPanel.add(totalLabel);
        statsPanel.add(Box.createHorizontalStrut(10));
        statsPanel.add(filteredLabel);
        
        // Update the stats when table data changes
        resultsModel.addTableModelListener(e -> {
            int totalRows = resultsModel.getRowCount();
            int filteredRows = resultsTable.getRowCount();
            totalLabel.setText("Total Results: " + totalRows);
            filteredLabel.setText("Filtered Results: " + filteredRows);
        });
        
        outerSearchPanel.add(statsPanel, BorderLayout.EAST);
        
        // Create advanced search panel (collapsible)
        JPanel advancedSearchPanel = createAdvancedSearchPanel();
        outerSearchPanel.add(advancedSearchPanel, BorderLayout.SOUTH);
        
        return outerSearchPanel;
    }
    
    /**
     * Apply search filter based on search field and selected search type
     */
    private void applySearchFilter() {
        String searchText = searchField.getText().trim().toLowerCase();
        String searchType = (String) searchTypeComboBox.getSelectedItem();
        
        if (searchText.isEmpty()) {
            sorter.setRowFilter(null); // Clear filter
            return;
        }
        
        try {
            RowFilter<DefaultTableModel, Object> rf = null;
            
            switch (searchType) {
                case SEARCH_USERNAME:
                    rf = RowFilter.regexFilter("(?i)" + searchText, 0); // Column 0 (Username)
                    break;
                    
                case SEARCH_QUIZ:
                    rf = RowFilter.regexFilter("(?i)" + searchText, 1); // Column 1 (Quiz)
                    break;
                    
                case SEARCH_SCORE:
                    rf = RowFilter.regexFilter("(?i)" + searchText, 2); // Column 2 (Score)
                    break;
                    
                case SEARCH_DATE:
                    rf = RowFilter.regexFilter("(?i)" + searchText, 3); // Column 3 (Date)
                    break;
                    
                case SEARCH_ALL:
                default:
                    // Search in all columns
                    ArrayList<RowFilter<Object, Object>> filters = new ArrayList<>();
                    for (int i = 0; i < resultsTable.getColumnCount(); i++) {
                        filters.add(RowFilter.regexFilter("(?i)" + searchText, i));
                    }
                    rf = RowFilter.orFilter(filters);
                    break;
            }
            
            sorter.setRowFilter(rf);
            
            // Update filtered count
            for (Component c : ((JPanel)getParent()).getComponents()) {
                if (c instanceof JLabel && ((JLabel)c).getText().startsWith("Filtered Results:")) {
                    ((JLabel)c).setText("Filtered Results: " + resultsTable.getRowCount());
                    break;
                }
            }
            
        } catch (PatternSyntaxException e) {
            // If the regex pattern is invalid, just show all results
            sorter.setRowFilter(null);
        }
    }
    
    /**
     * Create advanced search panel (collapsible)
     */
    private JPanel createAdvancedSearchPanel() {
        JPanel advancedPanel = new JPanel();
        advancedPanel.setLayout(new BoxLayout(advancedPanel, BoxLayout.Y_AXIS));
        advancedPanel.setBackground(BACKGROUND_COLOR);
        
        // Create toggle button for advanced search panel
        JButton toggleAdvancedBtn = new JButton("Advanced Search Options ▼");
        toggleAdvancedBtn.setFont(REGULAR_FONT);
        toggleAdvancedBtn.setForeground(HEADER_COLOR);
        toggleAdvancedBtn.setContentAreaFilled(false);
        toggleAdvancedBtn.setBorderPainted(false);
        toggleAdvancedBtn.setFocusPainted(false);
        toggleAdvancedBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleAdvancedBtn.setAlignmentX(LEFT_ALIGNMENT);
        
        // Create the actual advanced search panel (initially invisible)
        JPanel advancedOptions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        advancedOptions.setBackground(new Color(245, 245, 245));
        advancedOptions.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        advancedOptions.setVisible(false);
        
        // Add score range filter components
        JLabel minScoreLabel = new JLabel("Min Score:");
        minScoreLabel.setFont(REGULAR_FONT);
        JSpinner minScoreSpinner = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100.0, 5.0));
        minScoreSpinner.setPreferredSize(new Dimension(70, 25));
        
        JLabel maxScoreLabel = new JLabel("Max Score:");
        maxScoreLabel.setFont(REGULAR_FONT);
        JSpinner maxScoreSpinner = new JSpinner(new SpinnerNumberModel(100.0, 0.0, 100.0, 5.0));
        maxScoreSpinner.setPreferredSize(new Dimension(70, 25));
        
        JButton applyScoreFilterBtn = createStyledButton("Filter by Score", BUTTON_COLOR);
        applyScoreFilterBtn.setPreferredSize(new Dimension(130, 28));
        applyScoreFilterBtn.addActionListener(e -> {
            double minScore = (Double) minScoreSpinner.getValue();
            double maxScore = (Double) maxScoreSpinner.getValue();
            
            // Apply score range filter
            try {
                RowFilter<DefaultTableModel, Object> scoreFilter = new RowFilter<DefaultTableModel, Object>() {
                    @Override
                    public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
                        double score = Double.parseDouble(entry.getStringValue(2));
                        return (score >= minScore && score <= maxScore);
                    }
                };
                sorter.setRowFilter(scoreFilter);
            } catch (Exception ex) {
                sorter.setRowFilter(null);
            }
        });
        
        // Date filter components
        JLabel dateRangeLabel = new JLabel("Date Range:");
        dateRangeLabel.setFont(REGULAR_FONT);
        
        // Simple date fields (in production, use JDatePicker or similar)
        JTextField startDateField = new JTextField(10);
        startDateField.setToolTipText("YYYY-MM-DD");
        JTextField endDateField = new JTextField(10);
        endDateField.setToolTipText("YYYY-MM-DD");
        
        JButton applyDateFilterBtn = createStyledButton("Filter by Date", BUTTON_COLOR);
        applyDateFilterBtn.setPreferredSize(new Dimension(130, 28));
        
        // Add components to advanced panel
        advancedOptions.add(minScoreLabel);
        advancedOptions.add(minScoreSpinner);
        advancedOptions.add(Box.createHorizontalStrut(5));
        advancedOptions.add(maxScoreLabel);
        advancedOptions.add(maxScoreSpinner);
        advancedOptions.add(applyScoreFilterBtn);
        
        advancedOptions.add(Box.createHorizontalStrut(20));
        
        advancedOptions.add(dateRangeLabel);
        advancedOptions.add(startDateField);
        advancedOptions.add(new JLabel("to"));
        advancedOptions.add(endDateField);
        advancedOptions.add(applyDateFilterBtn);
        
        // Toggle button action
        toggleAdvancedBtn.addActionListener(e -> {
            advancedOptions.setVisible(!advancedOptions.isVisible());
            toggleAdvancedBtn.setText("Advanced Search Options " + 
                    (advancedOptions.isVisible() ? "▲" : "▼"));
        });
        
        advancedPanel.add(toggleAdvancedBtn);
        advancedPanel.add(advancedOptions);
        
        return advancedPanel;
    }
    
    /**
     * Create table panel with styling
     */
    private JScrollPane createTablePanel() {
        resultsTable = new JTable(resultsModel);
        resultsTable.setFont(REGULAR_FONT);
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
        resultsTable.getTableHeader().setFont(HEADER_FONT);
        resultsTable.getTableHeader().setBackground(HEADER_COLOR);
        resultsTable.getTableHeader().setForeground(Color.BLACK);
        resultsTable.getTableHeader().setPreferredSize(new Dimension(0, 30));
        
        // Add row sorter
        sorter = new TableRowSorter<>(resultsModel);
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
                BorderFactory.createLineBorder(HEADER_COLOR)));
        
        // Add right-click context menu
        createContextMenu();
        
        return scrollPane;
    }
    
    /**
     * Create right-click context menu for the table
     */
    private void createContextMenu() {
        JPopupMenu contextMenu = new JPopupMenu();
        
        JMenuItem viewItem = new JMenuItem("View Details");
        viewItem.setFont(REGULAR_FONT);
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
        deleteItem.setFont(REGULAR_FONT);
        deleteItem.addActionListener(e -> deleteSelectedResult());
        
        // New menu item - Find similar results
        JMenuItem findSimilarItem = new JMenuItem("Find Similar Results");
        findSimilarItem.setFont(REGULAR_FONT);
        findSimilarItem.addActionListener(e -> {
            int selectedRow = resultsTable.getSelectedRow();
            if (selectedRow != -1) {
                selectedRow = resultsTable.convertRowIndexToModel(selectedRow);
                String username = resultsModel.getValueAt(selectedRow, 0).toString();
                
                // Auto-fill the search field with the username
                searchTypeComboBox.setSelectedItem(SEARCH_USERNAME);
                searchField.setText(username);
                applySearchFilter();
            }
        });
        
        contextMenu.add(viewItem);
        contextMenu.add(deleteItem);
        contextMenu.add(new JSeparator());
        contextMenu.add(findSimilarItem);
        
        resultsTable.setComponentPopupMenu(contextMenu);
    }
    
    /**
     * Show detailed view of a result
     */
    private void showResultDetails(String username, String quizTitle, String score, String date) {
        JDialog detailsDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Result Details", true);
        detailsDialog.setLayout(new BorderLayout());
        detailsDialog.setSize(400, 300);
        detailsDialog.setLocationRelativeTo(this);
        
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
        
        JButton closeButton = createStyledButton("Close", BUTTON_COLOR);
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
    
    private JLabel createBoldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }
    
    /**
     * Create button panel with improved styling
     */
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        JButton exportBtn = createStyledButton("Export to CSV", new Color(46, 204, 113));
        exportBtn.setIcon(UIManager.getIcon("FileView.floppyDriveIcon"));
        
        JButton deleteBtn = createStyledButton("Delete Selected", new Color(231, 76, 60));
        deleteBtn.setIcon(UIManager.getIcon("FileChooser.detailsViewIcon"));
        
        JButton printBtn = createStyledButton("Print Results", BUTTON_COLOR);
        printBtn.setIcon(UIManager.getIcon("FileView.fileIcon"));
        
        exportBtn.addActionListener(e -> exportResultsToCSV());
        deleteBtn.addActionListener(e -> deleteSelectedResult());
        printBtn.addActionListener(e -> printResults());
        
        buttonPanel.add(exportBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(printBtn);
        
        return buttonPanel;
    }
    
    /**
     * Create a styled button with consistent look and feel
     */
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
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
     * Print the results table
     */
    private void printResults() {
        try {
            if (resultsTable.getRowCount() > 0) {
                boolean complete = resultsTable.print();
                if (complete) {
                    JOptionPane.showMessageDialog(this, 
                        "Print job completed successfully", 
                        "Print Results", 
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Print job was canceled", 
                        "Print Canceled", 
                        JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                    "No results to print", 
                    "Print Warning", 
                    JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            showErrorDialog("Error printing results", e);
        }
    }
    
    /**
     * Load all quiz results from the database
     */
    private void loadAllResults() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:quizapp.db");
            stmt = conn.createStatement();
            
            String sql = "SELECT u.username, q.title, qr.score, qr.completion_time " +
                         "FROM quiz_results qr " +
                         "JOIN users u ON qr.user_id = u.id " +
                         "JOIN quizzes q ON qr.quiz_id = q.id " +
                         "ORDER BY qr.completion_time DESC";
            
            rs = stmt.executeQuery(sql);
            
            // Clear existing data
            resultsModel.setRowCount(0);
            
            while (rs != null && rs.next()) {
                String username = rs.getString("username");
                String quizTitle = rs.getString("title");
                double score = rs.getDouble("score");
                String date = rs.getString("completion_time");
                
                resultsModel.addRow(new Object[]{username, quizTitle, score, date});
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading results", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    /**
     * Load results for a specific user
     * @param userId The ID of the user
     */
    private void loadResultsForUser(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:quizapp.db");
            
            String sql = "SELECT u.username, q.title, qr.score, qr.completion_time " +
                         "FROM quiz_results qr " +
                    "JOIN quizzes q ON qr.quiz_id = q.id " +
                         "WHERE qr.user_id = ? " +
                         "ORDER BY qr.completion_time DESC";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            
            rs = pstmt.executeQuery();
            
            while (rs != null && rs.next()) {
                String username = rs.getString("username");
                String quizTitle = rs.getString("title");
                double score = rs.getDouble("score");
                String date = rs.getString("completion_time");
                
                resultsModel.addRow(new Object[]{username, quizTitle, score, date});
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading results for user", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Get a user ID by username
     * @param username The username to look up
     * @return The user ID or -1 if not found
     */
    private int getUserIdByUsername(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int userId = -1;
        
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:quizapp.db");
            
            String sql = "SELECT id FROM users WHERE username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            
            rs = pstmt.executeQuery();
            
            if (rs != null && rs.next()) {
                userId = rs.getInt("id");
            }
        } catch (SQLException e) {
            showErrorDialog("Error getting user ID", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
        
        return userId;
    }
    
    /**
     * Delete the selected result from the table and database
     */
    private void deleteSelectedResult() {
        int selectedRow = resultsTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a result to delete", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Convert view index to model index
        selectedRow = resultsTable.convertRowIndexToModel(selectedRow);
        
        String username = resultsModel.getValueAt(selectedRow, 0).toString();
        String quizTitle = resultsModel.getValueAt(selectedRow, 1).toString();
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete the result for '" + username + 
            "' on quiz '" + quizTitle + "'?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            Connection conn = null;
            PreparedStatement pstmt = null;
            
            try {
                conn = DriverManager.getConnection("jdbc:sqlite:quizapp.db");
                
                // First get the user and quiz IDs
                int userId = getUserIdByUsername(username);
                int quizId = getQuizIdByTitle(quizTitle);
                
                if (userId > 0 && quizId > 0) {
                    String sql = "DELETE FROM quiz_results WHERE user_id = ? AND quiz_id = ?";
                    pstmt = conn.prepareStatement(sql);
                    pstmt.setInt(1, userId);
                    pstmt.setInt(2, quizId);
                    
                    int rowsAffected = pstmt.executeUpdate();
                    
                    if (rowsAffected > 0) {
                        // Remove from table model
                        resultsModel.removeRow(selectedRow);
                        JOptionPane.showMessageDialog(this,
                            "Result deleted successfully",
                            "Delete Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "No matching record found in database",
                            "Delete Failed",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (SQLException e) {
                showErrorDialog("Error deleting result", e);
            } finally {
                closeResources(conn, pstmt, null);
            }
        }
    }
    
    /**
     * Get a quiz ID by title
     * @param title The quiz title
     * @return The quiz ID or -1 if not found
     */
    private int getQuizIdByTitle(String title) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int quizId = -1;
        
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:quizapp.db");
            
            String sql = "SELECT id FROM quizzes WHERE title = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, title);
            
            rs = pstmt.executeQuery();
            
            if (rs != null && rs.next()) {
                quizId = rs.getInt("id");
            }
        } catch (SQLException e) {
            showErrorDialog("Error getting quiz ID", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
        
        return quizId;
    }
    
    /**
     * Export results to CSV file
     */
    private void exportResultsToCSV() {
        if (resultsTable.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                "No results to export",
                "Export Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Results");
        
        // Set the file filter to only show CSV files
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "CSV Files (*.csv)", "csv"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            
            // Add .csv extension if not present
            if (!filePath.toLowerCase().endsWith(".csv")) {
                filePath += ".csv";
            }
            
            try (FileWriter writer = new FileWriter(filePath)) {
                // Write header
                StringBuilder header = new StringBuilder();
                for (int i = 0; i < resultsModel.getColumnCount(); i++) {
                    header.append(resultsModel.getColumnName(i));
                    if (i < resultsModel.getColumnCount() - 1) {
                        header.append(",");
                    }
                }
                writer.write(header.toString() + "\n");
                
                // Write data
                for (int row = 0; row < resultsTable.getRowCount(); row++) {
                    StringBuilder rowData = new StringBuilder();
                    
                    for (int col = 0; col < resultsTable.getColumnCount(); col++) {
                        Object value = resultsTable.getValueAt(row, col);
                        rowData.append(value != null ? value.toString() : "");
                        
                        if (col < resultsTable.getColumnCount() - 1) {
                            rowData.append(",");
                        }
                    }
                    
                    writer.write(rowData.toString() + "\n");
                }
                
                JOptionPane.showMessageDialog(this,
                    "Results exported successfully to:\n" + filePath,
                    "Export Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (IOException e) {
                showErrorDialog("Error exporting results", e);
            }
        }
    }
    
    /**
     * Show an error dialog with exception details
     */
    private void showErrorDialog(String message, Exception ex) {
        JOptionPane.showMessageDialog(this,
            message + ":\n" + ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
    
    /**
     * Close database resources safely
     */
    private void closeResources(Connection conn, Statement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}