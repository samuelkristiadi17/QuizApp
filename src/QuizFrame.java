import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.awt.GraphicsEnvironment;
import java.awt.GraphicsDevice;
import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

// QuizFrame - the screen for taking a quiz with enhanced security features
public class QuizFrame extends JFrame {
    private Quiz quiz;
    private ArrayList<Question> questions;
    private int currentQuestionIndex;
    private int score;
    private String[] userAnswers;
    private Timer timer;
    private int timeRemaining;
    private JLabel timerLabel;
    private JPanel questionPanel;
    private JLabel questionNumberLabel;
    private String currentAnswer;
    
    // New variables for security
    private Timer focusCheckTimer;
    private int warningCount = 0;
    private Clip alertSound;
    private boolean quizStarted = false; // Flag untuk menandakan apakah ujian sudah dimulai
    
    
    public QuizFrame(Quiz quiz) {
        this.quiz = quiz;
        this.questions = quiz.getQuestions();
        this.currentQuestionIndex = 0;
        this.score = 0;
        this.userAnswers = new String[questions.size()];
        this.timeRemaining = quiz.getTimeLimit() * 60; // Convert to seconds
        this.currentAnswer = null;
        
        setTitle("QuizApp - " + quiz.getTitle());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        
        // Initialize alert sound
        initializeAlertSound();
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                // Hanya tampilkan konfirmasi keluar jika ujian sudah dimulai
                if (quizStarted) {
                    confirmExit();
                } else {
                    // Jika ujian belum dimulai, izinkan keluar biasa
                    dispose();
                }
            }
            
