// QuizResult class - stores the result of a quiz taken by a user
public class QuizResult {
    private Quiz quiz;
    private double score;
    private String completionTime;
    
    public QuizResult(Quiz quiz, double score, String completionTime) {
        this.quiz = quiz;
        this.score = score;
        this.completionTime = completionTime;
    }
    
    public Quiz getQuiz() {
        return quiz;
    }
    
    public double getScore() {
        return score;
    }
    
    public String getCompletionTime() {
        return completionTime;
    }
    
    public double getPercentage() {
        return score / quiz.getTotalPoints() * 100;
    }
    
    @Override
    public String toString() {
        return quiz.getTitle() + ": " + score + "/" + quiz.getTotalPoints() + 
               " (" + completionTime + ") - " + String.format("%.1f%%", getPercentage());
    }
}