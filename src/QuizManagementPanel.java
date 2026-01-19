import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Panel for managing quizzes in the admin interface
 */
public class QuizManagementPanel extends JPanel {
    private DefaultListModel<String> quizListModel;
    private JList<String> quizList;
    
    public QuizManagementPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Quiz list
        quizListModel = new DefaultListModel<>();
        quizList = new JList<>(quizListModel);
        JScrollPane scrollPane = new JScrollPane(quizList);
        add(scrollPane, BorderLayout.CENTER);
        
        // Populate quiz list
        refreshQuizList();
        
        // Control panel
        JPanel controlPanel = new JPanel();
        JButton addQuizBtn = new JButton("Add Quiz");
        JButton editQuizBtn = new JButton("Edit Quiz");
        JButton deleteQuizBtn = new JButton("Delete Quiz");
        
        addQuizBtn.addActionListener(e -> showAddQuizDialog());
        
        editQuizBtn.addActionListener(e -> {
            int index = quizList.getSelectedIndex();
            if (index != -1) {
                // Get selected quiz
                ArrayList<Quiz> quizzes = Database.getQuizzes();
                if (index < quizzes.size()) {
                    Quiz selectedQuiz = quizzes.get(index);
                    showEditQuizDialog(selectedQuiz);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a quiz to edit");
            }
        });
        
        deleteQuizBtn.addActionListener(e -> {
            int index = quizList.getSelectedIndex();
            if (index != -1) {
                // Get selected quiz
                ArrayList<Quiz> quizzes = Database.getQuizzes();
                if (index < quizzes.size()) {
                    Quiz selectedQuiz = quizzes.get(index);
                    
                    int choice = JOptionPane.showConfirmDialog(
                        this, 
                        "Are you sure you want to delete quiz: " + selectedQuiz.getTitle() + "?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION
                    );
                    
                    if (choice == JOptionPane.YES_OPTION) {
                        if (Database.deleteQuiz(selectedQuiz.getId())) {
                            JOptionPane.showMessageDialog(this, "Quiz deleted successfully");
                            refreshQuizList();
                        } else {
                            JOptionPane.showMessageDialog(this, "Failed to delete quiz");
                        }
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a quiz to delete");
            }
        });
        
        controlPanel.add(addQuizBtn);
        controlPanel.add(editQuizBtn);
        controlPanel.add(deleteQuizBtn);
        add(controlPanel, BorderLayout.SOUTH);
    }
    
    // Refresh the quiz list display
    private void refreshQuizList() {
        quizListModel.clear();
        ArrayList<Quiz> quizzes = Database.getQuizzes();
        for (Quiz quiz : quizzes) {
            quizListModel.addElement(quiz.getTitle() + " (" + quiz.getCategory() + ")");
        }
    }
    
    private void showAddQuizDialog() {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "Add New Quiz", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Quiz info panel
        JPanel quizInfoPanel = new JPanel();
        quizInfoPanel.setLayout(new GridLayout(3, 2, 5, 5));
        
        JTextField titleField = new JTextField(20);
        JTextField categoryField = new JTextField(20);
        JSpinner timeLimitSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 60, 1));
        
        quizInfoPanel.add(new JLabel("Quiz Title:"));
        quizInfoPanel.add(titleField);
        quizInfoPanel.add(new JLabel("Category:"));
        quizInfoPanel.add(categoryField);
        quizInfoPanel.add(new JLabel("Time Limit (minutes):"));
        quizInfoPanel.add(timeLimitSpinner);
        
        mainPanel.add(quizInfoPanel, BorderLayout.NORTH);
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel();
        JButton createButton = new JButton("Create Quiz");
        JButton cancelButton = new JButton("Cancel");
        
        createButton.addActionListener(e -> {
            String title = titleField.getText();
            String category = categoryField.getText();
            int timeLimit = (int) timeLimitSpinner.getValue();
            
            if (title.isEmpty() || category.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all fields");
                return;
            }
            
            try {
                int quizId = Database.createQuiz(title, category, timeLimit);
                if (quizId > 0) {
                    JOptionPane.showMessageDialog(dialog, "Quiz created successfully");
                    dialog.dispose();
                    refreshQuizList();
                    
                    // Ask if user wants to add questions now
                    int choice = JOptionPane.showConfirmDialog(
                        this,
                        "Do you want to add questions to this quiz now?",
                        "Add Questions",
                        JOptionPane.YES_NO_OPTION
                    );
                    
                    if (choice == JOptionPane.YES_OPTION) {
                        // Create a quiz object to pass to the question dialog
                        Quiz newQuiz = new Quiz(quizId, title, category, timeLimit);
                        showAddQuestionsDialog(newQuiz);
                    }
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to create quiz");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonsPanel.add(createButton);
        buttonsPanel.add(cancelButton);
        mainPanel.add(buttonsPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void showEditQuizDialog(Quiz quiz) {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "Edit Quiz: " + quiz.getTitle(), true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Basic quiz info at the top
        JPanel quizInfoPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        
        JTextField titleField = new JTextField(quiz.getTitle(), 20);
        JTextField categoryField = new JTextField(quiz.getCategory(), 20);
        JSpinner timeLimitSpinner = new JSpinner(new SpinnerNumberModel(
            quiz.getTimeLimit(), 1, 60, 1));
        
        quizInfoPanel.add(new JLabel("Quiz Title:"));
        quizInfoPanel.add(titleField);
        quizInfoPanel.add(new JLabel("Category:"));
        quizInfoPanel.add(categoryField);
        quizInfoPanel.add(new JLabel("Time Limit (minutes):"));
        quizInfoPanel.add(timeLimitSpinner);
        
        mainPanel.add(quizInfoPanel, BorderLayout.NORTH);
        
        // Questions management in the center
        JPanel questionsPanel = new JPanel(new BorderLayout());
        questionsPanel.setBorder(BorderFactory.createTitledBorder("Questions"));
        
        // Create a simple table to show questions
        DefaultTableModel questionTableModel = new DefaultTableModel();
        questionTableModel.addColumn("Question");
        questionTableModel.addColumn("Type");
        questionTableModel.addColumn("Points");
        
        // Add questions to the table
        for (Question question : quiz.getQuestions()) {
            String type = question instanceof MultipleChoiceQuestion ? "Multiple Choice" : "True/False";
            questionTableModel.addRow(new Object[]{
                question.getQuestionText(), // Changed from question.getText()
                type,
                question.getPoints()
            });
        }
        
        JTable questionsTable = new JTable(questionTableModel);
        JScrollPane scrollPane = new JScrollPane(questionsTable);
        questionsPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel questionButtonsPanel = new JPanel();
        JButton addQuestionBtn = new JButton("Add Question");
        JButton editQuestionBtn = new JButton("Edit Question");
        JButton deleteQuestionBtn = new JButton("Delete Question");
        
        addQuestionBtn.addActionListener(e -> {
            // Show a dialog to add a question
            showAddQuestionDialog(quiz);
            
            // Refresh the questions table
            questionTableModel.setRowCount(0);
            for (Question question : quiz.getQuestions()) {
                String type = question instanceof MultipleChoiceQuestion ? "Multiple Choice" : "True/False";
                questionTableModel.addRow(new Object[]{
                    question.getQuestionText(), // Changed from question.getText()
                    type,
                    question.getPoints()
                });
            }
        });
        
        questionButtonsPanel.add(addQuestionBtn);
        questionButtonsPanel.add(editQuestionBtn);
        questionButtonsPanel.add(deleteQuestionBtn);
        questionsPanel.add(questionButtonsPanel, BorderLayout.SOUTH);
        
        mainPanel.add(questionsPanel, BorderLayout.CENTER);
        
        // Save buttons at the bottom
        JPanel buttonsPanel = new JPanel();
        JButton saveButton = new JButton("Save Changes");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> {
            // Get updated values
            String title = titleField.getText().trim();
            String category = categoryField.getText().trim();
            int timeLimit = (int) timeLimitSpinner.getValue();
            
            if (title.isEmpty() || category.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Title and category cannot be empty");
                return;
            }
            
            // Update quiz object
            quiz.setTitle(title);
            quiz.setCategory(category);
            quiz.setTimeLimit(timeLimit);
            
            // Save to database
            try {
                if (Database.updateQuiz(quiz)) {
                    JOptionPane.showMessageDialog(dialog, "Quiz updated successfully");
                    dialog.dispose();
                    refreshQuizList();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update quiz");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonsPanel.add(saveButton);
        buttonsPanel.add(cancelButton);
        mainPanel.add(buttonsPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void showAddQuestionsDialog(Quiz quiz) {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "Add Questions to: " + quiz.getTitle(), true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Create tabbed pane for different question types
        JTabbedPane questionTypeTabs = new JTabbedPane();
        
        // Multiple Choice Question Panel
        JPanel mcPanel = createMultipleChoicePanel(quiz, dialog);
        questionTypeTabs.addTab("Multiple Choice", mcPanel);
        
        // True/False Question Panel
        JPanel tfPanel = createTrueFalsePanel(quiz, dialog);
        questionTypeTabs.addTab("True/False", tfPanel);
        
        mainPanel.add(questionTypeTabs, BorderLayout.CENTER);
        
        // Done button
        JButton doneButton = new JButton("Done Adding Questions");
        doneButton.addActionListener(e -> dialog.dispose());
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(doneButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private JPanel createMultipleChoicePanel(Quiz quiz, JDialog parentDialog) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Question text
        JLabel questionLabel = new JLabel("Question:");
        JTextArea questionArea = new JTextArea(3, 30);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        JScrollPane questionScroll = new JScrollPane(questionArea);
        
        // Points
        JLabel pointsLabel = new JLabel("Points:");
        JSpinner pointsSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 20, 1));
        
        // Options
        JLabel optionsLabel = new JLabel("Options (mark one as correct):");
        
        JPanel optionsPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        JTextField[] optionFields = new JTextField[4];
        JRadioButton[] correctRadios = new JRadioButton[4];
        ButtonGroup radioGroup = new ButtonGroup();
        
        for (int i = 0; i < 4; i++) {
            optionFields[i] = new JTextField(20);
            correctRadios[i] = new JRadioButton("Correct");
            radioGroup.add(correctRadios[i]);
            
            JPanel optionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            optionPanel.add(new JLabel((char)('A' + i) + ": "));
            optionPanel.add(optionFields[i]);
            optionPanel.add(correctRadios[i]);
            
            optionsPanel.add(optionPanel);
        }
        
        // Default select first option as correct
        correctRadios[0].setSelected(true);
        
        // Add Question button
        JButton addButton = new JButton("Add Question");
        addButton.addActionListener(e -> {
            String questionText = questionArea.getText().trim();
            int points = (int) pointsSpinner.getValue();
            
            if (questionText.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Please enter a question");
                return;
            }
            
            // Get options and find which is correct
            String[] options = new String[4];
            int correctIndex = -1;
            
            for (int i = 0; i < 4; i++) {
                options[i] = optionFields[i].getText().trim();
                if (options[i].isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Please fill all options");
                    return;
                }
                
                if (correctRadios[i].isSelected()) {
                    correctIndex = i;
                }
            }
            
            try {
                // Add to database
                int questionId = Database.addQuestion(quiz.getId(), questionText, "multiple_choice", points);
                
                // Add options to database
                for (int i = 0; i < 4; i++) {
                    Database.addOption(questionId, options[i], i == correctIndex);
                }
                
                // Add to quiz object
                quiz.addQuestion(new MultipleChoiceQuestion(questionId, questionText, options, correctIndex, points));
                
                // Clear fields
                questionArea.setText("");
                for (int i = 0; i < 4; i++) {
                    optionFields[i].setText("");
                }
                correctRadios[0].setSelected(true);
                
                JOptionPane.showMessageDialog(panel, "Question added successfully");
                
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(panel, "Error adding question: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
        
        // Add components to panel
        panel.add(questionLabel);
        panel.add(questionScroll);
        panel.add(Box.createVerticalStrut(10));
        panel.add(pointsLabel);
        panel.add(pointsSpinner);
        panel.add(Box.createVerticalStrut(10));
        panel.add(optionsLabel);
        panel.add(optionsPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(addButton);
        
        return panel;
    }
    
    private JPanel createTrueFalsePanel(Quiz quiz, JDialog parentDialog) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Question text
        JLabel questionLabel = new JLabel("Question:");
        JTextArea questionArea = new JTextArea(3, 30);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        JScrollPane questionScroll = new JScrollPane(questionArea);
        
        // Points
        JLabel pointsLabel = new JLabel("Points:");
        JSpinner pointsSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 20, 1));
        
        // True/False options
        JLabel correctLabel = new JLabel("Correct Answer:");
        JRadioButton trueRadio = new JRadioButton("True");
        JRadioButton falseRadio = new JRadioButton("False");
        ButtonGroup radioGroup = new ButtonGroup();
        radioGroup.add(trueRadio);
        radioGroup.add(falseRadio);
        trueRadio.setSelected(true);
        
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        radioPanel.add(trueRadio);
        radioPanel.add(falseRadio);
        
        // Add Question button
        JButton addButton = new JButton("Add Question");
        addButton.addActionListener(e -> {
            String questionText = questionArea.getText().trim();
            int points = (int) pointsSpinner.getValue();
            boolean isTrue = trueRadio.isSelected();
            
            if (questionText.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Please enter a question");
                return;
            }
            
            try {
                // Add to database
                int questionId = Database.addQuestion(quiz.getId(), questionText, "true_false", points);
                
                // Add options to database
                Database.addOption(questionId, "True", isTrue);
                Database.addOption(questionId, "False", !isTrue);
                
                // Add to quiz object
                quiz.addQuestion(new TrueFalseQuestion(questionId, questionText, isTrue, points));
                
                // Clear fields
                questionArea.setText("");
                trueRadio.setSelected(true);
                
                JOptionPane.showMessageDialog(panel, "Question added successfully");
                
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(panel, "Error adding question: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
        
        // Add components to panel
        panel.add(questionLabel);
        panel.add(questionScroll);
        panel.add(Box.createVerticalStrut(10));
        panel.add(pointsLabel);
        panel.add(pointsSpinner);
        panel.add(Box.createVerticalStrut(10));
        panel.add(correctLabel);
        panel.add(radioPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(addButton);
        
        return panel;
    }
    
    private void showAddQuestionDialog(Quiz quiz) {
        showAddQuestionsDialog(quiz);
    }
}