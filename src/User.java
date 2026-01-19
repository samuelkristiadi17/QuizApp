import java.util.ArrayList;

// User class - represents a user of the application
public class User {
    private int id;
    private String username;
    private String password;
    private String role; // "admin" atau "student"
    
    // Constructor tanpa ID (untuk pendaftaran baru)
    public User(String username, String password) {
        this(username, password, "student"); // Default role is student
    }
    
    // Constructor tanpa ID dengan role
    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }
    
    // Constructor dengan ID (untuk data dari database)
    public User(int id, String username, String password, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }
    
    
    // Getters and setters
    public int getId() {
        return id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }
    
    public String getRole() {
        return role;
    }
      public String getPassword() {
        return password;
    }
    
    public boolean isAdmin() {
        return "admin".equals(this.role);
    }
    
    // Mendapatkan riwayat kuis dari database
    public ArrayList<QuizResult> getQuizHistory() {
        return Database.getUserResults(this.id);
    }
    
    // Menambahkan hasil kuis ke database
    public void addQuizResult(QuizResult result) {
        Database.saveQuizResult(result);
    }
    
    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}