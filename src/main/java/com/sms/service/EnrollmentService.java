package com.sms.service;

import com.sms.model.Enrollment;

import java.util.List;

/**
 * Service contract for Course Allocation / Enrollment operations.
 */
public interface EnrollmentService {
    Enrollment allocateCourse(int studentId, int courseId, String semester);
    boolean dropCourse(int enrollmentId);
    Enrollment getEnrollmentById(int id);
    List<Enrollment> getAllEnrollments();
    List<Enrollment> getEnrollmentsByStudent(int studentId);
    List<Enrollment> getEnrollmentsByCourse(int courseId);
    int getTotalEnrollmentsCount();
}
