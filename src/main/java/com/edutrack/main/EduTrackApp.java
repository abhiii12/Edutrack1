package com.edutrack.main;

import com.edutrack.dao.*;
import com.edutrack.model.*;
import com.edutrack.util.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class EduTrackApp {

    // ── DAOs ──────────────────────────────────────────
    // Created once — reused for entire app session
    private static final StudentDAO    studentDAO    =
            new StudentDAO();
    private static final MarksDAO      marksDAO      =
            new MarksDAO();
    private static final AttendanceDAO attendanceDAO =
            new AttendanceDAO();
    private static final ReportDAO     reportDAO     =
            new ReportDAO();

    // One Scanner for entire app — never create multiple
    private static final Scanner sc = new Scanner(System.in);

    // ─────────────────────────────────────────────────
    // ENTRY POINT
    // ─────────────────────────────────────────────────
    public static void main(String[] args) {

        // Show welcome screen with live stats
        WelcomeScreen.display();

        boolean running = true;

        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice");

            switch (choice) {

                // ── STUDENTS ──────────────────────────
                case 1  -> addStudentFlow();
                case 2  -> viewAllStudentsFlow();
                case 3  -> searchStudentFlow();
                case 4  -> updateStudentFlow();
                case 5  -> deleteStudentFlow();
                case 6  -> {
                    int count = studentDAO.getTotalCount();
                    TablePrinter.printInfo(
                            "Total students: " + count
                    );
                }

                // ── MARKS ─────────────────────────────
                case 7  -> enterMarksFlow();
                case 8  -> viewReportCardFlow();
                case 9  -> updateMarkFlow();

                // ── ATTENDANCE ────────────────────────
                case 10 -> markAttendanceFlow();
                case 11 -> viewAttendanceFlow();
                case 12 -> viewAttendanceSummaryFlow();
                case 13 -> viewDefaultersFlow();

                // ── REPORTS ───────────────────────────
                case 14 -> classPerformanceFlow();
                case 15 -> topperBoardFlow();
                case 16 -> subjectAnalysisFlow();
                case 17 -> failingStudentsFlow();
                case 18 -> {
                    reportDAO.printOverallStats();
                    SessionStats.reportGenerated();
                }

                // ── EXIT ──────────────────────────────
                case 0  -> running = false;

                default -> TablePrinter.printWarning(
                        "Invalid choice. Enter 0-18."
                );
            }
        }

        // Print session summary before shutting down
        SessionStats.printSummary();
        DBConnection.shutdown();
    }

    // ─────────────────────────────────────────────────
    // MENU DISPLAY
    // ─────────────────────────────────────────────────
    private static void printMainMenu() {
        System.out.println();
        TablePrinter.printDoubleDivider(45);
        System.out.println("  📚 EDUTRACK — MAIN MENU");
        TablePrinter.printDoubleDivider(45);
        System.out.println("  ── STUDENTS ─────────────────────");
        System.out.println("  1.  Add Student");
        System.out.println("  2.  View All Students");
        System.out.println("  3.  Search Student by Name");
        System.out.println("  4.  Update Student");
        System.out.println("  5.  Delete Student");
        System.out.println("  6.  Total Student Count");
        System.out.println();
        System.out.println("  ── MARKS ────────────────────────");
        System.out.println("  7.  Enter Marks for Student");
        System.out.println("  8.  View Report Card");
        System.out.println("  9.  Update a Mark");
        System.out.println();
        System.out.println("  ── ATTENDANCE ───────────────────");
        System.out.println("  10. Mark Attendance for Class");
        System.out.println("  11. View Student Attendance");
        System.out.println("  12. Attendance Summary");
        System.out.println("  13. View Defaulters (< 75%)");
        System.out.println();
        System.out.println("  ── REPORTS ──────────────────────");
        System.out.println("  14. Class Performance Report");
        System.out.println("  15. Topper Board");
        System.out.println("  16. Subject-wise Analysis");
        System.out.println("  17. Students Needing Attention");
        System.out.println("  18. System Overview");
        System.out.println();
        System.out.println("  0.  Exit");
        TablePrinter.printDoubleDivider(45);
    }

    // ─────────────────────────────────────────────────
    // STUDENT FLOWS
    // ─────────────────────────────────────────────────
    private static void addStudentFlow() {
        TablePrinter.printHeader("Add New Student");

        // Validate name using InputValidator
        String name;
        while (true) {
            name = readString("Name");
            if (InputValidator.isValidName(name)) break;
            TablePrinter.printError(
                    "Invalid name. Use letters and spaces only " +
                            "(2-100 characters)."
            );
        }

        // Validate email
        String email;
        while (true) {
            email = readString("Email");
            if (InputValidator.isValidEmail(email)) break;
            TablePrinter.printError(
                    "Invalid email format. " +
                            "Example: rahul@email.com"
            );
        }

        // Validate course
        String course;
        while (true) {
            course = readString("Course");
            if (InputValidator.isValidCourse(course)) break;
            TablePrinter.printError(
                    "Invalid course name " +
                            "(2-50 characters required)."
            );
        }

        LocalDate date = readDate(
                "Enrolled Date (YYYY-MM-DD)"
        );

        Student student = new Student(
                name.trim(), email.trim().toLowerCase(),
                course.trim(), date
        );

        boolean success = studentDAO.addStudent(student);

        if (success) {
            TablePrinter.printSuccess(
                    name + " added successfully!"
            );
            // Track in session stats
            SessionStats.studentAdded();
        }
    }

    private static void viewAllStudentsFlow() {
        TablePrinter.printHeader("All Students");

        List<Student> students =
                studentDAO.getAllStudents();

        if (students.isEmpty()) {
            TablePrinter.printEmpty("students");
            return;
        }

        // Header row with truncation-aware widths
        System.out.printf(
                "  %-4s | %-18s | %-22s | %-15s | %s%n",
                "ID", "Name", "Email", "Course", "Enrolled"
        );
        TablePrinter.printDivider(TablePrinter.WIDE);

        for (Student s : students) {
            System.out.printf(
                    "  %-4d | %-18s | %-22s | %-15s | %s%n",
                    s.getId(),
                    // Truncate long values to keep table aligned
                    TablePrinter.truncate(s.getName(), 18),
                    TablePrinter.truncate(s.getEmail(), 22),
                    TablePrinter.truncate(s.getCourse(), 15),
                    s.getEnrolledDate()
            );
        }

        TablePrinter.printDivider(TablePrinter.WIDE);
        TablePrinter.printInfo(
                "Total: " + students.size() + " student(s)"
        );
    }

    private static void searchStudentFlow() {
        TablePrinter.printHeader("Search Student");

        String term = readString("Enter name to search");
        List<Student> results =
                studentDAO.searchByName(term);

        if (results.isEmpty()) {
            TablePrinter.printInfo(
                    "No students found matching: \"" + term + "\""
            );
            return;
        }

        TablePrinter.printInfo(
                results.size() + " result(s) for: \"" + term + "\""
        );

        System.out.printf(
                "  %-4s | %-18s | %-22s | %s%n",
                "ID", "Name", "Email", "Course"
        );
        TablePrinter.printDivider(TablePrinter.WIDE);

        for (Student s : results) {
            System.out.printf(
                    "  %-4d | %-18s | %-22s | %s%n",
                    s.getId(),
                    TablePrinter.truncate(s.getName(), 18),
                    TablePrinter.truncate(s.getEmail(), 22),
                    s.getCourse()
            );
        }
    }

    private static void updateStudentFlow() {
        TablePrinter.printHeader("Update Student");

        int id = readInt("Enter Student ID");

        // Validate ID format
        if (!InputValidator.isValidId(id)) {
            TablePrinter.printError("ID must be a positive number.");
            return;
        }

        Student existing = studentDAO.getStudentById(id);
        if (existing == null) {
            TablePrinter.printError(
                    "No student found with ID: " + id
            );
            return;
        }

        System.out.println();
        System.out.println("  Current details:");
        System.out.printf(
                "  Name  : %s%n", existing.getName()
        );
        System.out.printf(
                "  Email : %s%n", existing.getEmail()
        );
        System.out.printf(
                "  Course: %s%n", existing.getCourse()
        );
        System.out.println();
        TablePrinter.printInfo(
                "Press ENTER to keep current value."
        );
        System.out.println();

        // Read new values — keep existing if empty
        String name = readOptionalString(
                "New name  (" + existing.getName() + ")"
        );
        if (name.isEmpty()) name = existing.getName();
        else if (!InputValidator.isValidName(name)) {
            TablePrinter.printError("Invalid name — update cancelled.");
            return;
        }

        String email = readOptionalString(
                "New email (" + existing.getEmail() + ")"
        );
        if (email.isEmpty()) email = existing.getEmail();
        else if (!InputValidator.isValidEmail(email)) {
            TablePrinter.printError("Invalid email — update cancelled.");
            return;
        }

        String course = readOptionalString(
                "New course (" + existing.getCourse() + ")"
        );
        if (course.isEmpty()) course = existing.getCourse();
        else if (!InputValidator.isValidCourse(course)) {
            TablePrinter.printError("Invalid course — update cancelled.");
            return;
        }

        Student updated = new Student(
                id, name.trim(),
                email.trim().toLowerCase(),
                course.trim(),
                existing.getEnrolledDate()
        );

        boolean success = studentDAO.updateStudent(updated);
        if (success) {
            TablePrinter.printSuccess("Student updated!");
        }
    }

    private static void deleteStudentFlow() {
        TablePrinter.printHeader("Delete Student");

        int id = readInt("Enter Student ID");

        if (!InputValidator.isValidId(id)) {
            TablePrinter.printError(
                    "ID must be a positive number."
            );
            return;
        }

        Student student = studentDAO.getStudentById(id);
        if (student == null) {
            TablePrinter.printError(
                    "No student found with ID: " + id
            );
            return;
        }

        // Show full details before delete — clear confirmation
        System.out.println();
        System.out.println("  About to permanently delete:");
        System.out.printf(
                "  Name   : %s%n", student.getName()
        );
        System.out.printf(
                "  Email  : %s%n", student.getEmail()
        );
        System.out.printf(
                "  Course : %s%n", student.getCourse()
        );
        System.out.println();
        TablePrinter.printWarning(
                "This cannot be undone. " +
                        "Delete marks and attendance first " +
                        "if they exist."
        );

        String confirm = readString(
                "Type YES to confirm delete"
        );

        // Require uppercase YES — makes accidental delete harder
        if (!confirm.equals("YES")) {
            TablePrinter.printInfo("Delete cancelled.");
            return;
        }

        boolean success = studentDAO.deleteStudent(id);
        if (success) {
            TablePrinter.printSuccess(
                    student.getName() + " deleted."
            );
        }
    }

    // ─────────────────────────────────────────────────
    // MARKS FLOWS
    // ─────────────────────────────────────────────────
    private static void enterMarksFlow() {
        TablePrinter.printHeader("Enter Student Marks");

        int id = readInt("Student ID");

        if (!InputValidator.isValidId(id)) {
            TablePrinter.printError("Invalid ID.");
            return;
        }

        Student student = studentDAO.getStudentById(id);
        if (student == null) {
            TablePrinter.printError(
                    "No student found with ID: " + id
            );
            return;
        }

        if (marksDAO.hasMarksEntered(id)) {
            TablePrinter.printWarning(
                    "Marks already entered for: "
                            + student.getName()
            );
            TablePrinter.printInfo(
                    "Use option 9 to update individual marks."
            );
            return;
        }

        System.out.println();
        System.out.println(
                "  Entering marks for: " + student.getName()
        );
        System.out.println(
                "  Course: " + student.getCourse()
        );
        System.out.println();

        Map<Integer, String> subjects =
                marksDAO.getSubjects();

        if (subjects.isEmpty()) {
            TablePrinter.printError(
                    "No subjects found in system."
            );
            return;
        }

        Map<Integer, Integer> marksMap =
                new LinkedHashMap<>();

        for (Map.Entry<Integer, String> subj :
                subjects.entrySet()) {

            int marks;
            while (true) {
                marks = readInt(
                        "  " + String.format(
                                "%-22s (0-100)",
                                subj.getValue()
                        )
                );
                if (InputValidator.isValidMarks(marks)) break;
                TablePrinter.printError(
                        "Marks must be 0–100."
                );
            }

            marksMap.put(subj.getKey(), marks);
        }

        // Summary preview
        System.out.println();
        TablePrinter.printSubHeader("Marks Summary");
        for (Map.Entry<Integer, String> subj :
                subjects.entrySet()) {
            System.out.printf(
                    "  %-22s → %d%n",
                    subj.getValue(),
                    marksMap.get(subj.getKey())
            );
        }

        String confirm = readString(
                "\n  Save marks? (yes/no)"
        );

        if (!confirm.equalsIgnoreCase("yes")) {
            TablePrinter.printInfo("Marks entry cancelled.");
            return;
        }

        boolean success = marksDAO.addMarksForAllSubjects(
                id, marksMap, LocalDate.now()
        );

        if (success) SessionStats.marksEntered();
    }

    private static void viewReportCardFlow() {
        TablePrinter.printHeader("Student Report Card");

        int id = readInt("Student ID");

        if (!InputValidator.isValidId(id)) {
            TablePrinter.printError("Invalid ID.");
            return;
        }

        ReportCard rc = marksDAO.generateReportCard(id);
        if (rc == null) return;

        // ── Print Report Card ──────────────────────
        System.out.println();
        TablePrinter.printDoubleDivider(50);
        System.out.printf(
                "  %-15s : %s%n",
                "Student", rc.getStudent().getName()
        );
        System.out.printf(
                "  %-15s : %s%n",
                "Course", rc.getStudent().getCourse()
        );
        System.out.printf(
                "  %-15s : %s%n",
                "Enrolled",
                rc.getStudent().getEnrolledDate()
        );
        TablePrinter.printDivider(50);

        System.out.printf(
                "  %-20s  %-6s  %-6s  %s%n",
                "Subject", "Marks", "Max", "Percent"
        );
        TablePrinter.printDivider(50);

        for (SubjectResult sr : rc.getSubjectResults()) {
            System.out.printf(
                    "  %-20s  %-6d  %-6d  %.1f%%%n",
                    TablePrinter.truncate(
                            sr.getSubjectName(), 20),
                    sr.getMarksObtained(),
                    sr.getMaxMarks(),
                    sr.getPercentage()
            );
        }

        TablePrinter.printDivider(50);

        System.out.printf(
                "  %-20s  %.2f%%%n", "Average",
                rc.getAverage()
        );
        System.out.printf(
                "  %-20s  %s%n", "Grade", rc.getGrade()
        );

        TablePrinter.printDoubleDivider(50);

        // Progress bar for average
        TablePrinter.printProgressBar(
                "Performance", rc.getAverage()
        );
        TablePrinter.printProgressBar(
                "Attendance", rc.getAttendancePercent()
        );

        System.out.println();

        // Eligibility with clear explanation
        if (rc.isEligible()) {
            TablePrinter.printSuccess(
                    "ELIGIBLE — Attendance above 75%"
            );
        } else {
            TablePrinter.printError(
                    "NOT ELIGIBLE — Attendance below 75%"
            );
            TablePrinter.printWarning(
                    String.format(
                            "Current: %.1f%% — " +
                                    "needs 75%% to be eligible",
                            rc.getAttendancePercent()
                    )
            );
        }

        SessionStats.reportGenerated();
    }

    private static void updateMarkFlow() {
        TablePrinter.printHeader("Update a Mark");

        int studentId = readInt("Student ID");

        if (!InputValidator.isValidId(studentId)) {
            TablePrinter.printError("Invalid ID.");
            return;
        }

        Student student =
                studentDAO.getStudentById(studentId);
        if (student == null) {
            TablePrinter.printError("Student not found.");
            return;
        }

        // Show current marks before updating
        List<SubjectResult> current =
                marksDAO.getMarksByStudent(studentId);

        if (current.isEmpty()) {
            TablePrinter.printWarning(
                    "No marks found. Enter marks first (option 7)."
            );
            return;
        }

        System.out.println(
                "\n  Current marks for: "
                        + student.getName()
        );

        Map<Integer, String> subjects =
                marksDAO.getSubjects();

        for (Map.Entry<Integer, String> s :
                subjects.entrySet()) {
            System.out.printf(
                    "  [%d] %s%n",
                    s.getKey(), s.getValue()
            );
        }

        int subjectId = readInt("\n  Subject ID to update");
        int newMarks  = readInt(
                "  New marks (0-100)"
        );

        if (!InputValidator.isValidMarks(newMarks)) {
            TablePrinter.printError(
                    "Invalid marks. Must be 0–100."
            );
            return;
        }

        boolean success = marksDAO.updateMark(
                studentId, subjectId, newMarks
        );
        if (success) {
            TablePrinter.printSuccess("Mark updated!");
        }
    }

    // ─────────────────────────────────────────────────
    // ATTENDANCE FLOWS
    // ─────────────────────────────────────────────────
    private static void markAttendanceFlow() {
        TablePrinter.printHeader(
                "Mark Attendance for Class"
        );

        LocalDate date = readDate("Date (YYYY-MM-DD)");

        if (attendanceDAO.hasAttendanceForDate(date)) {
            TablePrinter.printWarning(
                    "Attendance already marked for: " + date
            );
            return;
        }

        List<Student> students =
                studentDAO.getAllStudents();

        if (students.isEmpty()) {
            TablePrinter.printEmpty("students");
            return;
        }

        System.out.println();
        System.out.println(
                "  Marking attendance for: " + date
        );
        System.out.println("  [P = Present  |  A = Absent]");
        System.out.println();

        List<Attendance> attendanceList = new ArrayList<>();

        for (Student s : students) {
            String input;
            while (true) {
                input = readString(
                        "  " + String.format(
                                "%-20s [P/A]",
                                TablePrinter.truncate(s.getName(), 20)
                        )
                ).toUpperCase().trim();

                if (InputValidator
                        .isValidAttendanceStatus(input)) break;
                TablePrinter.printError(
                        "Enter P or A only."
                );
            }

            attendanceList.add(new Attendance(
                    s.getId(), date, input.charAt(0)
            ));
        }

        // Summary before saving
        long present = attendanceList.stream()
                .filter(a -> a.getStatus() == 'P').count();

        System.out.println();
        System.out.printf(
                "  Present : %d  |  Absent: %d%n",
                present,
                attendanceList.size() - present
        );

        ReportPrinter.printProgressBar(
                "Present",
                (double) present / attendanceList.size() * 100
        );

        String confirm = readString(
                "\n  Save attendance? (yes/no)"
        );
        if (!confirm.equalsIgnoreCase("yes")) {
            TablePrinter.printInfo("Cancelled.");
            return;
        }

        boolean success = attendanceDAO
                .markAttendanceForClass(attendanceList);
        if (success) SessionStats.attendanceMarked();
    }

    private static void viewAttendanceFlow() {
        TablePrinter.printHeader(
                "Student Attendance History"
        );

        int id = readInt("Student ID");

        if (!InputValidator.isValidId(id)) {
            TablePrinter.printError("Invalid ID.");
            return;
        }

        Student student = studentDAO.getStudentById(id);
        if (student == null) {
            TablePrinter.printError("Student not found.");
            return;
        }

        List<Attendance> records =
                attendanceDAO.getAttendanceByStudent(id);

        if (records.isEmpty()) {
            TablePrinter.printEmpty(
                    "attendance records for " + student.getName()
            );
            return;
        }

        System.out.println(
                "\n  Attendance for: " + student.getName()
        );
        System.out.printf(
                "  %-15s  %s%n", "Date", "Status"
        );
        TablePrinter.printDivider(30);

        for (Attendance a : records) {
            System.out.printf(
                    "  %-15s  %s%n",
                    a.getDate(),
                    a.getStatus() == 'P'
                            ? "✅ Present"
                            : "❌ Absent"
            );
        }

        double pct =
                attendanceDAO.getAttendancePercent(id);

        TablePrinter.printDivider(30);
        TablePrinter.printProgressBar("Attendance", pct);

        if (pct < 75) {
            TablePrinter.printWarning(
                    "Below 75% — DEFAULTER!"
            );
        } else {
            TablePrinter.printSuccess("Satisfactory.");
        }
    }

    private static void viewAttendanceSummaryFlow() {
        TablePrinter.printHeader("Attendance Summary");

        List<AttendanceSummary> summaries =
                attendanceDAO.getAttendanceSummary();

        if (summaries.isEmpty()) {
            TablePrinter.printEmpty("attendance data");
            return;
        }

        System.out.printf(
                "  %-4s | %-18s | %5s | %7s | %10s | %s%n",
                "ID", "Name", "Total",
                "Present", "Percent", "Status"
        );
        TablePrinter.printDivider(TablePrinter.WIDE);

        for (AttendanceSummary as : summaries) {
            System.out.printf(
                    "  %-4d | %-18s | %5d | %7d | %9.1f%% | %s%n",
                    as.getStudentId(),
                    TablePrinter.truncate(
                            as.getStudentName(), 18),
                    as.getTotalDays(),
                    as.getPresentDays(),
                    as.getPercentage(),
                    as.isDefaulter() ? "⚠️  LOW" : "✅ OK"
            );
        }

        SessionStats.reportGenerated();
    }

    private static void viewDefaultersFlow() {
        TablePrinter.printHeader(
                "Defaulters — Below 75%"
        );

        List<AttendanceSummary> defaulters =
                attendanceDAO.getDefaulters();

        if (defaulters.isEmpty()) {
            TablePrinter.printSuccess(
                    "No defaulters! 🎉 " +
                            "Everyone above 75%."
            );
            return;
        }

        TablePrinter.printWarning(
                defaulters.size()
                        + " student(s) need attention!"
        );

        System.out.printf(
                "\n  %-4s | %-18s | %5s | %7s | %s%n",
                "ID", "Name", "Total",
                "Present", "Percent"
        );
        TablePrinter.printDivider(50);

        for (AttendanceSummary as : defaulters) {
            System.out.printf(
                    "  %-4d | %-18s | %5d | %7d | %.1f%%%n",
                    as.getStudentId(),
                    TablePrinter.truncate(
                            as.getStudentName(), 18),
                    as.getTotalDays(),
                    as.getPresentDays(),
                    as.getPercentage()
            );
        }

        SessionStats.reportGenerated();
    }

    // ─────────────────────────────────────────────────
    // REPORT FLOWS
    // ─────────────────────────────────────────────────
    private static void classPerformanceFlow() {
        ClassPerformance cp =
                reportDAO.getClassPerformanceReport();
        ReportPrinter.printClassPerformance(cp);
        if (cp != null) SessionStats.reportGenerated();
    }

    private static void topperBoardFlow() {
        TablePrinter.printHeader("Topper Board");

        System.out.println("  1. Top 5 students");
        System.out.println("  2. Top 10 students");
        System.out.println("  3. Full ranking");

        int choice = readInt("  Choose");

        int limit = switch (choice) {
            case 1  -> 5;
            case 2  -> 10;
            case 3  -> 0;
            default -> 5;
        };

        List<TopperEntry> toppers =
                reportDAO.getTopperBoard(limit);

        String title = limit == 0
                ? "Full Student Ranking"
                : "Top " + limit + " Students";

        ReportPrinter.printTopperBoard(toppers, title);

        if (!toppers.isEmpty())
            SessionStats.reportGenerated();
    }

    private static void subjectAnalysisFlow() {
        List<SubjectAnalysis> analyses =
                reportDAO.getSubjectAnalysis();
        ReportPrinter.printSubjectAnalysis(analyses);
        if (!analyses.isEmpty())
            SessionStats.reportGenerated();
    }

    private static void failingStudentsFlow() {
        List<TopperEntry> failing =
                reportDAO.getFailingStudents();

        if (failing.isEmpty()) {
            TablePrinter.printSuccess(
                    "No failing students! " +
                            "Everyone passed. 🎉"
            );
            return;
        }

        TablePrinter.printWarning(
                failing.size()
                        + " student(s) with avg below 45%"
        );
        ReportPrinter.printTopperBoard(
                failing, "Students Needing Attention"
        );
        SessionStats.reportGenerated();
    }

    // ─────────────────────────────────────────────────
    // INPUT HELPERS
    // ─────────────────────────────────────────────────
    private static int readInt(String prompt) {
        while (true) {
            System.out.print("  " + prompt + ": ");
            String input = sc.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                TablePrinter.printWarning(
                        "Enter a valid number."
                );
            }
        }
    }

    private static String readString(String prompt) {
        while (true) {
            System.out.print("  " + prompt + ": ");
            String input = sc.nextLine().trim();
            if (!input.isEmpty()) return input;
            TablePrinter.printWarning(
                    "This field cannot be empty."
            );
        }
    }

    /**
     * Like readString but allows empty input.
     * Empty = user wants to keep existing value.
     * Used in updateStudentFlow().
     */
    private static String readOptionalString(
            String prompt) {
        System.out.print("  " + prompt + ": ");
        return sc.nextLine().trim();
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print("  " + prompt + ": ");
            String input = sc.nextLine().trim();
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                TablePrinter.printWarning(
                        "Invalid date. Use: YYYY-MM-DD " +
                                "(e.g. 2024-01-15)"
                );
            }
        }
    }
}