package com.sms.dao.impl;

import com.sms.dao.StudentDAO;
import com.sms.exception.DatabaseException;
import com.sms.model.Student;
import com.sms.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Implementation of StudentDAO.
 * Employs PreparedStatement for SQL injection safety and try-with-resources for leak prevention.
 */
public class StudentDAOImpl implements StudentDAO {

    private final DatabaseConnection db = DatabaseConnection.getInstance();

    @Override
    public Student save(Student s) {
        String sql = "INSERT INTO students (student_code, first_name, last_name, email, phone, date_of_birth, gender, department, enrollment_date, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, s.getStudentCode());
            ps.setString(2, s.getFirstName());
            ps.setString(3, s.getLastName());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getPhone());
            ps.setDate(6, s.getDateOfBirth() != null ? Date.valueOf(s.getDateOfBirth()) : null);
            ps.setString(7, s.getGender());
            ps.setString(8, s.getDepartment());
            ps.setDate(9, s.getEnrollmentDate() != null ? Date.valueOf(s.getEnrollmentDate()) : Date.valueOf(java.time.LocalDate.now()));
            ps.setString(10, s.getStatus());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Creating student failed, no rows affected.");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    s.setId(generatedKeys.getInt(1));
                }
            }
            return s;
        } catch (SQLException e) {
            throw new DatabaseException("Error saving student: " + e.getMessage(), e);
        }
    }

    @Override
    public Student update(Student s) {
        String sql = "UPDATE students SET student_code = ?, first_name = ?, last_name = ?, email = ?, phone = ?, " +
                     "date_of_birth = ?, gender = ?, department = ?, enrollment_date = ?, status = ? WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getStudentCode());
            ps.setString(2, s.getFirstName());
            ps.setString(3, s.getLastName());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getPhone());
            ps.setDate(6, s.getDateOfBirth() != null ? Date.valueOf(s.getDateOfBirth()) : null);
            ps.setString(7, s.getGender());
            ps.setString(8, s.getDepartment());
            ps.setDate(9, s.getEnrollmentDate() != null ? Date.valueOf(s.getEnrollmentDate()) : null);
            ps.setString(10, s.getStatus());
            ps.setInt(11, s.getId());

            ps.executeUpdate();
            return s;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating student: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting student ID " + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Student findById(Integer id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToStudent(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding student by ID " + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Student findByCode(String studentCode) {
        String sql = "SELECT * FROM students WHERE student_code = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToStudent(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding student by code " + studentCode + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Student findByEmail(String email) {
        String sql = "SELECT * FROM students WHERE email = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToStudent(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding student by email " + email + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Student> findAll() {
        String sql = "SELECT * FROM students ORDER BY id DESC";
        List<Student> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToStudent(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching students: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Student> search(String keyword) {
        String sql = "SELECT * FROM students WHERE student_code LIKE ? OR first_name LIKE ? OR last_name LIKE ? OR email LIKE ? OR department LIKE ? ORDER BY id DESC";
        List<Student> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToStudent(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error searching students with keyword '" + keyword + "': " + e.getMessage(), e);
        }
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error counting students: " + e.getMessage(), e);
        }
    }

    private Student mapRowToStudent(ResultSet rs) throws SQLException {
        Date dobDate = rs.getDate("date_of_birth");
        Date enrDate = rs.getDate("enrollment_date");

        return new Student(
            rs.getInt("id"),
            rs.getString("student_code"),
            rs.getString("first_name"),
            rs.getString("last_name"),
            rs.getString("email"),
            rs.getString("phone"),
            dobDate != null ? dobDate.toLocalDate() : null,
            rs.getString("gender"),
            rs.getString("department"),
            enrDate != null ? enrDate.toLocalDate() : null,
            rs.getString("status")
        );
    }
}
