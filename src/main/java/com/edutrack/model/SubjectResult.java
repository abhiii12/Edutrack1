package com.edutrack.model;

/**
 * NOT a DB table — just a helper to carry
 * one row of report card data cleanly.
 * Holds subject name + marks for display.
 */
public class SubjectResult {

    private String subjectName;
    private int    marksObtained;
    private int    maxMarks;

    public SubjectResult(String subjectName,
                         int marksObtained,
                         int maxMarks) {
        this.subjectName   = subjectName;
        this.marksObtained = marksObtained;
        this.maxMarks      = maxMarks;
    }

    public String getSubjectName()   { return subjectName; }
    public int    getMarksObtained() { return marksObtained; }
    public int    getMaxMarks()      { return maxMarks; }

    /**
     * Percentage for THIS subject only.
     * e.g. 85/100 = 85.0%
     */
    public double getPercentage() {
        return ((double) marksObtained / maxMarks) * 100;
    }
}