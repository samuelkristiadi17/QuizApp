import java.sql.*;
import java.util.ArrayList;



/**
 * Database class - uses SQLite to store users and quizzes
 * Handles all database operations for the quiz application
 */
public class Database {
    private static final String DB_NAME = "quizapp.db";
    private static final String CONNECTION_URL = "jdbc:sqlite:" + DB_NAME;
    private static User currentUser = null;
    
    // Initialize database with tables and sample data
    static {
        try {
            // Make sure SQLite JDBC driver is in classpath
            Class.forName("org.sqlite.JDBC");
            
            // Create tables if they don't exist
            createTables();
            
            // Initialize with some sample data if database is empty
            if (isDatabaseEmpty()) {
                initializeSampleData();
            }
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Create connection to the SQLite database
     * @return Connection object to the database
     * @throws SQLException if connection fails
     */
    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(CONNECTION_URL);
    }
    
    /**
     * Create necessary tables if they don't exist
     * @throws SQLException if table creation fails
     */
    private static void createTables() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Users table
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                         "username TEXT UNIQUE NOT NULL," +
                         "password TEXT NOT NULL," +
                         "role TEXT NOT NULL)");
            
            // Quizzes table
            stmt.execute("CREATE TABLE IF NOT EXISTS quizzes (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                         "title TEXT NOT NULL," +
                         "category TEXT NOT NULL," +
                         "time_limit INTEGER NOT NULL)");
            
            // Questions table
            stmt.execute("CREATE TABLE IF NOT EXISTS questions (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                         "quiz_id INTEGER NOT NULL," +
                         "question_text TEXT NOT NULL," +
                         "question_type TEXT NOT NULL," + // 'multiple_choice' or 'true_false'
                         "points INTEGER NOT NULL," +
                         "FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE)");
            
            // Options table (for multiple choice questions)
            stmt.execute("CREATE TABLE IF NOT EXISTS options (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                         "question_id INTEGER NOT NULL," +
                         "option_text TEXT NOT NULL," +
                         "is_correct BOOLEAN NOT NULL," +
                         "FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE)");
            
            // Quiz results table
            stmt.execute("CREATE TABLE IF NOT EXISTS quiz_results (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                         "user_id INTEGER NOT NULL," +
                         "quiz_id INTEGER NOT NULL," +
                         "score REAL NOT NULL," +
                         "completion_time TEXT NOT NULL," +
                         "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE," +
                         "FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE)");
            
