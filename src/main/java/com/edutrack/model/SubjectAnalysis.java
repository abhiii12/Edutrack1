package com.edutrack.model;

/**
 * Carries analysis data for ONE subject across all students.
 * e.g. Mathematics: avg=72.4, highest=98, lowest=22
 *
 * Used in getSubjectAnalysis() report.
 */
public class SubjectAnalysis {

    private String subjectName;
    private double average;
    private int    highestMark;
    private int    lowestMark;
    private int    totalStudents;

    public SubjectAnalysis(String subjectName,
                           double average,
                           int    highestMark,
                           int    lowestMark,
                           int    totalStudents) {
        this.subjectName   = subjectName;
        this.average       = average;
        this.highestMark   = highestMark;
        this.lowestMark    = lowestMark;
        this.totalStudents = totalStudents;
    }

    public String getSubjectName()   { return subjectName; }
    public double getAverage()       { return average; }
    public int    getHighestMark()   { return highestMark; }
    public int    getLowestMark()    { return lowestMark; }
    public int    getTotalStudents() { return totalStudents; }

    /**
     * Difficulty indicator based on class average.
     * Gives a human-readable label for each subject.
     */
    public String getDifficultyLabel() {
        if (average >= 80) return "Easy";
        if (average >= 65) return "Moderate";
        if (average >= 50) return "Hard";
        return "Very Hard";
    }
}