            @Override
            public void windowLostFocus(WindowEvent e) {
                // Hanya panggil handleLostFocus jika ujian sudah dimulai
                if (quizStarted) {
                    handleLostFocus();
                }
            }
        });
        
        // Create the panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Timer panel at the top
        JPanel timerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        timerLabel = new JLabel(formatTime(timeRemaining));
        timerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        timerPanel.add(timerLabel);
        mainPanel.add(timerPanel, BorderLayout.NORTH);
        
        // Question panel in the center
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        
        questionNumberLabel = new JLabel("Question " + (currentQuestionIndex + 1) + " of " + questions.size());
        questionNumberLabel.setFont(new Font("Arial", Font.BOLD, 14));
        questionNumberLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(questionNumberLabel);
        centerPanel.add(Box.createVerticalStrut(20));
        
        questionPanel = new JPanel();
        questionPanel.setLayout(new BoxLayout(questionPanel, BoxLayout.Y_AXIS));
        centerPanel.add(questionPanel);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Navigation panel at the bottom
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton nextButton = new JButton("Next");
        nextButton.addActionListener(e -> nextQuestion());
        navPanel.add(nextButton);
        
        mainPanel.add(navPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Start the timer
        timer = new Timer(1000, e -> updateTimer());
        timer.start();
        
        // Start focus check timer
        startFocusCheckTimer();
        
        // Display the first question
        displayQuestion();
        
        // Aktifkan mode kiosk secara otomatis
        enableKioskMode();

        // Setel flag quizStarted setelah semua persiapan selesai
        // Tambahkan sedikit delay untuk memastikan semua komponen siap
        SwingUtilities.invokeLater(() -> {
            quizStarted = true;
        });
    }
    
    // Initialize alert sound
    private void initializeAlertSound() {
        try {
            File soundFile = new File("alert.wav"); // Make sure this file exists in your project directory
            
            // If the file doesn't exist, we won't use sound alerts
            if (!soundFile.exists()) {
                System.out.println("Alert sound file not found: " + soundFile.getAbsolutePath());
                return;
            }
            
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(soundFile);
            alertSound = AudioSystem.getClip();
            alertSound.open(audioInputStream);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Error loading alert sound: " + e.getMessage());
        }
    }
    
    // Play alert sound
    private void playAlertSound() {
        if (alertSound != null) {
            if (alertSound.isRunning()) {
                alertSound.stop();
            }
            alertSound.setFramePosition(0);
            alertSound.start();
        }
    }
    
    // Start timer to check if window is focused
    private void startFocusCheckTimer() {
        focusCheckTimer = new Timer(1000, e -> {
            // Hanya lakukan pengecekan fokus jika ujian sudah dimulai
            if (quizStarted && !this.isFocused()) {
                handleLostFocus();
            }
        });
        focusCheckTimer.start();
    }
    
    // Handle when window loses focus
    private void handleLostFocus() {
        playAlertSound();
        warningCount++;
        
        // Request focus back
        this.requestFocus();
        this.toFront();
        
        // Check if warning limit has been reached
        if (warningCount >= 3) {
            // Log the final attempt
            logWarningAttempt();
            
            // Show final warning
            JOptionPane.showMessageDialog(this, 
                "PERINGATAN TERAKHIR!\n\n" +
                "Anda telah mencoba keluar dari aplikasi ujian sebanyak " + warningCount + " kali.\n" +
                "Batas percobaan telah tercapai. Ujian akan dihentikan dan nilai Anda akan disimpan.",
                "PELANGGARAN KEAMANAN", JOptionPane.ERROR_MESSAGE);
            
            // Force end the quiz with zero score or current score
            forceEndQuiz();
            return;
        }
        
        // Show warning message
        JDialog warningDialog = new JDialog(this, "PERINGATAN!", true);
        warningDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        warningDialog.setSize(400, 150);
        warningDialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        String message = "<html><div style='text-align: center;'><b>PERINGATAN!</b><br>Ini adalah peringatan ke-" + 
                warningCount + " dari 3.<br>Dilarang keluar dari aplikasi ujian!<br>" + 
                "Jika mencoba keluar sebanyak 3 kali, ujian akan dihentikan.</div></html>";
        
        JLabel warningLabel = new JLabel(message);
        warningLabel.setForeground(Color.RED);
        warningLabel.setFont(new Font("Arial", Font.BOLD, 14));
        warningLabel.setHorizontalAlignment(JLabel.CENTER);
        panel.add(warningLabel, BorderLayout.CENTER);
        
        JButton okButton = new JButton("Kembali ke Ujian");
        okButton.addActionListener(ev -> warningDialog.dispose());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(okButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        warningDialog.add(panel);
        warningDialog.setVisible(true);
        
        // Log the attempt
        logWarningAttempt();
    }
    
    // Log warning attempts to a file or database
    private void logWarningAttempt() {
        try {
            // Get current date and time
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String timestamp = dateFormat.format(new java.util.Date());
            
            // Create a log entry
            String logEntry = timestamp + " - Attempt to leave quiz: " + quiz.getTitle() + 
                    " - Warning #" + warningCount + "\n";
            
            // Write to a log file (you might want to implement a proper logging system)
            java.io.FileWriter fw = new java.io.FileWriter("quiz_security_log.txt", true);
            fw.write(logEntry);
            fw.close();
            
            // You could also log to the database if you have a method for that
            // Database.logSecurityEvent(timestamp, "Attempt to leave quiz", quiz.getTitle(), warningCount);
            
            // If this is the last warning, log that the quiz was terminated
            if (warningCount >= 3) {
                logEntry = timestamp + " - QUIZ TERMINATED: " + quiz.getTitle() + 
                        " - Due to " + warningCount + " security violations\n";
                fw = new java.io.FileWriter("quiz_security_log.txt", true);
                fw.write(logEntry);
                fw.close();
                
                // You could also log to the database
                // Database.logSecurityEvent(timestamp, "QUIZ TERMINATED", quiz.getTitle(), warningCount);
            }
            
        } catch (IOException e) {
            System.err.println("Error writing to security log: " + e.getMessage());
        }
    }
    
    // Force end the quiz after 3 warnings
    private void forceEndQuiz() {
        timer.stop();
        
        // Clean up resources
        if (focusCheckTimer != null) {
            focusCheckTimer.stop();
        }
        
        if (alertSound != null) {
            alertSound.close();
        }
        
        // Nonaktifkan mode kiosk sebelum menampilkan hasil
        disableKioskMode();
        
        // Calculate results - optionally penalize for security violations
        int totalPoints = quiz.getTotalPoints();
        
        // Option 1: Keep current score
        // double percentage = (double) score / totalPoints * 100;
        
        // Option 2: Set score to zero as penalty
        score = 0;
        double percentage = 0.0;
        
        // Create and save the result with security violation note
        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm");
        String date = dateFormat.format(new java.util.Date());
        QuizResult result = new QuizResult(quiz, score, date);
        
        // If possible, add a note about security violation to the result
        // result.setNote("Terminated due to security violations");
        
        Database.saveQuizResult(result);
        
        // Show results
        String message = String.format("Quiz Terminated Due to Security Violations!\n\n" +
                                     "Score: %d/%d\nPercentage: %.1f%%\n\n" +
                                     "Peringatan: Anda telah 3 kali mencoba keluar dari ujian.\n" +
                                     "Pelanggaran ini telah dicatat dalam sistem.", 
                                     score, totalPoints, percentage);
        JOptionPane.showMessageDialog(this, message, "Quiz Terminated", JOptionPane.ERROR_MESSAGE);
        
        // Return to main menu
        MainFrame mainFrame = new MainFrame();
        mainFrame.setVisible(true);
        dispose();
    }
    
    // Metode untuk mengaktifkan mode kiosk
    private void enableKioskMode() {
        try {
            // Mengatur jendela menjadi full screen
            setUndecorated(true); // Menghilangkan title bar dan border
            
            // Set full screen dengan GraphicsDevice
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice gd = ge.getDefaultScreenDevice();
            if (gd.isFullScreenSupported()) {
                gd.setFullScreenWindow(this);
            } else {
                // Alternatif jika full screen tidak didukung
                setExtendedState(JFrame.MAXIMIZED_BOTH);
            }
            
            // Tampilkan pesan peringatan di awal ujian
            JOptionPane.showMessageDialog(this,
                "PERHATIAN!\n\n" +
                "Aplikasi ini berjalan dalam mode ujian yang aman.\n" +
                "Percobaan untuk keluar dari aplikasi akan memicu peringatan.\n" +
                "Setelah 3 kali percobaan keluar, ujian akan otomatis dihentikan.\n\n" +
                "Silakan tetap di aplikasi ini hingga ujian selesai.",
                "Mode Ujian Aktif", JOptionPane.WARNING_MESSAGE);
            
            // Menangkap semua key events global
            KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(new KeyEventDispatcher() {
                @Override
                public boolean dispatchKeyEvent(KeyEvent e) {
                    // Menonaktifkan kombinasi tombol yang umum digunakan untuk keluar
                    if ((e.getKeyCode() == KeyEvent.VK_TAB && e.isAltDown()) ||   // Alt+Tab
                        (e.getKeyCode() == KeyEvent.VK_ESCAPE) ||                 // Esc
                        (e.getKeyCode() == KeyEvent.VK_WINDOWS) ||                // Win key
                        (e.getKeyCode() == KeyEvent.VK_F4 && e.isAltDown()) ||    // Alt+F4
                        (e.getKeyCode() == KeyEvent.VK_S && e.isControlDown()) || // Ctrl+S
                        (e.getKeyCode() == KeyEvent.VK_PRINTSCREEN) ||            // Print Screen
                        (e.getKeyCode() == KeyEvent.VK_W && e.isControlDown()) || // Ctrl+W
                        (e.getKeyCode() == KeyEvent.VK_TAB && e.isControlDown())  // Ctrl+Tab
                       ) {
                        
                        // Bunyikan alarm dan tampilkan peringatan
                        handleLostFocus();
                        return true; // Konsumsi event (tidak diproses lebih lanjut)
                    }
                    return false; // Biarkan event lain diproses normal
                }
            });
            
            // Disable Windows key using native JNA library if available
            // Note: This requires additional dependencies and may not work on all systems
            try {
                // You can add JNA library code here if available
            } catch (Exception e) {
                System.err.println("Failed to disable Windows key: " + e.getMessage());
            }
            
        } catch (Exception e) {
            // Jika terjadi error saat mengaktifkan mode kiosk, lanjutkan tanpa mode kiosk
            System.err.println("Error mengaktifkan mode kiosk: " + e.getMessage());
            setUndecorated(false);
            setExtendedState(JFrame.NORMAL);
        }
    }
    
    // Metode untuk menonaktifkan mode kiosk
    private void disableKioskMode() {
        try {
            // Stop all security timers
            if (focusCheckTimer != null) {
                focusCheckTimer.stop();
            }
            
            // Kembalikan jendela ke normal
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice gd = ge.getDefaultScreenDevice();
            gd.setFullScreenWindow(null);
            
            setUndecorated(false);
            setExtendedState(JFrame.NORMAL);
            setLocationRelativeTo(null);
            
            // KeyEventDispatcher otomatis dihapus ketika frame ditutup
        } catch (Exception e) {
            System.err.println("Error menonaktifkan mode kiosk: " + e.getMessage());
        }
    }
    
    private void displayQuestion() {
        questionPanel.removeAll();
        Question question = questions.get(currentQuestionIndex);
        
        ActionListener answerListener = e -> {
            currentAnswer = e.getActionCommand();
        };
        
        JPanel panel = question.createQuestionPanel(answerListener);
        questionPanel.add(panel);
        
        questionPanel.revalidate();
        questionPanel.repaint();
    }
    
    private void nextQuestion() {
        // Save the current answer
        if (currentAnswer != null) {
            userAnswers[currentQuestionIndex] = currentAnswer;
            
            // Check if answer is correct
            if (questions.get(currentQuestionIndex).checkAnswer(currentAnswer)) {
                score += questions.get(currentQuestionIndex).getPoints();
            }
        }
        
        // Move to the next question or finish
        currentQuestionIndex++;
        currentAnswer = null;
        
        if (currentQuestionIndex < questions.size()) {
            questionNumberLabel.setText("Question " + (currentQuestionIndex + 1) + " of " + questions.size());
            displayQuestion();
        } else {
            finishQuiz();
        }
    }
    
    private void updateTimer() {
        timeRemaining--;
        timerLabel.setText(formatTime(timeRemaining));
        
        if (timeRemaining <= 0) {
            timer.stop();
            JOptionPane.showMessageDialog(this, "Time's up!", "Quiz Ended", JOptionPane.INFORMATION_MESSAGE);
            finishQuiz();
        }
    }
    
    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return String.format("Time: %02d:%02d", minutes, secs);
    }
    
    private void finishQuiz() {
        timer.stop();
        
        // Clean up resources
        if (focusCheckTimer != null) {
            focusCheckTimer.stop();
        }
        
        if (alertSound != null) {
            alertSound.close();
        }
        
        // Nonaktifkan mode kiosk sebelum menampilkan hasil
        disableKioskMode();
        
        // Calculate results
        int totalPoints = quiz.getTotalPoints();
        double percentage = (double) score / totalPoints * 100;
        
        // Create and save the result
        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm");
        String date = dateFormat.format(new java.util.Date());
        QuizResult result = new QuizResult(quiz, score, date);
        Database.saveQuizResult(result);
        
        // Show results
        String message = String.format("Quiz Completed!\n\nScore: %d/%d\nPercentage: %.1f%%", 
                                     score, totalPoints, percentage);
        JOptionPane.showMessageDialog(this, message, "Quiz Results", JOptionPane.INFORMATION_MESSAGE);
        
        // Return to main menu
        MainFrame mainFrame = new MainFrame();
        mainFrame.setVisible(true);
        dispose();
    }
    
    private void confirmExit() {
        // Tambah warningCount untuk percobaan keluar lewat X atau Alt+F4
        // Hanya jika ujian sudah dimulai
        if (quizStarted) {
            warningCount++;
        }
        
        if (warningCount >= 3) {
            // Log the final attempt
            logWarningAttempt();
            
            // Show final warning
            JOptionPane.showMessageDialog(this, 
                "PERINGATAN TERAKHIR!\n\n" +
                "Anda telah mencoba keluar dari aplikasi ujian sebanyak " + warningCount + " kali.\n" +
                "Batas percobaan telah tercapai. Ujian akan dihentikan dan nilai Anda akan disimpan.",
                "PELANGGARAN KEAMANAN", JOptionPane.ERROR_MESSAGE);
            
            // Force end the quiz
            forceEndQuiz();
            return;
        }
        
        // Tampilkan dialog password admin untuk keluar
        JPasswordField passwordField = new JPasswordField();
        int option = JOptionPane.showConfirmDialog(this, passwordField, 
                "Masukkan password admin untuk keluar:", JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            // Verifikasi password (ganti dengan password yang benar)
            String password = new String(passwordField.getPassword());
            if ("admin123".equals(password)) { // Ganti dengan password admin yang lebih aman
                timer.stop();
                disableKioskMode();
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Password salah!\nPeringatan ke-" + warningCount + " dari 3.\n" +
                    "Jika mencoba keluar sebanyak 3 kali, ujian akan dihentikan.", 
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
                
                // Log failed exit attempt
                logWarningAttempt();
            }
        } else {
            // User canceled, still show warning
            JOptionPane.showMessageDialog(this, 
                "Ini adalah peringatan ke-" + warningCount + " dari 3.\n" +
                "Dilarang keluar dari aplikasi ujian!\n" +
                "Jika mencoba keluar sebanyak 3 kali, ujian akan dihentikan.", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            
            // Log the attempt
            logWarningAttempt();
        }
    }
    
    // Clean up resources when frame is closed
    @Override
    public void dispose() {
        if (timer != null) {
            timer.stop();
        }
        if (focusCheckTimer != null) {
            focusCheckTimer.stop();
        }
        if (alertSound != null) {
            alertSound.close();
        }
        super.dispose();
    }
}