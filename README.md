# Campus Flow — Student Management System
### Advanced Java | JDBC | MySQL | Clean Architecture

A comprehensive, production-grade **Student Management System** developed in **Advanced Java** using **JDBC** for database connectivity and **MySQL** as the relational database engine. Designed according to **Object-Oriented Programming (OOP) principles** and **Clean Multi-Tier Architecture**, ready to open and run directly in **Apache NetBeans**.

---

## 🌟 Key Features

### 1. Student Registration & Management (CRUD)
- Register students with unique Student Code (e.g., `STU1001`), full name, email, phone number, date of birth, gender, department, and enrollment date.
- Real-time search and filtering by code, name, department, or email.
- Update student profiles and status (`ACTIVE`, `INACTIVE`, `GRADUATED`, `SUSPENDED`).
- Safe deletion with foreign key cascades across enrollments and marks.

### 2. Course Catalog & Allocation (Enrollment)
- Manage academic courses with course code (e.g., `CS101`), course name, credits (1–6), department, instructor, and maximum capacity.
- **Course Allocation**: Assign students to courses for specific semesters (e.g., `Fall 2026`).
- Automatic validation rules:
  - Prevents duplicate enrollments for the same student, course, and semester.
  - Enforces course seat capacity checks before allowing enrollment.
  - Only allows active students to enroll.
- Drop or cancel allocations on demand.

### 3. Marks & Grading Management
- Record academic assessments for enrolled students across three components:
  - **Assignment Score** (max 20 marks)
  - **Midterm Score** (max 30 marks)
  - **Final Exam Score** (max 50 marks)
- Automatic computation of:
  - **Total Marks** (out of 100)
  - **Letter Grade**: `A+` (≥90), `A` (≥80), `B+` (≥75), `B` (≥70), `C+` (≥65), `C` (≥60), `D` (≥50), `F` (<50)
  - **Grade Point (GP)**: 4.0, 3.7, 3.3, 3.0, 2.7, 2.3, 2.0, 0.0
- Live score preview while entering marks in the GUI.
- Update existing marks or enter teacher remarks.

### 4. Official Academic Transcript / Report Card Generator
- Select any student and semester (or all semesters) to generate a formatted academic report card.
- Computes **Total Credits Earned**, **Semester GPA (Grade Point Average)**, and **Overall Percentage**.
- One-click print/export capability from the Swing interface.

---

## 🏗️ Clean Architecture & OOP Principles

This project strictly adheres to clean architectural separation and core OOP principles:

```
src/main/java/com/sms/
├── StudentManagementSystemApp.java    # Main Entry Point (GUI & CLI launcher)
├── model/                             # Domain Entities (Encapsulation & Inheritance)
│   ├── Person.java                    # Base abstract class for personal info
│   ├── Student.java                   # Extends Person (Inheritance)
│   ├── Course.java                    # Course entity
│   ├── Enrollment.java                # Student-Course allocation entity
│   ├── Marks.java                     # Academic marks and auto-grading
│   └── StudentReportCard.java         # Transcript DTO with GPA calculations
├── dao/                               # Data Access Layer (Abstraction & Polymorphism)
│   ├── BaseDAO.java                   # Generic DAO interface (Generics)
│   ├── StudentDAO.java
│   ├── CourseDAO.java
│   ├── EnrollmentDAO.java
│   ├── MarksDAO.java
│   └── impl/                          # JDBC PreparedStatement Implementations
│       ├── StudentDAOImpl.java
│       ├── CourseDAOImpl.java
│       ├── EnrollmentDAOImpl.java
│       └── MarksDAOImpl.java
├── service/                           # Business Logic & Validation Layer
│   ├── StudentService.java / CourseService.java
│   ├── EnrollmentService.java / MarksService.java
│   └── impl/                          # Service implementations enforcing business rules
├── util/                              # Utilities & Infrastructure
│   ├── DatabaseConnection.java        # Singleton JDBC connection manager
│   ├── DatabaseInitializer.java       # Automatic DB & schema creation + demo seeder
│   └── ValidationUtils.java           # Email, phone, credits, and marks validators
├── exception/                         # Custom Exception Hierarchy
│   ├── SMSException.java
│   ├── ValidationException.java
│   ├── ResourceNotFoundException.java
│   └── DuplicateResourceException.java
└── ui/                                # Presentation Layer
    ├── gui/StudentManagementGUI.java  # Modern Swing UI (Tabs, Tables, Dialogs)
    └── cli/StudentManagementCLI.java  # Interactive Terminal CLI Menu
```

