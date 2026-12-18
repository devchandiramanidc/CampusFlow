package com.sms.service;

import com.sms.model.Course;

import java.util.List;

/**
 * Service contract for Course Management.
 */
public interface CourseService {
    Course addCourse(Course course);
    Course updateCourse(Course course);
    boolean deleteCourse(int id);
    Course getCourseById(int id);
    Course getCourseByCode(String courseCode);
    List<Course> getAllCourses();
    List<Course> searchCourses(String keyword);
    int getTotalCoursesCount();
}
