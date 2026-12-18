package com.sms.service;

import com.sms.model.Student;

import java.util.List;

/**
 * Service contract for Student Registration and Management.
 */
public interface StudentService {
    Student registerStudent(Student student);
    Student updateStudent(Student student);
    boolean deleteStudent(int id);
    Student getStudentById(int id);
    Student getStudentByCode(String studentCode);
    List<Student> getAllStudents();
    List<Student> searchStudents(String keyword);
    int getTotalStudentsCount();
}
