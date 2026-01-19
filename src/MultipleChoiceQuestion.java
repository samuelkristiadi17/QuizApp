import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;

// Multiple Choice Question class - a type of question with multiple options
public class MultipleChoiceQuestion extends Question {
    private String[] options;
    private int correctOptionIndex;
    
    // Constructor tanpa ID (untuk pembuatan baru)
    public MultipleChoiceQuestion(String questionText, String[] options, int correctOptionIndex, int points) {
        super(questionText, points);
        this.options = options;
        this.correctOptionIndex = correctOptionIndex;
    }
    
    // Constructor dengan ID (untuk memuat dari database)
    public MultipleChoiceQuestion(int id, String questionText, String[] options, int correctOptionIndex, int points) {
        super(id, questionText, points);
        this.options = options;
        this.correctOptionIndex = correctOptionIndex;
    }
    
    public String[] getOptions() {
        return options;
    }
    
    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }
    
    @Override
    public boolean checkAnswer(String userAnswer) {
        try {
            int userChoice = Integer.parseInt(userAnswer);
            return userChoice == correctOptionIndex;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    @Override
    public String getCorrectAnswer() {
        return options[correctOptionIndex];
    }
    
    @Override
    public String getQuestionType() {
        return "multiple_choice";
    }
    
    @Override
    public JPanel createQuestionPanel(ActionListener answerListener) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        JLabel questionLabel = new JLabel(questionText);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 14));
        questionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(questionLabel);
        panel.add(Box.createVerticalStrut(10));
        
        ButtonGroup buttonGroup = new ButtonGroup();
        
        for (int i = 0; i < options.length; i++) {
            JRadioButton radioButton = new JRadioButton(options[i]);
            radioButton.setActionCommand(String.valueOf(i));
            radioButton.addActionListener(answerListener);
            radioButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            buttonGroup.add(radioButton);
            panel.add(radioButton);
            panel.add(Box.createVerticalStrut(5));
        }
        
        return panel;
    }
    
    @Override
    public boolean saveToDatabase(int quizId) throws SQLException {
        // Simpan pertanyaan ke database dan dapatkan ID nya
        id = Database.addQuestion(quizId, questionText, getQuestionType(), points);
        
        if (id > 0) {
            // Simpan semua opsi jawaban
            for (int i = 0; i < options.length; i++) {
                boolean isCorrect = (i == correctOptionIndex);
                Database.addOption(id, options[i], isCorrect);
            }
            return true;
        }
        return false;
    }
}