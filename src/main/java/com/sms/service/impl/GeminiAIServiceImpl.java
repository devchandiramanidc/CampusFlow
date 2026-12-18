package com.sms.service.impl;

import com.sms.model.Course;
import com.sms.model.Enrollment;
import com.sms.model.Marks;
import com.sms.model.Student;
import com.sms.model.StudentReportCard;
import com.sms.service.AIService;
import com.sms.service.CourseService;
import com.sms.service.EnrollmentService;
import com.sms.service.MarksService;
import com.sms.service.StudentService;
import com.sms.util.GeminiClient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Gemini-powered AI Service with non-blocking execution, TTL caching,
 * and instant local heuristic fallback when offline or unconfigured.
 */
public class GeminiAIServiceImpl implements AIService {

    private final GeminiClient geminiClient;
    private final StudentService studentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final MarksService marksService;

    public GeminiAIServiceImpl() {
        this.geminiClient = GeminiClient.getInstance();
        this.studentService = new StudentServiceImpl();
        this.courseService = new CourseServiceImpl();
        this.enrollmentService = new EnrollmentServiceImpl();
        this.marksService = new MarksServiceImpl();
    }

    @Override
    public boolean isGeminiEnabled() {
        return geminiClient.isConfigured();
    }

    @Override
    public String getModeLabel() {
        return isGeminiEnabled()
                ? "Gemini AI (" + geminiClient.getModel() + ")"
                : "Local Smart Analytics (Set GEMINI_API_KEY for Gemini Cloud AI)";
    }

    @Override
    public CompletableFuture<String> generateStudentInsightsAsync(int studentId) {
        return CompletableFuture.supplyAsync(() -> {
            StudentReportCard card = marksService.generateReportCard(studentId, "All");
            Student s = card.getStudent();
            List<Marks> marksList = card.getCourseMarksList();

            StringBuilder prompt = new StringBuilder();
            prompt.append("You are an academic advisor. Provide a concise, actionable performance analysis ");
            prompt.append("and 3-step study plan in plain text (no markdown asterisks) for:\n");
            prompt.append("Student: ").append(s.getFullName()).append(" (").append(s.getStudentCode()).append(")\n");
            prompt.append("Department: ").append(s.getDepartment()).append(" | Status: ").append(s.getStatus()).append("\n");
            prompt.append(String.format("GPA: %.2f | Average: %.2f%% | Credits: %d\n",
                    card.getGpa(), card.getOverallPercentage(), card.getTotalCredits()));

            if (marksList.isEmpty()) {
                prompt.append("Courses: No graded courses recorded yet.\n");
            } else {
                prompt.append("Course Breakdown:\n");
                for (Marks m : marksList) {
                    prompt.append(String.format("- %s (%s): Assign %.1f/20, Mid %.1f/30, Final %.1f/50 -> %.1f/100 (%s)\n",
                            m.getCourseCode(), m.getCourseName(),
                            m.getAssignmentMarks(), m.getMidtermMarks(), m.getFinalMarks(),
                            m.getTotalMarks(), m.getGrade()));
                }
            }

            String cacheKey = "student_insights_" + studentId + "_" + marksList.size() + "_" + card.getOverallPercentage();
            String aiText = geminiClient.generateTextAsync(cacheKey, prompt.toString()).join();
            if (aiText != null && !aiText.isEmpty()) {
                return aiText;
            }
            return buildLocalStudentInsights(card);
        });
    }

