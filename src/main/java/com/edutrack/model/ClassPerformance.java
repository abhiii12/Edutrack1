package com.edutrack.model;

/**
 * Carries overall class performance data.
 * Built by ReportDAO.getClassPerformanceReport()
 *
 * Holds:
 * - class average
 * - highest mark in class
 * - lowest mark in class
 * - total students
 * - students who passed (avg >= 45)
 * - pass rate percentage
 */
public class ClassPerformance {

    private double classAverage;
    private int    highestMark;
    private int    lowestMark;
    private int    totalStudents;
    private int    passedStudents;

    public ClassPerformance(double classAverage,
                            int    highestMark,
                            int    lowestMark,
                            int    totalStudents,
                            int    passedStudents) {
        this.classAverage   = classAverage;
        this.highestMark    = highestMark;
        this.lowestMark     = lowestMark;
        this.totalStudents  = totalStudents;
        this.passedStudents = passedStudents;
    }

    public double getClassAverage()   { return classAverage; }
    public int    getHighestMark()    { return highestMark; }
    public int    getLowestMark()     { return lowestMark; }
    public int    getTotalStudents()  { return totalStudents; }
    public int    getPassedStudents() { return passedStudents; }

    /**
     * Calculated on the fly — not stored separately.
     * Failed = total - passed.
     */
    public int getFailedStudents() {
        return totalStudents - passedStudents;
    }

    /**
     * Pass rate as percentage.
     * e.g. 25 passed out of 30 = 83.3%
     */
    public double getPassRate() {
        if (totalStudents == 0) return 0.0;
        return ((double) passedStudents / totalStudents) * 100;
    }
}