package com.edutrack.util;

import com.edutrack.dao.ReportDAO;
import com.edutrack.dao.StudentDAO;

/**
 * Displays the welcome screen when app starts.
 *
 * Shows:
 * - ASCII art banner
 * - App version
 * - System overview stats (pulled live from DB)
 * - Quick tips
 *
 * First impression matters — this makes the app
 * feel like a real product, not a tutorial project.
 */
public class WelcomeScreen {

    public static void display() {

        System.out.println();
        TablePrinter.printDoubleDivider(55);

        // ASCII art banner — centered
        System.out.println(TablePrinter.center(
                "  ███████╗██████╗ ██╗   ██╗", 55));
        System.out.println(TablePrinter.center(
                "  ██╔════╝██╔══██╗██║   ██║", 55));
        System.out.println(TablePrinter.center(
                "  █████╗  ██║  ██║██║   ██║", 55));
        System.out.println(TablePrinter.center(
                "  ██╔══╝  ██║  ██║██║   ██║", 55));
        System.out.println(TablePrinter.center(
                "  ███████╗██████╔╝╚██████╔╝", 55));
        System.out.println(TablePrinter.center(
                "  ╚══════╝╚═════╝  ╚═════╝ ", 55));
        System.out.println();
        System.out.println(TablePrinter.center(
                "  T R A C K", 55));

        TablePrinter.printDoubleDivider(55);
        System.out.println(TablePrinter.center(
                "Student Result & Attendance System", 55));
        System.out.println(TablePrinter.center(
                "Version 1.0  |  Built with Java + JDBC", 55));
        TablePrinter.printDoubleDivider(55);

        // Live system stats from DB
        System.out.println();
        System.out.println("  Loading system data...");

        try {
            // Small pause for effect — feels like real loading
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Pull live stats
        ReportDAO reportDAO   = new ReportDAO();
        reportDAO.printOverallStats();

        // Quick tips section
        System.out.println();
        TablePrinter.printDivider(55);
        System.out.println("  💡 QUICK TIPS");
        TablePrinter.printDivider(55);
        System.out.println("  • Start with option 1 to add students");
        System.out.println("  • Enter marks (7) before viewing" +
                " report card (8)");
        System.out.println("  • Mark attendance (10) before" +
                " checking defaulters (13)");
        System.out.println("  • View system overview (18)" +
                " anytime for a summary");
        TablePrinter.printDivider(55);
        System.out.println();

        System.out.print("  Press ENTER to continue...");
        try {
            System.in.read();
            // Clear the buffer after reading enter
            System.in.skip(System.in.available());
        } catch (Exception e) {
            // Silent — just continue if read fails
        }
    }
}