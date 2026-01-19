import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// LoginFrame - the login screen
public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    
    public LoginFrame() {
        setTitle("QuizApp - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        
        // Create the panel
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // App title
        JLabel titleLabel = new JLabel("QuizApp");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(30));
        
        // Username field
        JPanel usernamePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        usernamePanel.setMaximumSize(new Dimension(350, 30));
        JLabel usernameLabel = new JLabel("Username: ");
        usernameField = new JTextField(15);
        usernamePanel.add(usernameLabel);
        usernamePanel.add(usernameField);
        panel.add(usernamePanel);
        panel.add(Box.createVerticalStrut(10));
        
        // Password field
        JPanel passwordPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        passwordPanel.setMaximumSize(new Dimension(350, 30));
        JLabel passwordLabel = new JLabel("Password: ");
        passwordField = new JPasswordField(15);
        passwordPanel.add(passwordLabel);
        passwordPanel.add(passwordField);
        panel.add(passwordPanel);
        panel.add(Box.createVerticalStrut(20));
        
        // Login button
        JButton loginButton = new JButton("Login");
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.addActionListener(e -> login());
        panel.add(loginButton);
        
        add(panel);
    }
    
    private void login() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password", 
                                         "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Use the new method to get user with role information
        User loggedInUser = Database.getAuthenticatedUser(username, password);
        
        if (loggedInUser != null) {
            // Login successful, show appropriate screen based on role
            if (loggedInUser.isAdmin()) {
                // Open admin panel
                openAdminPanel();
            } else {
                // Open student panel (regular MainFrame)
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);
            }
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password", 
                                         "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openAdminPanel() {
        // Open the admin panel
        JOptionPane.showMessageDialog(this, "Welcome Admin! Opening admin panel...", 
                                     "Admin Login", JOptionPane.INFORMATION_MESSAGE);
        
        AdminFrame adminFrame = new AdminFrame();
        adminFrame.setVisible(true);
    }
}