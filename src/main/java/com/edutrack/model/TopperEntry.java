package com.edutrack.model;

/**
 * Represents ONE student's entry in the topper board.
 * Carries rank, name, average, grade.
 *
 * List of these = full ranked topper board.
 */
public class TopperEntry {

    private int    rank;
    private int    studentId;
    private String studentName;
    private String course;
    private double average;
    private String grade;

    public TopperEntry(int rank, int studentId,
                       String studentName, String course,
                       double average) {
        this.rank        = rank;
        this.studentId   = studentId;
        this.studentName = studentName;
        this.course      = course;
        this.average     = average;
        this.grade       = calculateGrade(average);
    }

    private String calculateGrade(double avg) {
        if (avg >= 90) return "A";
        if (avg >= 75) return "B";
        if (avg >= 60) return "C";
        if (avg >= 45) return "D";
        return "F";
    }

    public int    getRank()        { return rank; }
    public int    getStudentId()   { return studentId; }
    public String getStudentName() { return studentName; }
    public String getCourse()      { return course; }
    public double getAverage()     { return average; }
    public String getGrade()       { return grade; }
}