### Applied OOP Principles:
1. **Encapsulation**: All fields in models are private with validated getters and setters; internal data structures are hidden.
2. **Inheritance**: `Student` inherits core identity attributes (`firstName`, `lastName`, `email`, `phone`, `gender`) from the abstract `Person` class.
3. **Polymorphism & Abstraction**: Interface-driven design throughout (`BaseDAO<T, ID>`, `StudentService`, etc.), isolating database queries and business rules from the user interface.
4. **Single Responsibility Principle (SRP)**: Distinct layers handle UI, business constraints, and JDBC persistence independently.

---

## 🚀 How to Open and Run in Apache NetBeans

### Method 1: Open as Maven Project (Recommended for NetBeans 9+)
1. Launch **Apache NetBeans**.
2. Click **File** > **Open Project...**
3. Browse to this directory: `c:\Users\devch\OneDrive\Desktop\student management system`.
4. NetBeans will display the project with a coffee cup / Maven icon named `Campus Flow - Student Management System`. Select it and click **Open Project**.
5. Right-click the project in NetBeans and select **Run** (or press `F6`). NetBeans will download the MySQL connector and launch the GUI application.

### Method 2: Open as Standard NetBeans Project (Ant)
1. In Apache NetBeans, click **File** > **Open Project...**
2. The folder includes ready-to-run NetBeans metadata in `nbproject/` and `build.xml`.
3. The bundled `lib/mysql-connector-j-8.4.0.jar` is already pre-configured in project libraries!
4. Click **Run** (`F6`) or **Clean and Build** (`Shift + F11`).

---

## 🗄️ MySQL Database Setup

### Automatic Initialization (Zero Setup Required!)
When you run the application with MySQL server running (e.g., via **XAMPP**, **WAMP**, or standard **MySQL Server** on `localhost:3306`), the application's `DatabaseInitializer` will:
1. Automatically create the database `student_management_db` if it doesn't exist.
2. Automatically create all tables (`students`, `courses`, `enrollments`, `marks`).
3. Automatically seed demo students, courses, and marks if the tables are empty!

### Database Configuration (`src/main/resources/db.properties`):
```properties
db.url=jdbc:mysql://localhost:3306/student_management_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=
db.driver=com.mysql.cj.jdbc.Driver
```
*Database connectivity is configured automatically via `src/main/resources/db.properties`.*

### Manual Database Import (Optional):
If you prefer creating the database manually in **MySQL Workbench** or `mysql` CLI:
```bash
mysql -u root -p < schema.sql
```

---

## 💻 Running from Terminal / Command Line

You can also compile and run directly without an IDE:

### Using the provided scripts:
- **Compile**: Double-click or run `compile.bat`
- **Run GUI**: Double-click or run `run.bat`
- **Run CLI (Terminal Mode)**: Run `run.bat --cli`

### Or using standard Java commands:
```bash
# Compile
javac -encoding UTF-8 -cp "lib/mysql-connector-j-8.4.0.jar" -d bin src/main/java/com/sms/**/*.java

# Run GUI
java -cp "bin;lib/mysql-connector-j-8.4.0.jar;src/main/resources" com.sms.StudentManagementSystemApp

# Run Console CLI
java -cp "bin;lib/mysql-connector-j-8.4.0.jar;src/main/resources" com.sms.StudentManagementSystemApp --cli
```

---

## 📊 Database Schema Summary

| Table | Description | Primary Key | Foreign Keys |
|---|---|---|---|
| `students` | Student biographical & academic profile | `id` | - |
| `courses` | Course catalog & credit definitions | `id` | - |
| `enrollments` | Student-to-course semester allocations | `id` | `student_id` -> `students.id`, `course_id` -> `courses.id` |
| `marks` | Assignment, midterm, final marks & grades | `id` | `enrollment_id` -> `enrollments.id` |
