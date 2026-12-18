package com.sms.service.impl;

import com.sms.dao.StudentDAO;
import com.sms.dao.impl.StudentDAOImpl;
import com.sms.exception.DuplicateResourceException;
import com.sms.exception.ResourceNotFoundException;
import com.sms.model.Student;
import com.sms.service.StudentService;
import com.sms.util.ValidationUtils;

import java.util.List;

/**
 * Service implementation for Student operations.
 * Implements input validation, business constraints, and delegates to StudentDAO.
 */
public class StudentServiceImpl implements StudentService {

    private final StudentDAO studentDAO;

    public StudentServiceImpl() {
        this.studentDAO = new StudentDAOImpl();
    }

    public StudentServiceImpl(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    @Override
    public Student registerStudent(Student student) {
        validateStudentInput(student);

        // Check if student code is already in use
        if (studentDAO.findByCode(student.getStudentCode().trim()) != null) {
            throw new DuplicateResourceException("Student code '" + student.getStudentCode() + "' is already registered.");
        }

        // Check if email is already in use
        if (studentDAO.findByEmail(student.getEmail().trim()) != null) {
            throw new DuplicateResourceException("Email address '" + student.getEmail() + "' is already registered.");
        }

        student.setStudentCode(student.getStudentCode().trim().toUpperCase());
        student.setEmail(student.getEmail().trim().toLowerCase());
        student.setFirstName(student.getFirstName().trim());
        student.setLastName(student.getLastName().trim());

        return studentDAO.save(student);
    }

    @Override
    public Student updateStudent(Student student) {
        if (student.getId() == null) {
            throw new IllegalArgumentException("Student ID cannot be null for update.");
        }
        validateStudentInput(student);

        Student existing = studentDAO.findById(student.getId());
        if (existing == null) {
            throw new ResourceNotFoundException("Student with ID " + student.getId() + " does not exist.");
        }

        // Check uniqueness of code if changed
        Student codeHolder = studentDAO.findByCode(student.getStudentCode().trim());
        if (codeHolder != null && !codeHolder.getId().equals(student.getId())) {
            throw new DuplicateResourceException("Student code '" + student.getStudentCode() + "' is already in use by another student.");
        }

        // Check uniqueness of email if changed
        Student emailHolder = studentDAO.findByEmail(student.getEmail().trim());
        if (emailHolder != null && !emailHolder.getId().equals(student.getId())) {
            throw new DuplicateResourceException("Email address '" + student.getEmail() + "' is already in use by another student.");
        }

        student.setStudentCode(student.getStudentCode().trim().toUpperCase());
        student.setEmail(student.getEmail().trim().toLowerCase());
        student.setFirstName(student.getFirstName().trim());
        student.setLastName(student.getLastName().trim());

        return studentDAO.update(student);
    }

    @Override
    public boolean deleteStudent(int id) {
        Student existing = studentDAO.findById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("Student with ID " + id + " does not exist.");
        }
        return studentDAO.deleteById(id);
    }

    @Override
    public Student getStudentById(int id) {
        Student s = studentDAO.findById(id);
        if (s == null) {
            throw new ResourceNotFoundException("Student with ID " + id + " not found.");
        }
        return s;
    }

    @Override
    public Student getStudentByCode(String studentCode) {
        Student s = studentDAO.findByCode(studentCode);
        if (s == null) {
            throw new ResourceNotFoundException("Student with code " + studentCode + " not found.");
        }
        return s;
    }

    @Override
    public List<Student> getAllStudents() {
        return studentDAO.findAll();
    }

    @Override
    public List<Student> searchStudents(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return studentDAO.findAll();
        }
        return studentDAO.search(keyword.trim());
    }

    @Override
    public int getTotalStudentsCount() {
        return studentDAO.count();
    }

    private void validateStudentInput(Student s) {
        ValidationUtils.requireNonEmpty(s.getStudentCode(), "Student Code");
        ValidationUtils.requireNonEmpty(s.getFirstName(), "First Name");
        ValidationUtils.requireNonEmpty(s.getLastName(), "Last Name");
        ValidationUtils.validateEmail(s.getEmail());
        ValidationUtils.validatePhone(s.getPhone());
        ValidationUtils.requireNonEmpty(s.getDepartment(), "Department");
    }
}
