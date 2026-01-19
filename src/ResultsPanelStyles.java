import java.awt.Color;
import java.awt.Font;

/**
 * Centralized styles for ResultsPanel components
 */
public class ResultsPanelStyles {
    // Color palette
    public static final Color HEADER_COLOR = new Color(44, 62, 80);
    public static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    public static final Color BUTTON_COLOR = new Color(52, 152, 219);
    public static final Color ACCENT_COLOR = new Color(41, 128, 185);
    public static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    public static final Color ERROR_COLOR = new Color(231, 76, 60);
    public static final Color SECONDARY_COLOR = new Color(149, 165, 166);

    // Font definitions
    public static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font REGULAR_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);

    // Search type constants
    public static final String SEARCH_ALL = "All Fields";
    public static final String SEARCH_USERNAME = "Username";
    public static final String SEARCH_QUIZ = "Quiz Title";
    public static final String SEARCH_SCORE = "Score";
    public static final String SEARCH_DATE = "Date";
}