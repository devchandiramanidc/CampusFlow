package com.sms.ui.gui;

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
import com.sms.util.CsvExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Modern Swing Graphical User Interface for Student Management System.
 * Tailored for Apache NetBeans with native UI responsiveness and visual aesthetics.
 */
public class StudentManagementGUI extends JFrame {

    private final StudentService studentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final MarksService marksService;
    private final AIService aiService;

    // Tabs
    private JTabbedPane tabbedPane;

    // Dashboard widgets
    private JLabel lblTotalStudents;
    private JLabel lblTotalCourses;
    private JLabel lblTotalEnrollments;
    private JLabel lblAverageMarks;

    // Student Tab widgets
    private JTable studentTable;
    private DefaultTableModel studentTableModel;
    private JTextField txtStudentSearch;

    // Course Tab widgets
    private JTable courseTable;
    private DefaultTableModel courseTableModel;
    private JTextField txtCourseSearch;

    // Allocation Tab widgets
    private JTable enrollmentTable;
    private DefaultTableModel enrollmentTableModel;
    private JComboBox<StudentComboItem> cbAllocationStudent;
    private JComboBox<CourseComboItem> cbAllocationCourse;
    private JTextField txtAllocationSemester;

    // Marks Tab widgets
    private JTable marksTable;
    private DefaultTableModel marksTableModel;
    private JComboBox<StudentComboItem> cbMarksStudent;
    private JComboBox<CourseComboItem> cbMarksCourse;
    private JTextField txtMarksSemester;
    private JTextField txtAssignmentMarks;
    private JTextField txtMidtermMarks;
    private JTextField txtFinalMarks;
    private JTextField txtRemarks;
    private JLabel lblPreviewScore;
    private JLabel lblFormMode;
    private Integer editingMarksId = null;

    // Report Tab widgets
    private JComboBox<StudentComboItem> cbReportStudent;
    private JTextField txtReportSemester;
    private JTextArea txtReportOutput;

    // AI Assistant Tab widgets
    private JComboBox<StudentComboItem> cbAIStudent;
    private JTextField txtAIQuestion;
    private JTextArea txtAIOutput;
    private JLabel lblAIStatus;

