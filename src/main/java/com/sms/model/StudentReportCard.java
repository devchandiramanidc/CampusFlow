package com.sms.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Report Card / Academic Transcript DTO encapsulating a student's
 * complete academic records, GPA calculation, and course results.
 */
public class StudentReportCard {
    private Student student;
    private String semester;
    private List<Marks> courseMarksList;
    private double gpa;
    private int totalCredits;
    private double overallPercentage;

    public StudentReportCard(Student student, String semester) {
        this.student = student;
        this.semester = semester;
        this.courseMarksList = new ArrayList<>();
    }

    public void addCourseMarks(Marks marks) {
        courseMarksList.add(marks);
        computeStatistics();
    }

    public void setCourseMarksList(List<Marks> list) {
        this.courseMarksList = list != null ? list : new ArrayList<>();
        computeStatistics();
    }

    private void computeStatistics() {
        if (courseMarksList.isEmpty()) {
            this.gpa = 0.0;
            this.totalCredits = 0;
            this.overallPercentage = 0.0;
            return;
        }

        double totalGradePointsTimesCredits = 0.0;
        int creditsSum = 0;
        double totalMarksSum = 0.0;

        for (Marks m : courseMarksList) {
            int cr = m.getCredits() > 0 ? m.getCredits() : 3;
            creditsSum += cr;
            totalGradePointsTimesCredits += (m.getGradePoint() * cr);
            totalMarksSum += m.getTotalMarks();
        }

        this.totalCredits = creditsSum;
        this.gpa = creditsSum > 0 ? Math.round((totalGradePointsTimesCredits / creditsSum) * 100.0) / 100.0 : 0.0;
        this.overallPercentage = Math.round((totalMarksSum / courseMarksList.size()) * 100.0) / 100.0;
    }

    public Student getStudent() {
        return student;
    }

    public String getSemester() {
        return semester;
    }

    public List<Marks> getCourseMarksList() {
        return courseMarksList;
    }

    public double getGpa() {
        return gpa;
    }

    public int getTotalCredits() {
        return totalCredits;
    }

    public double getOverallPercentage() {
        return overallPercentage;
    }
}
