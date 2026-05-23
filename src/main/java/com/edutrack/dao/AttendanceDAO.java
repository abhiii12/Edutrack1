package com.edutrack.dao;

import com.edutrack.model.Attendance;
import com.edutrack.model.AttendanceSummary;
import com.edutrack.util.DBConnection;
import com.edutrack.util.TablePrinter;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    // ─────────────────────────────────────────────────────
    // 1. CHECK IF ATTENDANCE ALREADY MARKED FOR A DATE
    // ─────────────────────────────────────────────────────
    /**
     * Before marking attendance for a date, we check
     * if it was already marked to prevent duplicates.
     *
     * Why check this?
     * If teacher marks attendance twice for same date,
     * percentage calculation becomes wrong.
     * e.g. student shows 200 total days which is impossible.
     *
     * We check if ANY record exists for that date.
     * If yes → already marked → don't allow again.
     */
    public boolean hasAttendanceForDate(LocalDate date) {

        String sql = "SELECT COUNT(*) AS total " +
                "FROM attendance WHERE date = ?";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql)) {

            // Convert LocalDate → java.sql.Date for JDBC
            ps.setDate(1, Date.valueOf(date));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }

        } catch (SQLException e) {
            TablePrinter.printError(
                    "Attendance check failed: " + e.getMessage()
            );
        }

        return false;
    }

    // ─────────────────────────────────────────────────────
    // 2. MARK ATTENDANCE FOR ENTIRE CLASS
    // ─────────────────────────────────────────────────────
    /**
     * This is the core method of Day 4.
     * Marks attendance for ALL students in ONE batch + transaction.
     *
     * How it works step by step:
     *
     * Step 1 → Turn off auto-commit (nothing saves until commit)
     * Step 2 → Loop through every student → add INSERT to batch
     * Step 3 → Execute entire batch in ONE DB trip
     * Step 4 → All good? → commit
     * Step 5 → Any error? → rollback (NOTHING saved)
     *
     * @param attendanceList  List of Attendance objects
     *                        one per student for that date
     *                        Each has: studentId, date, status(P/A)
     */
    public boolean markAttendanceForClass(
            List<Attendance> attendanceList) {

        if (attendanceList == null || attendanceList.isEmpty()) {
            TablePrinter.printError("No attendance data provided.");
            return false;
        }

        String sql = "INSERT INTO attendance " +
                "(student_id, date, status) " +
                "VALUES (?, ?, ?)";

        // Manual connection management needed for transaction control
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();

            // ── Step 1: Disable auto-commit ───────────────
            // From here, nothing goes to DB until commit()
            conn.setAutoCommit(false);

            PreparedStatement ps = conn.prepareStatement(sql);

            // ── Step 2: Build batch ───────────────────────
            // Loop every student → bind values → add to queue
            for (Attendance a : attendanceList) {

                // Validate status — must be P or A
                // Catch bad data before it reaches DB
                char status = Character.toUpperCase(a.getStatus());
                if (status != 'P' && status != 'A') {
                    throw new IllegalArgumentException(
                            "Invalid status '" + a.getStatus() +
                                    "' for student ID: " + a.getStudentId() +
                                    ". Must be P or A."
                    );
                }

                ps.setInt(1, a.getStudentId());
                ps.setDate(2, Date.valueOf(a.getDate()));

                // setString for CHAR(1) column
                ps.setString(3, String.valueOf(status));

                // Queue this INSERT — not sent to DB yet
                ps.addBatch();
            }

            // ── Step 3: Execute all queued INSERTs ────────
            // ONE network trip for ALL students
            int[] results = ps.executeBatch();

            // ── Step 4: Verify every insert worked ────────
            for (int i = 0; i < results.length; i++) {
                if (results[i] == Statement.EXECUTE_FAILED) {
                    throw new SQLException(
                            "Batch failed at student index: " + i
                    );
                }
            }

            // ── Step 5: Commit ────────────────────────────
            // Everything worked → save all permanently
            conn.commit();

            // Count P and A for summary message
            long presentCount = attendanceList.stream()
                    .filter(a -> Character.toUpperCase(a.getStatus()) == 'P')
                    .count();
            long absentCount = attendanceList.size() - presentCount;

            TablePrinter.printSuccess(
                    "Attendance marked for " + attendanceList.size() +
                            " students → Present: " + presentCount +
                            " | Absent: " + absentCount
            );

            return true;

        } catch (IllegalArgumentException e) {
            TablePrinter.printError(e.getMessage());
            rollback(conn);
            return false;

        } catch (SQLException e) {
            TablePrinter.printError(
                    "Attendance save failed: " + e.getMessage()
            );
            rollback(conn);
            return false;

        } finally {
            // Always restore auto-commit + close connection
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    TablePrinter.printError(
                            "Cleanup error: " + e.getMessage()
                    );
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────
    // 3. GET ATTENDANCE RECORDS FOR ONE STUDENT
    // ─────────────────────────────────────────────────────
    /**
     * Fetches all attendance records for a specific student.
     * Returns list of Attendance objects — one per date.
     *
     * Ordered by date ASC so we see chronological history.
     */
    public List<Attendance> getAttendanceByStudent(int studentId) {

        List<Attendance> records = new ArrayList<>();

        String sql = "SELECT id, student_id, date, status " +
                "FROM attendance " +
                "WHERE student_id = ? " +
                "ORDER BY date ASC";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(new Attendance(
                            rs.getInt("student_id"),
                            // java.sql.Date → LocalDate
                            rs.getDate("date").toLocalDate(),
                            // getString returns "P" or "A" → get first char
                            rs.getString("status").charAt(0)
                    ));
                }
            }

        } catch (SQLException e) {
            TablePrinter.printError(
                    "Failed to fetch attendance: " + e.getMessage()
            );
        }

        return records;
    }

    // ─────────────────────────────────────────────────────
    // 4. GET ATTENDANCE PERCENTAGE FOR ONE STUDENT
    // ─────────────────────────────────────────────────────
    /**
     * Calculates attendance % for a specific student.
     *
     * SQL does the math directly in the DB:
     *   COUNT(*)   → total days
     *   SUM(CASE…) → count only 'P' rows
     *
     * Why calculate in SQL instead of Java?
     * Faster — DB processes data without
     * sending all rows to Java first.
     * For 1000 rows, this is significantly faster.
     */
    public double getAttendancePercent(int studentId) {

        String sql = "SELECT " +
                "COUNT(*) AS total, " +
                // CASE WHEN: if status='P' count 1, else count 0
                // SUM adds all those 1s = total present days
                "SUM(CASE WHEN status = 'P' " +
                "    THEN 1 ELSE 0 END) AS present " +
                "FROM attendance " +
                "WHERE student_id = ?";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total   = rs.getInt("total");
                    int present = rs.getInt("present");

                    // Guard against division by zero
                    // happens when no attendance recorded yet
                    if (total == 0) return 0.0;

                    return ((double) present / total) * 100;
                }
            }

        } catch (SQLException e) {
            TablePrinter.printError(
                    "Percentage calculation failed: " + e.getMessage()
            );
        }

        return 0.0;
    }

    // ─────────────────────────────────────────────────────
    // 5. GET ATTENDANCE SUMMARY FOR ALL STUDENTS
    // ─────────────────────────────────────────────────────
    /**
     * Returns attendance summary for EVERY student.
     * One query fetches data for all students at once.
     *
     * Uses JOIN to get student name from students table.
     * Uses GROUP BY to aggregate per student.
     *
     * Why one query instead of looping per student?
     * If you have 500 students and call getAttendancePercent()
     * in a loop → 500 DB trips ❌ very slow.
     * One query with GROUP BY → 1 DB trip ✅ fast.
     *
     * This is called the N+1 problem — avoid it always.
     */
    public List<AttendanceSummary> getAttendanceSummary() {

        List<AttendanceSummary> summaries = new ArrayList<>();

        // JOIN attendance with students to get names
        // GROUP BY student → aggregate each student's data
        String sql =
                "SELECT " +
                        "  s.id, " +
                        "  s.name, " +
                        "  COUNT(a.id) AS total, " +
                        "  SUM(CASE WHEN a.status = 'P' " +
                        "      THEN 1 ELSE 0 END) AS present " +
                        "FROM students s " +
                        // LEFT JOIN → includes students with NO attendance yet
                        // INNER JOIN would exclude them — we want to show everyone
                        "LEFT JOIN attendance a ON s.id = a.student_id " +
                        "GROUP BY s.id, s.name " +
                        "ORDER BY s.name ASC";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql);
             ResultSet         rs   = ps.executeQuery()) {

            while (rs.next()) {
                summaries.add(new AttendanceSummary(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("total"),
                        rs.getInt("present")
                ));
            }

        } catch (SQLException e) {
            TablePrinter.printError(
                    "Summary fetch failed: " + e.getMessage()
            );
        }

        return summaries;
    }

    // ─────────────────────────────────────────────────────
    // 6. GET DEFAULTERS — STUDENTS BELOW 75%
    // ─────────────────────────────────────────────────────
    /**
     * Returns only students whose attendance is below 75%.
     *
     * Uses HAVING clause — not WHERE.
     * Why? Because the percentage is a calculated value
     * (not a stored column), so we filter AFTER aggregation.
     *
     * WHERE  → filters rows BEFORE grouping
     * HAVING → filters groups AFTER aggregation
     * This is exactly what we learned in Chapter 2!
     */
    public List<AttendanceSummary> getDefaulters() {

        List<AttendanceSummary> defaulters = new ArrayList<>();

        String sql =
                "SELECT " +
                        "  s.id, " +
                        "  s.name, " +
                        "  COUNT(a.id) AS total, " +
                        "  SUM(CASE WHEN a.status = 'P' " +
                        "      THEN 1 ELSE 0 END) AS present " +
                        "FROM students s " +
                        "LEFT JOIN attendance a ON s.id = a.student_id " +
                        "GROUP BY s.id, s.name " +
                        // HAVING filters after GROUP BY
                        // (present/total)*100 < 75 → below 75%
                        // NULLIF prevents division by zero
                        // NULLIF(total,0) returns NULL if total=0 → avoids crash
                        "HAVING (SUM(CASE WHEN a.status = 'P' " +
                        "        THEN 1 ELSE 0 END) " +
                        "        / NULLIF(COUNT(a.id), 0)) * 100 < 75 " +
                        "OR COUNT(a.id) = 0 " +  // include students with no attendance
                        "ORDER BY present ASC";   // worst attendance first

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql);
             ResultSet         rs   = ps.executeQuery()) {

            while (rs.next()) {
                defaulters.add(new AttendanceSummary(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("total"),
                        rs.getInt("present")
                ));
            }

        } catch (SQLException e) {
            TablePrinter.printError(
                    "Defaulter fetch failed: " + e.getMessage()
            );
        }

        return defaulters;
    }

    // ─────────────────────────────────────────────────────
    // PRIVATE HELPER — ROLLBACK
    // ─────────────────────────────────────────────────────
    /**
     * Same pattern as MarksDAO.
     * Safely rolls back transaction in one place.
     * Called from catch blocks.
     */
    private void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
                TablePrinter.printWarning(
                        "Transaction rolled back — " +
                                "no attendance was saved."
                );
            } catch (SQLException e) {
                TablePrinter.printError(
                        "Rollback failed: " + e.getMessage()
                );
            }
        }
    }
}