import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// Question abstract class - base class for different question types
public abstract class Question {
    protected int id;
    protected String questionText;
    protected int points;
    
    // Constructor tanpa ID (untuk pembuatan baru)
    public Question(String questionText, int points) {
        this.questionText = questionText;
        this.points = points;
    }
    
    // Constructor dengan ID (untuk memuat dari database)
    public Question(int id, String questionText, int points) {
        this.id = id;
        this.questionText = questionText;
        this.points = points;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
 public String getText() {
    return questionText;
}
    public String getQuestionText() {
    return questionText;
}
    public int getPoints() {
        return points;
    }
    
    // Abstract methods
    public abstract boolean checkAnswer(String userAnswer);
    public abstract String getCorrectAnswer();
    public abstract String getQuestionType();
    public abstract JPanel createQuestionPanel(ActionListener answerListener);
    
    // Method to save question to database (implemented by subclasses)
    public abstract boolean saveToDatabase(int quizId) throws Exception;
}