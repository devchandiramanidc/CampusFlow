package com.sms.model;

/**
 * Marks entity representing academic assessment for an enrollment.
 */
public class Marks {
    private Integer id;
    private Integer enrollmentId;
    private double assignmentMarks; // out of 20
    private double midtermMarks;    // out of 30
    private double finalMarks;      // out of 50
    private double totalMarks;      // calculated out of 100
    private String grade;           // A+, A, B+, B, C+, C, D, F
    private double gradePoint;      // 4.0, 3.7, 3.3, 3.0, 2.7, 2.3, 2.0, 0.0
    private String remarks;

    // Additional display fields
    private String studentCode;
    private String studentName;
    private String courseCode;
    private String courseName;
    private String semester;
    private int credits;

    public Marks() {
        this.assignmentMarks = 0.0;
        this.midtermMarks = 0.0;
        this.finalMarks = 0.0;
        recalculate();
    }

    public Marks(Integer id, Integer enrollmentId, double assignmentMarks, double midtermMarks,
                 double finalMarks, String remarks) {
        this.id = id;
        this.enrollmentId = enrollmentId;
        this.assignmentMarks = assignmentMarks;
        this.midtermMarks = midtermMarks;
        this.finalMarks = finalMarks;
        this.remarks = remarks;
        recalculate();
    }

    /**
     * Recalculates total marks, letter grade, and grade point based on component scores.
     */
    public void recalculate() {
        this.totalMarks = Math.round((this.assignmentMarks + this.midtermMarks + this.finalMarks) * 100.0) / 100.0;

        if (this.totalMarks >= 90.0) {
            this.grade = "A+";
            this.gradePoint = 4.0;
        } else if (this.totalMarks >= 80.0) {
            this.grade = "A";
            this.gradePoint = 3.7;
        } else if (this.totalMarks >= 75.0) {
            this.grade = "B+";
            this.gradePoint = 3.3;
        } else if (this.totalMarks >= 70.0) {
            this.grade = "B";
            this.gradePoint = 3.0;
        } else if (this.totalMarks >= 65.0) {
            this.grade = "C+";
            this.gradePoint = 2.7;
        } else if (this.totalMarks >= 60.0) {
            this.grade = "C";
            this.gradePoint = 2.3;
        } else if (this.totalMarks >= 50.0) {
            this.grade = "D";
            this.gradePoint = 2.0;
        } else {
            this.grade = "F";
            this.gradePoint = 0.0;
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(Integer enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public double getAssignmentMarks() {
        return assignmentMarks;
    }

    public void setAssignmentMarks(double assignmentMarks) {
        this.assignmentMarks = assignmentMarks;
        recalculate();
    }

    public double getMidtermMarks() {
        return midtermMarks;
    }

    public void setMidtermMarks(double midtermMarks) {
        this.midtermMarks = midtermMarks;
        recalculate();
    }

    public double getFinalMarks() {
        return finalMarks;
    }

    public void setFinalMarks(double finalMarks) {
        this.finalMarks = finalMarks;
        recalculate();
    }

    public double getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(double totalMarks) {
        this.totalMarks = totalMarks;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public double getGradePoint() {
        return gradePoint;
    }

    public void setGradePoint(double gradePoint) {
        this.gradePoint = gradePoint;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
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

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }
}
