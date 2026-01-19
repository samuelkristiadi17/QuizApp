import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;

// True/False Question class - a type of question with only true/false options
public class TrueFalseQuestion extends Question {
    private boolean correctAnswer;
    
    // Constructor tanpa ID (untuk pembuatan baru)
    public TrueFalseQuestion(String questionText, boolean correctAnswer, int points) {
        super(questionText, points);
        this.correctAnswer = correctAnswer;
    }
    
    // Constructor dengan ID (untuk memuat dari database)
    public TrueFalseQuestion(int id, String questionText, boolean correctAnswer, int points) {
        super(id, questionText, points);
        this.correctAnswer = correctAnswer;
    }
    
    public boolean isCorrectAnswerTrue() {
        return correctAnswer;
    }
    
    @Override
    public boolean checkAnswer(String answer) {
        return (answer.equalsIgnoreCase("true") && correctAnswer) || 
               (answer.equalsIgnoreCase("false") && !correctAnswer);
    }
    
    @Override
    public String getCorrectAnswer() {
        return correctAnswer ? "True" : "False";
    }
    
    @Override
    public String getQuestionType() {
        return "true_false";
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
        
        JRadioButton trueButton = new JRadioButton("True");
        trueButton.setActionCommand("true");
        trueButton.addActionListener(answerListener);
        trueButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JRadioButton falseButton = new JRadioButton("False");
        falseButton.setActionCommand("false");
        falseButton.addActionListener(answerListener);
        falseButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        buttonGroup.add(trueButton);
        buttonGroup.add(falseButton);
        
        panel.add(trueButton);
        panel.add(Box.createVerticalStrut(5));
        panel.add(falseButton);
        
        return panel;
    }
    
    @Override
    public boolean saveToDatabase(int quizId) throws SQLException {
        // Simpan pertanyaan ke database dan dapatkan ID nya
        id = Database.addQuestion(quizId, questionText, getQuestionType(), points);
        
        if (id > 0) {
            // Simpan opsi True dan False, dengan menandai yang benar
            Database.addOption(id, "True", correctAnswer);
            Database.addOption(id, "False", !correctAnswer);
            return true;
        }
        return false;
    }
}