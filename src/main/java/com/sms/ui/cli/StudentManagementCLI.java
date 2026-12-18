package com.sms.ui.cli;

import com.sms.exception.SMSException;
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
import com.sms.service.impl.CourseServiceImpl;
import com.sms.service.impl.EnrollmentServiceImpl;
import com.sms.service.impl.GeminiAIServiceImpl;
import com.sms.service.impl.MarksServiceImpl;
import com.sms.service.impl.StudentServiceImpl;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Interactive Console / Terminal User Interface for Student Management System.
 */
public class StudentManagementCLI {

    private final StudentService studentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final MarksService marksService;
    private final AIService aiService;
    private final Scanner scanner;

    public StudentManagementCLI() {
        this.studentService = new StudentServiceImpl();
        this.courseService = new CourseServiceImpl();
        this.enrollmentService = new EnrollmentServiceImpl();
        this.marksService = new MarksServiceImpl();
        this.aiService = new GeminiAIServiceImpl();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean exit = false;
        while (!exit) {
            printMainMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleStudentMenu();
                    break;
                case "2":
                    handleCourseMenu();
                    break;
                case "3":
                    handleAllocationMenu();
                    break;
                case "4":
                    handleMarksMenu();
                    break;
                case "5":
                    handleReportCard();
                    break;
                case "6":
                    handleAIMenu();
                    break;
                case "0":
                    exit = true;
                    System.out.println("\nExiting Campus Flow. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid selection. Please choose an option from the menu.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n=======================================================");
        System.out.println("       CAMPUS FLOW — STUDENT MANAGEMENT SYSTEM       ");
        System.out.println("=======================================================");
        System.out.println("  1. Student Registration & Management (CRUD)");
        System.out.println("  2. Course Catalog Management (CRUD)");
        System.out.println("  3. Course Allocation / Enrollment");
        System.out.println("  4. Marks & Grading Management");
        System.out.println("  5. Generate Student Report Card / Transcript");
        System.out.println("  6. AI Academic Assistant (Insights & Q&A)");
        System.out.println("  0. Exit");
        System.out.print("Enter your choice: ");
    }

    // =========================================================================
    // STUDENT CRUD
    // =========================================================================
    private void handleStudentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- STUDENT MANAGEMENT ---");
            System.out.println("1. Register New Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student (by ID, Code, Name)");
            System.out.println("4. Update Student Details");
            System.out.println("5. Delete Student");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        registerStudent();
                        break;
                    case "2":
                        viewAllStudents();
                        break;
                    case "3":
                        searchStudent();
                        break;
                    case "4":
                        updateStudent();
                        break;
                    case "5":
                        deleteStudent();
                        break;
                    case "0":
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (SMSException e) {
                System.err.println("[Error] " + e.getMessage());
            } catch (Exception e) {
                System.err.println("[Unexpected Error] " + e.getMessage());
            }
        }
    }

    private void registerStudent() {
        System.out.println("\n--- Register New Student ---");
        System.out.print("Student Code (e.g. STU1005): ");
        String code = scanner.nextLine().trim();

        System.out.print("First Name: ");
        String firstName = scanner.nextLine().trim();

        System.out.print("Last Name: ");
        String lastName = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();

        System.out.print("Date of Birth (YYYY-MM-DD) [Optional, press Enter to skip]: ");
        String dobStr = scanner.nextLine().trim();
        LocalDate dob = null;
        if (!dobStr.isEmpty()) {
            try {
                dob = LocalDate.parse(dobStr);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format, skipping DOB.");
            }
        }

        System.out.print("Gender (Male/Female/Other): ");
        String gender = scanner.nextLine().trim();

        System.out.print("Department (e.g. Computer Science): ");
        String dept = scanner.nextLine().trim();

        Student s = new Student();
        s.setStudentCode(code);
        s.setFirstName(firstName);
        s.setLastName(lastName);
        s.setEmail(email);
        s.setPhone(phone);
        s.setDateOfBirth(dob);
        s.setGender(gender);
        s.setDepartment(dept);
        s.setStatus("ACTIVE");

        Student registered = studentService.registerStudent(s);
        System.out.println(">> Student registered successfully! Assigned DB ID: " + registered.getId());
        System.out.print("Would you like to enter/edit marks for this student now? (y/N): ");
        String enterNow = scanner.nextLine().trim();
        if ("y".equalsIgnoreCase(enterNow)) {
            System.out.print("Enter Course ID to assign marks: ");
            int cid = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter Semester [Fall 2026]: ");
            String sem = scanner.nextLine().trim();
            if (sem.isEmpty()) sem = "Fall 2026";

            System.out.print("Assignment Marks (max 20): ");
            double a = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Midterm Marks (max 30): ");
            double m = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Final Exam Marks (max 50): ");
            double f = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Remarks: ");
            String rem = scanner.nextLine().trim();

            Marks savedMarks = marksService.recordOrUpdateMarks(registered.getId(), cid, sem, a, m, f, rem);
            System.out.println(">> Marks recorded successfully!");
            System.out.printf("   Total: %.2f/100 | Grade: %s | Grade Point: %.2f\n",
                    savedMarks.getTotalMarks(), savedMarks.getGrade(), savedMarks.getGradePoint());
        }
    }

    private void viewAllStudents() {
        List<Student> list = studentService.getAllStudents();
        if (list.isEmpty()) {
            System.out.println("No students found in the database.");
            return;
        }
        System.out.println("\n---------------------------------------------------------------------------------------------");
        System.out.printf("%-5s | %-10s | %-22s | %-25s | %-18s | %-8s\n", "ID", "Code", "Name", "Email", "Department", "Status");
        System.out.println("---------------------------------------------------------------------------------------------");
        for (Student s : list) {
            System.out.printf("%-5d | %-10s | %-22s | %-25s | %-18s | %-8s\n",
                    s.getId(), s.getStudentCode(), s.getFullName(), s.getEmail(), s.getDepartment(), s.getStatus());
        }
        System.out.println("---------------------------------------------------------------------------------------------");
        System.out.println("Total: " + list.size() + " students.");
    }

    private void searchStudent() {
        System.out.print("\nEnter keyword to search (code, name, email, department): ");
        String kw = scanner.nextLine().trim();
        List<Student> list = studentService.searchStudents(kw);
        if (list.isEmpty()) {
            System.out.println("No matching students found.");
            return;
        }
        for (Student s : list) {
            System.out.println("ID: " + s.getId() + " | Code: " + s.getStudentCode() + " | Name: " + s.getFullName() +
                               " | Email: " + s.getEmail() + " | Dept: " + s.getDepartment());
        }
    }

    private void updateStudent() {
        System.out.print("\nEnter Student ID to update: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        Student s = studentService.getStudentById(id);

        System.out.print("First Name [" + s.getFirstName() + "]: ");
        String fn = scanner.nextLine().trim();
        if (!fn.isEmpty()) s.setFirstName(fn);

        System.out.print("Last Name [" + s.getLastName() + "]: ");
        String ln = scanner.nextLine().trim();
        if (!ln.isEmpty()) s.setLastName(ln);

        System.out.print("Email [" + s.getEmail() + "]: ");
        String email = scanner.nextLine().trim();
        if (!email.isEmpty()) s.setEmail(email);

        System.out.print("Phone [" + s.getPhone() + "]: ");
        String phone = scanner.nextLine().trim();
        if (!phone.isEmpty()) s.setPhone(phone);

        System.out.print("Department [" + s.getDepartment() + "]: ");
        String dept = scanner.nextLine().trim();
        if (!dept.isEmpty()) s.setDepartment(dept);

        System.out.print("Status [" + s.getStatus() + "] (ACTIVE, INACTIVE, GRADUATED): ");
        String status = scanner.nextLine().trim();
        if (!status.isEmpty()) s.setStatus(status.toUpperCase());

        studentService.updateStudent(s);
        System.out.println(">> Student updated successfully!");
    }

    private void deleteStudent() {
        System.out.print("\nEnter Student ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Are you sure you want to delete student ID " + id + "? (y/N): ");
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("y")) {
            studentService.deleteStudent(id);
            System.out.println(">> Student deleted successfully.");
        } else {
            System.out.println("Operation canceled.");
        }
    }

    // =========================================================================
    // COURSE CRUD
    // =========================================================================
    private void handleCourseMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- COURSE CATALOG MANAGEMENT ---");
            System.out.println("1. Add New Course");
            System.out.println("2. View All Courses");
            System.out.println("3. Search Courses");
            System.out.println("4. Update Course");
            System.out.println("5. Delete Course");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        addCourse();
                        break;
                    case "2":
                        viewAllCourses();
                        break;
                    case "3":
                        searchCourse();
                        break;
                    case "4":
                        updateCourse();
                        break;
                    case "5":
                        deleteCourse();
                        break;
                    case "0":
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (SMSException e) {
                System.err.println("[Error] " + e.getMessage());
            } catch (Exception e) {
                System.err.println("[Unexpected Error] " + e.getMessage());
            }
        }
    }

    private void addCourse() {
        System.out.println("\n--- Add New Course ---");
        System.out.print("Course Code (e.g. CS301): ");
        String code = scanner.nextLine().trim();

        System.out.print("Course Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Credits (1-6): ");
        int credits = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Department: ");
        String dept = scanner.nextLine().trim();

        System.out.print("Instructor: ");
        String instructor = scanner.nextLine().trim();

        System.out.print("Max Capacity (default 40): ");
        String capStr = scanner.nextLine().trim();
        int cap = capStr.isEmpty() ? 40 : Integer.parseInt(capStr);

        Course c = new Course(null, code, name, credits, dept, instructor, cap);
        Course added = courseService.addCourse(c);
        System.out.println(">> Course added successfully! ID: " + added.getId());
    }

    private void viewAllCourses() {
        List<Course> list = courseService.getAllCourses();
        if (list.isEmpty()) {
            System.out.println("No courses registered.");
            return;
        }
        System.out.println("\n--------------------------------------------------------------------------------------------");
        System.out.printf("%-5s | %-10s | %-32s | %-8s | %-20s | %-6s\n", "ID", "Code", "Name", "Credits", "Instructor", "Cap");
        System.out.println("--------------------------------------------------------------------------------------------");
        for (Course c : list) {
            System.out.printf("%-5d | %-10s | %-32s | %-8d | %-20s | %-6d\n",
                    c.getId(), c.getCourseCode(), c.getCourseName(), c.getCredits(), c.getInstructor(), c.getMaxCapacity());
        }
        System.out.println("--------------------------------------------------------------------------------------------");
    }

    private void searchCourse() {
        System.out.print("\nEnter keyword to search courses: ");
        String kw = scanner.nextLine().trim();
        List<Course> list = courseService.searchCourses(kw);
        for (Course c : list) {
            System.out.println(c.getId() + ": " + c.getCourseCode() + " - " + c.getCourseName() + " (" + c.getCredits() + " cr, " + c.getInstructor() + ")");
        }
    }

    private void updateCourse() {
        System.out.print("\nEnter Course ID to update: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        Course c = courseService.getCourseById(id);

        System.out.print("Course Name [" + c.getCourseName() + "]: ");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) c.setCourseName(name);

        System.out.print("Credits [" + c.getCredits() + "]: ");
        String cr = scanner.nextLine().trim();
        if (!cr.isEmpty()) c.setCredits(Integer.parseInt(cr));

        System.out.print("Instructor [" + c.getInstructor() + "]: ");
        String inst = scanner.nextLine().trim();
        if (!inst.isEmpty()) c.setInstructor(inst);

        System.out.print("Max Capacity [" + c.getMaxCapacity() + "]: ");
        String cap = scanner.nextLine().trim();
        if (!cap.isEmpty()) c.setMaxCapacity(Integer.parseInt(cap));

        courseService.updateCourse(c);
        System.out.println(">> Course updated successfully!");
    }

    private void deleteCourse() {
        System.out.print("\nEnter Course ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Are you sure? All related enrollments and marks will be removed. (y/N): ");
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("y")) {
            courseService.deleteCourse(id);
            System.out.println(">> Course deleted successfully.");
        }
    }

    // =========================================================================
    // COURSE ALLOCATION / ENROLLMENT
    // =========================================================================
    private void handleAllocationMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- COURSE ALLOCATION / ENROLLMENT ---");
            System.out.println("1. Allocate Course to Student");
            System.out.println("2. View All Allocations");
            System.out.println("3. Drop / Cancel Allocation");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        allocateCourse();
                        break;
                    case "2":
                        viewAllAllocations();
                        break;
                    case "3":
                        dropAllocation();
                        break;
                    case "0":
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (SMSException e) {
                System.err.println("[Error] " + e.getMessage());
            } catch (Exception e) {
                System.err.println("[Unexpected Error] " + e.getMessage());
            }
        }
    }

    private void allocateCourse() {
        System.out.println("\n--- Allocate Course to Student ---");
        System.out.print("Enter Student ID: ");
        int studentId = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Enter Course ID: ");
        int courseId = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Semester (e.g. Fall 2026, Spring 2027): ");
        String sem = scanner.nextLine().trim();

        Enrollment enr = enrollmentService.allocateCourse(studentId, courseId, sem);
        System.out.println(">> Course allocated successfully! Enrollment ID: " + enr.getId());
    }

    private void viewAllAllocations() {
        List<Enrollment> list = enrollmentService.getAllEnrollments();
        if (list.isEmpty()) {
            System.out.println("No course allocations found.");
            return;
        }
        System.out.println("\n------------------------------------------------------------------------------------------------");
        System.out.printf("%-5s | %-10s | %-22s | %-10s | %-26s | %-12s\n", "EnrID", "Student", "Name", "Course", "Title", "Semester");
        System.out.println("------------------------------------------------------------------------------------------------");
        for (Enrollment e : list) {
            System.out.printf("%-5d | %-10s | %-22s | %-10s | %-26s | %-12s\n",
                    e.getId(), e.getStudentCode(), e.getStudentName(), e.getCourseCode(), e.getCourseName(), e.getSemester());
        }
        System.out.println("------------------------------------------------------------------------------------------------");
    }

    private void dropAllocation() {
        System.out.print("\nEnter Enrollment ID to drop: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        enrollmentService.dropCourse(id);
        System.out.println(">> Allocation removed successfully.");
    }

    // =========================================================================
    // MARKS MANAGEMENT
    // =========================================================================
    private void handleMarksMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- MARKS & GRADING MANAGEMENT ---");
            System.out.println("1. Enter / Update Marks for Enrollment");
            System.out.println("2. View All Recorded Marks");
            System.out.println("3. View Average Performance");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        recordMarks();
                        break;
                    case "2":
                        viewAllMarks();
                        break;
                    case "3":
                        System.out.printf(">> Overall System Average Score: %.2f%%\n", marksService.getSystemAverageMarks());
                        break;
                    case "0":
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (SMSException e) {
                System.err.println("[Error] " + e.getMessage());
            } catch (Exception e) {
                System.err.println("[Unexpected Error] " + e.getMessage());
            }
        }
    }

    private void recordMarks() {
        System.out.println("\n--- Enter / Update Marks ---");
        System.out.println("1. Enter marks by Student ID & Course ID (Auto-allocates if not enrolled)");
        System.out.println("2. Enter marks by Enrollment ID");
        System.out.print("Select option (default 1): ");
        String opt = scanner.nextLine().trim();

        int studentId = 0, courseId = 0, enrId = 0;
        String semester = "Fall 2026";
        boolean byStudentCourse = !"2".equals(opt);

        if (byStudentCourse) {
            System.out.print("Enter Student ID: ");
            studentId = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter Course ID: ");
            courseId = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter Semester [Fall 2026]: ");
            String s = scanner.nextLine().trim();
            if (!s.isEmpty()) semester = s;
        } else {
            System.out.print("Enter Enrollment ID: ");
            enrId = Integer.parseInt(scanner.nextLine().trim());
        }

        System.out.print("Assignment Marks (max 20): ");
        double assign = Double.parseDouble(scanner.nextLine().trim());

        System.out.print("Midterm Marks (max 30): ");
        double midterm = Double.parseDouble(scanner.nextLine().trim());

        System.out.print("Final Exam Marks (max 50): ");
        double finalExam = Double.parseDouble(scanner.nextLine().trim());

        System.out.print("Instructor Remarks: ");
        String remarks = scanner.nextLine().trim();

        Marks m;
        if (byStudentCourse) {
            m = marksService.recordOrUpdateMarks(studentId, courseId, semester, assign, midterm, finalExam, remarks);
        } else {
            m = marksService.recordMarks(enrId, assign, midterm, finalExam, remarks);
        }
        System.out.println(">> Marks recorded successfully!");
        System.out.printf("   Total: %.2f/100 | Grade: %s | Grade Point: %.2f\n",
                m.getTotalMarks(), m.getGrade(), m.getGradePoint());
    }

    private void viewAllMarks() {
        List<Marks> list = marksService.getAllMarks();
        if (list.isEmpty()) {
            System.out.println("No marks recorded yet.");
            return;
        }
        System.out.println("\n-----------------------------------------------------------------------------------------------------------");
        System.out.printf("%-5s | %-10s | %-20s | %-10s | %-6s | %-6s | %-6s | %-7s | %-5s | %-4s\n",
                "ID", "Student", "Name", "Course", "Assign", "Mid", "Final", "Total", "Grade", "GP");
        System.out.println("-----------------------------------------------------------------------------------------------------------");
        for (Marks m : list) {
            System.out.printf("%-5d | %-10s | %-20s | %-10s | %-6.1f | %-6.1f | %-6.1f | %-7.1f | %-5s | %-4.1f\n",
                    m.getId(), m.getStudentCode(), m.getStudentName(), m.getCourseCode(),
                    m.getAssignmentMarks(), m.getMidtermMarks(), m.getFinalMarks(),
                    m.getTotalMarks(), m.getGrade(), m.getGradePoint());
        }
        System.out.println("-----------------------------------------------------------------------------------------------------------");
    }

    // =========================================================================
    // REPORT CARD / TRANSCRIPT
    // =========================================================================
    private void handleReportCard() {
        try {
            System.out.println("\n--- GENERATE STUDENT REPORT CARD / TRANSCRIPT ---");
            System.out.print("Enter Student ID: ");
            int studentId = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter Semester (or 'All'): ");
            String semester = scanner.nextLine().trim();

            StudentReportCard report = marksService.generateReportCard(studentId, semester);
            Student s = report.getStudent();

            System.out.println("\n===============================================================================");
            System.out.println("                          OFFICIAL ACADEMIC TRANSCRIPT                         ");
            System.out.println("===============================================================================");
            System.out.println(" Student Code : " + s.getStudentCode() + "           Name       : " + s.getFullName());
            System.out.println(" Department   : " + s.getDepartment()  + "           Semester   : " + report.getSemester());
            System.out.println(" Status       : " + s.getStatus()     + "           Email      : " + s.getEmail());
            System.out.println("-------------------------------------------------------------------------------");
            System.out.printf("%-10s | %-28s | %-7s | %-7s | %-6s | %-5s\n", "Code", "Course Name", "Credits", "Score", "Grade", "GP");
            System.out.println("-------------------------------------------------------------------------------");

            for (Marks m : report.getCourseMarksList()) {
                System.out.printf("%-10s | %-28s | %-7d | %-7.1f | %-6s | %-5.1f\n",
                        m.getCourseCode(), m.getCourseName(), m.getCredits(), m.getTotalMarks(), m.getGrade(), m.getGradePoint());
            }

            System.out.println("-------------------------------------------------------------------------------");
            System.out.printf(" Total Credits Earned: %-5d | Semester GPA: %-5.2f | Overall Average: %.2f%%\n",
                    report.getTotalCredits(), report.getGpa(), report.getOverallPercentage());
            System.out.println("===============================================================================");
        } catch (SMSException e) {
            System.err.println("[Error] " + e.getMessage());
        }
    }

    // =========================================================================
    // AI ACADEMIC ASSISTANT
    // =========================================================================
    private void handleAIMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- AI ACADEMIC ASSISTANT (" + aiService.getModeLabel() + ") ---");
            System.out.println("1. Student Performance Insights & Study Plan");
            System.out.println("2. Cohort / Class Analytics Summary");
            System.out.println("3. Ask AI Assistant a Question");
            System.out.println("4. Recommend Next Courses for Student");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        System.out.print("Enter Student ID: ");
                        int sid = Integer.parseInt(scanner.nextLine().trim());
                        System.out.println("\n" + aiService.generateStudentInsightsAsync(sid).join());
                        break;
                    case "2":
                        System.out.println("\n" + aiService.generateCohortSummaryAsync().join());
                        break;
                    case "3":
                        System.out.print("Enter your question: ");
                        String q = scanner.nextLine().trim();
                        System.out.println("\n" + aiService.askAssistantAsync(q).join());
                        break;
                    case "4":
                        System.out.print("Enter Student ID: ");
                        int recSid = Integer.parseInt(scanner.nextLine().trim());
                        System.out.println("\n" + aiService.recommendCoursesAsync(recSid).join());
                        break;
                    case "0":
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (SMSException e) {
                System.err.println("[Error] " + e.getMessage());
            } catch (Exception e) {
                System.err.println("[Unexpected Error] " + e.getMessage());
            }
        }
    }
}
