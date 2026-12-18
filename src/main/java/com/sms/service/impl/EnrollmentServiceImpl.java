package com.sms.service.impl;

import com.sms.dao.CourseDAO;
import com.sms.dao.EnrollmentDAO;
import com.sms.dao.StudentDAO;
import com.sms.dao.impl.CourseDAOImpl;
import com.sms.dao.impl.EnrollmentDAOImpl;
import com.sms.dao.impl.StudentDAOImpl;
import com.sms.exception.DuplicateResourceException;
import com.sms.exception.ResourceNotFoundException;
import com.sms.exception.ValidationException;
import com.sms.model.Course;
import com.sms.model.Enrollment;
import com.sms.model.Student;
import com.sms.service.EnrollmentService;
import com.sms.util.ValidationUtils;

import java.time.LocalDate;
import java.util.List;

/**
 * Service implementation for Course Allocation and Enrollment.
 */
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentDAO enrollmentDAO;
    private final StudentDAO studentDAO;
    private final CourseDAO courseDAO;

    public EnrollmentServiceImpl() {
        this.enrollmentDAO = new EnrollmentDAOImpl();
        this.studentDAO = new StudentDAOImpl();
        this.courseDAO = new CourseDAOImpl();
    }

    public EnrollmentServiceImpl(EnrollmentDAO enrollmentDAO, StudentDAO studentDAO, CourseDAO courseDAO) {
        this.enrollmentDAO = enrollmentDAO;
        this.studentDAO = studentDAO;
        this.courseDAO = courseDAO;
    }

    @Override
    public Enrollment allocateCourse(int studentId, int courseId, String semester) {
        ValidationUtils.requireNonEmpty(semester, "Semester");

        // Validate Student
        Student student = studentDAO.findById(studentId);
        if (student == null) {
            throw new ResourceNotFoundException("Student with ID " + studentId + " does not exist.");
        }
        if (!"ACTIVE".equalsIgnoreCase(student.getStatus())) {
            throw new ValidationException("Cannot allocate course to student with status '" + student.getStatus() + "'.");
        }

        // Validate Course
        Course course = courseDAO.findById(courseId);
        if (course == null) {
            throw new ResourceNotFoundException("Course with ID " + courseId + " does not exist.");
        }

        // Check if student is already enrolled in this course in the same semester
        if (enrollmentDAO.isStudentEnrolled(studentId, courseId, semester.trim())) {
            throw new DuplicateResourceException(
                "Student " + student.getFullName() + " (" + student.getStudentCode() + ") is already enrolled in " +
                course.getCourseCode() + " for " + semester.trim() + "."
            );
        }

        // Check Course Capacity
        int currentlyEnrolled = courseDAO.getEnrolledCount(courseId, semester.trim());
        if (currentlyEnrolled >= course.getMaxCapacity()) {
            throw new ValidationException(
                "Course " + course.getCourseCode() + " has reached its maximum capacity (" +
                currentlyEnrolled + "/" + course.getMaxCapacity() + ") for semester " + semester.trim() + "."
            );
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setCourseId(courseId);
        enrollment.setSemester(semester.trim());
        enrollment.setEnrollmentDate(LocalDate.now());
        enrollment.setStatus("ENROLLED");

        return enrollmentDAO.save(enrollment);
    }

    @Override
    public boolean dropCourse(int enrollmentId) {
        Enrollment existing = enrollmentDAO.findById(enrollmentId);
        if (existing == null) {
            throw new ResourceNotFoundException("Enrollment with ID " + enrollmentId + " does not exist.");
        }
        return enrollmentDAO.deleteById(enrollmentId);
    }

    @Override
    public Enrollment getEnrollmentById(int id) {
        Enrollment e = enrollmentDAO.findById(id);
        if (e == null) {
            throw new ResourceNotFoundException("Enrollment with ID " + id + " not found.");
        }
        return e;
    }

    @Override
    public List<Enrollment> getAllEnrollments() {
        return enrollmentDAO.findAllWithDetails();
    }

    @Override
    public List<Enrollment> getEnrollmentsByStudent(int studentId) {
        return enrollmentDAO.findByStudentId(studentId);
    }

    @Override
    public List<Enrollment> getEnrollmentsByCourse(int courseId) {
        return enrollmentDAO.findByCourseId(courseId);
    }

    @Override
    public int getTotalEnrollmentsCount() {
        return enrollmentDAO.count();
    }
}
