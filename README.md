# QuizApp - Desktop Quiz Application

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-07405E?style=for-the-badge&logo=sqlite&logoColor=white)
![Swing](https://img.shields.io/badge/Swing-007396?style=for-the-badge&logo=java&logoColor=white)

A comprehensive desktop quiz application built with Java Swing and SQLite, featuring secure exam proctoring capabilities and robust admin management tools.

## 📋 Table of Contents

- [Features](#features)
- [System Requirements](#system-requirements)
- [Installation](#installation)
- [Usage](#usage)
- [Project Structure](#project-structure)
- [Database Schema](#database-schema)
- [Security Features](#security-features)
- [Default Credentials](#default-credentials)
- [Contributing](#contributing)
- [License](#license)

## ✨ Features

### For Students
- **User Authentication**: Secure login/registration system
- **Quiz Taking Interface**: Clean, intuitive quiz-taking experience
- **Multiple Question Types**: 
  - Multiple Choice Questions
  - True/False Questions
- **Timer Functionality**: Countdown timer for timed quizzes
- **Results History**: View past quiz results and performance
- **Real-time Score Calculation**: Automatic scoring after quiz completion

### For Administrators
- **User Management**: 
  - Add, edit, and delete users
  - Role assignment (student/admin)
  - Password management
- **Quiz Management**:
  - Create new quizzes
  - Edit existing quizzes
  - Add/remove questions
  - Set time limits and categories
- **Results Management**:
  - View all quiz results
  - Advanced search and filtering
  - Export results to CSV
  - Print functionality
  - Delete individual results

### Security Features
- **Kiosk Mode**: Full-screen exam mode with restricted access
- **Focus Monitoring**: Detects when students try to leave the application
- **Warning System**: Three-strike system before automatic quiz termination
- **Security Logging**: All security violations are logged with timestamps
- **Keyboard Shortcuts Blocking**: Prevents Alt+Tab, Ctrl+W, Print Screen, etc.
- **Admin Password Protection**: Exit quiz requires admin authentication

## 🖥️ System Requirements

- **Java**: JDK 8 or higher
- **Operating System**: Windows, macOS, or Linux
- **RAM**: Minimum 2GB
- **Disk Space**: 50MB free space
- **Display**: 1024x768 resolution or higher

## 📦 Installation

### Prerequisites

1. Install Java JDK 8 or higher:
   - Download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://openjdk.org/)
   - Verify installation: `java -version`

2. Download SQLite JDBC Driver:
   - Download `sqlite-jdbc-3.x.x.jar` from [SQLite JDBC](https://github.com/xerial/sqlite-jdbc)
   - Place in your project's `lib` folder

### Setup Steps

1. **Clone the repository**:
   ```bash
   git clone https://github.com/yourusername/quizapp.git
   cd quizapp
   ```

2. **Compile the project**:
   ```bash
   javac -cp ".:lib/sqlite-jdbc-3.x.x.jar" src/*.java -d bin
   ```
   
   *On Windows, use semicolon (;) instead of colon:*
   ```bash
   javac -cp ".;lib/sqlite-jdbc-3.x.x.jar" src/*.java -d bin
   ```

3. **Run the application**:
   ```bash
   java -cp "bin:lib/sqlite-jdbc-3.x.x.jar" QuizApp
   ```

### Using Apache Ant (Alternative)

If you have Apache Ant installed:

```bash
ant compile
ant run
```

## 🚀 Usage

### First Launch

When you first run the application:

1. The database will be automatically created with sample data
2. Sample quizzes will be available:
   - Java Basics (Programming)
   - Basic Mathematics

### Login

Use the default credentials:

**Administrator:**
- Username: `admin`
- Password: `admin123`

**Student:**
- Username: `student`
- Password: `student123`

### Taking a Quiz (Student)

1. Log in with student credentials
2. Select a quiz from the available list
3. Click "Start" to begin
4. Answer questions one by one
5. The quiz runs in secure kiosk mode
6. View your results after completion
7. Check your quiz history anytime

### Managing Content (Admin)

#### User Management
1. Navigate to "User Management" tab
2. Add new users with roles (student/admin)
3. Edit user passwords and roles
4. Delete users as needed

#### Quiz Management
1. Go to "Quiz Management" tab
2. Create new quizzes with:
   - Title and category
   - Time limit (minutes)
   - Questions (Multiple Choice or True/False)
3. Edit existing quizzes
4. Delete outdated quizzes

#### Results Management
1. Open "Quiz Results" tab
2. View all quiz attempts
3. Search and filter results by:
   - Username
   - Quiz title
   - Score range
   - Date
4. Export results to CSV
5. Print or delete individual results

## 📁 Project Structure

```
quizapp/
├── src/
│   ├── QuizApp.java                    # Main application entry point
│   ├── Database.java                   # Database operations & SQLite integration
│   ├── User.java                       # User model
│   ├── Quiz.java                       # Quiz model
│   ├── Question.java                   # Abstract question class
│   ├── MultipleChoiceQuestion.java     # Multiple choice implementation
│   ├── TrueFalseQuestion.java          # True/false implementation
│   ├── QuizResult.java                 # Quiz result model
│   ├── LoginFrame.java                 # Login UI
│   ├── MainFrame.java                  # Student main UI
│   ├── QuizFrame.java                  # Quiz-taking UI with security
│   ├── AdminFrame.java                 # Admin panel
│   ├── UserManagementPanel.java        # User CRUD operations
│   ├── QuizManagementPanel.java        # Quiz CRUD operations
│   ├── ResultsPanel.java               # Results viewing & management
│   ├── UserDialogUtils.java            # User dialog utilities
│   ├── UserManagementConstants.java    # UI constants
│   ├── QuizDialogStyles.java           # Quiz dialog styling
│   ├── ResultsPanelComponents.java     # Results panel components
│   ├── ResultsPanelStyles.java         # Results panel styling
│   ├── ResultsDatabaseHelper.java      # Results database operations
│   └── ResultsExportHelper.java        # CSV export functionality
├── lib/
│   └── sqlite-jdbc-3.x.x.jar           # SQLite JDBC driver
├── build.xml                            # Ant build file
├── manifest.mf                          # JAR manifest
├── quizapp.db                           # SQLite database (auto-generated)
├── quiz_security_log.txt                # Security violation logs
└── README.md                            # This file
```

## 🗄️ Database Schema

### Tables

**users**
```sql
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    role TEXT NOT NULL
);
```

**quizzes**
```sql
CREATE TABLE quizzes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    category TEXT NOT NULL,
    time_limit INTEGER NOT NULL
);
```

**questions**
```sql
CREATE TABLE questions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    quiz_id INTEGER NOT NULL,
    question_text TEXT NOT NULL,
    question_type TEXT NOT NULL,
    points INTEGER NOT NULL,
    FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE
);
```

**options**
```sql
CREATE TABLE options (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    question_id INTEGER NOT NULL,
    option_text TEXT NOT NULL,
    is_correct BOOLEAN NOT NULL,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);
```

**quiz_results**
```sql
CREATE TABLE quiz_results (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    quiz_id INTEGER NOT NULL,
    score REAL NOT NULL,
    completion_time TEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE
);
```

## 🔒 Security Features

### Kiosk Mode
When a quiz starts, the application enters kiosk mode:
- Full-screen without window decorations
- Blocks common keyboard shortcuts:
  - `Alt+Tab` - Switch windows
  - `Ctrl+W` - Close window
  - `Ctrl+S` - Save
  - `Windows Key` - Start menu
  - `Alt+F4` - Close application
  - `Print Screen` - Screenshot
  - `Ctrl+Tab` - Switch tabs
  - `Escape` - Exit

### Warning System
1. **First Warning**: Dialog appears, attempt logged
2. **Second Warning**: Second dialog with count
3. **Third Warning**: Quiz terminates, score set to zero

### Security Logging
All violations are logged in `quiz_security_log.txt`:
```
2025-05-12 20:27:36 - KEY_COMBINATION - Attempt to leave quiz: Web dev - Warning #1
2025-05-12 20:27:42 - FOCUS_LOST - Attempt to leave quiz: Web dev - Warning #3
2025-05-12 20:27:42 - QUIZ TERMINATED: Web dev - Due to 3 security violations
```

### Focus Monitoring
- Checks window focus every second
- Triggers warning when focus is lost
- Audio alert plays (if `alert.wav` available)

### Admin Exit Protection
- Attempting to close quiz requires admin password
- Default password: `admin123`
- Failed attempts count toward violations

## 🔑 Default Credentials

### Admin Account
```
Username: admin
Password: admin123
Role: admin
```

### Student Account
```
Username: student
Password: student123
Role: student
```

**⚠️ Important**: Change these default passwords after first login!

## 🎨 UI Features

### Modern Design
- **Color Scheme**: Professional blue and gray tones
- **Typography**: Segoe UI font family
- **Responsive**: Adapts to different screen sizes
- **Hover Effects**: Interactive button feedback

### Advanced Search & Filter
- Search by username, quiz title, score, or date
- Real-time filtering as you type
- Score range filtering
- Date range filtering (advanced)
- Export filtered results to CSV

### Table Sorting
- Click column headers to sort
- Ascending/descending toggle
- Smart sorting (numeric for scores, text for names)

## 🔧 Configuration

### Minimum Username/Password Length
Edit `UserManagementConstants.java`:
```java
public static final int MIN_USERNAME_LENGTH = 3;
public static final int MAX_USERNAME_LENGTH = 20;
public static final int MIN_PASSWORD_LENGTH = 6;
```

### Quiz Time Limits
Edit when creating quiz or modify in `QuizManagementPanel.java`:
```java
JSpinner timeLimitSpinner = new JSpinner(
    new SpinnerNumberModel(10, 1, 60, 1)  // default, min, max, step
);
```

### Security Warning Limit
Edit `QuizFrame.java`:
```java
if (warningCount >= 3) {  // Change this number
    forceEndQuiz();
}
```

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

### Coding Standards
- Follow Java naming conventions
- Add JavaDoc comments for public methods
- Write clean, readable code
- Test thoroughly before submitting
- Update README if adding new features

## 📝 Future Enhancements

- [ ] Image support in questions
- [ ] Essay-type questions with manual grading
- [ ] Question bank management
- [ ] Statistical analysis and charts
- [ ] Multi-language support (i18n)
- [ ] Dark mode theme
- [ ] Database encryption
- [ ] Cloud backup integration
- [ ] Email notifications for results
- [ ] Randomize question order
- [ ] Question pool per quiz
- [ ] Partial credit scoring
- [ ] Mobile app version
- [ ] Web-based version
- [ ] LMS integration (Moodle, Canvas)

## 🐛 Known Issues

1. **Alert Sound**: May not work if `alert.wav` file is missing from project root
2. **Windows Key**: Cannot be fully disabled on some Windows systems
3. **Multi-Monitor**: Full-screen mode uses primary monitor only
4. **High DPI**: UI scaling may not be perfect on 4K displays
5. **macOS**: Some keyboard shortcuts cannot be blocked due to OS restrictions

### Workarounds

**Alert Sound**: Create a simple WAV file or disable sound in `QuizFrame.java`
```java
// Comment out these lines:
// playAlertSound();
```

**Windows Key**: Use third-party tools like AutoHotkey for complete blocking

## 📄 License

This project is licensed under the MIT License - see below:

```
MIT License

Copyright (c) 2025 QuizApp Contributors

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## 👥 Authors

- **M.Rizal Basri**  - [mrizalbasri](https://github.com/mrizalbasri)

## 🙏 Acknowledgments

- SQLite team for the excellent embedded database
- Java Swing documentation and community
- Stack Overflow community for problem-solving
- All contributors who helped improve this project



## 📊 Statistics

- **Lines of Code**: ~3,500+
- **Classes**: 25+
- **Database Tables**: 5
- **Supported Question Types**: 2 (extendable)

## 🔄 Version History

### v1.0.0 (Current)
- Initial release
- Basic quiz functionality
- User and admin management
- Security features with kiosk mode
- Results management and export

---

**Made with ☕ using Java Swing**
