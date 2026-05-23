package com.edutrack.dao;

import com.edutrack.model.*;
import com.edutrack.util.DBConnection;
import com.edutrack.util.TablePrinter;

import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

public class MarksDAO {

    // ─────────────────────────────────────────────────
    // 1. GET ALL SUBJECTS
    // ─────────────────────────────────────────────────
    /**
     * Fetches all subjects from DB.
     * Used by the menu to show which subjects
     * the user needs to enter marks for.
     *
     * Returns Map<Integer, String> where:
     *   key   = subject id
     *   value = subject name
     *
     * Why Map instead of List?
     * Because we need to look up subject by ID quickly.
     */
    public Map<Integer, String> getSubjects() {

        // LinkedHashMap preserves insertion order
        // so subjects always appear in same order
        Map<Integer, String> subjects = new LinkedHashMap<>();

        String sql = "SELECT id, subject_name FROM subjects ORDER BY id";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql);
             ResultSet         rs   = ps.executeQuery()) {

            while (rs.next()) {
                subjects.put(
                        rs.getInt("id"),
                        rs.getString("subject_name")
                );
            }

        } catch (SQLException e) {
            TablePrinter.printError("Failed to load subjects: "
                    + e.getMessage());
        }

        return subjects;
    }

    // ─────────────────────────────────────────────────
    // 2. CHECK IF MARKS ALREADY ENTERED
    // ─────────────────────────────────────────────────
    /**
     * Checks if marks are already entered for a student.
     * We call this BEFORE addMarksForAllSubjects()
     * to prevent duplicate entries.
     *
     * COUNT(*) > 0 means marks already exist.
     */
    public boolean hasMarksEntered(int studentId) {

        String sql = "SELECT COUNT(*) AS total " +
                "FROM marks WHERE student_id = ?";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // If count > 0, marks already entered
                    return rs.getInt("total") > 0;
                }
            }

        } catch (SQLException e) {
            TablePrinter.printError("Check failed: " + e.getMessage());
        }

        return false;
    }

    // ─────────────────────────────────────────────────
    // 3. ADD MARKS FOR ALL SUBJECTS — TRANSACTION + BATCH
    // ─────────────────────────────────────────────────
    /**
     * This is the most important method in Day 3.
     * It inserts marks for ALL subjects in ONE transaction.
     *
     * Here's exactly what happens step by step:
     *
     * 1. Turn OFF auto-commit → nothing saves until we say so
     * 2. Loop through all subjects
     * 3. Add each INSERT to a batch (queue them up)
     * 4. Execute entire batch in ONE DB trip
     * 5. If everything OK → commit (save permanently)
     * 6. If ANYTHING fails → rollback (undo everything)
     *
     * Why batch AND transaction together?
     * - Transaction → ensures ALL or NOTHING saves
     * - Batch       → sends all INSERTs in ONE network trip (fast)
     * Both together = safe + fast ✅
     *
     * @param studentId  the student getting marks
     * @param marksMap   Map of subjectId → marksObtained
     *                   e.g. {1=85, 2=78, 3=91, 4=88, 5=95}
     * @param examDate   date of the exam
     */
    public boolean addMarksForAllSubjects(int studentId,
                                          Map<Integer, Integer> marksMap,
                                          LocalDate examDate) {

        String sql = "INSERT INTO marks " +
                "(student_id, subject_id, marks_obtained, exam_date) " +
                "VALUES (?, ?, ?, ?)";

        // We get connection OUTSIDE try-with-resources here
        // because we need manual control for setAutoCommit
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();

            // ── STEP 1: Turn off auto-commit ──────────────
            // From this point, NOTHING is saved to DB
            // until we explicitly call conn.commit()
            conn.setAutoCommit(false);

            PreparedStatement ps = conn.prepareStatement(sql);

            // ── STEP 2: Build the batch ───────────────────
            // Loop through every subject → add to batch queue
            // Nothing is sent to DB yet — just queued in memory
            for (Map.Entry<Integer, Integer> entry : marksMap.entrySet()) {

                int subjectId      = entry.getKey();
                int marksObtained  = entry.getValue();

                // Validate marks range before adding to batch
                // Catch bad data BEFORE sending to DB
                if (marksObtained < 0 || marksObtained > 100) {
                    // Throw exception to trigger rollback below
                    throw new IllegalArgumentException(
                            "Invalid marks for subject " + subjectId +
                                    ": " + marksObtained +
                                    " (must be 0–100)"
                    );
                }

                // Bind values for this INSERT
                ps.setInt(1, studentId);
                ps.setInt(2, subjectId);
                ps.setInt(3, marksObtained);
                ps.setDate(4, Date.valueOf(examDate));

                // Add this INSERT to the batch queue
                // NOT executed yet — just queued
                ps.addBatch();
            }

            // ── STEP 3: Execute entire batch ──────────────
            // ALL queued INSERTs sent to DB in ONE network trip
            // Returns int[] — each element = rows affected by that statement
            int[] results = ps.executeBatch();

            // ── STEP 4: Verify all inserts succeeded ──────
            // Check every result — should all be 1 (one row inserted each)
            for (int i = 0; i < results.length; i++) {
                if (results[i] == Statement.EXECUTE_FAILED) {
                    // One insert failed → throw to trigger rollback
                    throw new SQLException(
                            "Batch insert failed at position: " + i
                    );
                }
            }

            // ── STEP 5: Commit ─────────────────────────────
            // Everything succeeded → save ALL changes permanently
            conn.commit();
            TablePrinter.printSuccess(
                    "Marks saved for " + marksMap.size() + " subjects ✅"
            );
            return true;

        } catch (IllegalArgumentException e) {
            // Bad marks value → rollback everything
            TablePrinter.printError(e.getMessage());
            rollback(conn);   // helper method below
            return false;

        } catch (SQLException e) {
            // Any DB error → rollback everything
            TablePrinter.printError("Failed to save marks: " + e.getMessage());
            rollback(conn);
            return false;

        } finally {
            // ALWAYS restore auto-commit and close connection
            // finally block runs even if exception occurred
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);  // restore default behavior
                    conn.close();              // return to pool
                } catch (SQLException e) {
                    TablePrinter.printError("Cleanup error: " + e.getMessage());
                }
            }
        }
    }

    // ─────────────────────────────────────────────────
    // 4. GET MARKS BY STUDENT
    // ─────────────────────────────────────────────────
    /**
     * Fetches all marks for a specific student.
     * JOINs marks with subjects to get subject names.
     *
     * Why JOIN here?
     * marks table only stores subject_id (a number).
     * To show "Mathematics: 85" we need the name from subjects table.
     * JOIN connects both tables in one query.
     */
    public List<SubjectResult> getMarksByStudent(int studentId) {

        List<SubjectResult> results = new ArrayList<>();

        // JOIN marks with subjects to get subject name + max marks
        String sql = "SELECT s.subject_name, m.marks_obtained, s.max_marks " +
                "FROM marks m " +
                "JOIN subjects s ON m.subject_id = s.id " +
                "WHERE m.student_id = ? " +
                "ORDER BY s.id";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new SubjectResult(
                            rs.getString("subject_name"),
                            rs.getInt("marks_obtained"),
                            rs.getInt("max_marks")
                    ));
                }
            }

        } catch (SQLException e) {
            TablePrinter.printError("Failed to fetch marks: " + e.getMessage());
        }

        return results;
    }

    // ─────────────────────────────────────────────────
    // 5. GENERATE REPORT CARD
    // ─────────────────────────────────────────────────
    /**
     * Builds a complete ReportCard for a student.
     *
     * Steps:
     * 1. Fetch student info
     * 2. Fetch all subject marks
     * 3. Calculate average
     * 4. Fetch attendance % (from attendance table)
     * 5. Build and return ReportCard object
     *
     * Returns null if student not found or no marks.
     */
    public ReportCard generateReportCard(int studentId) {

        // Step 1: Get student
        StudentDAO studentDAO = new StudentDAO();
        Student student = studentDAO.getStudentById(studentId);

        if (student == null) {
            TablePrinter.printError("Student not found: " + studentId);
            return null;
        }

        // Step 2: Get marks
        List<SubjectResult> subjectResults = getMarksByStudent(studentId);

        if (subjectResults.isEmpty()) {
            TablePrinter.printWarning(
                    "No marks found for: " + student.getName()
            );
            return null;
        }

        // Step 3: Calculate average
        // Sum all marks → divide by number of subjects
        double totalMarks = 0;
        for (SubjectResult sr : subjectResults) {
            totalMarks += sr.getMarksObtained();
        }
        double average = totalMarks / subjectResults.size();

        // Step 4: Get attendance percentage
        double attendancePercent = getAttendancePercent(studentId);

        // Step 5: Build and return report card
        return new ReportCard(student, subjectResults,
                average, attendancePercent);
    }

    // ─────────────────────────────────────────────────
    // 6. UPDATE ONE SUBJECT'S MARK
    // ─────────────────────────────────────────────────
    /**
     * Updates marks for one specific subject for a student.
     * Used when a mark was entered wrong and needs correction.
     */
    public boolean updateMark(int studentId,
                              int subjectId,
                              int newMarks) {

        // Validate before hitting DB
        if (newMarks < 0 || newMarks > 100) {
            TablePrinter.printError(
                    "Invalid marks: " + newMarks + " (must be 0–100)"
            );
            return false;
        }

        String sql = "UPDATE marks SET marks_obtained = ? " +
                "WHERE student_id = ? AND subject_id = ?";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql)) {

            ps.setInt(1, newMarks);
            ps.setInt(2, studentId);
            ps.setInt(3, subjectId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                TablePrinter.printWarning(
                        "No mark found for that student + subject combination."
                );
                return false;
            }

            return true;

        } catch (SQLException e) {
            TablePrinter.printError("Update failed: " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────────
    // PRIVATE HELPER — ROLLBACK
    // ─────────────────────────────────────────────────
    /**
     * Safely rolls back a transaction.
     * Called in catch blocks when something fails.
     *
     * Why a separate method?
     * Because rollback itself can throw SQLException.
     * Having it in one place keeps catch blocks clean.
     */
    private void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
                TablePrinter.printWarning(
                        "Transaction rolled back — no marks were saved."
                );
            } catch (SQLException e) {
                TablePrinter.printError(
                        "Rollback failed: " + e.getMessage()
                );
            }
        }
    }

    // ─────────────────────────────────────────────────
    // PRIVATE HELPER — GET ATTENDANCE PERCENT
    // ─────────────────────────────────────────────────
    /**
     * Calculates attendance % for a student.
     * Called inside generateReportCard().
     *
     * Formula:
     *   (days present / total days) × 100
     *
     * Uses SQL to count directly in DB — faster than
     * fetching all records and counting in Java.
     */
    private double getAttendancePercent(int studentId) {

        String sql = "SELECT " +
                "COUNT(*) AS total, " +
                // CASE WHEN counts only 'P' rows
                "SUM(CASE WHEN status = 'P' THEN 1 ELSE 0 END) AS present " +
                "FROM attendance WHERE student_id = ?";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total   = rs.getInt("total");
                    int present = rs.getInt("present");

                    // Avoid division by zero if no attendance recorded
                    if (total == 0) return 0.0;

                    return ((double) present / total) * 100;
                }
            }

        } catch (SQLException e) {
            TablePrinter.printError(
                    "Attendance fetch failed: " + e.getMessage()
            );
        }

        return 0.0;
    }
}