    @Override
    public CompletableFuture<String> generateMarksRemarksAsync(
            String studentName, String courseName,
            double assignment, double midterm, double finalExam) {

        Marks preview = new Marks(null, null, assignment, midterm, finalExam, "");
        String cacheKey = String.format("remarks_%.1f_%.1f_%.1f_%s",
                assignment, midterm, finalExam, courseName == null ? "" : courseName);

        if (!geminiClient.isConfigured()) {
            return CompletableFuture.completedFuture(buildLocalRemarks(preview));
        }

        String prompt = String.format(
                "Write a single concise, constructive instructor remark (max 15 words, plain text) for student %s in %s. " +
                "Scores: Assignment %.1f/20, Midterm %.1f/30, Final %.1f/50, Total %.1f/100 (Grade %s).",
                studentName != null ? studentName : "Student",
                courseName != null ? courseName : "Course",
                assignment, midterm, finalExam, preview.getTotalMarks(), preview.getGrade());

        return geminiClient.generateTextAsync(cacheKey, prompt)
                .thenApply(res -> (res != null && !res.isEmpty()) ? res.replace("\n", " ").trim() : buildLocalRemarks(preview));
    }

    @Override
    public CompletableFuture<String> generateCohortSummaryAsync() {
        return CompletableFuture.supplyAsync(() -> {
            List<Student> students = studentService.getAllStudents();
            List<Course> courses = courseService.getAllCourses();
            List<Enrollment> enrollments = enrollmentService.getAllEnrollments();
            List<Marks> allMarks = marksService.getAllMarks();

            String context = buildCompactCohortContext(students, courses, enrollments, allMarks);
            String prompt = "You are an academic dean assistant. Summarize key trends, top performers, " +
                    "at-risk students (score < 60), and 3 recommendations in clean plain text (no markdown):\n" + context;

            String cacheKey = "cohort_" + students.size() + "_" + courses.size() + "_" + allMarks.size();
            String aiText = geminiClient.generateTextAsync(cacheKey, prompt).join();
            if (aiText != null && !aiText.isEmpty()) {
                return aiText;
            }
            return buildLocalCohortSummary(students, courses, enrollments, allMarks);
        });
    }

    @Override
    public CompletableFuture<String> recommendCoursesAsync(int studentId) {
        return CompletableFuture.supplyAsync(() -> {
            Student s = studentService.getStudentById(studentId);
            List<Course> allCourses = courseService.getAllCourses();
            List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(studentId);
            List<Marks> marks = marksService.getMarksByStudent(studentId);

            java.util.Set<Integer> enrolledIds = enrollments.stream()
                    .map(Enrollment::getCourseId)
                    .collect(Collectors.toSet());

            List<Course> available = allCourses.stream()
                    .filter(c -> !enrolledIds.contains(c.getId()))
                    .collect(Collectors.toList());

            if (available.isEmpty()) {
                return s.getFullName() + " is already enrolled in all available courses in the catalog.";
            }

            StringBuilder prompt = new StringBuilder();
            prompt.append("You are an academic course advisor. Recommend the best 2-3 courses from the AVAILABLE list ")
                  .append("for this student in plain text (no markdown):\n")
                  .append("Student: ").append(s.getFullName()).append(" | Dept: ").append(s.getDepartment()).append("\n")
                  .append("Current Avg: ").append(String.format("%.1f%%",
                          marks.stream().mapToDouble(Marks::getTotalMarks).average().orElse(0.0))).append("\n")
                  .append("Available Courses:\n");
            for (Course c : available) {
                prompt.append("- ").append(c.getCourseCode()).append(": ").append(c.getCourseName())
                      .append(" (Dept: ").append(c.getDepartment()).append(", ").append(c.getCredits()).append(" cr)\n");
            }

            String cacheKey = "rec_" + studentId + "_" + enrolledIds.size() + "_" + allCourses.size();
            String aiText = geminiClient.generateTextAsync(cacheKey, prompt.toString()).join();
            if (aiText != null && !aiText.isEmpty()) {
                return aiText;
            }

            StringBuilder local = new StringBuilder();
            local.append("COURSE RECOMMENDATIONS FOR ").append(s.getFullName().toUpperCase()).append("\n");
            local.append("=====================================================\n");
            local.append("Department: ").append(s.getDepartment()).append("\n\nRecommended Courses:\n");
            available.stream()
                    .sorted((a, b) -> {
                        boolean aMatch = a.getDepartment().equalsIgnoreCase(s.getDepartment());
                        boolean bMatch = b.getDepartment().equalsIgnoreCase(s.getDepartment());
                        return Boolean.compare(bMatch, aMatch);
                    })
                    .limit(3)
                    .forEach(c -> {
                        String reason = c.getDepartment().equalsIgnoreCase(s.getDepartment())
                                ? "Core match for " + s.getDepartment()
                                : "Cross-disciplinary elective (" + c.getDepartment() + ")";
                        local.append(String.format("- %s: %s (%d cr, %s) — %s\n",
                                c.getCourseCode(), c.getCourseName(), c.getCredits(), c.getInstructor(), reason));
                    });
            return local.toString();
        });
    }

