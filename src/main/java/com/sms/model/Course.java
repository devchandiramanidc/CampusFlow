package com.sms.model;

/**
 * Course entity representing academic courses.
 */
public class Course {
    private Integer id;
    private String courseCode;
    private String courseName;
    private int credits;
    private String department;
    private String instructor;
    private int maxCapacity;

    public Course() {
        this.maxCapacity = 50;
        this.credits = 3;
    }

    public Course(Integer id, String courseCode, String courseName, int credits,
                  String department, String instructor, int maxCapacity) {
        this.id = id;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.credits = credits;
        this.department = department;
        this.instructor = instructor;
        this.maxCapacity = maxCapacity;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    @Override
    public String toString() {
        return courseCode + " - " + courseName + " (" + credits + " cr)";
    }
}
