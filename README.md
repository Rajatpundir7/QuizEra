<p align="center">
  <img src="https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17+"/>
  <img src="https://img.shields.io/badge/JavaFX-17-3776AB?style=for-the-badge&logo=java&logoColor=white" alt="JavaFX 17"/>
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL 8"/>
  <img src="https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white" alt="Maven"/>
  <img src="https://img.shields.io/badge/BCrypt-Security-2C2D72?style=for-the-badge&logo=letsencrypt&logoColor=white" alt="BCrypt"/>
  <img src="https://img.shields.io/badge/License-MIT-green?style=for-the-badge" alt="License"/>
</p>

<h1 align="center">🧠 QuizEra</h1>

<p align="center">
  <b>A feature-rich, full-stack desktop quiz application with secure authentication, real-time scoring, and an interactive JavaFX GUI.</b>
</p>

<p align="center">
  <a href="#-features">Features</a> •
  <a href="#-tech-stack">Tech Stack</a> •
  <a href="#-architecture">Architecture</a> •
  <a href="#-database-schema">Database</a> •
  <a href="#-getting-started">Getting Started</a> •
  <a href="#-screenshots">Screenshots</a> •
  <a href="#-project-structure">Structure</a> •
  <a href="#-roadmap">Roadmap</a> •
  <a href="#-contributing">Contributing</a>
</p>

---

## 📌 About

**QuizEra** is a Java-based interactive quiz platform that allows users to register, log in securely, and take timed quizzes across multiple categories. Built with a focus on clean architecture, secure authentication, and an engaging user experience — it demonstrates mastery of **Java 17**, **JavaFX**, **MySQL**, **JDBC**, and the **DAO design pattern**.

> 💡 Perfect for learning full-stack Java development with real-world design patterns.

---

## ✨ Features

| Category | Feature | Details |
|:---:|---|---|
| 🔐 | **Secure Authentication** | User registration & login with **BCrypt** password hashing (workload factor 12) |
| 📝 | **Multiple Quiz Categories** | General Knowledge, Computer Science, World Geography — with 5 questions each |
| ⚡ | **Real-Time Scoring** | Instant score calculation after quiz completion |
| 🎨 | **JavaFX GUI** | Beautiful tabbed interface with custom color scheme and 5+ interactive screens |
| 💾 | **MySQL Backend** | Persistent data storage with auto-initialization and transaction handling |
| 🏗️ | **DAO Pattern** | Clean separation of concerns — 4 Models + 4 DAOs |
| 🌱 | **Auto Seeding** | Database auto-populates with sample quizzes on first launch |
| 🖥️ | **Dual Interface** | Both GUI (JavaFX) and CLI (Console) modes available |
| 👤 | **User Profiles** | View profile details (username, email) after login |
| 📊 | **Result Tracking** | Quiz results saved with timestamps for history tracking |
| ✅ | **Input Validation** | All models enforce strict validation on fields |
| 🧪 | **Unit Tests** | DAO layer tested with dedicated test classes |

---

## 🛠️ Tech Stack

```
┌─────────────────────────────────────────────────────┐
│                    QuizEra Stack                     │
├──────────────┬──────────────────────────────────────┤
│ Language     │ Java 17+                             │
│ UI Framework │ JavaFX 17 (FXML + Controls)          │
│ Database     │ MySQL 8.0                            │
│ Connectivity │ JDBC (mysql-connector-j)             │
│ Security     │ BCrypt (jBCrypt)                     │
│ Build Tool   │ Maven                                │
│ Architecture │ DAO (Data Access Object) Pattern     │
│ Testing      │ JUnit (DAO Unit Tests)               │
└──────────────┴──────────────────────────────────────┘
```

---

## 🏗️ Architecture

QuizEra follows a **3-layer architecture** with clean separation of concerns:

