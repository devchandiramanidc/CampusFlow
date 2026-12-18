package com.sms.dao.impl;

import com.sms.dao.CourseDAO;
import com.sms.exception.DatabaseException;
import com.sms.model.Course;
import com.sms.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Implementation of CourseDAO.
 */
public class CourseDAOImpl implements CourseDAO {

    private final DatabaseConnection db = DatabaseConnection.getInstance();

    @Override
    public Course save(Course c) {
        String sql = "INSERT INTO courses (course_code, course_name, credits, department, instructor, max_capacity) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getCourseCode());
            ps.setString(2, c.getCourseName());
            ps.setInt(3, c.getCredits());
            ps.setString(4, c.getDepartment());
            ps.setString(5, c.getInstructor());
            ps.setInt(6, c.getMaxCapacity());

            ps.executeUpdate();
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    c.setId(generatedKeys.getInt(1));
                }
            }
            return c;
        } catch (SQLException e) {
            throw new DatabaseException("Error saving course: " + e.getMessage(), e);
        }
    }

    @Override
    public Course update(Course c) {
        String sql = "UPDATE courses SET course_code = ?, course_name = ?, credits = ?, department = ?, " +
                     "instructor = ?, max_capacity = ? WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getCourseCode());
            ps.setString(2, c.getCourseName());
            ps.setInt(3, c.getCredits());
            ps.setString(4, c.getDepartment());
            ps.setString(5, c.getInstructor());
            ps.setInt(6, c.getMaxCapacity());
            ps.setInt(7, c.getId());

            ps.executeUpdate();
            return c;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating course: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting course ID " + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Course findById(Integer id) {
        String sql = "SELECT * FROM courses WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCourse(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding course by ID " + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Course findByCode(String courseCode) {
        String sql = "SELECT * FROM courses WHERE course_code = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCourse(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding course by code " + courseCode + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Course> findAll() {
        String sql = "SELECT * FROM courses ORDER BY course_code ASC";
        List<Course> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToCourse(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching courses: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Course> search(String keyword) {
        String sql = "SELECT * FROM courses WHERE course_code LIKE ? OR course_name LIKE ? OR department LIKE ? OR instructor LIKE ? ORDER BY course_code ASC";
        List<Course> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToCourse(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error searching courses: " + e.getMessage(), e);
        }
    }

    @Override
    public int getEnrolledCount(int courseId, String semester) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE course_id = ? AND semester = ? AND status = 'ENROLLED'";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ps.setString(2, semester);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error checking course enrolled count: " + e.getMessage(), e);
        }
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM courses";
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error counting courses: " + e.getMessage(), e);
        }
    }

    private Course mapRowToCourse(ResultSet rs) throws SQLException {
        return new Course(
            rs.getInt("id"),
            rs.getString("course_code"),
            rs.getString("course_name"),
            rs.getInt("credits"),
            rs.getString("department"),
            rs.getString("instructor"),
            rs.getInt("max_capacity")
        );
    }
}
