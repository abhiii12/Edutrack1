package com.edutrack.util;

import com.edutrack.model.*;
import java.util.List;

/**
 * Handles ALL console output for reports.
 *
 * Why separate from DAO?
 * DAO = data fetching logic
 * ReportPrinter = display logic
 * Changing one doesn't affect the other.
 * This is called Separation of Concerns.
 */
public class ReportPrinter {

    // ──────────────────────────────────────────
    // PRINT CLASS PERFORMANCE
    // ──────────────────────────────────────────
    public static void printClassPerformance(
            ClassPerformance cp) {
        if (cp == null) return;

        TablePrinter.printHeader(
                "Class Performance Report"
        );

        TablePrinter.printDivider(45);
        System.out.printf(
                "  %-25s : %.2f%%%n",
                "Class Average", cp.getClassAverage()
        );
        System.out.printf(
                "  %-25s : %d%n",
                "Highest Mark", cp.getHighestMark()
        );
        System.out.printf(
                "  %-25s : %d%n",
                "Lowest Mark", cp.getLowestMark()
        );
        TablePrinter.printDivider(45);
        System.out.printf(
                "  %-25s : %d%n",
                "Total Students", cp.getTotalStudents()
        );
        System.out.printf(
                "  %-25s : %d%n",
                "Passed (avg >= 45)", cp.getPassedStudents()
        );
        System.out.printf(
                "  %-25s : %d%n",
                "Failed (avg < 45)", cp.getFailedStudents()
        );
        System.out.printf(
                "  %-25s : %.1f%%%n",
                "Pass Rate", cp.getPassRate()
        );
        TablePrinter.printDivider(45);

        // Visual pass rate bar
        // Shows filled blocks proportional to pass rate
        printProgressBar("Pass Rate", cp.getPassRate());
    }

    // ──────────────────────────────────────────
    // PRINT TOPPER BOARD
    // ──────────────────────────────────────────
    public static void printTopperBoard(
            List<TopperEntry> toppers,
            String title) {
        if (toppers == null || toppers.isEmpty()) {
            TablePrinter.printInfo(
                    "No data available."
            );
            return;
        }

        TablePrinter.printHeader(title);

        // Column headers
        System.out.printf(
                "%-5s | %-20s | %-15s | %8s | %s%n",
                "Rank", "Name", "Course",
                "Average", "Grade"
        );
        TablePrinter.printDivider(62);

        for (TopperEntry t : toppers) {

            // Special medals for top 3 🥇🥈🥉
            String rankDisplay;
            switch (t.getRank()) {
                case 1  -> rankDisplay = "🥇 1 ";
                case 2  -> rankDisplay = "🥈 2 ";
                case 3  -> rankDisplay = "🥉 3 ";
                default -> rankDisplay =
                        String.format("   %d", t.getRank());
            }

            // Grade with emoji
            String gradeDisplay = switch (t.getGrade()) {
                case "A" -> "A ⭐";
                case "B" -> "B ✅";
                case "C" -> "C 📘";
                case "D" -> "D ⚠️ ";
                default  -> "F ❌";
            };

            System.out.printf(
                    "%-5s | %-20s | %-15s | %7.2f%% | %s%n",
                    rankDisplay,
                    t.getStudentName(),
                    t.getCourse(),
                    t.getAverage(),
                    gradeDisplay
            );
        }

        TablePrinter.printDivider(62);
    }

    // ──────────────────────────────────────────
    // PRINT SUBJECT ANALYSIS
    // ──────────────────────────────────────────
    public static void printSubjectAnalysis(
            List<SubjectAnalysis> analyses) {
        if (analyses == null || analyses.isEmpty()) {
            TablePrinter.printInfo("No data available.");
            return;
        }

        TablePrinter.printHeader("Subject-wise Analysis");

        System.out.printf(
                "%-20s | %7s | %7s | %7s | %9s | %s%n",
                "Subject", "Average",
                "Highest", "Lowest",
                "Students", "Difficulty"
        );
        TablePrinter.printDivider(70);

        for (SubjectAnalysis sa : analyses) {
            System.out.printf(
                    "%-20s | %6.1f%% | %7d | %7d | %9d | %s%n",
                    sa.getSubjectName(),
                    sa.getAverage(),
                    sa.getHighestMark(),
                    sa.getLowestMark(),
                    sa.getTotalStudents(),
                    sa.getDifficultyLabel()
            );
        }

        TablePrinter.printDivider(70);

        // Identify and highlight hardest + easiest subject
        // First in list = hardest (sorted ASC by average)
        // Last in list  = easiest
        SubjectAnalysis hardest = analyses.get(0);
        SubjectAnalysis easiest = analyses.get(
                analyses.size() - 1);

        System.out.println();
        TablePrinter.printWarning(
                "Hardest subject : " + hardest.getSubjectName() +
                        String.format(" (avg: %.1f%%)", hardest.getAverage())
        );
        TablePrinter.printSuccess(
                "Easiest subject : " + easiest.getSubjectName() +
                        String.format(" (avg: %.1f%%)", easiest.getAverage())
        );
    }

    // ──────────────────────────────────────────
    // PROGRESS BAR — visual % indicator
    // ──────────────────────────────────────────
    /**
     * Prints a visual progress bar like:
     * Pass Rate  [████████████████░░░░]  83.3%
     *
     * Makes console output look like a real dashboard.
     * 20 blocks total → each block = 5%
     */
    public static void printProgressBar(
            String label,
            double percentage) {
        int    total     = 20;
        int    filled    = (int) (percentage / 100 * total);
        int    empty     = total - filled;

        String bar = "█".repeat(filled) +
                "░".repeat(empty);

        System.out.printf(
                "%n  %-12s [%s]  %.1f%%%n",
                label, bar, percentage
        );
    }
}