    @Override
    public CompletableFuture<String> askAssistantAsync(String question) {
        return CompletableFuture.supplyAsync(() -> {
            String q = question == null ? "" : question.trim();
            if (q.isEmpty()) {
                return "Please enter a question about students, courses, enrollments, or marks.";
            }

            List<Student> students = studentService.getAllStudents();
            List<Course> courses = courseService.getAllCourses();
            List<Enrollment> enrollments = enrollmentService.getAllEnrollments();
            List<Marks> allMarks = marksService.getAllMarks();

            String context = buildCompactCohortContext(students, courses, enrollments, allMarks);
            String prompt = "You are the Campus Flow AI Assistant for the Student Management System. Answer concisely in plain text " +
                    "using ONLY the database snapshot below.\n\n" +
                    "DATABASE SNAPSHOT:\n" + context + "\n\nUSER QUESTION: " + q;

            String cacheKey = "ask_" + q.toLowerCase().hashCode() + "_" + students.size() + "_" + allMarks.size();
            String aiText = geminiClient.generateTextAsync(cacheKey, prompt).join();
            if (aiText != null && !aiText.isEmpty()) {
                return aiText;
            }
            return buildLocalQueryAnswer(q, students, courses, allMarks);
        });
    }

    private String buildCompactCohortContext(
            List<Student> students, List<Course> courses,
            List<Enrollment> enrollments, List<Marks> allMarks) {

        StringBuilder sb = new StringBuilder();
        sb.append("Totals: Students=").append(students.size())
          .append(", Courses=").append(courses.size())
          .append(", Enrollments=").append(enrollments.size())
          .append(", GradedRecords=").append(allMarks.size()).append("\n");

        sb.append("Students (up to 25):\n");
        students.stream().limit(25).forEach(s ->
                sb.append("  ").append(s.getStudentCode()).append(" | ").append(s.getFullName())
                  .append(" | ").append(s.getDepartment()).append(" | ").append(s.getStatus()).append("\n"));

        sb.append("Courses:\n");
        courses.stream().limit(20).forEach(c ->
                sb.append("  ").append(c.getCourseCode()).append(" | ").append(c.getCourseName())
                  .append(" (").append(c.getCredits()).append(" cr, ").append(c.getInstructor()).append(")\n"));

        sb.append("Marks (up to 35):\n");
        allMarks.stream().limit(35).forEach(m ->
                sb.append(String.format("  %s (%s) in %s: %.1f/100 (%s)\n",
                        m.getStudentName(), m.getStudentCode(), m.getCourseCode(),
                        m.getTotalMarks(), m.getGrade())));
        return sb.toString();
    }

