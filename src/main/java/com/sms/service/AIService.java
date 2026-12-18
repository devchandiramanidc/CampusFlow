package com.sms.service;

import java.util.concurrent.CompletableFuture;

/**
 * Asynchronous AI Service contract for Student Management System.
 * All operations execute off the UI/main thread via CompletableFuture
 * so core CRUD response times remain unaffected.
 */
public interface AIService {

    boolean isGeminiEnabled();

    String getModeLabel();

    /**
     * Generates personalized academic insights and a study plan for a student.
     */
    CompletableFuture<String> generateStudentInsightsAsync(int studentId);

    /**
     * Generates concise, constructive instructor remarks for a student's course marks.
     */
    CompletableFuture<String> generateMarksRemarksAsync(
            String studentName, String courseName,
            double assignment, double midterm, double finalExam);

    /**
     * Generates a cohort/class-wide performance summary across all students and courses.
     */
    CompletableFuture<String> generateCohortSummaryAsync();

    /**
     * Recommends next courses for a student based on department, current enrollments, and performance.
     */
    CompletableFuture<String> recommendCoursesAsync(int studentId);

    /**
     * Answers a natural-language question grounded in live student, course, and marks data.
     */
    CompletableFuture<String> askAssistantAsync(String question);
}
