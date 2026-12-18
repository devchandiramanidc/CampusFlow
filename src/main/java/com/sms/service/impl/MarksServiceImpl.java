package com.sms.service.impl;

import com.sms.dao.EnrollmentDAO;
import com.sms.dao.MarksDAO;
import com.sms.dao.StudentDAO;
import com.sms.dao.impl.EnrollmentDAOImpl;
import com.sms.dao.impl.MarksDAOImpl;
import com.sms.dao.impl.StudentDAOImpl;
import com.sms.exception.ResourceNotFoundException;
import com.sms.model.Enrollment;
import com.sms.model.Marks;
import com.sms.model.Student;
import com.sms.model.StudentReportCard;
import com.sms.service.MarksService;
import com.sms.util.GeminiClient;
import com.sms.util.ValidationUtils;

import java.time.LocalDate;
import java.util.List;

/**
 * Service implementation for Marks and Grading management.
 */
public class MarksServiceImpl implements MarksService {

    private final MarksDAO marksDAO;
    private final EnrollmentDAO enrollmentDAO;
    private final StudentDAO studentDAO;

    public MarksServiceImpl() {
        this.marksDAO = new MarksDAOImpl();
        this.enrollmentDAO = new EnrollmentDAOImpl();
        this.studentDAO = new StudentDAOImpl();
    }

    public MarksServiceImpl(MarksDAO marksDAO, EnrollmentDAO enrollmentDAO, StudentDAO studentDAO) {
        this.marksDAO = marksDAO;
        this.enrollmentDAO = enrollmentDAO;
        this.studentDAO = studentDAO;
    }

    @Override
    public Marks recordMarks(int enrollmentId, double assignmentMarks, double midtermMarks, double finalMarks, String remarks) {
        ValidationUtils.validateMarks(assignmentMarks, midtermMarks, finalMarks);

        Enrollment enrollment = enrollmentDAO.findById(enrollmentId);
        if (enrollment == null) {
            throw new ResourceNotFoundException("Enrollment record with ID " + enrollmentId + " does not exist.");
        }

        Marks saved;
        Marks existingMarks = marksDAO.findByEnrollmentId(enrollmentId);
        if (existingMarks != null) {
            // Update existing marks
            existingMarks.setAssignmentMarks(assignmentMarks);
            existingMarks.setMidtermMarks(midtermMarks);
            existingMarks.setFinalMarks(finalMarks);
            existingMarks.setRemarks(remarks != null ? remarks.trim() : "");
            saved = marksDAO.update(existingMarks);
        } else {
            // Insert new marks
            Marks marks = new Marks();
            marks.setEnrollmentId(enrollmentId);
            marks.setAssignmentMarks(assignmentMarks);
            marks.setMidtermMarks(midtermMarks);
            marks.setFinalMarks(finalMarks);
            marks.setRemarks(remarks != null ? remarks.trim() : "");
            saved = marksDAO.save(marks);
        }
        GeminiClient.getInstance().clearCache();
        return saved;
    }

    @Override
    public Marks recordOrUpdateMarks(int studentId, int courseId, String semester, double assignmentMarks, double midtermMarks, double finalMarks, String remarks) {
        ValidationUtils.validateMarks(assignmentMarks, midtermMarks, finalMarks);
        ValidationUtils.requireNonEmpty(semester, "Semester");

        Student student = studentDAO.findById(studentId);
        if (student == null) {
            throw new ResourceNotFoundException("Student with ID " + studentId + " not found.");
        }

        // Find or create enrollment
        Enrollment enrollment = enrollmentDAO.findByStudentCourseSemester(studentId, courseId, semester.trim());
        if (enrollment == null) {
            enrollment = new Enrollment();
            enrollment.setStudentId(studentId);
            enrollment.setCourseId(courseId);
            enrollment.setSemester(semester.trim());
            enrollment.setEnrollmentDate(LocalDate.now());
            enrollment.setStatus("ENROLLED");
            enrollment = enrollmentDAO.save(enrollment);
        }

        return recordMarks(enrollment.getId(), assignmentMarks, midtermMarks, finalMarks, remarks);
    }

    @Override
    public Marks getMarksByStudentAndCourse(int studentId, int courseId, String semester) {
        Enrollment enrollment = enrollmentDAO.findByStudentCourseSemester(studentId, courseId, semester.trim());
        if (enrollment == null) {
            return null;
        }
        return marksDAO.findByEnrollmentId(enrollment.getId());
    }

    @Override
    public Marks updateMarks(Marks marks) {
        if (marks.getId() == null) {
            throw new IllegalArgumentException("Marks ID cannot be null for update.");
        }
        ValidationUtils.validateMarks(marks.getAssignmentMarks(), marks.getMidtermMarks(), marks.getFinalMarks());

        Marks existing = marksDAO.findById(marks.getId());
        if (existing == null) {
            throw new ResourceNotFoundException("Marks record with ID " + marks.getId() + " does not exist.");
        }

        marks.recalculate();
        Marks updated = marksDAO.update(marks);
        GeminiClient.getInstance().clearCache();
        return updated;
    }

    @Override
    public boolean deleteMarks(int id) {
        Marks existing = marksDAO.findById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("Marks record with ID " + id + " does not exist.");
        }
        boolean deleted = marksDAO.deleteById(id);
        if (deleted) {
            GeminiClient.getInstance().clearCache();
        }
        return deleted;
    }

    @Override
    public Marks getMarksByEnrollmentId(int enrollmentId) {
        return marksDAO.findByEnrollmentId(enrollmentId);
    }

    @Override
    public List<Marks> getAllMarks() {
        return marksDAO.findAllWithDetails();
    }

    @Override
    public List<Marks> getMarksByStudent(int studentId) {
        return marksDAO.findByStudentId(studentId);
    }

    @Override
    public StudentReportCard generateReportCard(int studentId, String semester) {
        Student student = studentDAO.findById(studentId);
        if (student == null) {
            throw new ResourceNotFoundException("Student with ID " + studentId + " does not exist.");
        }

        List<Marks> marksList;
        if (semester != null && !semester.trim().isEmpty() && !semester.equalsIgnoreCase("All")) {
            marksList = marksDAO.findByStudentIdAndSemester(studentId, semester.trim());
        } else {
            marksList = marksDAO.findByStudentId(studentId);
        }

        StudentReportCard reportCard = new StudentReportCard(student, semester);
        reportCard.setCourseMarksList(marksList);
        return reportCard;
    }

    @Override
    public double getSystemAverageMarks() {
        return marksDAO.getAverageMarks();
    }
}
