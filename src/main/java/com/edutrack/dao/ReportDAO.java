package com.edutrack.dao;

import com.edutrack.model.*;
import com.edutrack.util.DBConnection;
import com.edutrack.util.TablePrinter;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    // ──────────────────────────────────────────────────────
    // 1. CLASS PERFORMANCE REPORT
    // ──────────────────────────────────────────────────────
    /**
     * Generates overall class performance in ONE query.
     *
     * Key SQL concepts used here:
     * - AVG()   → class average across ALL marks
     * - MAX()   → highest single mark in class
     * - MIN()   → lowest single mark in class
     * - Subquery inside COUNT → counts distinct students
     *   whose per-student average is >= 45 (passed)
     *
     * Why subquery for pass count?
     * We can't use WHERE avg >= 45 directly because
     * avg is a calculated value, not a stored column.
     * Subquery calculates per-student average first,
     * then outer query counts those with avg >= 45.
     *
     * This is a real-world SQL pattern worth knowing.
     */
    public ClassPerformance getClassPerformanceReport() {

        // Outer query: overall stats
        String sql =
                "SELECT " +
                        "  AVG(m.marks_obtained)  AS class_avg, " +
                        "  MAX(m.marks_obtained)  AS highest, " +
                        "  MIN(m.marks_obtained)  AS lowest, " +
                        "  COUNT(DISTINCT m.student_id) AS total_students, " +
                        // Subquery counts students whose average >= 45
                        "  (SELECT COUNT(*) FROM ( " +
                        "     SELECT student_id " +
                        "     FROM marks " +
                        "     GROUP BY student_id " +
                        "     HAVING AVG(marks_obtained) >= 45 " +
                        "   ) AS passed) AS passed_students " +
                        "FROM marks m";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql);
             ResultSet         rs   = ps.executeQuery()) {

            if (rs.next()) {

                // If no marks at all → AVG returns NULL
                // rs.getDouble returns 0.0 for NULL → safe
                double avg     = rs.getDouble("class_avg");
                int    highest = rs.getInt("highest");
                int    lowest  = rs.getInt("lowest");
                int    total   = rs.getInt("total_students");
                int    passed  = rs.getInt("passed_students");

                // If total is 0 → no marks entered yet
                if (total == 0) {
                    TablePrinter.printWarning(
                            "No marks data found. " +
                                    "Enter marks first."
                    );
                    return null;
                }

                return new ClassPerformance(
                        avg, highest, lowest, total, passed
                );
            }

        } catch (SQLException e) {
            TablePrinter.printError(
                    "Report failed: " + e.getMessage()
            );
        }

        return null;
    }

    // ──────────────────────────────────────────────────────
    // 2. TOPPER BOARD
    // ──────────────────────────────────────────────────────
    /**
     * Returns all students ranked by their average marks.
     * Highest average = rank 1.
     *
     * Key SQL concepts:
     * - GROUP BY student_id → one row per student
     * - AVG() → each student's average
     * - ORDER BY avg DESC → highest first
     * - JOIN students → get name and course
     *
     * Rank is assigned in Java using the loop index
     * because SQL RANK() is not available in all MySQL versions.
     *
     * @param limit  how many to show (e.g. top 10)
     *               pass 0 to show all students
     */
    public List<TopperEntry> getTopperBoard(int limit) {

        List<TopperEntry> toppers = new ArrayList<>();

        String sql =
                "SELECT " +
                        "  s.id, " +
                        "  s.name, " +
                        "  s.course, " +
                        "  AVG(m.marks_obtained) AS average " +
                        "FROM marks m " +
                        "JOIN students s ON m.student_id = s.id " +
                        "GROUP BY s.id, s.name, s.course " +
                        "ORDER BY average DESC";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql);
             ResultSet         rs   = ps.executeQuery()) {

            int rank  = 1;
            int count = 0;

            while (rs.next()) {

                // If limit set → stop after limit rows
                // limit=0 means show all
                if (limit > 0 && count >= limit) break;

                toppers.add(new TopperEntry(
                        rank,
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getDouble("average")
                ));

                rank++;
                count++;
            }

        } catch (SQLException e) {
            TablePrinter.printError(
                    "Topper board failed: " + e.getMessage()
            );
        }

        return toppers;
    }

    // ──────────────────────────────────────────────────────
    // 3. SUBJECT-WISE ANALYSIS
    // ──────────────────────────────────────────────────────
    /**
     * Analyses every subject across ALL students.
     * Shows which subjects students struggle with most.
     *
     * Key SQL concepts:
     * - GROUP BY subject_id → one row per subject
     * - JOIN subjects → get subject name
     * - AVG, MAX, MIN per subject
     * - COUNT(DISTINCT student_id) → how many attempted
     * - ORDER BY average ASC → hardest subject first
     *
     * This is genuinely useful in real edtech systems —
     * teachers see which topics need more focus.
     */
    public List<SubjectAnalysis> getSubjectAnalysis() {

        List<SubjectAnalysis> analyses = new ArrayList<>();

        String sql =
                "SELECT " +
                        "  sub.subject_name, " +
                        "  AVG(m.marks_obtained)          AS average, " +
                        "  MAX(m.marks_obtained)          AS highest, " +
                        "  MIN(m.marks_obtained)          AS lowest, " +
                        "  COUNT(DISTINCT m.student_id)   AS total_students " +
                        "FROM marks m " +
                        "JOIN subjects sub ON m.subject_id = sub.id " +
                        "GROUP BY sub.id, sub.subject_name " +
                        // Hardest subject (lowest average) appears first
                        "ORDER BY average ASC";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql);
             ResultSet         rs   = ps.executeQuery()) {

            while (rs.next()) {
                analyses.add(new SubjectAnalysis(
                        rs.getString("subject_name"),
                        rs.getDouble("average"),
                        rs.getInt("highest"),
                        rs.getInt("lowest"),
                        rs.getInt("total_students")
                ));
            }

        } catch (SQLException e) {
            TablePrinter.printError(
                    "Subject analysis failed: " + e.getMessage()
            );
        }

        return analyses;
    }

    // ──────────────────────────────────────────────────────
    // 4. FAILING STUDENTS
    // ──────────────────────────────────────────────────────
    /**
     * Returns students whose average marks are below 45.
     *
     * Uses HAVING (not WHERE) because we filter
     * on a calculated aggregate value (AVG).
     *
     * Remember from Chapter 2:
     * WHERE  → filters BEFORE grouping (raw rows)
     * HAVING → filters AFTER grouping  (aggregated values)
     *
     * Here AVG(marks_obtained) is calculated per GROUP,
     * so we MUST use HAVING to filter on it.
     */
    public List<TopperEntry> getFailingStudents() {

        List<TopperEntry> failing = new ArrayList<>();

        String sql =
                "SELECT " +
                        "  s.id, " +
                        "  s.name, " +
                        "  s.course, " +
                        "  AVG(m.marks_obtained) AS average " +
                        "FROM marks m " +
                        "JOIN students s ON m.student_id = s.id " +
                        "GROUP BY s.id, s.name, s.course " +
                        // HAVING filters after GROUP BY aggregation
                        "HAVING AVG(m.marks_obtained) < 45 " +
                        // Worst performer first
                        "ORDER BY average ASC";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql);
             ResultSet         rs   = ps.executeQuery()) {

            // Rank starts at 1 but meaningfully shows worst first
            int rank = 1;
            while (rs.next()) {
                failing.add(new TopperEntry(
                        rank++,
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getDouble("average")
                ));
            }

        } catch (SQLException e) {
            TablePrinter.printError(
                    "Failing students query failed: " + e.getMessage()
            );
        }

        return failing;
    }

    // ──────────────────────────────────────────────────────
    // 5. OVERALL SYSTEM STATS
    // ──────────────────────────────────────────────────────
    /**
     * Returns a quick summary of the entire system.
     * Used for the dashboard header.
     *
     * Multiple COUNT queries combined using subqueries
     * → everything in ONE DB trip instead of 4 separate calls.
     *
     * This is a performance optimization pattern.
     * One round-trip is always better than four.
     */
    public void printOverallStats() {

        String sql =
                "SELECT " +
                        // Total students in system
                        "  (SELECT COUNT(*) FROM students) " +
                        "   AS total_students, " +
                        // Students who have marks entered
                        "  (SELECT COUNT(DISTINCT student_id) " +
                        "   FROM marks) " +
                        "   AS students_with_marks, " +
                        // Total attendance records
                        "  (SELECT COUNT(*) FROM attendance) " +
                        "   AS total_attendance_records, " +
                        // Students who are attendance defaulters
                        "  (SELECT COUNT(*) FROM ( " +
                        "     SELECT student_id " +
                        "     FROM attendance " +
                        "     GROUP BY student_id " +
                        "     HAVING (SUM(CASE WHEN status='P' " +
                        "             THEN 1 ELSE 0 END) " +
                        "             / COUNT(*)) * 100 < 75 " +
                        "   ) AS def) " +
                        "   AS defaulter_count";

        try (Connection       conn = DBConnection.getConnection();
             PreparedStatement ps   = conn.prepareStatement(sql);
             ResultSet         rs   = ps.executeQuery()) {

            if (rs.next()) {

                int totalStudents     = rs.getInt("total_students");
                int withMarks         = rs.getInt("students_with_marks");
                int attendanceRecords = rs.getInt(
                        "total_attendance_records");
                int defaulters        = rs.getInt("defaulter_count");

                // Print a clean dashboard header
                System.out.println();
                TablePrinter.printDivider(50);
                System.out.println("  📊 EDUTRACK SYSTEM OVERVIEW");
                TablePrinter.printDivider(50);
                System.out.printf(
                        "  Total Students         : %d%n",
                        totalStudents
                );
                System.out.printf(
                        "  Students with Marks    : %d%n",
                        withMarks
                );
                System.out.printf(
                        "  Pending Marks Entry    : %d%n",
                        totalStudents - withMarks
                );
                System.out.printf(
                        "  Attendance Records     : %d%n",
                        attendanceRecords
                );
                System.out.printf(
                        "  Attendance Defaulters  : %d%n",
                        defaulters
                );
                TablePrinter.printDivider(50);
            }

        } catch (SQLException e) {
            TablePrinter.printError(
                    "Stats failed: " + e.getMessage()
            );
        }
    }
}