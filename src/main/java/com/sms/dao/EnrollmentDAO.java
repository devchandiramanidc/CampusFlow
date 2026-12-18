package com.sms.dao;

import com.sms.model.Enrollment;

import java.util.List;

/**
 * Data Access Object contract for Enrollment (Course Allocation) entity.
 */
public interface EnrollmentDAO extends BaseDAO<Enrollment, Integer> {
    List<Enrollment> findByStudentId(int studentId);
    List<Enrollment> findByCourseId(int courseId);
    Enrollment findByStudentCourseSemester(int studentId, int courseId, String semester);
    List<Enrollment> findAllWithDetails();
    boolean isStudentEnrolled(int studentId, int courseId, String semester);
    int count();
}
