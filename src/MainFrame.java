import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

// MainFrame - the main application screen
public class MainFrame extends JFrame {
    private JPanel contentPanel;
    
    public MainFrame() {
        setTitle("QuizApp - Main Menu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        
        // Create the panel
        contentPanel = new JPanel(new CardLayout());
        
        // Create the main menu
        createMainMenu();
        
        add(contentPanel);
    }
    
    private void createMainMenu() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Welcome message
        JLabel welcomeLabel = new JLabel("Welcome, " + Database.getCurrentUser().getUsername() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(welcomeLabel);
        panel.add(Box.createVerticalStrut(30));
        
        // Available quizzes section
        JLabel quizzesLabel = new JLabel("Available Quizzes");
        quizzesLabel.setFont(new Font("Arial", Font.BOLD, 14));
        quizzesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(quizzesLabel);
        panel.add(Box.createVerticalStrut(10));
        
        JPanel quizzesPanel = new JPanel();
        quizzesPanel.setLayout(new BoxLayout(quizzesPanel, BoxLayout.Y_AXIS));
        quizzesPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        quizzesPanel.setBackground(new Color(240, 240, 240));
        
        // Add each quiz as a button
        for (Quiz quiz : Database.getQuizzes()) {
            JPanel quizItemPanel = new JPanel(new BorderLayout());
            quizItemPanel.setMaximumSize(new Dimension(550, 50));
            quizItemPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            
            JLabel quizTitle = new JLabel(quiz.getTitle());
            quizTitle.setFont(new Font("Arial", Font.BOLD, 12));
            quizItemPanel.add(quizTitle, BorderLayout.WEST);
            
            JLabel quizCategory = new JLabel("Category: " + quiz.getCategory());
            quizItemPanel.add(quizCategory, BorderLayout.CENTER);
            
            JButton startButton = new JButton("Start");
            startButton.addActionListener(e -> startQuiz(quiz));
            quizItemPanel.add(startButton, BorderLayout.EAST);
            
            quizzesPanel.add(quizItemPanel);
            quizzesPanel.add(Box.createVerticalStrut(5));
        }
        
        JScrollPane scrollPane = new JScrollPane(quizzesPanel);
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        scrollPane.setPreferredSize(new Dimension(550, 200));
        panel.add(scrollPane);
        panel.add(Box.createVerticalStrut(20));
        
        // View history button
        JButton historyButton = new JButton("View Quiz History");
        historyButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        historyButton.addActionListener(e -> showQuizHistory());
        panel.add(historyButton);
        panel.add(Box.createVerticalStrut(10));
        
        // Logout button
        JButton logoutButton = new JButton("Logout");
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.addActionListener(e -> logout());
        panel.add(logoutButton);
        
        contentPanel.add(panel, "mainMenu");
    }
    
    private void startQuiz(Quiz quiz) {
        QuizFrame quizFrame = new QuizFrame(quiz);
        quizFrame.setVisible(true);
        dispose();
    }    
    private void showQuizHistory() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title
        JLabel titleLabel = new JLabel("Quiz History");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(20));
        
        // Results panel
        JPanel resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        resultsPanel.setBackground(new Color(240, 240, 240));
        
        ArrayList<QuizResult> history = Database.getCurrentUser().getQuizHistory();
        
        if (history.isEmpty()) {
            JLabel noHistoryLabel = new JLabel("No quiz history available");
            noHistoryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            resultsPanel.add(noHistoryLabel);
        } else {
            // Add each result
            for (QuizResult result : history) {
                JPanel resultItemPanel = new JPanel(new BorderLayout());
                resultItemPanel.setMaximumSize(new Dimension(550, 50));
                resultItemPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                
                JLabel quizTitle = new JLabel(result.getQuiz().getTitle());
                quizTitle.setFont(new Font("Arial", Font.BOLD, 12));
                resultItemPanel.add(quizTitle, BorderLayout.WEST);
                
                // Fix: Use %.1f for score instead of %d since score is a double
                JLabel scoreLabel = new JLabel(String.format("Score: %.1f/%.1f (%.1f%%)", 
                                             result.getScore(), 
                                             (double)result.getQuiz().getTotalPoints(),
                                             result.getPercentage()));
                resultItemPanel.add(scoreLabel, BorderLayout.CENTER);
                
                JLabel dateLabel = new JLabel("Date: " + result.getCompletionTime());
                resultItemPanel.add(dateLabel, BorderLayout.EAST);
                
                resultsPanel.add(resultItemPanel);
                resultsPanel.add(Box.createVerticalStrut(5));
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(resultsPanel);
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        scrollPane.setPreferredSize(new Dimension(550, 300));
        panel.add(scrollPane);
        panel.add(Box.createVerticalStrut(20));
        
        // Back button
        JButton backButton = new JButton("Back to Main Menu");
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.addActionListener(e -> {
            CardLayout cl = (CardLayout) contentPanel.getLayout();
            cl.show(contentPanel, "mainMenu");
        });
        panel.add(backButton);
        
        contentPanel.add(panel, "history");
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, "history");
    }
    
    private void logout() {
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        dispose();
    }
}