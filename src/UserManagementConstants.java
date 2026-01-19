import java.awt.Color;
import java.awt.Font;

/**
 * Constants for User Management Panel styling and configuration
 */
public class UserManagementConstants {
    // Color Palette
    public static final Color HEADER_COLOR = new Color(44, 62, 80);
    public static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    public static final Color BUTTON_COLOR_PRIMARY = new Color(52, 152, 219);
    public static final Color BUTTON_COLOR_SUCCESS = new Color(46, 204, 113);
    public static final Color BUTTON_COLOR_DANGER = new Color(231, 76, 60);
    public static final Color BUTTON_COLOR_EDIT = new Color(66, 139, 202);
    
    // Fonts
    public static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font REGULAR_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 12);
    
    // Roles
    public static final String[] USER_ROLES = {"student", "admin"};
    
    // Validation Constants
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 20;
    public static final int MIN_PASSWORD_LENGTH = 6;
}