    public StudentManagementGUI() {
        super("Campus Flow — Student Management System (Advanced Java & JDBC)");
        this.studentService = new StudentServiceImpl();
        this.courseService = new CourseServiceImpl();
        this.enrollmentService = new EnrollmentServiceImpl();
        this.marksService = new MarksServiceImpl();
        this.aiService = new GeminiAIServiceImpl();

        initUI();
        refreshAllData();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 750);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);

        // Header Panel
        JPanel headerPanel = createHeaderPanel();

        // Main Tabbed Pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Students", createStudentsPanel());
        tabbedPane.addTab("Courses", createCoursesPanel());
        tabbedPane.addTab("Course Allocation", createAllocationPanel());
        tabbedPane.addTab("Marks & Grades", createMarksPanel());
        tabbedPane.addTab("Report Card", createReportCardPanel());
        tabbedPane.addTab("AI Assistant", createAIAssistantPanel());

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(headerPanel, BorderLayout.NORTH);
        getContentPane().add(tabbedPane, BorderLayout.CENTER);

        // Auto-refresh when tab switches
        tabbedPane.addChangeListener(e -> refreshActiveTabData());
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(24, 43, 73));
        panel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("Campus Flow");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Student Management System | Advanced Java | JDBC | MySQL");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(180, 200, 230));

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(subtitle);

        // Header Actions (No DB Config button - DB is configured automatically on its own)
        JPanel actionBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        actionBox.setOpaque(false);

        JButton btnRefreshAll = new JButton("Refresh All Data");
        btnRefreshAll.setFocusPainted(false);
        btnRefreshAll.setBackground(new Color(40, 140, 80));
        btnRefreshAll.setForeground(Color.WHITE);
        btnRefreshAll.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefreshAll.addActionListener(e -> refreshAllData());

        actionBox.add(btnRefreshAll);

        panel.add(titleBox, BorderLayout.WEST);
        panel.add(actionBox, BorderLayout.EAST);
        return panel;
    }

    // =========================================================================
    // 1. DASHBOARD PANEL
    // =========================================================================
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Metric Cards Grid
        JPanel cardsGrid = new JPanel(new GridLayout(1, 4, 15, 0));
        cardsGrid.setOpaque(false);

        lblTotalStudents = new JLabel("0", SwingConstants.CENTER);
        lblTotalCourses = new JLabel("0", SwingConstants.CENTER);
        lblTotalEnrollments = new JLabel("0", SwingConstants.CENTER);
        lblAverageMarks = new JLabel("0.0%", SwingConstants.CENTER);

        cardsGrid.add(createMetricCard("Total Students", lblTotalStudents, new Color(41, 128, 185)));
        cardsGrid.add(createMetricCard("Total Courses", lblTotalCourses, new Color(39, 174, 96)));
        cardsGrid.add(createMetricCard("Allocations", lblTotalEnrollments, new Color(142, 68, 173)));
        cardsGrid.add(createMetricCard("Average Score", lblAverageMarks, new Color(211, 84, 0)));

        // Quick Navigation / System Info Box
        JPanel infoPanel = new JPanel(new BorderLayout(10, 10));
        infoPanel.setBorder(new TitledBorder("System Highlights & Clean Architecture"));

        JTextArea infoText = new JTextArea();
        infoText.setEditable(false);
        infoText.setFont(new Font("Monospaced", Font.PLAIN, 13));
        infoText.setBackground(new Color(248, 249, 250));
        infoText.setText(
            "Welcome to Campus Flow — Student Management System (Advanced Java, JDBC, MySQL)\n" +
            "--------------------------------------------------------------------------\n" +
            "• Layered Clean Architecture: Model -> DAO (JDBC) -> Service -> UI (Swing & CLI)\n" +
            "• OOP Principles Applied: Encapsulation, Inheritance (Person -> Student), Polymorphism\n" +
            "• Full CRUD Operations: Student Registration, Course Allocations, Marks Management\n" +
            "• Seamless Marks Editing: Add any student and immediately enter or edit their marks!\n" +
            "• Automatic Database Connectivity: Handled internally on its own without manual setup\n" +
            "--------------------------------------------------------------------------\n" +
            "Select any tab above to begin managing Students, Courses, Allocations, and Marks."
        );
        infoPanel.add(new JScrollPane(infoText), BorderLayout.CENTER);

        panel.add(cardsGrid, BorderLayout.NORTH);
        panel.add(infoPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, Color barColor) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel topBar = new JPanel();
        topBar.setBackground(barColor);
        topBar.setPreferredSize(new Dimension(10, 4));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(new Color(100, 100, 100));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(new Color(30, 30, 30));

        card.add(topBar, BorderLayout.NORTH);
        card.add(titleLabel, BorderLayout.CENTER);
        card.add(valueLabel, BorderLayout.SOUTH);
        return card;
    }

    // =========================================================================
    // 2. STUDENTS MANAGEMENT PANEL
    // =========================================================================
    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(10, 10));
        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBox.add(new JLabel("Search:"));
        txtStudentSearch = new JTextField(18);
        txtStudentSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                loadStudentsTable(txtStudentSearch.getText().trim());
            }
        });
        searchBox.add(txtStudentSearch);

        JPanel buttonBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnAdd = new JButton("Register New Student");
        JButton btnEdit = new JButton("Edit Selected");
        JButton btnEnterMarks = new JButton("Enter / Edit Marks");
        JButton btnDelete = new JButton("Delete");
        JButton btnExport = new JButton("Export CSV");
        JButton btnRefresh = new JButton("Refresh");

        btnAdd.setBackground(new Color(41, 128, 185));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.addActionListener(e -> showStudentDialog(null));

        btnEdit.addActionListener(e -> {
            Student s = getSelectedStudent();
            if (s != null) showStudentDialog(s);
        });

        // Dedicated button allowing instant editing of marks for any selected student!
        btnEnterMarks.setBackground(new Color(211, 84, 0));
        btnEnterMarks.setForeground(Color.WHITE);
        btnEnterMarks.setFocusPainted(false);
        btnEnterMarks.addActionListener(e -> {
            Student s = getSelectedStudent();
            if (s != null) {
                showStudentMarksDialog(s);
            }
        });

        btnDelete.setBackground(new Color(192, 57, 43));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFocusPainted(false);
        btnDelete.addActionListener(e -> deleteSelectedStudent());

        btnExport.addActionListener(e -> exportTableCsv(studentTable, "students_export.csv"));
        btnRefresh.addActionListener(e -> loadStudentsTable(""));

        buttonBox.add(btnAdd);
        buttonBox.add(btnEdit);
        buttonBox.add(btnEnterMarks);
        buttonBox.add(btnDelete);
        buttonBox.add(btnExport);
        buttonBox.add(btnRefresh);

        toolbar.add(searchBox, BorderLayout.WEST);
        toolbar.add(buttonBox, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Student Code", "Name", "Email", "Phone", "Department", "Enrollment Date", "Status"};
        studentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        studentTable = new JTable(studentTableModel);
        styleTable(studentTable);

        // Double click on student row to quickly manage/edit marks
        studentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Student s = getSelectedStudent();
                    if (s != null) showStudentMarksDialog(s);
                }
            }
        });

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        return panel;
    }

    private Student getSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int studentId = (int) studentTableModel.getValueAt(selectedRow, 0);
        return studentService.getStudentById(studentId);
    }

    private void deleteSelectedStudent() {
        Student s = getSelectedStudent();
        if (s == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete student: " + s.getFullName() + " (" + s.getStudentCode() + ")?\n" +
                "All associated enrollments and marks will also be deleted.",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                studentService.deleteStudent(s.getId());
                JOptionPane.showMessageDialog(this, "Student deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to delete student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showStudentDialog(Student studentToEdit) {
        boolean isEdit = studentToEdit != null;
        JDialog dialog = new JDialog(this, isEdit ? "Edit Student" : "Register New Student", true);
        dialog.setSize(450, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(8, 2, 8, 8));
        form.setBorder(new EmptyBorder(15, 20, 15, 20));

        JTextField txtCode = new JTextField(isEdit ? studentToEdit.getStudentCode() : "");
        JTextField txtFirst = new JTextField(isEdit ? studentToEdit.getFirstName() : "");
        JTextField txtLast = new JTextField(isEdit ? studentToEdit.getLastName() : "");
        JTextField txtEmail = new JTextField(isEdit ? studentToEdit.getEmail() : "");
        JTextField txtPhone = new JTextField(isEdit ? studentToEdit.getPhone() : "");
        JComboBox<String> cbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        if (isEdit && studentToEdit.getGender() != null) cbGender.setSelectedItem(studentToEdit.getGender());

        JTextField txtDept = new JTextField(isEdit ? studentToEdit.getDepartment() : "Computer Science");
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE", "GRADUATED", "SUSPENDED"});
        if (isEdit && studentToEdit.getStatus() != null) cbStatus.setSelectedItem(studentToEdit.getStatus());

        form.add(new JLabel("Student Code:"));
        form.add(txtCode);
        form.add(new JLabel("First Name:"));
        form.add(txtFirst);
        form.add(new JLabel("Last Name:"));
        form.add(txtLast);
        form.add(new JLabel("Email:"));
        form.add(txtEmail);
        form.add(new JLabel("Phone:"));
        form.add(txtPhone);
        form.add(new JLabel("Gender:"));
        form.add(cbGender);
        form.add(new JLabel("Department:"));
        form.add(txtDept);
        form.add(new JLabel("Status:"));
        form.add(cbStatus);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSave = new JButton(isEdit ? "Update" : "Register");
        btnSave.setBackground(new Color(41, 128, 185));
        btnSave.setForeground(Color.WHITE);

        btnSave.addActionListener(e -> {
            try {
                Student s = isEdit ? studentToEdit : new Student();
                s.setStudentCode(txtCode.getText().trim());
                s.setFirstName(txtFirst.getText().trim());
                s.setLastName(txtLast.getText().trim());
                s.setEmail(txtEmail.getText().trim());
                s.setPhone(txtPhone.getText().trim());
                s.setGender((String) cbGender.getSelectedItem());
                s.setDepartment(txtDept.getText().trim());
                s.setStatus((String) cbStatus.getSelectedItem());

                Student savedStudent;
                if (isEdit) {
                    savedStudent = studentService.updateStudent(s);
                    JOptionPane.showMessageDialog(dialog, "Student updated successfully!");
                } else {
                    savedStudent = studentService.registerStudent(s);
                    int enterMarksPrompt = JOptionPane.showConfirmDialog(dialog,
                            "Student registered successfully!\nWould you like to enter marks for this student now?",
                            "Enter Marks Now?", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                    dialog.dispose();
                    refreshAllData();
                    if (enterMarksPrompt == JOptionPane.YES_OPTION) {
                        showStudentMarksDialog(savedStudent);
                    }
                    return;
                }
                dialog.dispose();
                refreshAllData();
            } catch (SMSException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnCancel = new JButton("Cancel");
        btnCancel.addActionListener(e -> dialog.dispose());

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    /**
     * Dedicated dialog allowing direct entering and editing of marks for any student!
     */
    private void showStudentMarksDialog(Student student) {
        JDialog dialog = new JDialog(this, "Enter / Edit Marks for " + student.getFullName() + " (" + student.getStudentCode() + ")", true);
        dialog.setSize(580, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel header = new JPanel(new GridLayout(2, 1, 4, 4));
        header.setBorder(new EmptyBorder(12, 15, 8, 15));
        header.setBackground(new Color(245, 247, 250));
        JLabel lblHeaderName = new JLabel("Student: " + student.getFullName() + " (" + student.getStudentCode() + ")");
        lblHeaderName.setFont(new Font("Segoe UI", Font.BOLD, 15));
        JLabel lblHeaderDept = new JLabel("Department: " + student.getDepartment() + " | Status: " + student.getStatus());
        lblHeaderDept.setForeground(Color.GRAY);
        header.add(lblHeaderName);
        header.add(lblHeaderDept);

        // Form
        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.setBorder(new EmptyBorder(10, 20, 10, 20));

        JComboBox<CourseComboItem> cbCourse = new JComboBox<>();
        List<Course> courses = courseService.getAllCourses();
        for (Course c : courses) {
            cbCourse.addItem(new CourseComboItem(c.getId(), c.getCourseCode() + " - " + c.getCourseName()));
        }

        JTextField txtSemester = new JTextField("Fall 2026");
        JTextField txtAssign = new JTextField("0.0");
        JTextField txtMid = new JTextField("0.0");
        JTextField txtFin = new JTextField("0.0");
        JTextField txtRem = new JTextField("Satisfactory");

        JLabel lblPreview = new JLabel("Preview: 0.00% (F, 0.0 GP)");
        lblPreview.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPreview.setForeground(new Color(41, 128, 185));

        Runnable loadExistingForSelection = () -> {
            CourseComboItem selectedCourse = (CourseComboItem) cbCourse.getSelectedItem();
            if (selectedCourse != null) {
                Marks existing = marksService.getMarksByStudentAndCourse(student.getId(), selectedCourse.id, txtSemester.getText().trim());
                if (existing != null) {
                    txtAssign.setText(String.valueOf(existing.getAssignmentMarks()));
                    txtMid.setText(String.valueOf(existing.getMidtermMarks()));
                    txtFin.setText(String.valueOf(existing.getFinalMarks()));
                    txtRem.setText(existing.getRemarks() != null ? existing.getRemarks() : "");
                    lblPreview.setText(String.format("Preview: %.2f/100 (Grade: %s, GP: %.1f) [Existing Marks Loaded]",
                            existing.getTotalMarks(), existing.getGrade(), existing.getGradePoint()));
                } else {
                    txtAssign.setText("0.0");
                    txtMid.setText("0.0");
                    txtFin.setText("0.0");
                    txtRem.setText("");
                    lblPreview.setText("Preview: No marks recorded yet (Ready to Enter)");
                }
            }
        };

        cbCourse.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                loadExistingForSelection.run();
            }
        });

        KeyAdapter watcher = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                try {
                    double a = Double.parseDouble(txtAssign.getText().trim());
                    double m = Double.parseDouble(txtMid.getText().trim());
                    double f = Double.parseDouble(txtFin.getText().trim());
                    Marks temp = new Marks(null, null, a, m, f, "");
                    lblPreview.setText(String.format("Preview: %.2f/100 (Grade: %s, GP: %.1f)", temp.getTotalMarks(), temp.getGrade(), temp.getGradePoint()));
                } catch (Exception ignored) {
                    lblPreview.setText("Preview: -");
                }
            }
        };
        txtAssign.addKeyListener(watcher);
        txtMid.addKeyListener(watcher);
        txtFin.addKeyListener(watcher);

        form.add(new JLabel("Select Course:"));
        form.add(cbCourse);
        form.add(new JLabel("Semester:"));
        form.add(txtSemester);
        form.add(new JLabel("Assignment (max 20):"));
        form.add(txtAssign);
        form.add(new JLabel("Midterm (max 30):"));
        form.add(txtMid);
        form.add(new JLabel("Final Exam (max 50):"));
        form.add(txtFin);
        form.add(new JLabel("Remarks:"));
        form.add(txtRem);

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.add(form, BorderLayout.CENTER);
        JPanel previewPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        previewPanel.add(lblPreview);
        centerPanel.add(previewPanel, BorderLayout.SOUTH);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnAiRemarks = new JButton("AI Remarks");
        btnAiRemarks.setBackground(new Color(41, 128, 185));
        btnAiRemarks.setForeground(Color.WHITE);
        btnAiRemarks.setFocusPainted(false);
        btnAiRemarks.addActionListener(e -> {
            CourseComboItem selectedCourse = (CourseComboItem) cbCourse.getSelectedItem();
            if (selectedCourse == null) return;
            try {
                double a = Double.parseDouble(txtAssign.getText().trim());
                double m = Double.parseDouble(txtMid.getText().trim());
                double f = Double.parseDouble(txtFin.getText().trim());
                btnAiRemarks.setEnabled(false);
                btnAiRemarks.setText("Generating...");
                aiService.generateMarksRemarksAsync(student.getFullName(), selectedCourse.label, a, m, f)
                        .thenAccept(remark -> SwingUtilities.invokeLater(() -> {
                            txtRem.setText(remark);
                            btnAiRemarks.setText("AI Remarks");
                            btnAiRemarks.setEnabled(true);
                        }));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Enter valid numeric marks first.", "Input Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton btnSave = new JButton("Save / Update Marks");
        btnSave.setBackground(new Color(211, 84, 0));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnSave.addActionListener(e -> {
            CourseComboItem selectedCourse = (CourseComboItem) cbCourse.getSelectedItem();
            if (selectedCourse == null) {
                JOptionPane.showMessageDialog(dialog, "Please select a course.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                double a = Double.parseDouble(txtAssign.getText().trim());
                double m = Double.parseDouble(txtMid.getText().trim());
                double f = Double.parseDouble(txtFin.getText().trim());
                String sem = txtSemester.getText().trim();
                String remarks = txtRem.getText().trim();

                Marks saved = marksService.recordOrUpdateMarks(student.getId(), selectedCourse.id, sem, a, m, f, remarks);
                JOptionPane.showMessageDialog(dialog,
                        String.format("Marks saved successfully for %s!\nCourse: %s | Total: %.2f | Grade: %s | GP: %.1f",
                                student.getFullName(), selectedCourse.label, saved.getTotalMarks(), saved.getGrade(), saved.getGradePoint()),
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numeric scores.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (SMSException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Notice", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> dialog.dispose());

        btnPanel.add(btnAiRemarks);
        btnPanel.add(btnSave);
        btnPanel.add(btnClose);

        dialog.add(header, BorderLayout.NORTH);
        dialog.add(centerPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        // Initial check if first course already has marks
        loadExistingForSelection.run();

        dialog.setVisible(true);
    }

    // =========================================================================
    // 3. COURSES CATALOG PANEL
    // =========================================================================
    private JPanel createCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel toolbar = new JPanel(new BorderLayout(10, 10));
        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBox.add(new JLabel("Search Courses:"));
        txtCourseSearch = new JTextField(20);
        txtCourseSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                loadCoursesTable(txtCourseSearch.getText().trim());
            }
        });
        searchBox.add(txtCourseSearch);

        JPanel buttonBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnAdd = new JButton("Add Course");
        JButton btnEdit = new JButton("Edit Selected");
        JButton btnDelete = new JButton("Delete");
        JButton btnExport = new JButton("Export CSV");
        JButton btnRefresh = new JButton("Refresh");

        btnAdd.setBackground(new Color(39, 174, 96));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.addActionListener(e -> showCourseDialog(null));

        btnEdit.addActionListener(e -> {
            Course c = getSelectedCourse();
            if (c != null) showCourseDialog(c);
        });

        btnDelete.setBackground(new Color(192, 57, 43));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFocusPainted(false);
        btnDelete.addActionListener(e -> deleteSelectedCourse());

        btnRefresh.addActionListener(e -> loadCoursesTable(""));

        buttonBox.add(btnAdd);
        buttonBox.add(btnEdit);
        buttonBox.add(btnDelete);
        buttonBox.add(btnRefresh);

        toolbar.add(searchBox, BorderLayout.WEST);
        toolbar.add(buttonBox, BorderLayout.EAST);

        String[] columns = {"ID", "Course Code", "Course Name", "Credits", "Department", "Instructor", "Max Capacity"};
        courseTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        courseTable = new JTable(courseTableModel);
        styleTable(courseTable);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(courseTable), BorderLayout.CENTER);
        return panel;
    }

    private Course getSelectedCourse() {
        int selectedRow = courseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a course from the table first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int courseId = (int) courseTableModel.getValueAt(selectedRow, 0);
        return courseService.getCourseById(courseId);
    }

    private void deleteSelectedCourse() {
        Course c = getSelectedCourse();
        if (c == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete course: " + c.getCourseCode() + " - " + c.getCourseName() + "?\n" +
                "All associated allocations and marks will also be deleted.",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                courseService.deleteCourse(c.getId());
                JOptionPane.showMessageDialog(this, "Course deleted successfully.");
                refreshAllData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to delete course: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showCourseDialog(Course courseToEdit) {
        boolean isEdit = courseToEdit != null;
        JDialog dialog = new JDialog(this, isEdit ? "Edit Course" : "Add Course", true);
        dialog.setSize(420, 340);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.setBorder(new EmptyBorder(15, 20, 15, 20));

        JTextField txtCode = new JTextField(isEdit ? courseToEdit.getCourseCode() : "");
        JTextField txtName = new JTextField(isEdit ? courseToEdit.getCourseName() : "");
        JSpinner spCredits = new JSpinner(new SpinnerNumberModel(isEdit ? courseToEdit.getCredits() : 3, 1, 10, 1));
        JTextField txtDept = new JTextField(isEdit ? courseToEdit.getDepartment() : "Computer Science");
        JTextField txtInst = new JTextField(isEdit ? courseToEdit.getInstructor() : "");
        JSpinner spCap = new JSpinner(new SpinnerNumberModel(isEdit ? courseToEdit.getMaxCapacity() : 40, 1, 500, 5));

        form.add(new JLabel("Course Code:"));
        form.add(txtCode);
        form.add(new JLabel("Course Name:"));
        form.add(txtName);
        form.add(new JLabel("Credits:"));
        form.add(spCredits);
        form.add(new JLabel("Department:"));
        form.add(txtDept);
        form.add(new JLabel("Instructor:"));
        form.add(txtInst);
        form.add(new JLabel("Max Capacity:"));
        form.add(spCap);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSave = new JButton(isEdit ? "Update" : "Save");
        btnSave.setBackground(new Color(39, 174, 96));
        btnSave.setForeground(Color.WHITE);

        btnSave.addActionListener(e -> {
            try {
                Course c = isEdit ? courseToEdit : new Course();
                c.setCourseCode(txtCode.getText().trim());
                c.setCourseName(txtName.getText().trim());
                c.setCredits((Integer) spCredits.getValue());
                c.setDepartment(txtDept.getText().trim());
                c.setInstructor(txtInst.getText().trim());
                c.setMaxCapacity((Integer) spCap.getValue());

                if (isEdit) {
                    courseService.updateCourse(c);
                    JOptionPane.showMessageDialog(dialog, "Course updated successfully!");
                } else {
                    courseService.addCourse(c);
                    JOptionPane.showMessageDialog(dialog, "Course added successfully!");
                }
                dialog.dispose();
                refreshAllData();
            } catch (SMSException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnCancel = new JButton("Cancel");
        btnCancel.addActionListener(e -> dialog.dispose());

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // =========================================================================
    // 4. COURSE ALLOCATION PANEL
    // =========================================================================
    private JPanel createAllocationPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Form at top for course allocation
        JPanel formCard = new JPanel(new BorderLayout(10, 10));
        formCard.setBorder(new TitledBorder("Allocate Course to Student"));

        JPanel inputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));

        cbAllocationStudent = new JComboBox<>();
        cbAllocationStudent.setPreferredSize(new Dimension(250, 26));

        cbAllocationCourse = new JComboBox<>();
        cbAllocationCourse.setPreferredSize(new Dimension(250, 26));

        txtAllocationSemester = new JTextField("Fall 2026", 10);

        JButton btnAllocate = new JButton("Allocate Course");
        btnAllocate.setBackground(new Color(142, 68, 173));
        btnAllocate.setForeground(Color.WHITE);
        btnAllocate.setFocusPainted(false);
        btnAllocate.addActionListener(e -> allocateCourseAction());

        inputs.add(new JLabel("Student:"));
        inputs.add(cbAllocationStudent);
        inputs.add(new JLabel("Course:"));
        inputs.add(cbAllocationCourse);
        inputs.add(new JLabel("Semester:"));
        inputs.add(txtAllocationSemester);
        inputs.add(btnAllocate);

        formCard.add(inputs, BorderLayout.CENTER);

        // Table of allocations
        JPanel tablePanel = new JPanel(new BorderLayout(8, 8));
        String[] columns = {"Enrollment ID", "Student Code", "Student Name", "Course Code", "Course Title", "Credits", "Semester", "Status"};
        enrollmentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        enrollmentTable = new JTable(enrollmentTableModel);
        styleTable(enrollmentTable);

        JPanel tableToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnDrop = new JButton("Drop Selected Allocation");
        btnDrop.setBackground(new Color(192, 57, 43));
        btnDrop.setForeground(Color.WHITE);
        btnDrop.setFocusPainted(false);
        btnDrop.addActionListener(e -> dropSelectedAllocation());

        tableToolbar.add(btnDrop);
        tablePanel.add(tableToolbar, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(enrollmentTable), BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }

    private void allocateCourseAction() {
        StudentComboItem sItem = (StudentComboItem) cbAllocationStudent.getSelectedItem();
        CourseComboItem cItem = (CourseComboItem) cbAllocationCourse.getSelectedItem();
        String semester = txtAllocationSemester.getText().trim();

        if (sItem == null || cItem == null) {
            JOptionPane.showMessageDialog(this, "Please select both a student and a course.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            enrollmentService.allocateCourse(sItem.id, cItem.id, semester);
            JOptionPane.showMessageDialog(this, "Course allocated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshAllData();
        } catch (SMSException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Allocation Notice", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void dropSelectedAllocation() {
        int selectedRow = enrollmentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an allocation to drop.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int enrId = (int) enrollmentTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Drop allocation #" + enrId + "? Any entered marks will also be dropped.",
                "Confirm Drop", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                enrollmentService.dropCourse(enrId);
                JOptionPane.showMessageDialog(this, "Allocation dropped.");
                refreshAllData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to drop allocation: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // =========================================================================
    // 5. MARKS & GRADES PANEL (With direct Student & Course selection + row-click edit)
    // =========================================================================
    private JPanel createMarksPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Form Card at top
        JPanel formCard = new JPanel(new BorderLayout(8, 8));
        formCard.setBorder(new TitledBorder("Record / Edit Student Marks"));

        JPanel inputGrid = new JPanel(new GridLayout(2, 1, 5, 5));

        // Row 1: Student, Course, Semester selectors
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        cbMarksStudent = new JComboBox<>();
        cbMarksStudent.setPreferredSize(new Dimension(240, 26));

        cbMarksCourse = new JComboBox<>();
        cbMarksCourse.setPreferredSize(new Dimension(240, 26));

        txtMarksSemester = new JTextField("Fall 2026", 8);

        lblFormMode = new JLabel("[New Entry / Auto-Enroll]");
        lblFormMode.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblFormMode.setForeground(new Color(41, 128, 185));

        row1.add(new JLabel("Student:"));
        row1.add(cbMarksStudent);
        row1.add(new JLabel("Course:"));
        row1.add(cbMarksCourse);
        row1.add(new JLabel("Semester:"));
        row1.add(txtMarksSemester);
        row1.add(lblFormMode);

        // Row 2: Marks fields & Save button
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        txtAssignmentMarks = new JTextField("18.0", 5);
        txtMidtermMarks = new JTextField("25.0", 5);
        txtFinalMarks = new JTextField("45.0", 5);
        txtRemarks = new JTextField("Good progress", 12);

        lblPreviewScore = new JLabel("Preview: 88.00% (A, 3.7 GP)");
        lblPreviewScore.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPreviewScore.setForeground(new Color(39, 174, 96));

        JButton btnAiRemarks = new JButton("AI Remarks");
        btnAiRemarks.setBackground(new Color(41, 128, 185));
        btnAiRemarks.setForeground(Color.WHITE);
        btnAiRemarks.setFocusPainted(false);
        btnAiRemarks.addActionListener(e -> generateMarksTabRemarksAsync(btnAiRemarks));

        JButton btnSaveMarks = new JButton("Save / Update Marks");
        btnSaveMarks.setBackground(new Color(211, 84, 0));
        btnSaveMarks.setForeground(Color.WHITE);
        btnSaveMarks.setFocusPainted(false);
        btnSaveMarks.addActionListener(e -> saveMarksAction());

        JButton btnClear = new JButton("Clear Form");
        btnClear.addActionListener(e -> clearMarksForm());

        row2.add(new JLabel("Assign (20):"));
        row2.add(txtAssignmentMarks);
        row2.add(new JLabel("Mid (30):"));
        row2.add(txtMidtermMarks);
        row2.add(new JLabel("Final (50):"));
        row2.add(txtFinalMarks);
        row2.add(new JLabel("Remarks:"));
        row2.add(txtRemarks);
        row2.add(btnAiRemarks);
        row2.add(btnSaveMarks);
        row2.add(btnClear);
        row2.add(lblPreviewScore);

        inputGrid.add(row1);
        inputGrid.add(row2);
        formCard.add(inputGrid, BorderLayout.CENTER);

        // Watchers for dynamic score calculation
        KeyAdapter scoreWatcher = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updateScorePreview();
            }
        };
        txtAssignmentMarks.addKeyListener(scoreWatcher);
        txtMidtermMarks.addKeyListener(scoreWatcher);
        txtFinalMarks.addKeyListener(scoreWatcher);

        // When student or course selection changes, check if existing marks exist and populate!
        ItemEventConsumer selectionWatcher = () -> autoLoadExistingMarksForForm();
        cbMarksStudent.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) selectionWatcher.onItemEvent();
        });
        cbMarksCourse.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) selectionWatcher.onItemEvent();
        });

        // Table Panel with Action buttons
        JPanel tablePanel = new JPanel(new BorderLayout(8, 8));
        JPanel tableToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));

        JButton btnEditSelectedMarks = new JButton("Edit Selected Row");
        btnEditSelectedMarks.setBackground(new Color(41, 128, 185));
        btnEditSelectedMarks.setForeground(Color.WHITE);
        btnEditSelectedMarks.setFocusPainted(false);
        btnEditSelectedMarks.addActionListener(e -> loadSelectedMarksRowIntoForm());

        JButton btnDeleteMarks = new JButton("Delete Marks");
        btnDeleteMarks.setBackground(new Color(192, 57, 43));
        btnDeleteMarks.setForeground(Color.WHITE);
        btnDeleteMarks.setFocusPainted(false);
        btnDeleteMarks.addActionListener(e -> deleteSelectedMarks());

        JButton btnExportMarks = new JButton("Export CSV");
        btnExportMarks.addActionListener(e -> exportTableCsv(marksTable, "marks_export.csv"));

        tableToolbar.add(new JLabel("Click any row to edit:"));
        tableToolbar.add(btnEditSelectedMarks);
        tableToolbar.add(btnDeleteMarks);
        tableToolbar.add(btnExportMarks);

        // Marks Table
        String[] columns = {"ID", "Student Code", "Student Name", "Course Code", "Semester", "Assign (20)", "Mid (30)", "Final (50)", "Total (100)", "Grade", "GP", "Remarks"};
        marksTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        marksTable = new JTable(marksTableModel);
        styleTable(marksTable);

        // Row click in table immediately populates the form for editing!
        marksTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                loadSelectedMarksRowIntoForm();
            }
        });

        tablePanel.add(tableToolbar, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(marksTable), BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }

    private void autoLoadExistingMarksForForm() {
        StudentComboItem sItem = (StudentComboItem) cbMarksStudent.getSelectedItem();
        CourseComboItem cItem = (CourseComboItem) cbMarksCourse.getSelectedItem();
        if (sItem == null || cItem == null) return;

        String semester = txtMarksSemester.getText().trim();
        Marks existing = marksService.getMarksByStudentAndCourse(sItem.id, cItem.id, semester);
        if (existing != null) {
            editingMarksId = existing.getId();
            txtAssignmentMarks.setText(String.valueOf(existing.getAssignmentMarks()));
            txtMidtermMarks.setText(String.valueOf(existing.getMidtermMarks()));
            txtFinalMarks.setText(String.valueOf(existing.getFinalMarks()));
            txtRemarks.setText(existing.getRemarks() != null ? existing.getRemarks() : "");
            lblFormMode.setText("[Editing Marks #" + existing.getId() + "]");
            lblFormMode.setForeground(new Color(211, 84, 0));
            updateScorePreview();
        } else {
            editingMarksId = null;
            lblFormMode.setText("[New Entry / Auto-Enroll]");
            lblFormMode.setForeground(new Color(41, 128, 185));
            updateScorePreview();
        }
    }

    private void loadSelectedMarksRowIntoForm() {
        int selectedRow = marksTable.getSelectedRow();
        if (selectedRow == -1) return;

        int marksId = (int) marksTableModel.getValueAt(selectedRow, 0);
        Marks m = marksService.getAllMarks().stream()
                .filter(x -> x.getId().equals(marksId))
                .findFirst()
                .orElse(null);

        if (m != null) {
            editingMarksId = m.getId();
            selectComboItemById(cbMarksStudent, m.getStudentCode());
            selectComboItemByCode(cbMarksCourse, m.getCourseCode());
            txtMarksSemester.setText(m.getSemester());
            txtAssignmentMarks.setText(String.valueOf(m.getAssignmentMarks()));
            txtMidtermMarks.setText(String.valueOf(m.getMidtermMarks()));
            txtFinalMarks.setText(String.valueOf(m.getFinalMarks()));
            txtRemarks.setText(m.getRemarks() != null ? m.getRemarks() : "");

            lblFormMode.setText("[Editing Marks #" + m.getId() + " - " + m.getStudentName() + "]");
            lblFormMode.setForeground(new Color(211, 84, 0));
            updateScorePreview();
        }
    }

    private void clearMarksForm() {
        editingMarksId = null;
        txtAssignmentMarks.setText("0.0");
        txtMidtermMarks.setText("0.0");
        txtFinalMarks.setText("0.0");
        txtRemarks.setText("");
        lblFormMode.setText("[New Entry / Auto-Enroll]");
        lblFormMode.setForeground(new Color(41, 128, 185));
        updateScorePreview();
    }

    private void deleteSelectedMarks() {
        int selectedRow = marksTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a marks record from the table first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int marksId = (int) marksTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete marks record #" + marksId + "?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                marksService.deleteMarks(marksId);
                JOptionPane.showMessageDialog(this, "Marks deleted successfully.");
                clearMarksForm();
                refreshAllData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to delete marks: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateScorePreview() {
        try {
            double a = Double.parseDouble(txtAssignmentMarks.getText().trim());
            double m = Double.parseDouble(txtMidtermMarks.getText().trim());
            double f = Double.parseDouble(txtFinalMarks.getText().trim());
            Marks temp = new Marks(null, null, a, m, f, "");
            lblPreviewScore.setText(String.format("Preview: %.2f/100 (Grade: %s, GP: %.1f)", temp.getTotalMarks(), temp.getGrade(), temp.getGradePoint()));
        } catch (Exception ignored) {
            lblPreviewScore.setText("Preview: -");
        }
    }

    private void saveMarksAction() {
        StudentComboItem sItem = (StudentComboItem) cbMarksStudent.getSelectedItem();
        CourseComboItem cItem = (CourseComboItem) cbMarksCourse.getSelectedItem();
        String semester = txtMarksSemester.getText().trim();

        if (sItem == null || cItem == null) {
            JOptionPane.showMessageDialog(this, "Please select both a student and a course.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double a = Double.parseDouble(txtAssignmentMarks.getText().trim());
            double m = Double.parseDouble(txtMidtermMarks.getText().trim());
            double f = Double.parseDouble(txtFinalMarks.getText().trim());
            String rem = txtRemarks.getText().trim();

            Marks recorded = marksService.recordOrUpdateMarks(sItem.id, cItem.id, semester, a, m, f, rem);
            JOptionPane.showMessageDialog(this,
                    String.format("Marks saved successfully for %s!\nCourse: %s | Total: %.2f | Grade: %s | Grade Point: %.2f",
                            sItem.label, cItem.label, recorded.getTotalMarks(), recorded.getGrade(), recorded.getGradePoint()),
                    "Saved", JOptionPane.INFORMATION_MESSAGE);

            refreshAllData();
            autoLoadExistingMarksForForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric scores.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (SMSException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Notice", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // 6. REPORT CARD / TRANSCRIPT PANEL
    // =========================================================================
    private JPanel createReportCardPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        toolbar.setBorder(new TitledBorder("Generate Official Student Report Card"));

        cbReportStudent = new JComboBox<>();
        cbReportStudent.setPreferredSize(new Dimension(280, 26));

        txtReportSemester = new JTextField("All", 10);

        JButton btnGenerate = new JButton("Generate Report Card");
        btnGenerate.setBackground(new Color(41, 128, 185));
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setFocusPainted(false);
        btnGenerate.addActionListener(e -> generateReportCardAction());

        JButton btnPrint = new JButton("Print / Export");
        btnPrint.addActionListener(e -> {
            try {
                txtReportOutput.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Printing: " + ex.getMessage());
            }
        });

        JButton btnAiInsights = new JButton("AI Insights");
        btnAiInsights.setBackground(new Color(142, 68, 173));
        btnAiInsights.setForeground(Color.WHITE);
        btnAiInsights.setFocusPainted(false);
        btnAiInsights.addActionListener(e -> {
            StudentComboItem sItem = (StudentComboItem) cbReportStudent.getSelectedItem();
            if (sItem != null && cbAIStudent != null) {
                for (int i = 0; i < cbAIStudent.getItemCount(); i++) {
                    if (cbAIStudent.getItemAt(i).id == sItem.id) {
                        cbAIStudent.setSelectedIndex(i);
                        break;
                    }
                }
                tabbedPane.setSelectedIndex(6);
                runStudentInsightsAsync();
            }
        });

        toolbar.add(new JLabel("Select Student:"));
        toolbar.add(cbReportStudent);
        toolbar.add(new JLabel("Semester:"));
        toolbar.add(txtReportSemester);
        toolbar.add(btnGenerate);
        toolbar.add(btnPrint);
        toolbar.add(btnAiInsights);

        txtReportOutput = new JTextArea();
        txtReportOutput.setEditable(false);
        txtReportOutput.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtReportOutput.setBackground(Color.WHITE);
        txtReportOutput.setBorder(new EmptyBorder(15, 15, 15, 15));

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtReportOutput), BorderLayout.CENTER);
        return panel;
    }

    private void generateReportCardAction() {
        StudentComboItem sItem = (StudentComboItem) cbReportStudent.getSelectedItem();
        if (sItem == null) {
            JOptionPane.showMessageDialog(this, "Please select a student.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String sem = txtReportSemester.getText().trim();
            StudentReportCard card = marksService.generateReportCard(sItem.id, sem);
            Student s = card.getStudent();

            StringBuilder sb = new StringBuilder();
            sb.append("========================================================================================\n");
            sb.append("                              OFFICIAL ACADEMIC TRANSCRIPT                              \n");
            sb.append("                        CAMPUS FLOW — STUDENT MANAGEMENT SYSTEM                         \n");
            sb.append("========================================================================================\n");
            sb.append(String.format(" Student Code  : %-25s  Name         : %s\n", s.getStudentCode(), s.getFullName()));
            sb.append(String.format(" Department    : %-25s  Semester     : %s\n", s.getDepartment(), card.getSemester()));
            sb.append(String.format(" Email         : %-25s  Status       : %s\n", s.getEmail(), s.getStatus()));
            sb.append(String.format(" Issue Date    : %-25s\n", LocalDate.now()));
            sb.append("----------------------------------------------------------------------------------------\n");
            sb.append(String.format("%-10s | %-32s | %-8s | %-8s | %-6s | %-5s\n",
                    "Course", "Course Title", "Credits", "Score", "Grade", "GP"));
            sb.append("----------------------------------------------------------------------------------------\n");

            if (card.getCourseMarksList().isEmpty()) {
                sb.append(" No marks records found for this student/semester.\n");
            } else {
                for (Marks m : card.getCourseMarksList()) {
                    sb.append(String.format("%-10s | %-32s | %-8d | %-8.1f | %-6s | %-5.1f\n",
                            m.getCourseCode(), m.getCourseName(), m.getCredits(), m.getTotalMarks(), m.getGrade(), m.getGradePoint()));
                }
            }

            sb.append("----------------------------------------------------------------------------------------\n");
            sb.append(String.format(" Total Credits Earned : %-5d | Semester GPA : %-5.2f | Overall Average : %.2f%%\n",
                    card.getTotalCredits(), card.getGpa(), card.getOverallPercentage()));
            sb.append("========================================================================================\n");
            sb.append(" Status: Official Record | Generated via Advanced Java JDBC Architecture\n");

            txtReportOutput.setText(sb.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // DATA REFRESH ROUTINES
    // =========================================================================
    public void refreshAllData() {
        try {
            loadDashboardMetrics();
            loadStudentsTable("");
            loadCoursesTable("");
            loadEnrollmentsTable();
            loadMarksTable();
            populateDropdowns();
        } catch (Exception ex) {
            System.err.println("Refresh warning: " + ex.getMessage());
        }
    }

    private void refreshActiveTabData() {
        int idx = tabbedPane.getSelectedIndex();
        if (idx == 0) loadDashboardMetrics();
        else if (idx == 1) loadStudentsTable(txtStudentSearch != null ? txtStudentSearch.getText().trim() : "");
        else if (idx == 2) loadCoursesTable(txtCourseSearch != null ? txtCourseSearch.getText().trim() : "");
        else if (idx == 3) { loadEnrollmentsTable(); populateDropdowns(); }
        else if (idx == 4) { loadMarksTable(); populateDropdowns(); }
        else if (idx == 5) populateDropdowns();
        else if (idx == 6) populateDropdowns();
    }

    private void loadDashboardMetrics() {
        try {
            int students = studentService.getTotalStudentsCount();
            int courses = courseService.getTotalCoursesCount();
            int enrollments = enrollmentService.getTotalEnrollmentsCount();
            double avg = marksService.getSystemAverageMarks();

            lblTotalStudents.setText(String.valueOf(students));
            lblTotalCourses.setText(String.valueOf(courses));
            lblTotalEnrollments.setText(String.valueOf(enrollments));
            lblAverageMarks.setText(String.format("%.1f%%", avg));
        } catch (Exception ignored) {
        }
    }

    private void loadStudentsTable(String search) {
        studentTableModel.setRowCount(0);
        try {
            List<Student> list = studentService.searchStudents(search);
            for (Student s : list) {
                studentTableModel.addRow(new Object[]{
                        s.getId(), s.getStudentCode(), s.getFullName(), s.getEmail(),
                        s.getPhone(), s.getDepartment(), s.getEnrollmentDate(), s.getStatus()
                });
            }
        } catch (Exception ignored) {
        }
    }

    private void loadCoursesTable(String search) {
        courseTableModel.setRowCount(0);
        try {
            List<Course> list = courseService.searchCourses(search);
            for (Course c : list) {
                courseTableModel.addRow(new Object[]{
                        c.getId(), c.getCourseCode(), c.getCourseName(), c.getCredits(),
                        c.getDepartment(), c.getInstructor(), c.getMaxCapacity()
                });
            }
        } catch (Exception ignored) {
        }
    }

    private void loadEnrollmentsTable() {
        enrollmentTableModel.setRowCount(0);
        try {
            List<Enrollment> list = enrollmentService.getAllEnrollments();
            for (Enrollment e : list) {
                enrollmentTableModel.addRow(new Object[]{
                        e.getId(), e.getStudentCode(), e.getStudentName(), e.getCourseCode(),
                        e.getCourseName(), e.getCourseCredits(), e.getSemester(), e.getStatus()
                });
            }
        } catch (Exception ignored) {
        }
    }

    private void loadMarksTable() {
        marksTableModel.setRowCount(0);
        try {
            List<Marks> list = marksService.getAllMarks();
            for (Marks m : list) {
                marksTableModel.addRow(new Object[]{
                        m.getId(), m.getStudentCode(), m.getStudentName(), m.getCourseCode(),
                        m.getSemester(), m.getAssignmentMarks(), m.getMidtermMarks(),
                        m.getFinalMarks(), m.getTotalMarks(), m.getGrade(), m.getGradePoint(), m.getRemarks()
                });
            }
        } catch (Exception ignored) {
        }
    }

    private void populateDropdowns() {
        try {
            // Students
            List<Student> students = studentService.getAllStudents();
            if (cbAllocationStudent != null) {
                cbAllocationStudent.removeAllItems();
                for (Student s : students) {
                    cbAllocationStudent.addItem(new StudentComboItem(s.getId(), s.getStudentCode() + " - " + s.getFullName()));
                }
            }
            if (cbMarksStudent != null) {
                cbMarksStudent.removeAllItems();
                for (Student s : students) {
                    cbMarksStudent.addItem(new StudentComboItem(s.getId(), s.getStudentCode() + " - " + s.getFullName()));
                }
            }
            if (cbReportStudent != null) {
                cbReportStudent.removeAllItems();
                for (Student s : students) {
                    cbReportStudent.addItem(new StudentComboItem(s.getId(), s.getStudentCode() + " - " + s.getFullName()));
                }
            }
            if (cbAIStudent != null) {
                cbAIStudent.removeAllItems();
                for (Student s : students) {
                    cbAIStudent.addItem(new StudentComboItem(s.getId(), s.getStudentCode() + " - " + s.getFullName()));
                }
            }

            // Courses
            List<Course> courses = courseService.getAllCourses();
            if (cbAllocationCourse != null) {
                cbAllocationCourse.removeAllItems();
                for (Course c : courses) {
                    cbAllocationCourse.addItem(new CourseComboItem(c.getId(), c.getCourseCode() + " - " + c.getCourseName()));
                }
            }
            if (cbMarksCourse != null) {
                cbMarksCourse.removeAllItems();
                for (Course c : courses) {
                    cbMarksCourse.addItem(new CourseComboItem(c.getId(), c.getCourseCode() + " - " + c.getCourseName()));
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void selectComboItemById(JComboBox<StudentComboItem> combo, String studentCode) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            StudentComboItem item = combo.getItemAt(i);
            if (item.label.contains(studentCode)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectComboItemByCode(JComboBox<CourseComboItem> combo, String courseCode) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            CourseComboItem item = combo.getItemAt(i);
            if (item.label.startsWith(courseCode)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(240, 243, 246));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 230, 230));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        if (table.getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setPreferredWidth(50);
            table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        }
    }

    // =========================================================================
    // 7. AI ASSISTANT PANEL (Non-blocking Gemini AI + Instant Local Fallback)
    // =========================================================================
    private JPanel createAIAssistantPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topControls = new JPanel(new GridLayout(3, 1, 6, 6));

        // Row 1: Mode & Status
        JPanel statusRow = new JPanel(new BorderLayout(10, 5));
        statusRow.setBorder(new EmptyBorder(2, 4, 2, 4));
        JLabel lblMode = new JLabel("Engine: " + aiService.getModeLabel());
        lblMode.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMode.setForeground(aiService.isGeminiEnabled() ? new Color(39, 174, 96) : new Color(41, 128, 185));

        lblAIStatus = new JLabel("Ready (Async non-blocking)");
        lblAIStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAIStatus.setForeground(Color.GRAY);

        statusRow.add(lblMode, BorderLayout.WEST);
        statusRow.add(lblAIStatus, BorderLayout.EAST);

        // Row 2: Student Insights & Cohort Summary
        JPanel insightsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        insightsRow.setBorder(new TitledBorder("Performance Analytics"));

        cbAIStudent = new JComboBox<>();
        cbAIStudent.setPreferredSize(new Dimension(260, 26));

        JButton btnStudentInsights = new JButton("Analyze Student");
        btnStudentInsights.setBackground(new Color(41, 128, 185));
        btnStudentInsights.setForeground(Color.WHITE);
        btnStudentInsights.setFocusPainted(false);
        btnStudentInsights.addActionListener(e -> runStudentInsightsAsync());

        JButton btnRecommendCourses = new JButton("Recommend Courses");
        btnRecommendCourses.setBackground(new Color(211, 84, 0));
        btnRecommendCourses.setForeground(Color.WHITE);
        btnRecommendCourses.setFocusPainted(false);
        btnRecommendCourses.addActionListener(e -> runCourseRecommendationAsync());

        JButton btnCohortSummary = new JButton("Cohort Summary");
        btnCohortSummary.setBackground(new Color(142, 68, 173));
        btnCohortSummary.setForeground(Color.WHITE);
        btnCohortSummary.setFocusPainted(false);
        btnCohortSummary.addActionListener(e -> runCohortSummaryAsync());

        insightsRow.add(new JLabel("Student:"));
        insightsRow.add(cbAIStudent);
        insightsRow.add(btnStudentInsights);
        insightsRow.add(btnRecommendCourses);
        insightsRow.add(btnCohortSummary);

        // Row 3: Ask Natural Language Question
        JPanel askRow = new JPanel(new BorderLayout(8, 5));
        askRow.setBorder(new TitledBorder("Ask AI Assistant about Students, Courses & Marks"));

        txtAIQuestion = new JTextField();
        txtAIQuestion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAIQuestion.addActionListener(e -> runAskAssistantAsync());

        JPanel askButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnAsk = new JButton("Ask AI");
        btnAsk.setBackground(new Color(39, 174, 96));
        btnAsk.setForeground(Color.WHITE);
        btnAsk.setFocusPainted(false);
        btnAsk.addActionListener(e -> runAskAssistantAsync());

        JButton btnAtRisk = new JButton("At-Risk?");
        btnAtRisk.addActionListener(e -> {
            txtAIQuestion.setText("Which students are at risk or struggling?");
            runAskAssistantAsync();
        });

        JButton btnTop = new JButton("Top Performers?");
        btnTop.addActionListener(e -> {
            txtAIQuestion.setText("Who are the top performing students?");
            runAskAssistantAsync();
        });

        askButtons.add(btnAtRisk);
        askButtons.add(btnTop);
        askButtons.add(btnAsk);

        askRow.add(txtAIQuestion, BorderLayout.CENTER);
        askRow.add(askButtons, BorderLayout.EAST);

        topControls.add(statusRow);
        topControls.add(insightsRow);
        topControls.add(askRow);

        txtAIOutput = new JTextArea();
        txtAIOutput.setEditable(false);
        txtAIOutput.setLineWrap(true);
        txtAIOutput.setWrapStyleWord(true);
        txtAIOutput.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAIOutput.setBackground(Color.WHITE);
        txtAIOutput.setBorder(new EmptyBorder(12, 12, 12, 12));
        txtAIOutput.setText("Select a student and click 'Analyze Student', click 'Cohort Summary', or ask any question above.\nAll AI requests run asynchronously in the background so the app stays fast.");

        panel.add(topControls, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtAIOutput), BorderLayout.CENTER);
        return panel;
    }

    private void generateMarksTabRemarksAsync(JButton triggerBtn) {
        StudentComboItem sItem = (StudentComboItem) cbMarksStudent.getSelectedItem();
        CourseComboItem cItem = (CourseComboItem) cbMarksCourse.getSelectedItem();
        if (sItem == null || cItem == null) return;

        try {
            double a = Double.parseDouble(txtAssignmentMarks.getText().trim());
            double m = Double.parseDouble(txtMidtermMarks.getText().trim());
            double f = Double.parseDouble(txtFinalMarks.getText().trim());
            triggerBtn.setEnabled(false);
            triggerBtn.setText("...");
            aiService.generateMarksRemarksAsync(sItem.label, cItem.label, a, m, f)
                    .thenAccept(remark -> SwingUtilities.invokeLater(() -> {
                        txtRemarks.setText(remark);
                        triggerBtn.setText("AI Remarks");
                        triggerBtn.setEnabled(true);
                    }));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid numeric marks first.", "Input Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void runStudentInsightsAsync() {
        StudentComboItem sItem = (StudentComboItem) cbAIStudent.getSelectedItem();
        if (sItem == null) {
            JOptionPane.showMessageDialog(this, "Please select a student first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        long start = System.currentTimeMillis();
        lblAIStatus.setText("Analyzing " + sItem.label + " in background...");
        txtAIOutput.setText("Generating academic insights for " + sItem.label + "...");

        aiService.generateStudentInsightsAsync(sItem.id)
                .thenAccept(result -> SwingUtilities.invokeLater(() -> {
                    long elapsed = System.currentTimeMillis() - start;
                    txtAIOutput.setText(result);
                    txtAIOutput.setCaretPosition(0);
                    lblAIStatus.setText("Completed in " + elapsed + " ms");
                }))
                .exceptionally(ex -> {
                    SwingUtilities.invokeLater(() -> {
                        txtAIOutput.setText("Unable to generate insights: " + ex.getMessage());
                        lblAIStatus.setText("Error");
                    });
                    return null;
                });
    }

    private void runCohortSummaryAsync() {
        long start = System.currentTimeMillis();
        lblAIStatus.setText("Analyzing cohort in background...");
        txtAIOutput.setText("Generating cohort performance summary...");

        aiService.generateCohortSummaryAsync()
                .thenAccept(result -> SwingUtilities.invokeLater(() -> {
                    long elapsed = System.currentTimeMillis() - start;
                    txtAIOutput.setText(result);
                    txtAIOutput.setCaretPosition(0);
                    lblAIStatus.setText("Completed in " + elapsed + " ms");
                }))
                .exceptionally(ex -> {
                    SwingUtilities.invokeLater(() -> {
                        txtAIOutput.setText("Unable to generate cohort summary: " + ex.getMessage());
                        lblAIStatus.setText("Error");
                    });
                    return null;
                });
    }

    private void runAskAssistantAsync() {
        String q = txtAIQuestion.getText().trim();
        if (q.isEmpty()) return;

        long start = System.currentTimeMillis();
        lblAIStatus.setText("Thinking in background...");
        txtAIOutput.setText("Query: " + q + "\n\nGenerating answer...");

        aiService.askAssistantAsync(q)
                .thenAccept(result -> SwingUtilities.invokeLater(() -> {
                    long elapsed = System.currentTimeMillis() - start;
                    txtAIOutput.setText("Q: " + q + "\n\n" + result);
                    txtAIOutput.setCaretPosition(0);
                    lblAIStatus.setText("Answered in " + elapsed + " ms");
                }))
                .exceptionally(ex -> {
                    SwingUtilities.invokeLater(() -> {
                        txtAIOutput.setText("Error: " + ex.getMessage());
                        lblAIStatus.setText("Error");
                    });
                    return null;
                });
    }

    private void runCourseRecommendationAsync() {
        StudentComboItem sItem = (StudentComboItem) cbAIStudent.getSelectedItem();
        if (sItem == null) {
            JOptionPane.showMessageDialog(this, "Please select a student first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        long start = System.currentTimeMillis();
        lblAIStatus.setText("Recommending courses for " + sItem.label + "...");
        txtAIOutput.setText("Finding best next courses for " + sItem.label + "...");

        aiService.recommendCoursesAsync(sItem.id)
                .thenAccept(result -> SwingUtilities.invokeLater(() -> {
                    long elapsed = System.currentTimeMillis() - start;
                    txtAIOutput.setText(result);
                    txtAIOutput.setCaretPosition(0);
                    lblAIStatus.setText("Completed in " + elapsed + " ms");
                }))
                .exceptionally(ex -> {
                    SwingUtilities.invokeLater(() -> {
                        txtAIOutput.setText("Unable to recommend courses: " + ex.getMessage());
                        lblAIStatus.setText("Error");
                    });
                    return null;
                });
    }

    private void exportTableCsv(JTable table, String defaultFileName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(defaultFileName));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                CsvExporter.exportTableToCsv(table, chooser.getSelectedFile());
                JOptionPane.showMessageDialog(this,
                        "Exported successfully to:\n" + chooser.getSelectedFile().getAbsolutePath(),
                        "CSV Export", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private interface ItemEventConsumer {
        void onItemEvent();
    }

    // Helper item classes for JComboBox
    private static class StudentComboItem {
        final int id;
        final String label;

        StudentComboItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class CourseComboItem {
        final int id;
        final String label;

        CourseComboItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
