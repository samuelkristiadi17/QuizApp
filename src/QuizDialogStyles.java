import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Centralized styles and utility methods for quiz-related dialogs
 */
public class QuizDialogStyles {
    // Consistent dialog styling methods
    public static void styleDialog(JDialog dialog) {
        dialog.getContentPane().setBackground(ResultsPanelStyles.BACKGROUND_COLOR);
        dialog.setFont(ResultsPanelStyles.REGULAR_FONT);
    }
    
    // Create a styled text field
    public static JTextField createStyledTextField() {
        JTextField textField = new JTextField();
        textField.setFont(ResultsPanelStyles.REGULAR_FONT);
        textField.setBorder(createCompoundBorder());
        return textField;
    }
    
    // Create a styled text area
    public static JTextArea createStyledTextArea() {
        JTextArea textArea = new JTextArea();
        textArea.setFont(ResultsPanelStyles.REGULAR_FONT);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setBorder(createCompoundBorder());
        return textArea;
    }
    
    // Create a styled spinner
    public static JSpinner createStyledSpinner(SpinnerModel model) {
        JSpinner spinner = new JSpinner(model);
        spinner.setFont(ResultsPanelStyles.REGULAR_FONT);
        return spinner;
    }
    
    // Create a styled label
    public static JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(ResultsPanelStyles.REGULAR_FONT);
        return label;
    }
    
    // Create a compound border for input components
    private static Border createCompoundBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ResultsPanelStyles.SECONDARY_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        );
    }
    
    // Create a styled button
    public static JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(ResultsPanelStyles.BUTTON_FONT);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        return button;
    }
    
    // Show a styled confirmation dialog
    public static int showConfirmDialog(Component parent, String message, String title) {
        UIManager.put("OptionPane.background", ResultsPanelStyles.BACKGROUND_COLOR);
        UIManager.put("Panel.background", ResultsPanelStyles.BACKGROUND_COLOR);
        UIManager.put("OptionPane.messageFont", ResultsPanelStyles.REGULAR_FONT);
        UIManager.put("OptionPane.buttonFont", ResultsPanelStyles.BUTTON_FONT);
        
        return JOptionPane.showConfirmDialog(
            parent, 
            message, 
            title, 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.QUESTION_MESSAGE
        );
    }
    
    // Show a styled error dialog
    public static void showErrorDialog(Component parent, String message) {
        UIManager.put("OptionPane.background", ResultsPanelStyles.BACKGROUND_COLOR);
        UIManager.put("Panel.background", ResultsPanelStyles.BACKGROUND_COLOR);
        UIManager.put("OptionPane.messageFont", ResultsPanelStyles.REGULAR_FONT);
        
        JOptionPane.showMessageDialog(
            parent, 
            message, 
            "Error", 
            JOptionPane.ERROR_MESSAGE
        );
    }
    
    // Show a styled success dialog
    public static void showSuccessDialog(Component parent, String message) {
        UIManager.put("OptionPane.background", ResultsPanelStyles.BACKGROUND_COLOR);
        UIManager.put("Panel.background", ResultsPanelStyles.BACKGROUND_COLOR);
        UIManager.put("OptionPane.messageFont", ResultsPanelStyles.REGULAR_FONT);
        
        JOptionPane.showMessageDialog(
            parent, 
            message, 
            "Success", 
            JOptionPane.INFORMATION_MESSAGE
        );
    }
}