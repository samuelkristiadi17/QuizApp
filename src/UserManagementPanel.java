import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;

/**
 * Panel for managing users in the admin interface with improved design
 */
public class UserManagementPanel extends JPanel {
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JButton editButton;
    private JButton deleteButton;
    
    public UserManagementPanel() {
        setLayout(new BorderLayout());
        setBackground(UserManagementConstants.BACKGROUND_COLOR);
        
        // Header panel with title
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Create table for users
        JScrollPane tableScrollPane = createUserTablePanel();
        add(tableScrollPane, BorderLayout.CENTER);
        
        // Create control panel at the bottom
        JPanel controlPanel = createControlPanel();
        add(controlPanel, BorderLayout.SOUTH);
        
        // Populate user list
        refreshUserList();
    }
    
    /**
     * Create header panel with title
     */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UserManagementConstants.HEADER_COLOR);
        headerPanel.setPreferredSize(new Dimension(getWidth(), 50));
        
        JLabel titleLabel = new JLabel("User Management");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        return headerPanel;
    }
    
    /**
     * Create user table panel
     */
    private JScrollPane createUserTablePanel() {
        // Table columns
        String[] columns = {"ID", "Username", "Password", "Role"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make all cells non-editable
            }
        };
        
        userTable = new JTable(tableModel);
        userTable.setRowHeight(35);
        userTable.setShowGrid(true);
        userTable.setGridColor(Color.LIGHT_GRAY);
        userTable.setSelectionBackground(new Color(230, 230, 250));
        
        // Customize header
        JTableHeader header = userTable.getTableHeader();
        header.setBackground(new Color(240, 240, 240));
        header.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Set column widths
        userTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        userTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        userTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        userTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        
        // Add selection listener to enable/disable buttons based on selection
        ListSelectionModel selectionModel = userTable.getSelectionModel();
        selectionModel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        selectionModel.addListSelectionListener(e -> {
            boolean hasSelection = userTable.getSelectedRow() != -1;
            editButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
        });
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        return scrollPane;
    }
    
    /**
     * Create control panel with action buttons
     */
    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Button panel on the right side
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        // Edit button
        editButton = UserDialogUtils.createStyledButton("Edit User", UserManagementConstants.BUTTON_COLOR_EDIT);
        editButton.setEnabled(false); // Initially disabled
        editButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow != -1) {
                String username = (String) userTable.getValueAt(selectedRow, 1);
                String password = (String) userTable.getValueAt(selectedRow, 2);
                String role = (String) userTable.getValueAt(selectedRow, 3);
                showEditUserDialog(username, password, role);
            }
        });
        
        // Delete button
        deleteButton = UserDialogUtils.createStyledButton("Delete User", UserManagementConstants.BUTTON_COLOR_DANGER);
        deleteButton.setEnabled(false); // Initially disabled
        deleteButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow != -1) {
                String username = (String) userTable.getValueAt(selectedRow, 1);
                int choice = JOptionPane.showConfirmDialog(
                    this, 
                    "Are you sure you want to delete user: " + username + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
                );
                
                if (choice == JOptionPane.YES_OPTION) {
                    if (Database.deleteUser(username)) {
                        JOptionPane.showMessageDialog(this, "User deleted successfully");
                        refreshUserList();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to delete user");
                    }
                }
            }
        });
        
        // Add User button
        JButton addUserBtn = UserDialogUtils.createStyledButton("Add User", UserManagementConstants.BUTTON_COLOR_SUCCESS);
        addUserBtn.addActionListener(e -> showAddUserDialog());
        
        // Layout buttons
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.add(addUserBtn);
        
        controlPanel.add(leftPanel, BorderLayout.WEST);
        controlPanel.add(buttonPanel, BorderLayout.EAST);
        
        return controlPanel;
    }
    
    /**
     * Refresh the user table with latest data from database
     */
    private void refreshUserList() {
        tableModel.setRowCount(0); // Clear the table
        
        ArrayList<User> users = Database.getAllUsers();
        for (User user : users) {
            Object[] row = {
                user.getId(), 
                user.getUsername(), 
                user.getPassword(), 
                user.getRole()
            };
            tableModel.addRow(row);
        }
    }
    
    /**
     * Show dialog to add a new user
     */
    private void showAddUserDialog() {
        UserDialogUtils.UserDialogResult result = UserDialogUtils.showUserDialog(
            this,
            "Add New User", 
            false, 
            "", 
            "", 
            UserManagementConstants.USER_ROLES[0]
        );
        
        if (result != null) {
            if (Database.registerUser(result.username, result.password, result.role)) {
                JOptionPane.showMessageDialog(this, "User added successfully");
                refreshUserList();
            } else {
                JOptionPane.showMessageDialog(this, "Username already exists");
            }
        }
    }
    
    /**
     * Show dialog to edit an existing user
     */
    private void showEditUserDialog(String username, String currentPassword, String currentRole) {
        UserDialogUtils.UserDialogResult result = UserDialogUtils.showUserDialog(
            this,
            "Edit User: " + username, 
            true, 
            username, 
            currentPassword, 
            currentRole
        );
        
        if (result != null) {
            User user = Database.getUserByUsername(username);
            if (user != null) {
                if (Database.updateUser(user.getId(), result.password, result.role)) {
                    JOptionPane.showMessageDialog(this, "User updated successfully");
                    refreshUserList();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update user");
                }
            }
        }
    }
}