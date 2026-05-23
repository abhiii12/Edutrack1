package com.edutrack.util;

/**
 * Centralised input validation rules.
 *
 * Why centralise validation?
 * If you validate email in 3 different places
 * and the rule changes, you update 3 places.
 * Here it's in ONE place — update once, applies everywhere.
 */
public class InputValidator {

    // ── NAME ─────────────────────────────────────────
    /**
     * Valid name rules:
     * - Not empty
     * - At least 2 characters
     * - Max 100 characters
     * - Only letters and spaces (no numbers or symbols)
     *
     * matches() uses regex:
     * [a-zA-Z ]+ means one or more letters or spaces
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        if (name.trim().length() < 2)              return false;
        if (name.trim().length() > 100)            return false;
        return name.trim().matches("[a-zA-Z ]+");
    }

    // ── EMAIL ────────────────────────────────────────
    /**
     * Basic email validation.
     * Must contain @ and a dot after @.
     * e.g. rahul@email.com ✅
     *      rahulemail.com  ❌ (no @)
     *      rahul@emailcom  ❌ (no dot after @)
     *
     * Real email validation is complex —
     * this covers 99% of real cases simply.
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        if (email.length() > 100)                   return false;

        // Simple regex: something@something.something
        return email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        );
    }

    // ── MARKS ────────────────────────────────────────
    /**
     * Marks must be between 0 and 100 inclusive.
     * Negative marks = invalid.
     * Marks > 100 = invalid (can't exceed max).
     */
    public static boolean isValidMarks(int marks) {
        return marks >= 0 && marks <= 100;
    }

    // ── ID ───────────────────────────────────────────
    /**
     * Any ID must be a positive integer.
     * 0 and negative are not valid DB IDs.
     */
    public static boolean isValidId(int id) {
        return id > 0;
    }

    // ── COURSE ───────────────────────────────────────
    /**
     * Course name rules:
     * - Not empty
     * - At least 2 characters
     * - Max 50 characters
     */
    public static boolean isValidCourse(String course) {
        if (course == null || course.trim().isEmpty()) return false;
        String trimmed = course.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 50;
    }

    // ── ATTENDANCE STATUS ────────────────────────────
    /**
     * Only 'P' (present) or 'A' (absent) allowed.
     * Case-insensitive — accepts 'p' and 'a' too.
     */
    public static boolean isValidAttendanceStatus(String s) {
        if (s == null || s.trim().isEmpty()) return false;
        String upper = s.trim().toUpperCase();
        return upper.equals("P") || upper.equals("A");
    }
}