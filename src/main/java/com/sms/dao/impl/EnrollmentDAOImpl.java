package com.sms.dao.impl;

import com.sms.dao.EnrollmentDAO;
import com.sms.exception.DatabaseException;
import com.sms.model.Enrollment;
import com.sms.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Implementation of EnrollmentDAO for course allocation.
 */
public class EnrollmentDAOImpl implements EnrollmentDAO {

    private final DatabaseConnection db = DatabaseConnection.getInstance();

    @Override
    public Enrollment save(Enrollment e) {
        String sql = "INSERT INTO enrollments (student_id, course_id, semester, enrollment_date, status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, e.getStudentId());
            ps.setInt(2, e.getCourseId());
            ps.setString(3, e.getSemester());
            ps.setDate(4, e.getEnrollmentDate() != null ? Date.valueOf(e.getEnrollmentDate()) : Date.valueOf(java.time.LocalDate.now()));
            ps.setString(5, e.getStatus() != null ? e.getStatus() : "ENROLLED");

            ps.executeUpdate();
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    e.setId(generatedKeys.getInt(1));
                }
            }
            return e;
        } catch (SQLException ex) {
            throw new DatabaseException("Error saving enrollment: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Enrollment update(Enrollment e) {
        String sql = "UPDATE enrollments SET student_id = ?, course_id = ?, semester = ?, enrollment_date = ?, status = ? WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, e.getStudentId());
            ps.setInt(2, e.getCourseId());
            ps.setString(3, e.getSemester());
            ps.setDate(4, e.getEnrollmentDate() != null ? Date.valueOf(e.getEnrollmentDate()) : null);
            ps.setString(5, e.getStatus());
            ps.setInt(6, e.getId());

            ps.executeUpdate();
            return e;
        } catch (SQLException ex) {
            throw new DatabaseException("Error updating enrollment: " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM enrollments WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DatabaseException("Error deleting enrollment ID " + id + ": " + ex.getMessage(), ex);
        }
    }

    @Override
    public Enrollment findById(Integer id) {
        String sql = "SELECT e.*, s.student_code, CONCAT(s.first_name, ' ', s.last_name) AS student_name, " +
                     "c.course_code, c.course_name, c.credits " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.student_id = s.id " +
                     "JOIN courses c ON e.course_id = c.id " +
                     "WHERE e.id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowWithDetails(rs);
                }
            }
            return null;
        } catch (SQLException ex) {
            throw new DatabaseException("Error finding enrollment by ID " + id + ": " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Enrollment> findAll() {
        return findAllWithDetails();
    }

    @Override
    public List<Enrollment> findAllWithDetails() {
        String sql = "SELECT e.*, s.student_code, CONCAT(s.first_name, ' ', s.last_name) AS student_name, " +
                     "c.course_code, c.course_name, c.credits " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.student_id = s.id " +
                     "JOIN courses c ON e.course_id = c.id " +
                     "ORDER BY e.id DESC";
        List<Enrollment> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowWithDetails(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DatabaseException("Error fetching enrollments: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Enrollment> findByStudentId(int studentId) {
        String sql = "SELECT e.*, s.student_code, CONCAT(s.first_name, ' ', s.last_name) AS student_name, " +
                     "c.course_code, c.course_name, c.credits " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.student_id = s.id " +
                     "JOIN courses c ON e.course_id = c.id " +
                     "WHERE e.student_id = ? " +
                     "ORDER BY e.id DESC";
        List<Enrollment> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowWithDetails(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DatabaseException("Error finding enrollments for student ID " + studentId + ": " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Enrollment> findByCourseId(int courseId) {
        String sql = "SELECT e.*, s.student_code, CONCAT(s.first_name, ' ', s.last_name) AS student_name, " +
                     "c.course_code, c.course_name, c.credits " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.student_id = s.id " +
                     "JOIN courses c ON e.course_id = c.id " +
                     "WHERE e.course_id = ? " +
                     "ORDER BY e.id DESC";
        List<Enrollment> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowWithDetails(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DatabaseException("Error finding enrollments for course ID " + courseId + ": " + ex.getMessage(), ex);
        }
    }

    @Override
    public Enrollment findByStudentCourseSemester(int studentId, int courseId, String semester) {
        String sql = "SELECT e.*, s.student_code, CONCAT(s.first_name, ' ', s.last_name) AS student_name, " +
                     "c.course_code, c.course_name, c.credits " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.student_id = s.id " +
                     "JOIN courses c ON e.course_id = c.id " +
                     "WHERE e.student_id = ? AND e.course_id = ? AND e.semester = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.setString(3, semester);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowWithDetails(rs);
                }
            }
            return null;
        } catch (SQLException ex) {
            throw new DatabaseException("Error checking existing enrollment: " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean isStudentEnrolled(int studentId, int courseId, String semester) {
        String sql = "SELECT 1 FROM enrollments WHERE student_id = ? AND course_id = ? AND semester = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.setString(3, semester);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Error checking enrollment status: " + ex.getMessage(), ex);
        }
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM enrollments";
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException ex) {
            throw new DatabaseException("Error counting enrollments: " + ex.getMessage(), ex);
        }
    }

    private Enrollment mapRowWithDetails(ResultSet rs) throws SQLException {
        Date enrDate = rs.getDate("enrollment_date");
        Enrollment e = new Enrollment(
            rs.getInt("id"),
            rs.getInt("student_id"),
            rs.getInt("course_id"),
            rs.getString("semester"),
            enrDate != null ? enrDate.toLocalDate() : null,
            rs.getString("status")
        );
        e.setStudentCode(rs.getString("student_code"));
        e.setStudentName(rs.getString("student_name"));
        e.setCourseCode(rs.getString("course_code"));
        e.setCourseName(rs.getString("course_name"));
        e.setCourseCredits(rs.getInt("credits"));
        return e;
    }
}
