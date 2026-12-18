package com.sms.model;

import java.time.LocalDate;

/**
 * Concrete Student entity inheriting common attributes from Person.
 * Demonstrates OOP Inheritance and Encapsulation.
 */
public class Student extends Person {
    private String studentCode;
    private String department;
    private LocalDate enrollmentDate;
    private String status; // ACTIVE, INACTIVE, GRADUATED, SUSPENDED

    public Student() {
        super();
        this.status = "ACTIVE";
        this.enrollmentDate = LocalDate.now();
    }

    public Student(Integer id, String studentCode, String firstName, String lastName,
                   String email, String phone, LocalDate dateOfBirth, String gender,
                   String department, LocalDate enrollmentDate, String status) {
        super(id, firstName, lastName, email, phone, dateOfBirth, gender);
        this.studentCode = studentCode;
        this.department = department;
        this.enrollmentDate = enrollmentDate != null ? enrollmentDate : LocalDate.now();
        this.status = status != null ? status : "ACTIVE";
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return studentCode + " - " + getFullName() + " (" + department + ")";
    }
}
