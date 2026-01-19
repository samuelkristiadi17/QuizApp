import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Utility class for creating user-related dialogs
 */
public class UserDialogUtils {
    /**
     * Create a styled button with consistent look and feel
     * @param text Button text
     * @param bgColor Background color
     * @return Styled JButton
     */
    public static JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(UserManagementConstants.BUTTON_FONT);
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
     * Create a user input dialog with username, password, and role fields
     * @param title Dialog title
     * @param isEditMode Whether this is an edit dialog
     * @param currentUsername Current username (for edit mode)
     * @param currentPassword Current password (for edit mode)
     * @param currentRole Current role (for edit mode)
     * @return UserDialogResult containing user input
     */
    public static UserDialogResult showUserDialog(
            JComponent parentComponent, 
            String title, 
            boolean isEditMode, 
            String currentUsername, 
            String currentPassword, 
            String currentRole) {
        
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(parentComponent), title, true);
        dialog.setSize(300, 240);
        dialog.setLocationRelativeTo(parentComponent);
        
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Username field
        JTextField usernameField = new JTextField(15);
        if (isEditMode) {
            usernameField.setText(currentUsername);
            usernameField.setEditable(false);
            usernameField.setBackground(new Color(240, 240, 240));
        }
        
        // Password field
        JTextField passwordField = new JTextField(15);
        if (isEditMode) {
            passwordField.setText(currentPassword);
        }
        
        // Role combo box
        JComboBox<String> roleCombo = new JComboBox<>(UserManagementConstants.USER_ROLES);
        if (isEditMode) {
            roleCombo.setSelectedItem(currentRole);
        }
        
        // Add components to panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(usernameField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(passwordField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Role:"), gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(roleCombo, gbc);
        
        // Mutable boolean to track dialog result
        boolean[] dialogConfirmed = {false};
        UserDialogResult[] result = {null};
        
        // Button
        JButton actionButton = createStyledButton(
            isEditMode ? "Update User" : "Add User", 
            isEditMode ? UserManagementConstants.BUTTON_COLOR_EDIT : UserManagementConstants.BUTTON_COLOR_SUCCESS
        );
        
        actionButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();
            String role = (String) roleCombo.getSelectedItem();
            
            // Validate inputs
            if (validateUserInput(parentComponent, username, password, isEditMode)) {
                result[0] = new UserDialogResult(username, password, role);
                dialogConfirmed[0] = true;
                dialog.dispose();
            }
        });
        
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.insets = new Insets(15, 5, 5, 5);
        panel.add(actionButton, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
        
        return dialogConfirmed[0] ? result[0] : null;
    }
    
    /**
     * Validate user input for username and password
     * @param parentComponent Parent component for error dialogs
     * @param username Username to validate
     * @param password Password to validate
     * @param isEditMode Whether this is an edit dialog
     * @return true if input is valid, false otherwise
     */
    private static boolean validateUserInput(
            JComponent parentComponent, 
            String username, 
            String password, 
            boolean isEditMode) {
        // Skip username validation for edit mode
        if (!isEditMode) {
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(parentComponent, 
                    "Username cannot be empty", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            if (username.length() < UserManagementConstants.MIN_USERNAME_LENGTH || 
                username.length() > UserManagementConstants.MAX_USERNAME_LENGTH) {
                JOptionPane.showMessageDialog(parentComponent, 
                    "Username must be between " + 
                    UserManagementConstants.MIN_USERNAME_LENGTH + " and " + 
                    UserManagementConstants.MAX_USERNAME_LENGTH + " characters", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        
        // Password validation
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(parentComponent, 
                "Password cannot be empty", 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (password.length() < UserManagementConstants.MIN_PASSWORD_LENGTH) {
            JOptionPane.showMessageDialog(parentComponent, 
                "Password must be at least " + 
                UserManagementConstants.MIN_PASSWORD_LENGTH + " characters", 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    /**
     * Inner class to hold user dialog results
     */
    public static class UserDialogResult {
        public final String username;
        public final String password;
        public final String role;
        
        public UserDialogResult(String username, String password, String role) {
            this.username = username;
            this.password = password;
            this.role = role;
        }
    }
}