```
┌─────────────────────────────────────────────────┐
│              Presentation Layer                  │
│  ┌───────────────┐    ┌──────────────────────┐  │
│  │  QuizAppGUI   │    │     MainMenu         │  │
│  │  (JavaFX)     │    │     (Console)        │  │
│  └───────┬───────┘    └──────────┬───────────┘  │
├──────────┼───────────────────────┼──────────────┤
│          │    Business Layer     │               │
│          ▼                       ▼               │
│  ┌───────────────┐    ┌──────────────────────┐  │
│  │  QuizManager  │    │   PasswordUtil       │  │
│  │               │    │   (BCrypt)           │  │
│  └───────┬───────┘    └──────────────────────┘  │
├──────────┼──────────────────────────────────────┤
│          │      Data Access Layer (DAO)          │
│          ▼                                       │
│  ┌────────────┐ ┌──────────┐ ┌───────────────┐  │
│  │  UserDAO   │ │ QuizDAO  │ │ QuestionsDAO  │  │
│  ├────────────┤ ├──────────┤ ├───────────────┤  │
│  │ ResultDAO  │ │          │ │               │  │
│  └─────┬──────┘ └────┬─────┘ └──────┬────────┘  │
├────────┼─────────────┼──────────────┼───────────┤
│        ▼             ▼              ▼            │
│  ┌───────────────────────────────────────────┐   │
│  │  DatabaseConnection / DatabaseInitializer │   │
│  │              MySQL 8.0                    │   │
│  └───────────────────────────────────────────┘   │
└─────────────────────────────────────────────────┘
```

---

## 🗄️ Database Schema

```sql
┌──────────────────────────┐     ┌──────────────────────────┐
│         users            │     │         quizzes           │
├──────────────────────────┤     ├──────────────────────────┤
│ id        INT PK AUTO    │     │ id        INT PK AUTO    │
│ username  VARCHAR(50)    │     │ title     VARCHAR(100)   │
│ email     VARCHAR(100)   │     │ description TEXT         │
│ password  VARCHAR(255)   │     └──────────┬───────────────┘
└──────────┬───────────────┘                │
           │                                │
           │     ┌──────────────────────────┐│
           │     │       questions          ││
           │     ├──────────────────────────┤│
           │     │ id             INT PK    ││
           │     │ quiz_id        INT FK ───┘│
           │     │ question_text  TEXT       │
           │     │ option_a       VARCHAR    │
           │     │ option_b       VARCHAR    │
           │     │ option_c       VARCHAR    │
           │     │ option_d       VARCHAR    │
           │     │ correct_option CHAR(1)   │
           │     └──────────────────────────┘
           │
           │     ┌──────────────────────────┐
           │     │        results           │
           │     ├──────────────────────────┤
           └────►│ id           INT PK      │
                 │ user_id      INT FK      │
                 │ quiz_id      INT FK      │
                 │ score        INT         │
                 │ attempt_time TIMESTAMP   │
                 └──────────────────────────┘
```

**4 Tables** | **15+ Pre-seeded Questions** | **3 Quiz Categories** | **Foreign Key Constraints with CASCADE**

---

## 🚀 Getting Started

### Prerequisites

| Requirement | Version |
|---|---|
| Java JDK | 17 or higher |
| MySQL Server | 8.0+ |
| Maven | 3.8+ |
| JavaFX SDK | 17 |

### Installation

```bash
# 1. Clone the repository
git clone https://github.com/Rajatpundir7/QuizEra.git
cd QuizEra

# 2. Set up MySQL database
mysql -u root -p
```

```sql
-- Create the database
CREATE DATABASE quiz_db;
USE quiz_db;

-- Create users table
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL
);
```

```bash
# 3. Update database credentials in DatabaseConnection.java
#    Change USER and PASSWORD to match your MySQL setup

# 4. Build with Maven
mvn clean install

# 5. Run the application
mvn javafx:run
# OR
java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -cp target/classes Main
```

### ⚙️ Configuration

Update `DatabaseConnection.java` with your MySQL credentials:

```java
private static final String URL = "jdbc:mysql://localhost:3306/quiz_db";
private static final String USER = "root";          // ← Your MySQL username
private static final String PASSWORD = "your_pass"; // ← Your MySQL password
```

---

## 📁 Project Structure