    private String buildLocalStudentInsights(StudentReportCard card) {
        Student s = card.getStudent();
        List<Marks> list = card.getCourseMarksList();
        StringBuilder sb = new StringBuilder();

        sb.append("ACADEMIC PERFORMANCE INSIGHTS (Fast Local Analysis)\n");
        sb.append("=====================================================\n");
        sb.append("Student    : ").append(s.getFullName()).append(" (").append(s.getStudentCode()).append(")\n");
        sb.append("Department : ").append(s.getDepartment()).append("\n");
        sb.append(String.format("GPA: %.2f | Overall Average: %.2f%% | Credits: %d\n\n",
                card.getGpa(), card.getOverallPercentage(), card.getTotalCredits()));

        if (list.isEmpty()) {
            sb.append("Status: No graded courses recorded yet.\n");
            sb.append("Recommendation: Allocate courses and enter initial assignment/midterm marks to unlock trend insights.");
            return sb.toString();
        }

        double avg = card.getOverallPercentage();
        String standing = avg >= 85 ? "Excellent Standing (Dean's List Trajectory)"
                : avg >= 70 ? "Good Standing (On Track)"
                : avg >= 55 ? "Moderate Standing (Needs Focused Review)"
                : "At-Risk Standing (Immediate Academic Support Recommended)";
        sb.append("Risk / Standing: ").append(standing).append("\n\n");

        Marks best = list.stream().max(Comparator.comparingDouble(Marks::getTotalMarks)).orElse(null);
        Marks weakest = list.stream().min(Comparator.comparingDouble(Marks::getTotalMarks)).orElse(null);

        if (best != null) {
            sb.append(String.format("Strongest Course : %s - %s (%.1f%%, Grade %s)\n",
                    best.getCourseCode(), best.getCourseName(), best.getTotalMarks(), best.getGrade()));
        }
        if (weakest != null && weakest != best) {
            sb.append(String.format("Needs Focus      : %s - %s (%.1f%%, Grade %s)\n",
                    weakest.getCourseCode(), weakest.getCourseName(), weakest.getTotalMarks(), weakest.getGrade()));
        }

        double assignPct = list.stream().mapToDouble(m -> m.getAssignmentMarks() / 20.0 * 100.0).average().orElse(0);
        double midPct = list.stream().mapToDouble(m -> m.getMidtermMarks() / 30.0 * 100.0).average().orElse(0);
        double finalPct = list.stream().mapToDouble(m -> m.getFinalMarks() / 50.0 * 100.0).average().orElse(0);

        sb.append(String.format("\nComponent Averages: Assignments %.1f%% | Midterms %.1f%% | Finals %.1f%%\n",
                assignPct, midPct, finalPct));

        sb.append("\nRecommended Study Plan:\n");
        if (finalPct < midPct) {
            sb.append("1. Prioritize cumulative final-exam practice problems and timed mock tests.\n");
        } else {
            sb.append("1. Maintain consistent weekly revision across all enrolled modules.\n");
        }
        if (assignPct < 75) {
            sb.append("2. Improve coursework consistency by starting assignments earlier.\n");
        } else {
            sb.append("2. Leverage strong coursework habits to reinforce exam readiness.\n");
        }
        if (weakest != null && weakest.getTotalMarks() < 75) {
            sb.append("3. Schedule office hours for ").append(weakest.getCourseCode()).append(".\n");
        } else {
            sb.append("3. Consider advanced electives or peer mentoring in ").append(s.getDepartment()).append(".\n");
        }
        return sb.toString();
    }

    private String buildLocalRemarks(Marks m) {
        double total = m.getTotalMarks();
        if (total >= 90) return "Outstanding mastery across all assessments; exemplary work.";
        if (total >= 80) return "Strong performance with solid conceptual understanding.";
        if (total >= 70) return "Good progress; minor review on exam topics will boost grade.";
        if (total >= 60) return "Satisfactory effort; focus on strengthening core fundamentals.";
        if (total >= 50) return "Passing, but additional practice and office hours recommended.";
        return "At risk; immediate academic support and revision plan needed.";
    }

