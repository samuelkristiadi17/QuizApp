import javax.swing.*;

import java.awt.*;

/**
 * Main AdminFrame class that hosts the tabbed interface
 * for the admin panel functionality
 */
public class AdminFrame extends JFrame {
    
    public AdminFrame() {
        setTitle("QuizApp - Admin Panel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        // Create tabs for different admin functions
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // User Management Tab
        UserManagementPanel userPanel = new UserManagementPanel();
        tabbedPane.addTab("User Management", userPanel);
        
        // Quiz Management Tab
        QuizManagementPanel quizPanel = new QuizManagementPanel();
        tabbedPane.addTab("Quiz Management", quizPanel);
        
        // Results Overview Tab
        ResultsPanel resultsPanel = new ResultsPanel();
        tabbedPane.addTab("Quiz Results", resultsPanel);
        
        add(tabbedPane);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AdminFrame().setVisible(true);
        });
    }
}