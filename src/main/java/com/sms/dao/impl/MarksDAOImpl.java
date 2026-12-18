package com.sms.dao.impl;

import com.sms.dao.MarksDAO;
import com.sms.exception.DatabaseException;
import com.sms.model.Marks;
import com.sms.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Implementation of MarksDAO for student grading and performance tracking.
 */
public class MarksDAOImpl implements MarksDAO {

    private final DatabaseConnection db = DatabaseConnection.getInstance();

    @Override
    public Marks save(Marks m) {
        m.recalculate();
        String sql = "INSERT INTO marks (enrollment_id, assignment_marks, midterm_marks, final_marks, total_marks, grade, grade_point, remarks) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, m.getEnrollmentId());
            ps.setDouble(2, m.getAssignmentMarks());
            ps.setDouble(3, m.getMidtermMarks());
            ps.setDouble(4, m.getFinalMarks());
            ps.setDouble(5, m.getTotalMarks());
            ps.setString(6, m.getGrade());
            ps.setDouble(7, m.getGradePoint());
            ps.setString(8, m.getRemarks());

            ps.executeUpdate();
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    m.setId(generatedKeys.getInt(1));
                }
            }
            return m;
        } catch (SQLException ex) {
            throw new DatabaseException("Error saving marks: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Marks update(Marks m) {
        m.recalculate();
        String sql = "UPDATE marks SET assignment_marks = ?, midterm_marks = ?, final_marks = ?, " +
                     "total_marks = ?, grade = ?, grade_point = ?, remarks = ? WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, m.getAssignmentMarks());
            ps.setDouble(2, m.getMidtermMarks());
            ps.setDouble(3, m.getFinalMarks());
            ps.setDouble(4, m.getTotalMarks());
            ps.setString(5, m.getGrade());
            ps.setDouble(6, m.getGradePoint());
            ps.setString(7, m.getRemarks());
            ps.setInt(8, m.getId());

            ps.executeUpdate();
            return m;
        } catch (SQLException ex) {
            throw new DatabaseException("Error updating marks: " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM marks WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DatabaseException("Error deleting marks ID " + id + ": " + ex.getMessage(), ex);
        }
    }

    @Override
    public Marks findById(Integer id) {
        String sql = "SELECT m.*, e.student_id, e.course_id, e.semester, " +
                     "s.student_code, CONCAT(s.first_name, ' ', s.last_name) AS student_name, " +
                     "c.course_code, c.course_name, c.credits " +
                     "FROM marks m " +
                     "JOIN enrollments e ON m.enrollment_id = e.id " +
                     "JOIN students s ON e.student_id = s.id " +
                     "JOIN courses c ON e.course_id = c.id " +
                     "WHERE m.id = ?";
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
            throw new DatabaseException("Error finding marks by ID " + id + ": " + ex.getMessage(), ex);
        }
    }

    @Override
    public Marks findByEnrollmentId(int enrollmentId) {
        String sql = "SELECT m.*, e.student_id, e.course_id, e.semester, " +
                     "s.student_code, CONCAT(s.first_name, ' ', s.last_name) AS student_name, " +
                     "c.course_code, c.course_name, c.credits " +
                     "FROM marks m " +
                     "JOIN enrollments e ON m.enrollment_id = e.id " +
                     "JOIN students s ON e.student_id = s.id " +
                     "JOIN courses c ON e.course_id = c.id " +
                     "WHERE m.enrollment_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enrollmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowWithDetails(rs);
                }
            }
            return null;
        } catch (SQLException ex) {
            throw new DatabaseException("Error finding marks by enrollment ID " + enrollmentId + ": " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Marks> findAll() {
        return findAllWithDetails();
    }

    @Override
    public List<Marks> findAllWithDetails() {
        String sql = "SELECT m.*, e.student_id, e.course_id, e.semester, " +
                     "s.student_code, CONCAT(s.first_name, ' ', s.last_name) AS student_name, " +
                     "c.course_code, c.course_name, c.credits " +
                     "FROM marks m " +
                     "JOIN enrollments e ON m.enrollment_id = e.id " +
                     "JOIN students s ON e.student_id = s.id " +
                     "JOIN courses c ON e.course_id = c.id " +
                     "ORDER BY m.id DESC";
        List<Marks> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowWithDetails(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DatabaseException("Error fetching marks: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Marks> findByStudentId(int studentId) {
        String sql = "SELECT m.*, e.student_id, e.course_id, e.semester, " +
                     "s.student_code, CONCAT(s.first_name, ' ', s.last_name) AS student_name, " +
                     "c.course_code, c.course_name, c.credits " +
                     "FROM marks m " +
                     "JOIN enrollments e ON m.enrollment_id = e.id " +
                     "JOIN students s ON e.student_id = s.id " +
                     "JOIN courses c ON e.course_id = c.id " +
                     "WHERE e.student_id = ? " +
                     "ORDER BY e.semester DESC, c.course_code ASC";
        List<Marks> list = new ArrayList<>();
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
            throw new DatabaseException("Error finding marks for student " + studentId + ": " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Marks> findByStudentIdAndSemester(int studentId, String semester) {
        String sql = "SELECT m.*, e.student_id, e.course_id, e.semester, " +
                     "s.student_code, CONCAT(s.first_name, ' ', s.last_name) AS student_name, " +
                     "c.course_code, c.course_name, c.credits " +
                     "FROM marks m " +
                     "JOIN enrollments e ON m.enrollment_id = e.id " +
                     "JOIN students s ON e.student_id = s.id " +
                     "JOIN courses c ON e.course_id = c.id " +
                     "WHERE e.student_id = ? AND e.semester = ? " +
                     "ORDER BY c.course_code ASC";
        List<Marks> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, semester);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowWithDetails(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DatabaseException("Error finding marks for student " + studentId + " semester " + semester + ": " + ex.getMessage(), ex);
        }
    }

    @Override
    public double getAverageMarks() {
        String sql = "SELECT AVG(total_marks) FROM marks";
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return Math.round(rs.getDouble(1) * 100.0) / 100.0;
            }
            return 0.0;
        } catch (SQLException ex) {
            throw new DatabaseException("Error calculating average marks: " + ex.getMessage(), ex);
        }
    }

    private Marks mapRowWithDetails(ResultSet rs) throws SQLException {
        Marks m = new Marks();
        m.setId(rs.getInt("id"));
        m.setEnrollmentId(rs.getInt("enrollment_id"));
        m.setAssignmentMarks(rs.getDouble("assignment_marks"));
        m.setMidtermMarks(rs.getDouble("midterm_marks"));
        m.setFinalMarks(rs.getDouble("final_marks"));
        m.setTotalMarks(rs.getDouble("total_marks"));
        m.setGrade(rs.getString("grade"));
        m.setGradePoint(rs.getDouble("grade_point"));
        m.setRemarks(rs.getString("remarks"));

        m.setStudentCode(rs.getString("student_code"));
        m.setStudentName(rs.getString("student_name"));
        m.setCourseCode(rs.getString("course_code"));
        m.setCourseName(rs.getString("course_name"));
        m.setSemester(rs.getString("semester"));
        m.setCredits(rs.getInt("credits"));
        return m;
    }
}
