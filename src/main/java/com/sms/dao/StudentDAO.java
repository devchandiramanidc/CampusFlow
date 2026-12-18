package com.sms.dao;

import com.sms.model.Student;

import java.util.List;

/**
 * Data Access Object contract for Student entity.
 */
public interface StudentDAO extends BaseDAO<Student, Integer> {
    Student findByCode(String studentCode);
    Student findByEmail(String email);
    List<Student> search(String keyword);
    int count();
}
