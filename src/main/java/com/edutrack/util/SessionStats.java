package com.edutrack.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Tracks user activity in the current session.
 *
 * Why include this?
 * Real admin systems always log activity.
 * This shows awareness of real-world requirements
 * without needing a full logging framework.
 *
 * Displayed when user exits the app.
 */
public class SessionStats {

    private static final LocalDateTime startTime =
            LocalDateTime.now();

    // Counters — incremented by menu flows
    private static int studentsAdded     = 0;
    private static int marksEntered      = 0;
    private static int attendanceMarked  = 0;
    private static int reportsGenerated  = 0;

    // ── INCREMENT METHODS ─────────────────────────────
    // Called from EduTrackApp flow methods

    public static void studentAdded()    { studentsAdded++; }
    public static void marksEntered()    { marksEntered++; }
    public static void attendanceMarked(){ attendanceMarked++; }
    public static void reportGenerated() { reportsGenerated++; }

    // ── PRINT SUMMARY ─────────────────────────────────
    /**
     * Called on app exit.
     * Shows what was done this session.
     */
    public static void printSummary() {
        LocalDateTime endTime = LocalDateTime.now();

        // Format dates nicely
        DateTimeFormatter fmt = DateTimeFormatter
                .ofPattern("HH:mm:ss");

        System.out.println();
        TablePrinter.printDoubleDivider(45);
        System.out.println("  📋 SESSION SUMMARY");
        TablePrinter.printDoubleDivider(45);
        System.out.printf(
                "  Started          : %s%n",
                startTime.format(fmt)
        );
        System.out.printf(
                "  Ended            : %s%n",
                endTime.format(fmt)
        );
        TablePrinter.printDivider(45);
        System.out.printf(
                "  Students Added   : %d%n", studentsAdded
        );
        System.out.printf(
                "  Marks Entered    : %d%n", marksEntered
        );
        System.out.printf(
                "  Attendance Sets  : %d%n", attendanceMarked
        );
        System.out.printf(
                "  Reports Viewed   : %d%n", reportsGenerated
        );
        TablePrinter.printDoubleDivider(45);
        System.out.println(
                "  Thank you for using EduTrack! 👋"
        );
        System.out.println();
    }
}