    private String buildLocalCohortSummary(
            List<Student> students, List<Course> courses,
            List<Enrollment> enrollments, List<Marks> allMarks) {

        StringBuilder sb = new StringBuilder();
        sb.append("COHORT ANALYTICS SUMMARY (Fast Local Analysis)\n");
        sb.append("=====================================================\n");
        sb.append(String.format("Students: %d | Courses: %d | Enrollments: %d | Graded Records: %d\n\n",
                students.size(), courses.size(), enrollments.size(), allMarks.size()));

        if (allMarks.isEmpty()) {
            sb.append("No marks recorded yet. Add student marks to generate cohort analytics.");
            return sb.toString();
        }

        DoubleSummaryStatistics stats = allMarks.stream()
                .mapToDouble(Marks::getTotalMarks)
                .summaryStatistics();
        sb.append(String.format("Score Stats -> Avg: %.2f%% | Highest: %.1f%% | Lowest: %.1f%%\n\n",
                stats.getAverage(), stats.getMax(), stats.getMin()));

        List<Marks> top = allMarks.stream()
                .sorted(Comparator.comparingDouble(Marks::getTotalMarks).reversed())
                .limit(3)
                .collect(Collectors.toList());
        sb.append("Top Performances:\n");
        for (Marks m : top) {
            sb.append(String.format("- %s in %s: %.1f%% (%s)\n",
                    m.getStudentName(), m.getCourseCode(), m.getTotalMarks(), m.getGrade()));
        }

        List<Marks> atRisk = allMarks.stream()
                .filter(m -> m.getTotalMarks() < 60.0)
                .collect(Collectors.toList());
        sb.append("\nStudents Needing Support (< 60%): ").append(atRisk.size()).append("\n");
        for (Marks m : atRisk) {
            sb.append(String.format("- %s (%s) in %s: %.1f%% (%s)\n",
                    m.getStudentName(), m.getStudentCode(), m.getCourseCode(), m.getTotalMarks(), m.getGrade()));
        }

        Map<String, Double> courseAvg = allMarks.stream()
                .collect(Collectors.groupingBy(Marks::getCourseCode,
                        Collectors.averagingDouble(Marks::getTotalMarks)));
        sb.append("\nCourse Averages:\n");
        courseAvg.forEach((code, avg) ->
                sb.append(String.format("- %s: %.1f%%\n", code, avg)));

        return sb.toString();
    }

    private String buildLocalQueryAnswer(
            String question, List<Student> students,
            List<Course> courses, List<Marks> allMarks) {

        String q = question.toLowerCase();
        if (q.contains("top") || q.contains("best") || q.contains("highest")) {
            Marks best = allMarks.stream().max(Comparator.comparingDouble(Marks::getTotalMarks)).orElse(null);
            if (best != null) {
                return String.format("Top score is %s (%s) in %s with %.1f/100 (Grade %s).",
                        best.getStudentName(), best.getStudentCode(), best.getCourseCode(),
                        best.getTotalMarks(), best.getGrade());
            }
            return "No marks records available yet.";
        }
        if (q.contains("risk") || q.contains("struggl") || q.contains("fail") || q.contains("low")) {
            List<Marks> low = allMarks.stream().filter(m -> m.getTotalMarks() < 65.0).collect(Collectors.toList());
            if (low.isEmpty()) {
                return "All graded students are currently scoring 65% or above.";
            }
            StringBuilder sb = new StringBuilder("Students below 65%:\n");
            for (Marks m : low) {
                sb.append(String.format("- %s (%s) in %s: %.1f%% (%s)\n",
                        m.getStudentName(), m.getStudentCode(), m.getCourseCode(), m.getTotalMarks(), m.getGrade()));
            }
            return sb.toString();
        }
        if (q.contains("average") || q.contains("gpa") || q.contains("summary")) {
            return buildLocalCohortSummary(students, courses, new ArrayList<>(), allMarks);
        }
        return String.format(
                "Local Fast Mode Summary: %d students, %d courses, %d graded entries (avg %.1f%%).\n" +
                "Tip: Set the GEMINI_API_KEY environment variable (or gemini.api.key in db.properties) " +
                "for full natural-language Gemini AI responses.",
                students.size(), courses.size(), allMarks.size(),
                allMarks.stream().mapToDouble(Marks::getTotalMarks).average().orElse(0.0));
    }
}
