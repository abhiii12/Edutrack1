package com.edutrack.model;

/**
 * Helper class — NOT a DB table.
 * Carries one student's attendance summary:
 *   name, total days, days present, percentage.
 *
 * Built by AttendanceDAO.getAttendanceSummary()
 * and printed by the menu.
 */
public class AttendanceSummary {

    private int    studentId;
    private String studentName;
    private int    totalDays;
    private int    presentDays;
    private double percentage;

    public AttendanceSummary(int studentId,
                             String studentName,
                             int totalDays,
                             int presentDays) {
        this.studentId   = studentId;
        this.studentName = studentName;
        this.totalDays   = totalDays;
        this.presentDays = presentDays;

        // Calculate percentage here in constructor
        // so it's always in sync with totalDays/presentDays
        this.percentage  = totalDays == 0 ? 0.0
                : ((double) presentDays / totalDays) * 100;
    }

    public int    getStudentId()   { return studentId; }
    public String getStudentName() { return studentName; }
    public int    getTotalDays()   { return totalDays; }
    public int    getPresentDays() { return presentDays; }
    public double getPercentage()  { return percentage; }

    /**
     * Returns true if student is below 75% attendance.
     * Used to flag defaulters.
     */
    public boolean isDefaulter() {
        return percentage < 75.0;
    }
}