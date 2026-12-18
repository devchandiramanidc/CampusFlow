package com.sms.dao;

import com.sms.model.Marks;

import java.util.List;

/**
 * Data Access Object contract for Marks entity.
 */
public interface MarksDAO extends BaseDAO<Marks, Integer> {
    Marks findByEnrollmentId(int enrollmentId);
    List<Marks> findByStudentId(int studentId);
    List<Marks> findByStudentIdAndSemester(int studentId, String semester);
    List<Marks> findAllWithDetails();
    double getAverageMarks();
}
