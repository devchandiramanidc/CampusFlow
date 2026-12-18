package com.sms.service;

import com.sms.model.Marks;
import com.sms.model.StudentReportCard;

import java.util.List;

/**
 * Service contract for Marks Management and Grading.
 */
public interface MarksService {
    Marks recordMarks(int enrollmentId, double assignmentMarks, double midtermMarks, double finalMarks, String remarks);
    Marks recordOrUpdateMarks(int studentId, int courseId, String semester, double assignmentMarks, double midtermMarks, double finalMarks, String remarks);
    Marks updateMarks(Marks marks);
    boolean deleteMarks(int id);
    Marks getMarksByEnrollmentId(int enrollmentId);
    Marks getMarksByStudentAndCourse(int studentId, int courseId, String semester);
    List<Marks> getAllMarks();
    List<Marks> getMarksByStudent(int studentId);
    StudentReportCard generateReportCard(int studentId, String semester);
    double getSystemAverageMarks();
}