            // Enable foreign key constraints
            stmt.execute("PRAGMA foreign_keys = ON");
        }
    }
    
    /**
     * Check if database is empty (no users)
     * @return true if database is empty, false otherwise
     * @throws SQLException if query fails
     */
    private static boolean isDatabaseEmpty() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
            
            return rs.next() && rs.getInt(1) == 0;
        }
    }
    
    /**
     * Initialize database with sample data
     * Only called when database is empty
     */
    private static void initializeSampleData() {
        try {
            // Create sample users
            registerUser("admin", "admin123", "admin");
            registerUser("student", "student123", "student");
            
            // Create Java quiz
            int javaQuizId = createQuiz("Java Basics", "Programming", 10);
            
            // Add questions to Java quiz
            int q1Id = addQuestion(javaQuizId, "Which of the following is not a Java feature?", "multiple_choice", 5);
            addOption(q1Id, "Object-Oriented", false);
            addOption(q1Id, "Use of Pointers", true);
            addOption(q1Id, "Portable", false);
            addOption(q1Id, "Dynamic", false);
            
            int q2Id = addQuestion(javaQuizId, "Java is a purely object-oriented programming language.", "true_false", 5);
            addOption(q2Id, "True", false);
            addOption(q2Id, "False", true);
            
            int q3Id = addQuestion(javaQuizId, "Which of these keywords is used to define interfaces in Java?", "multiple_choice", 5);
            addOption(q3Id, "interface", true);
            addOption(q3Id, "Interface", false);
            addOption(q3Id, "intf", false);
            addOption(q3Id, "Intf", false);
            
            // Create Math quiz
            int mathQuizId = createQuiz("Basic Mathematics", "Mathematics", 15);
            
            // Add questions to Math quiz
            int m1Id = addQuestion(mathQuizId, "What is the value of π (pi) to two decimal places?", "multiple_choice", 5);
            addOption(m1Id, "3.14", true);
            addOption(m1Id, "3.15", false);
            addOption(m1Id, "3.16", false);
            addOption(m1Id, "3.17", false);
            
            int m2Id = addQuestion(mathQuizId, "The square root of 16 is 4.", "true_false", 5);
            addOption(m2Id, "True", true);
            addOption(m2Id, "False", false);
            
        } catch (SQLException e) {
            System.err.println("Error initializing sample data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Update an existing quiz
     * @param quiz Quiz object with updated information
     * @return true if update successful, false otherwise
     * @throws SQLException if update fails
     */
    public static boolean updateQuiz(Quiz quiz) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE quizzes SET title = ?, category = ?, time_limit = ? WHERE id = ?")) {
            
            ps.setString(1, quiz.getTitle());
            ps.setString(2, quiz.getCategory());
            ps.setInt(3, quiz.getTimeLimit());
            ps.setInt(4, quiz.getId());
            
            return ps.executeUpdate() > 0;
        }
    }
    
    /**
     * Authenticate a user
     * @param username User's username
     * @param password User's password
     * @return true if authentication successful, false otherwise
     */
    public static boolean authenticateUser(String username, String password) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT * FROM users WHERE username = ? AND password = ?")) {
            
            ps.setString(1, username);
            ps.setString(2, password);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    currentUser = new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                    );
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Authentication error: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Get authenticated user with role information
     * @param username User's username
     * @param password User's password
     * @return User object if authentication successful, null otherwise
     */
    public static User getAuthenticatedUser(String username, String password) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT * FROM users WHERE username = ? AND password = ?")) {
            
            ps.setString(1, username);
            ps.setString(2, password);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    currentUser = new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                    );
                    return currentUser;
                }
            }
        } catch (SQLException e) {
            System.err.println("Authentication error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Register a new user with default student role
     * @param username User's username
     * @param password User's password
     * @return true if registration successful, false otherwise
     */
    public static boolean registerUser(String username, String password) {
        return registerUser(username, password, "student"); // Default role is student
    }
    
    /**
     * Register a new user with specified role
     * @param username User's username
     * @param password User's password
     * @param role User's role (admin or student)
     * @return true if registration successful, false otherwise
     */
    public static boolean registerUser(String username, String password, String role) {
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            return false;
        }
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO users (username, password, role) VALUES (?, ?, ?)")) {
            
            ps.setString(1, username.trim());
            ps.setString(2, password);
            ps.setString(3, role);
            
            ps.executeUpdate();
            
            // Set as current user
            currentUser = getAuthenticatedUser(username, password);
            return true;
            
        } catch (SQLException e) {
            // Username might already exist (due to UNIQUE constraint)
            System.err.println("Registration error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get current authenticated user
     * @return User object of current user, null if not authenticated
     */
    public static User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Check if current user is an admin
     * @return true if current user is admin, false otherwise
     */
    public static boolean isCurrentUserAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }
    
    /**
     * Update a user's password and role
     * @param userId ID of the user
     * @param password New password
     * @param role New role
     * @return true if update successful, false otherwise
     */
    public static boolean updateUser(int userId, String password, String role) {
        if (userId <= 0 || role == null || role.trim().isEmpty()) {
            return false;
        }
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE users SET password = ?, role = ? WHERE id = ?")) {
            
            ps.setString(1, password);
            ps.setString(2, role.trim());
            ps.setInt(3, userId);
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Update a user's role
     * @param username Username of the user
     * @param role New role
     * @return true if update successful, false otherwise
     */
    public static boolean updateUserRole(String username, String role) {
        if (username == null || username.trim().isEmpty() ||
            role == null || role.trim().isEmpty()) {
            return false;
        }
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE users SET role = ? WHERE username = ?")) {
            
            ps.setString(1, role.trim());
            ps.setString(2, username.trim());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating user role: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Reset a user's password
     * @param username Username of the user
     * @param newPassword New password
     * @return true if reset successful, false otherwise
     */
    public static boolean resetPassword(String username, String newPassword) {
        if (username == null || username.trim().isEmpty() ||
            newPassword == null || newPassword.isEmpty()) {
            return false;
        }
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE users SET password = ? WHERE username = ?")) {
            
            ps.setString(1, newPassword);
            ps.setString(2, username.trim());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error resetting password: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Delete a user by username
     * @param username Username of the user to delete
     * @return true if deletion successful, false otherwise
     */
    public static boolean deleteUser(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "DELETE FROM users WHERE username = ?")) {
            
            ps.setString(1, username.trim());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get a user by username
     * @param username Username to look up
     * @return User object if found, null otherwise
     */
    public static User getUserByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT * FROM users WHERE username = ?")) {
            
            ps.setString(1, username.trim());
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                    );
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user by username: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    /**
     * Get all quizzes from database
     * @return ArrayList of Quiz objects
     */
    public static ArrayList<Quiz> getQuizzes() {
        ArrayList<Quiz> quizList = new ArrayList<>();
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM quizzes")) {
            
            while (rs.next()) {
                int quizId = rs.getInt("id");
                Quiz quiz = new Quiz(
                    quizId,
                    rs.getString("title"),
                    rs.getString("category"),
                    rs.getInt("time_limit")
                );
                
                // Get all questions for this quiz
                loadQuestionsForQuiz(quiz, quizId);
                
                quizList.add(quiz);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting quizzes: " + e.getMessage());
            e.printStackTrace();
        }
        
        return quizList;
    }
    
    /**
     * Load questions for a specific quiz
     * @param quiz Quiz object to load questions into
     * @param quizId ID of the quiz
     * @throws SQLException if loading fails
     */
    private static void loadQuestionsForQuiz(Quiz quiz, int quizId) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT * FROM questions WHERE quiz_id = ?")) {
            
            ps.setInt(1, quizId);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int questionId = rs.getInt("id");
                    String questionText = rs.getString("question_text");
                    String questionType = rs.getString("question_type");
                    int points = rs.getInt("points");
                    
                    if ("multiple_choice".equals(questionType)) {
                        // Load options for multiple choice question
                        String[] options = getOptionsForQuestion(questionId);
                        int correctOptionIndex = getCorrectOptionIndex(questionId);
                        
                        quiz.addQuestion(new MultipleChoiceQuestion(
                            questionId, questionText, options, correctOptionIndex, points));
                        
                    } else if ("true_false".equals(questionType)) {
                        // Load correct answer for true/false question
                        boolean isTrue = getCorrectAnswerForTrueFalse(questionId);
                        
                        quiz.addQuestion(new TrueFalseQuestion(
                            questionId, questionText, isTrue, points));
                    }
                }
            }
        }
    }
    
    /**
     * Get options for a multiple choice question
     * @param questionId ID of the question
     * @return Array of option strings
     * @throws SQLException if loading fails
     */
    private static String[] getOptionsForQuestion(int questionId) throws SQLException {
        ArrayList<String> options = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT option_text FROM options WHERE question_id = ? ORDER BY id")) {
            
            ps.setInt(1, questionId);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    options.add(rs.getString("option_text"));
                }
            }
        }
        
        return options.toArray(new String[0]);
    }
    
    /**
     * Get correct option index for a multiple choice question
     * @param questionId ID of the question
     * @return Index of correct option
     * @throws SQLException if loading fails
     */
    private static int getCorrectOptionIndex(int questionId) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT id FROM options WHERE question_id = ? AND is_correct = 1 ORDER BY id")) {
            
            ps.setInt(1, questionId);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Get the index from the ordered list of options
                    int correctId = rs.getInt("id");
                    
                    try (PreparedStatement countPs = conn.prepareStatement(
                        "SELECT COUNT(*) FROM options WHERE question_id = ? AND id < ?")) {
                        
                        countPs.setInt(1, questionId);
                        countPs.setInt(2, correctId);
                        
                        try (ResultSet countRs = countPs.executeQuery()) {
                            if (countRs.next()) {
                                return countRs.getInt(1);
                            }
                        }
                    }
                }
            }
        }
        return 0; // Default to first option if not found
    }
    
    /**
     * Get correct answer for a true/false question
     * @param questionId ID of the question
     * @return true if correct answer is "True", false otherwise
     * @throws SQLException if loading fails
     */
    private static boolean getCorrectAnswerForTrueFalse(int questionId) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT option_text FROM options WHERE question_id = ? AND is_correct = 1")) {
            
            ps.setInt(1, questionId);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String correctAnswer = rs.getString("option_text");
                    return correctAnswer.equalsIgnoreCase("True");
                }
            }
        }
        return false; // Default to false if not found
    }
    
    /**
     * Save quiz result to database
     * @param result QuizResult object to save
     */
    public static void saveQuizResult(QuizResult result) {
        if (currentUser == null) return;
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO quiz_results (user_id, quiz_id, score, completion_time) VALUES (?, ?, ?, ?)")) {
            
            ps.setInt(1, currentUser.getId());
            ps.setInt(2, result.getQuiz().getId());
            ps.setDouble(3, result.getScore());
            ps.setString(4, result.getCompletionTime());
            
            ps.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error saving quiz result: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Get quiz results for a specific user
     * @param userId ID of the user
     * @return ArrayList of QuizResult objects
     */
    public static ArrayList<QuizResult> getUserResults(int userId) {
        ArrayList<QuizResult> results = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT qr.*, q.title, q.category FROM quiz_results qr " +
                 "JOIN quizzes q ON qr.quiz_id = q.id " +
                 "WHERE qr.user_id = ? " +
                 "ORDER BY qr.completion_time DESC")) {
            
            ps.setInt(1, userId);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Quiz quiz = new Quiz(
                        rs.getInt("quiz_id"),
                        rs.getString("title"),
                        rs.getString("category"),
                        0 // Time limit not needed for result display
                    );
                    
                    QuizResult result = new QuizResult(
                        quiz,
                        rs.getDouble("score"),
                        rs.getString("completion_time")
                    );
                    
                    results.add(result);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user results: " + e.getMessage());
            e.printStackTrace();
        }
        
        return results;
    }
    
    /**
     * Get all users from database
     * @return ArrayList of User objects
     */
    public static ArrayList<User> getAllUsers() {
        ArrayList<User> userList = new ArrayList<>();
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM users ORDER BY username")) {
            
            while (rs.next()) {
                User user = new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("role")
                );
                userList.add(user);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all users: " + e.getMessage());
            e.printStackTrace();
        }
        
        return userList;
    }
    
    /**
     * Create a new quiz
     * @param title Title of the quiz
     * @param category Category of the quiz
     * @param timeLimit Time limit for the quiz in minutes
     * @return ID of the created quiz, -1 if creation fails
     * @throws SQLException if creation fails
     */
    public static int createQuiz(String title, String category, int timeLimit) throws SQLException {
        if (title == null || title.trim().isEmpty() || 
            category == null || category.trim().isEmpty() || 
            timeLimit <= 0) {
            return -1;
        }
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO quizzes (title, category, time_limit) VALUES (?, ?, ?)",
                 Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, title.trim());
            ps.setString(2, category.trim());
            ps.setInt(3, timeLimit);
            
            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return -1;
    }
    
    /**
     * Add a question to a quiz
     * @param quizId ID of the quiz
     * @param questionText Text of the question
     * @param questionType Type of the question (multiple_choice or true_false)
     * @param points Points for the question
     * @return ID of the created question, -1 if creation fails
     * @throws SQLException if creation fails
     */
    public static int addQuestion(int quizId, String questionText, String questionType, int points) throws SQLException {
        if (questionText == null || questionText.trim().isEmpty() || points <= 0) {
            return -1;
        }
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO questions (quiz_id, question_text, question_type, points) VALUES (?, ?, ?, ?)",
                 Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setInt(1, quizId);
            ps.setString(2, questionText.trim());
            ps.setString(3, questionType);
            ps.setInt(4, points);
            
            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return -1;
    }
    
    /**
     * Add an option to a question
     * @param questionId ID of the question
     * @param optionText Text of the option
     * @param isCorrect Whether this option is correct
     * @throws SQLException if creation fails
     */
    public static void addOption(int questionId, String optionText, boolean isCorrect) throws SQLException {
        if (optionText == null || optionText.trim().isEmpty()) {
            return;
        }
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO options (question_id, option_text, is_correct) VALUES (?, ?, ?)")) {
            
            ps.setInt(1, questionId);
            ps.setString(2, optionText.trim());
            ps.setBoolean(3, isCorrect);
            
            ps.executeUpdate();
        }
    }
    
    /**
     * Delete a quiz and all its questions/options
     * @param quizId ID of the quiz to delete
     * @return true if deletion successful, false otherwise
     */
    public static boolean deleteQuiz(int quizId) {
        try (Connection conn = getConnection()) {
            // Enable foreign key constraints
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
            
            // With ON DELETE CASCADE, we only need to delete the quiz
            // and all related records will be automatically deleted
            try (PreparedStatement ps = conn.prepareStatement(
                 "DELETE FROM quizzes WHERE id = ?")) {
                
                ps.setInt(1, quizId);
                return ps.executeUpdate() > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error deleting quiz: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Delete a specific question from a quiz
     * @param questionId ID of the question to delete
     * @return true if deletion successful, false otherwise
     */
    public static boolean deleteQuestion(int questionId) {
        try (Connection conn = getConnection()) {
            // Enable foreign key constraints
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
            
            // With ON DELETE CASCADE, we only need to delete the question
            // and all related options will be automatically deleted
            try (PreparedStatement ps = conn.prepareStatement(
                 "DELETE FROM questions WHERE id = ?")) {
                
                ps.setInt(1, questionId);
                return ps.executeUpdate() > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error deleting question: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Update a question
     * @param questionId ID of the question
     * @param questionText Updated question text
     * @param points Updated points
     * @return true if update successful, false otherwise
     */
    public static boolean updateQuestion(int questionId, String questionText, int points) {
        if (questionText == null || questionText.trim().isEmpty() || points <= 0) {
            return false;
        }
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE questions SET question_text = ?, points = ? WHERE id = ?")) {
            
            ps.setString(1, questionText.trim());
            ps.setInt(2, points);
            ps.setInt(3, questionId);
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating question: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

  
}