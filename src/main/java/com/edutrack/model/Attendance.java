package com.edutrack.model;

import java.time.LocalDate;

public class Attendance {

    private int       id;
    private int       studentId;
    private LocalDate date;
    private char      status;   // 'P' = Present, 'A' = Absent

    // Constructor for inserting
    public Attendance(int studentId, LocalDate date, char status) {
        this.studentId = studentId;
        this.date      = date;
        this.status    = status;
    }

    // Getters
    public int       getId()        { return id; }
    public int       getStudentId() { return studentId; }
    public LocalDate getDate()      { return date; }
    public char      getStatus()    { return status; }
}