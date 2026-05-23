package com.edutrack.util;

/**
 * Handles ALL console formatting for EduTrack.
 *
 * Centralising formatting here means:
 * - Changing output style = change ONE file
 * - Consistent look throughout entire app
 * - Clean separation between logic and display
 */
public class TablePrinter {

    // Width constants — change these to resize all output
    public static final int WIDE   = 65;
    public static final int NORMAL = 50;
    public static final int NARROW = 35;

    // ── DIVIDERS ──────────────────────────────────────
    public static void printDivider(int width) {
        System.out.println("─".repeat(width));
    }

    public static void printDoubleDivider(int width) {
        System.out.println("═".repeat(width));
    }

    // ── HEADERS ───────────────────────────────────────
    /**
     * Prints a section header with double border.
     * Example:
     * ══════════════════════════════════════
     *   ALL STUDENTS
     * ══════════════════════════════════════
     */
    public static void printHeader(String title) {
        System.out.println();
        printDoubleDivider(NORMAL);
        System.out.printf("  %s%n", title.toUpperCase());
        printDoubleDivider(NORMAL);
    }

    /**
     * Prints a sub-section header with single border.
     * Used inside a section for sub-categories.
     */
    public static void printSubHeader(String title) {
        System.out.println();
        printDivider(NORMAL);
        System.out.printf("  %s%n", title);
        printDivider(NORMAL);
    }

    // ── STATUS MESSAGES ───────────────────────────────
    public static void printSuccess(String message) {
        System.out.println("  ✅ " + message);
    }

    public static void printError(String message) {
        System.out.println("  ❌ " + message);
    }

    public static void printWarning(String message) {
        System.out.println("  ⚠️  " + message);
    }

    public static void printInfo(String message) {
        System.out.println("  ℹ️  " + message);
    }

    // ── TEXT UTILITIES ─────────────────────────────────
    /**
     * Truncates text if longer than maxLength.
     * Adds "..." to show it was cut.
     *
     * Why needed?
     * Long student names break table column alignment.
     * e.g. "Rajesh Kumar Sharma Verma" in a 15-char column
     * would overflow and shift all other columns.
     *
     * With truncate: "Rajesh Kumar Sh..."
     * Table stays aligned ✅
     */
    public static String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    /**
     * Centers text within a given width.
     * Used for headers and banners.
     * e.g. center("HELLO", 20) → "       HELLO       "
     */
    public static String center(String text, int width) {
        if (text.length() >= width) return text;
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text;
    }

    // ── PROGRESS BAR ──────────────────────────────────
    /**
     * Visual percentage bar.
     * [████████████░░░░░░░░]  60.0%
     *
     * totalBlocks = how many █ + ░ total (default 20)
     * filled = proportional to percentage
     */
    public static void printProgressBar(String label,
                                        double percentage) {
        int total  = 20;
        int filled = (int) Math.min(
                percentage / 100 * total, total);
        int empty  = total - filled;

        // Color-code by percentage range
        String status;
        if      (percentage >= 75) status = "✅";
        else if (percentage >= 50) status = "⚠️ ";
        else                       status = "❌";

        System.out.printf(
                "  %-14s [%s%s]  %5.1f%%  %s%n",
                label,
                "█".repeat(filled),
                "░".repeat(empty),
                percentage,
                status
        );
    }

    // ── SECTION SEPARATOR ─────────────────────────────
    /**
     * Blank line + divider — visual break between sections.
     */
    public static void printSeparator() {
        System.out.println();
        printDivider(NORMAL);
    }

    // ── EMPTY STATE ───────────────────────────────────
    /**
     * Shows a friendly "no data" message.
     * Called when a list/query returns empty.
     */
    public static void printEmpty(String context) {
        System.out.println();
        printDivider(NARROW);
        System.out.println("  No " + context + " found.");
        printDivider(NARROW);
    }
}