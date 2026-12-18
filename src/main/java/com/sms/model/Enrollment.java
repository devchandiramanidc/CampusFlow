package com.sms.model;

import java.time.LocalDate;

/**
 * Enrollment entity representing Course Allocation to Students.
 */
public class Enrollment {
    private Integer id;
    private Integer studentId;
    private Integer courseId;
    private String semester;
    private LocalDate enrollmentDate;
    private String status; // ENROLLED, COMPLETED, DROPPED

    // Joined fields for display
    private String studentCode;
    private String studentName;
    private String courseCode;
    private String courseName;
    private int courseCredits;

    public Enrollment() {
        this.enrollmentDate = LocalDate.now();
        this.status = "ENROLLED";
    }

    public Enrollment(Integer id, Integer studentId, Integer courseId, String semester,
                      LocalDate enrollmentDate, String status) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.semester = semester;
        this.enrollmentDate = enrollmentDate != null ? enrollmentDate : LocalDate.now();
        this.status = status != null ? status : "ENROLLED";
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(Integer courseId) {
        this.courseId = courseId;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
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

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public int getCourseCredits() {
        return courseCredits;
    }

    public void setCourseCredits(int courseCredits) {
        this.courseCredits = courseCredits;
    }

    @Override
    public String toString() {
        return "Enrollment #" + id + ": " + studentName + " -> " + courseCode + " (" + semester + ")";
    }
}
