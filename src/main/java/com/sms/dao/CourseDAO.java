package com.sms.dao;

import com.sms.model.Course;

import java.util.List;

/**
 * Data Access Object contract for Course entity.
 */
public interface CourseDAO extends BaseDAO<Course, Integer> {
    Course findByCode(String courseCode);
    List<Course> search(String keyword);
    int getEnrolledCount(int courseId, String semester);
    int count();
}