```
QuizEra/
│
├── 📄 Main.java                 # Application entry point — DB init + GUI launch
├── 🎨 QuizAppGUI.java           # JavaFX GUI — 5+ screens with custom styling
├── 🖥️ MainMenu.java              # Console-based fallback menu system
├── 🎮 QuizManager.java           # Quiz workflow — questions, scoring, results
│
├── 📦 Models
│   ├── User.java                 # User entity (id, username, email, password)
│   ├── Quiz.java                 # Quiz entity (id, title, description)
│   ├── Question.java             # Question entity (text, options A-D, answer)
│   └── Result.java               # Result entity (userId, quizId, score, time)
│
├── 🗃️ Data Access (DAO)
│   ├── UserDAO.java              # CRUD operations for users
│   ├── QuizDAO.java              # CRUD operations for quizzes
│   ├── QuestionsDAO.java         # CRUD operations for questions
│   └── ResultDAO.java            # Save & retrieve quiz results
│
├── 🔧 Utilities
│   ├── DatabaseConnection.java   # JDBC connection manager (MySQL 8)
│   ├── DatabaseConnection1.java  # Alternate DB connection handler
│   ├── DatabaseInitializer.java  # Auto-creates tables on first run
│   └── PasswordUtil.java         # BCrypt hashing & verification
│
├── 🧪 Tests
│   ├── TestQuizDAO.java          # Unit tests for QuizDAO
│   └── TestUserDAO.java          # Unit tests for UserDAO
│
└── 📋 pom.xml                    # Maven dependencies (JavaFX, MySQL, BCrypt)
```

---

## 📊 Project Stats

<p align="center">

| Metric | Count |
|:---|:---:|
| Total Java Classes | **18** |
| Entity Models | **4** |
| DAO Classes | **4** |
| Database Tables | **4** |
| GUI Screens | **5+** |
| Quiz Categories | **3** |
| Pre-seeded Questions | **15** |
| MCQ Options/Question | **4** |
| Test Classes | **2** |
| Language | **100% Java** |

</p>

---

## 🗺️ Roadmap

- [x] User Authentication (Login/Register)
- [x] BCrypt Password Security
- [x] JavaFX GUI Interface
- [x] MySQL Database Integration
- [x] Multiple Quiz Categories
- [x] Real-time Scoring
- [x] Auto Database Seeding
- [ ] ⏱️ Timer-Based Quizzes (countdown per question)
- [ ] 🏆 Global Leaderboard System
- [ ] 📈 Analytics Dashboard (score history, accuracy charts)
- [ ] 🔄 Spring Boot Migration (REST API backend)
- [ ] 🌐 React.js Web Frontend
- [ ] 🔑 JWT Authentication
- [ ] 🐳 Docker Containerization
- [ ] 🤖 AI-Powered Question Generation (OpenAI API)
- [ ] 📱 Mobile App (React Native)

---

## 🤝 Contributing

Contributions are welcome! Here's how to get started:

```bash
# 1. Fork the repository

# 2. Create your feature branch
git checkout -b feature/amazing-feature

# 3. Commit your changes
git commit -m "Add: amazing new feature"

# 4. Push to the branch
git push origin feature/amazing-feature

# 5. Open a Pull Request
```

### Contribution Guidelines
- Follow Java naming conventions
- Add Javadoc comments for public methods
- Write unit tests for new DAO methods
- Update this README if adding new features

---

## 📜 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

---

## 👨‍💻 Author

<p align="center">
  <b>Rajat Pundir</b><br/>
  <a href="https://github.com/Rajatpundir7">
    <img src="https://img.shields.io/badge/GitHub-Rajatpundir7-181717?style=for-the-badge&logo=github" alt="GitHub"/>
  </a>
</p>

---

<p align="center">
  <b>⭐ If you found this project useful, please give it a star!</b><br/><br/>
  <img src="https://img.shields.io/github/stars/Rajatpundir7/QuizEra?style=social" alt="Stars"/>
  <img src="https://img.shields.io/github/forks/Rajatpundir7/QuizEra?style=social" alt="Forks"/>
</p>
