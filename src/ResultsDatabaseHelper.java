import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Helper class for database operations related to quiz results
 */
public class ResultsDatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:quizapp.db";

    /**
     * Load all quiz results from the database
     * @return List of quiz results as Object arrays
     */
    public static List<Object[]> loadAllResults() {
        List<Object[]> results = new ArrayList<>();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DriverManager.getConnection(DB_URL);
            stmt = conn.createStatement();
            
            String sql = "SELECT u.username, q.title, qr.score, qr.completion_time " +
                         "FROM quiz_results qr " +
                         "JOIN users u ON qr.user_id = u.id " +
                         "JOIN quizzes q ON qr.quiz_id = q.id " +
                         "ORDER BY qr.completion_time DESC";
            
            rs = stmt.executeQuery(sql);
            
            while (rs != null && rs.next()) {
                String username = rs.getString("username");
                String quizTitle = rs.getString("title");
                double score = rs.getDouble("score");
                String date = rs.getString("completion_time");
                
                results.add(new Object[]{username, quizTitle, score, date});
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading results", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
        
        return results;
    }

    /**
     * Load results for a specific user
     * @param userId The ID of the user
     * @return List of quiz results for the user
     */
    public static List<Object[]> loadResultsForUser(int userId) {
        List<Object[]> results = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DriverManager.getConnection(DB_URL);
            
            String sql = "SELECT u.username, q.title, qr.score, qr.completion_time " +
                         "FROM quiz_results qr " +
                         "JOIN quizzes q ON qr.quiz_id = q.id " +
                         "JOIN users u ON qr.user_id = u.id " +
                         "WHERE qr.user_id = ? " +
                         "ORDER BY qr.completion_time DESC";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            
            rs = pstmt.executeQuery();
            
            while (rs != null && rs.next()) {
                String username = rs.getString("username");
                String quizTitle = rs.getString("title");
                double score = rs.getDouble("score");
                String date = rs.getString("completion_time");
                
                results.add(new Object[]{username, quizTitle, score, date});
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading results for user", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
        
        return results;
    }

    /**
     * Get a user ID by username
     * @param username The username to look up
     * @return The user ID or -1 if not found
     */
    public static int getUserIdByUsername(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int userId = -1;
        
        try {
            conn = DriverManager.getConnection(DB_URL);
            
            String sql = "SELECT id FROM users WHERE username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            
            rs = pstmt.executeQuery();
            
            if (rs != null && rs.next()) {
                userId = rs.getInt("id");
            }
        } catch (SQLException e) {
            showErrorDialog("Error getting user ID", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
        
        return userId;
    }

    /**
     * Get a quiz ID by title
     * @param title The quiz title
     * @return The quiz ID or -1 if not found
     */
    public static int getQuizIdByTitle(String title) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int quizId = -1;
        
        try {
            conn = DriverManager.getConnection(DB_URL);
            
            String sql = "SELECT id FROM quizzes WHERE title = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, title);
            
            rs = pstmt.executeQuery();
            
            if (rs != null && rs.next()) {
                quizId = rs.getInt("id");
            }
        } catch (SQLException e) {
            showErrorDialog("Error getting quiz ID", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
        
        return quizId;
    }

    /**
     * Delete a specific quiz result
     * @param username Username of the result
     * @param quizTitle Title of the quiz
     * @return true if deletion was successful, false otherwise
     */
    public static boolean deleteResult(String username, String quizTitle) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DriverManager.getConnection(DB_URL);
            
            // First get the user and quiz IDs
            int userId = getUserIdByUsername(username);
            int quizId = getQuizIdByTitle(quizTitle);
            
            if (userId > 0 && quizId > 0) {
                String sql = "DELETE FROM quiz_results WHERE user_id = ? AND quiz_id = ?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, userId);
                pstmt.setInt(2, quizId);
                
                int rowsAffected = pstmt.executeUpdate();
                
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            showErrorDialog("Error deleting result", e);
        } finally {
            closeResources(conn, pstmt, null);
        }
        
        return false;
    }

    /**
     * Close database resources safely
     */
    private static void closeResources(Connection conn, Statement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Show an error dialog with exception details
     */
    private static void showErrorDialog(String message, Exception ex) {
        JOptionPane.showMessageDialog(null,
            message + ":\n" + ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
}