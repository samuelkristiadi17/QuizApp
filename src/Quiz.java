import java.util.ArrayList;

// Quiz class - represents a quiz with multiple questions
public class Quiz {
    private int id;
    private String title;
    private String category;
    private ArrayList<Question> questions;
    private int timeLimit; // in minutes
    
    // Constructor tanpa ID (untuk pembuatan kuis baru)
    public Quiz(String title, String category, int timeLimit) {
        this.title = title;
        this.category = category;
        this.timeLimit = timeLimit;
        this.questions = new ArrayList<>();
    }
    
    // Constructor dengan ID (untuk memuat dari database)
    public Quiz(int id, String title, String category, int timeLimit) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.timeLimit = timeLimit;
        this.questions = new ArrayList<>();
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public void addQuestion(Question question) {
        questions.add(question);
    }
    
    public String getTitle() {
        return title;
    }
    
    public String getCategory() {
        return category;
    }
    
    public ArrayList<Question> getQuestions() {
        return questions;
    }
    
    public int getTimeLimit() {
        return timeLimit;
    }
    
    public int getTotalPoints() {
        int total = 0;
        for (Question q : questions) {
            total += q.getPoints();
        }
        return total;
    }
    
    // Menyimpan kuis baru ke database
    public boolean saveToDatabase() {
        try {
            id = Database.createQuiz(title, category, timeLimit);
            
            if (id > 0) {
                // Simpan semua pertanyaan
                for (Question question : questions) {
                    question.saveToDatabase(id);
                }
                return true;
            }
        } catch (Exception e) {
            System.err.println("Error saving quiz: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    // Menghapus kuis dari database
    public boolean deleteFromDatabase() {
        if (id > 0) {
            return Database.deleteQuiz(id);
        }
        return false;
    }
    
    public void setTitle(String title) {
    this.title = title;
}

public void setCategory(String category) {
    this.category = category;
}

public void setTimeLimit(int timeLimit) {
    this.timeLimit = timeLimit;
}
    @Override
    public String toString() {
        return title + " (" + category + ")";
    }
}