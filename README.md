# 📚 EduTrack — Student Result & Attendance System

![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=java)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?logo=mysql)
![JDBC](https://img.shields.io/badge/JDBC-Pure%20Java-green)
![HikariCP](https://img.shields.io/badge/HikariCP-Connection%20Pool-yellow)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

A **command-line student management system** built with
Pure Java and JDBC — no frameworks, no shortcuts.
Manages students, marks, attendance, and generates
analytical reports with a clean console dashboard.

Built as a deep-dive JDBC learning project covering
transactions, batch processing, stored procedures,
connection pooling, and real-world design patterns.

---

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Database Schema](#-database-schema)
- [JDBC Concepts Covered](#-jdbc-concepts-covered)
- [Project Structure](#-project-structure)
- [Setup & Run](#-setup--run)
- [Screenshots](#-screenshots)
- [What I Learned](#-what-i-learned)

---

## ✨ Features

### 👤 Student Management
- Add, view, search, update, delete students
- Email uniqueness enforced at DB level
- Name/email/course validation before DB insert
- Partial name search using SQL LIKE

### 📝 Marks Management
- Enter marks for all subjects in one transaction
- If any subject fails → entire entry rolls back
- Batch processing — all inserts in one DB trip
- Auto-calculated grade (A/B/C/D/F)
- Update individual subject marks

### 📅 Attendance Management
- Mark attendance for entire class in one batch
- Prevents duplicate entries for same date
- Calculates attendance % per student
- Flags defaulters (below 75%)
- Visual attendance history per student

### 📊 Reports & Analytics
- **Class Performance** — avg, highest, lowest, pass rate
- **Topper Board** — ranked students with 🥇🥈🥉 medals
- **Subject Analysis** — per-subject difficulty labels
- **Failing Students** — students needing attention
- **System Overview** — live stats on startup
- Progress bars for visual percentage display

### 🎯 Production-Quality Features
- HikariCP connection pooling
- Credentials loaded from external config file
- Input validation with clear error messages
- Session activity tracking
- Graceful empty-state handling
- Table formatting with truncation for long names

---

## 🛠 Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 17+ | Core language |
| JDBC | 4.0 | Database connectivity |
| MySQL | 8.0 | Relational database |
| HikariCP | 5.1.0 | Connection pooling |
| Maven | 3.x | Dependency management |

> No Spring, no Hibernate, no shortcuts.
> Every DB interaction is raw JDBC — intentionally.

---

## 🗄 Database Schema
 



          ┌─────────────┐         ┌──────────────┐
          │  students   │         │   subjects   │
          ├─────────────┤         ├──────────────┤
          │ id (PK)     │         │ id (PK)      │
          │ name        │         │ subject_name │
          │ email       │    ┌────│ max_marks    │
          │ course      │    │    └──────────────┘
          │enrolled_date│    │
          └──────┬──────┘  ┌──────────────┐
          │           │    │    marks     │
          │           │    ├──────────────┤
          │           └───▶│ id (PK)      │
          │                │ student_id   │◀─┐
          │                │ subject_id   │  │
          │                │marks_obtained│  │
          │                │ exam_date    │  │
          │                └──────────────┘  │
          │                                  │
          │           ┌──────────────────────┘
          │           │
          │    ┌──────┴───────┐
          └───▶│  attendance  │
               ├──────────────┤
               │ id (PK)      │
               │ student_id   │
               │ date         │
               │ status (P/A) │
               └──────────────┘

---

## 📖 JDBC Concepts Covered

Every concept from a complete JDBC course
is used somewhere in this project:

| Concept | Where Used |
|---|---|
| `PreparedStatement` | Every single query — SQL injection prevention |
| `ResultSet` navigation | All SELECT operations |
| `Transactions` | Marks entry — all subjects or none |
| `Batch Processing` | Marks + Attendance — entire class at once |
| `Connection Pooling` | HikariCP — production-grade pooling |
| `SQLException` handling | Specific subclasses caught and handled |
| `ResultSetMetaData` | Dynamic column info in TablePrinter |
| `JOIN` queries | Marks with subject names, attendance summaries |
| `Aggregate functions` | AVG, COUNT, MAX, MIN in reports |
| `Subqueries` | Pass rate calculation in ClassPerformance |
| `HAVING` clause | Failing students, defaulter detection |
| `CASE WHEN` in SQL | Present/absent counting |
| `NULLIF` | Division by zero prevention |
| `Date` type handling | `LocalDate` ↔ `java.sql.Date` conversion |
| DAO Pattern | Separate DAO per table |

---

## 📁 Project Structure
        
        EduTrack/
        ├── src/main/java/com/edutrack/
        │   ├── model/
        │   │   ├── Student.java
        │   │   ├── Marks.java
        │   │   ├── Attendance.java
        │   │   ├── SubjectResult.java
        │   │   ├── ReportCard.java
        │   │   ├── AttendanceSummary.java
        │   │   ├── ClassPerformance.java
        │   │   ├── TopperEntry.java
        │   │   └── SubjectAnalysis.java
        │   ├── dao/
        │   │   ├── StudentDAO.java
        │   │   ├── MarksDAO.java
        │   │   ├── AttendanceDAO.java
        │   │   └── ReportDAO.java
        │   ├── util/
        │   │   ├── DBConnection.java
        │   │   ├── TablePrinter.java
        │   │   ├── InputValidator.java
        │   │   ├── ReportPrinter.java
        │   │   ├── WelcomeScreen.java
        │   │   └── SessionStats.java
        │   └── main/
        │       └── EduTrackApp.java
        ├── src/main/resources
        │   └── db.properties
        ├── db/
        │   └── schema.sql
        ├── .gitignore
        ├── pom.xml
        └── README.md

---

## 🚀 Setup & Run

### Prerequisites

     ✅ Java 17 or higher
     ✅ MySQL 8.0 running locally
     ✅ Maven 3.x
     ✅ IntelliJ IDEA (recommended)

### Step 1 — Clone the repository
```bash
git clone https://github.com/YOUR_USERNAME/EduTrack.git
cd EduTrack
```

### Step 2 — Create the database
```bash
# Login to MySQL
mysql -u root -p

# Run the schema file
source db/schema.sql
```

### Step 3 — Configure credentials
```bash
# Copy the example config
cp src/main/resources/db.properties.example \
   src/main/resources/db.properties

# Edit db.properties with your MySQL credentials
# db.username=your_username
# db.password=your_password
```

### Step 4 — Run with Maven
```bash
mvn compile exec:java \
  -Dexec.mainClass="com.edutrack.main.EduTrackApp"
```

### Or run directly in IntelliJ
    Open EduTrackApp.java → Click the green ▶ Run button

---

## 🖥 Screenshots

### Welcome Screen

    ═══════════════════════════════════════════════════════
    ███████╗██████╗ ██╗   ██╗
    ██╔════╝██╔══██╗██║   ██║
    █████╗  ██║  ██║██║   ██║
    ██╔══╝  ██║  ██║██║   ██║
    ███████╗██████╔╝╚██████╔╝
    ╚══════╝╚═════╝  ╚═════╝
    T R A C K
    ═══════════════════════════════════════════════════════
    Student Result & Attendance System
    Version 1.0  |  Built with Java + JDBC
    ═══════════════════════════════════════════════════════
    📊 EDUTRACK SYSTEM OVERVIEW
    ──────────────────────────────────────────────────────
    Total Students         : 3
    Students with Marks    : 3
    Pending Marks Entry    : 0
    Attendance Records     : 9
    Attendance Defaulters  : 1
    ──────────────────────────────────────────────────────
    
    ### Topper Board
    ══════════════════════════════════════════════════════
    TOP 3 STUDENTS
    ══════════════════════════════════════════════════════
    Rank  | Name                 | Course          | Average  | Grade
    ──────────────────────────────────────────────────────────────
    🥇 1  | Rahul Sharma         | Computer Sci    |  90.80%  | A ⭐
    🥈 2  | Priya Singh          | Mathematics     |  81.20%  | B ✅
    🥉 3  | Arjun Mehta          | Physics         |  74.60%  | C 📘
    ──────────────────────────────────────────────────────────────
    
    ### Report Card
    ══════════════════════════════════════════════════════
    Student         : Rahul Sharma
    Course          : Computer Science
    Enrolled        : 2024-01-15
    ──────────────────────────────────────────────────────
    Subject               Marks   Max    Percent
    ──────────────────────────────────────────────────────
    Mathematics           85      100    85.0%
    Physics               95      100    95.0%
    Chemistry             91      100    91.0%
    English               88      100    88.0%
    Computer Science      95      100    95.0%
    ──────────────────────────────────────────────────────
    Average               90.80%
    Grade                 A
    ──────────────────────────────────────────────────────
    Performance   [████████████████████]   90.8%  ✅
    Attendance    [████████████████░░░░]   80.0%  ✅
    ✅ ELIGIBLE — Attendance above 75%
    ══════════════════════════════════════════════════════
    
---

## 💡 What I Learned

Building this project taught me things
no tutorial ever explained clearly:

**Transactions are non-negotiable for related data**
Entering marks for 5 subjects must be atomic.
If subject 3 fails, rolling back subjects 1 and 2
is the only correct behaviour. Auto-commit would
silently corrupt the data.

**Batch processing is not just an optimization**
Marking attendance for 30 students with 30 separate
DB trips is genuinely unusable at scale.
One batch = one network trip = the right way.

**DAO pattern keeps code sane**
When SQL changes, you change one method in one file.
Without DAO, the same SQL leaks into 10 places
and becomes unmaintainable.

**Connection pooling is not optional in real apps**
Creating a new connection per request is fine for
a tutorial. For a web app with 50 concurrent users,
it crashes. HikariCP made this production-ready.

**Validation belongs before the DB, not after**
Catching `SQLIntegrityConstraintViolationException`
is a fallback. Validating email format and marks
range in Java before the query is the right approach.

---

## 📄 License

MIT License — free to use, learn from, and build on.

---

## 🤝 Connect
Built by Abhishek

https://abhiishekyadav.netlify.app/

*If this project helped you learn JDBC,
a ⭐ on GitHub would mean a lot!*