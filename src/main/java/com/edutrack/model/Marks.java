package com.edutrack.model;

import java.time.LocalDate;

public class Marks {

    private int       id;
    private int       studentId;
    private int       subjectId;
    private int       marksObtained;
    private LocalDate examDate;

    // Constructor for inserting
    public Marks(int studentId, int subjectId,
                 int marksObtained, LocalDate examDate) {
        this.studentId     = studentId;
        this.subjectId     = subjectId;
        this.marksObtained = marksObtained;
        this.examDate      = examDate;
    }

    // Getters
    public int       getId()            { return id; }
    public int       getStudentId()     { return studentId; }
    public int       getSubjectId()     { return subjectId; }
    public int       getMarksObtained() { return marksObtained; }
    public LocalDate getExamDate()      { return examDate; }
}