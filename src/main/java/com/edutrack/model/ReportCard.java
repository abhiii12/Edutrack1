package com.edutrack.model;

import java.util.List;

/**
 * Carries the full report card for one student.
 * Built by MarksDAO.generateReportCard()
 * and printed by the menu.
 *
 * Keeping calculation logic HERE (not in menu)
 * is clean separation of concerns.
 */
public class ReportCard {

    private Student            student;
    private List<SubjectResult> subjectResults;
    private double             average;
    private String             grade;
    private double             attendancePercent;
    private boolean            eligible;

    public ReportCard(Student student,
                      List<SubjectResult> subjectResults,
                      double average,
                      double attendancePercent) {
        this.student           = student;
        this.subjectResults    = subjectResults;
        this.average           = average;
        this.attendancePercent = attendancePercent;

        // Calculate grade from average
        this.grade   = calculateGrade(average);

        // Not eligible if attendance below 75%
        this.eligible = attendancePercent >= 75.0;
    }

    /**
     * Grade logic lives HERE — one place.
     * If rules change, change only here.
     */
    private String calculateGrade(double avg) {
        if (avg >= 90) return "A";
        if (avg >= 75) return "B";
        if (avg >= 60) return "C";
        if (avg >= 45) return "D";
        return "F";
    }

    // Getters
    public Student             getStudent()           { return student; }
    public List<SubjectResult> getSubjectResults()    { return subjectResults; }
    public double              getAverage()           { return average; }
    public String              getGrade()             { return grade; }
    public double              getAttendancePercent() { return attendancePercent; }
    public boolean             isEligible()           { return eligible; }
}