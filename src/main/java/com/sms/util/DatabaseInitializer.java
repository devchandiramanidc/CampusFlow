package com.sms.util;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Automatically initializes database tables and seeds demo data on application startup.
 * Ensures the app works effortlessly out of the box in Apache NetBeans.
 */
public class DatabaseInitializer {

    public static void initialize() {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Create Students Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS students (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY," +
                "  student_code VARCHAR(20) NOT NULL UNIQUE," +
                "  first_name VARCHAR(50) NOT NULL," +
                "  last_name VARCHAR(50) NOT NULL," +
                "  email VARCHAR(100) NOT NULL UNIQUE," +
                "  phone VARCHAR(20)," +
                "  date_of_birth DATE," +
                "  gender VARCHAR(15)," +
                "  department VARCHAR(50) NOT NULL," +
                "  enrollment_date DATE NOT NULL," +
                "  status VARCHAR(20) DEFAULT 'ACTIVE'," +
                "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB"
            );

            // 2. Create Courses Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS courses (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY," +
                "  course_code VARCHAR(20) NOT NULL UNIQUE," +
                "  course_name VARCHAR(100) NOT NULL," +
                "  credits INT NOT NULL," +
                "  department VARCHAR(50) NOT NULL," +
                "  instructor VARCHAR(100)," +
                "  max_capacity INT DEFAULT 50," +
                "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB"
            );

            // 3. Create Enrollments Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS enrollments (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY," +
                "  student_id INT NOT NULL," +
                "  course_id INT NOT NULL," +
                "  semester VARCHAR(20) NOT NULL," +
                "  enrollment_date DATE DEFAULT (CURRENT_DATE)," +
                "  status VARCHAR(20) DEFAULT 'ENROLLED'," +
                "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE," +
                "  CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE," +
                "  CONSTRAINT uq_student_course_sem UNIQUE (student_id, course_id, semester)" +
                ") ENGINE=InnoDB"
            );

            // 4. Create Marks Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS marks (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY," +
                "  enrollment_id INT NOT NULL UNIQUE," +
                "  assignment_marks DOUBLE NOT NULL DEFAULT 0.0," +
                "  midterm_marks DOUBLE NOT NULL DEFAULT 0.0," +
                "  final_marks DOUBLE NOT NULL DEFAULT 0.0," +
                "  total_marks DOUBLE NOT NULL DEFAULT 0.0," +
                "  grade VARCHAR(5) NOT NULL DEFAULT 'F'," +
                "  grade_point DOUBLE NOT NULL DEFAULT 0.0," +
                "  remarks VARCHAR(255)," +
                "  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                "  CONSTRAINT fk_marks_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollments(id) ON DELETE CASCADE" +
                ") ENGINE=InnoDB"
            );

            // Seed initial data if tables are empty
            seedInitialDataIfEmpty(stmt);

            System.out.println("Database tables checked and initialized successfully.");
        } catch (Exception e) {
            System.err.println("Database initialization skipped or encountered warning: " + e.getMessage());
        }
    }

    private static void seedInitialDataIfEmpty(Statement stmt) {
        try {
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students");
            if (rs.next() && rs.getInt(1) == 0) {
                // Students
                stmt.executeUpdate(
                    "INSERT INTO students (id, student_code, first_name, last_name, email, phone, date_of_birth, gender, department, enrollment_date, status) VALUES " +
                    "(1, 'STU1001', 'Alice', 'Johnson', 'alice.johnson@example.com', '555-0101', '2003-04-15', 'Female', 'Computer Science', '2023-09-01', 'ACTIVE')," +
                    "(2, 'STU1002', 'Bob', 'Smith', 'bob.smith@example.com', '555-0102', '2002-11-20', 'Male', 'Information Technology', '2023-09-01', 'ACTIVE')," +
                    "(3, 'STU1003', 'Charlie', 'Davis', 'charlie.davis@example.com', '555-0103', '2004-01-10', 'Male', 'Computer Science', '2024-01-15', 'ACTIVE')," +
                    "(4, 'STU1004', 'Diana', 'Prince', 'diana.prince@example.com', '555-0104', '2003-08-25', 'Female', 'Data Science', '2023-09-01', 'ACTIVE')"
                );

                // Courses
                stmt.executeUpdate(
                    "INSERT INTO courses (id, course_code, course_name, credits, department, instructor, max_capacity) VALUES " +
                    "(1, 'CS101', 'Intro to Computer Science', 3, 'Computer Science', 'Dr. Alan Turing', 40)," +
                    "(2, 'CS201', 'Data Structures & Algorithms', 4, 'Computer Science', 'Prof. Donald Knuth', 35)," +
                    "(3, 'DB301', 'Database Systems & JDBC', 4, 'Information Technology', 'Dr. Edgar Codd', 30)," +
                    "(4, 'DS102', 'Probability & Statistics', 3, 'Data Science', 'Prof. Thomas Bayes', 45)"
                );

                // Enrollments
                stmt.executeUpdate(
                    "INSERT INTO enrollments (id, student_id, course_id, semester, enrollment_date, status) VALUES " +
                    "(1, 1, 1, 'Fall 2026', '2026-09-01', 'ENROLLED')," +
                    "(2, 1, 3, 'Fall 2026', '2026-09-01', 'ENROLLED')," +
                    "(3, 2, 3, 'Fall 2026', '2026-09-02', 'ENROLLED')," +
                    "(4, 3, 1, 'Fall 2026', '2026-09-03', 'ENROLLED')," +
                    "(5, 4, 4, 'Fall 2026', '2026-09-04', 'ENROLLED')"
                );

                // Marks
                stmt.executeUpdate(
                    "INSERT INTO marks (id, enrollment_id, assignment_marks, midterm_marks, final_marks, total_marks, grade, grade_point, remarks) VALUES " +
                    "(1, 1, 18.5, 27.0, 46.5, 92.0, 'A+', 4.0, 'Outstanding work')," +
                    "(2, 2, 16.0, 24.5, 42.0, 82.5, 'A', 3.7, 'Very good analytical skills')," +
                    "(3, 3, 14.0, 21.0, 38.0, 73.0, 'B', 3.0, 'Good progress')," +
                    "(4, 4, 19.0, 28.0, 48.0, 95.0, 'A+', 4.0, 'Exemplary performance')," +
                    "(5, 5, 17.0, 25.0, 44.0, 86.0, 'A', 3.7, 'Solid grasp of concepts')"
                );
                System.out.println("Sample student, course, and marks records seeded.");
            }
        } catch (Exception e) {
            System.err.println("Notice: Sample data seeding skipped: " + e.getMessage());
        }
    }
}
