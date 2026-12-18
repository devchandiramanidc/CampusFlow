package com.sms.service.impl;

import com.sms.dao.CourseDAO;
import com.sms.dao.impl.CourseDAOImpl;
import com.sms.exception.DuplicateResourceException;
import com.sms.exception.ResourceNotFoundException;
import com.sms.model.Course;
import com.sms.service.CourseService;
import com.sms.util.ValidationUtils;

import java.util.List;

/**
 * Service implementation for Course operations.
 */
public class CourseServiceImpl implements CourseService {

    private final CourseDAO courseDAO;

    public CourseServiceImpl() {
        this.courseDAO = new CourseDAOImpl();
    }

    public CourseServiceImpl(CourseDAO courseDAO) {
        this.courseDAO = courseDAO;
    }

    @Override
    public Course addCourse(Course course) {
        validateCourseInput(course);

        if (courseDAO.findByCode(course.getCourseCode().trim()) != null) {
            throw new DuplicateResourceException("Course code '" + course.getCourseCode() + "' is already registered.");
        }

        course.setCourseCode(course.getCourseCode().trim().toUpperCase());
        course.setCourseName(course.getCourseName().trim());

        return courseDAO.save(course);
    }

    @Override
    public Course updateCourse(Course course) {
        if (course.getId() == null) {
            throw new IllegalArgumentException("Course ID cannot be null for update.");
        }
        validateCourseInput(course);

        Course existing = courseDAO.findById(course.getId());
        if (existing == null) {
            throw new ResourceNotFoundException("Course with ID " + course.getId() + " does not exist.");
        }

        Course codeHolder = courseDAO.findByCode(course.getCourseCode().trim());
        if (codeHolder != null && !codeHolder.getId().equals(course.getId())) {
            throw new DuplicateResourceException("Course code '" + course.getCourseCode() + "' is in use by another course.");
        }

        course.setCourseCode(course.getCourseCode().trim().toUpperCase());
        course.setCourseName(course.getCourseName().trim());

        return courseDAO.update(course);
    }

    @Override
    public boolean deleteCourse(int id) {
        Course existing = courseDAO.findById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("Course with ID " + id + " does not exist.");
        }
        return courseDAO.deleteById(id);
    }

    @Override
    public Course getCourseById(int id) {
        Course c = courseDAO.findById(id);
        if (c == null) {
            throw new ResourceNotFoundException("Course with ID " + id + " not found.");
        }
        return c;
    }

    @Override
    public Course getCourseByCode(String courseCode) {
        Course c = courseDAO.findByCode(courseCode);
        if (c == null) {
            throw new ResourceNotFoundException("Course with code " + courseCode + " not found.");
        }
        return c;
    }

    @Override
    public List<Course> getAllCourses() {
        return courseDAO.findAll();
    }

    @Override
    public List<Course> searchCourses(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return courseDAO.findAll();
        }
        return courseDAO.search(keyword.trim());
    }

    @Override
    public int getTotalCoursesCount() {
        return courseDAO.count();
    }

    private void validateCourseInput(Course c) {
        ValidationUtils.requireNonEmpty(c.getCourseCode(), "Course Code");
        ValidationUtils.requireNonEmpty(c.getCourseName(), "Course Name");
        ValidationUtils.requireNonEmpty(c.getDepartment(), "Department");
        ValidationUtils.validateCredits(c.getCredits());
        ValidationUtils.validateCapacity(c.getMaxCapacity());
    }
}
