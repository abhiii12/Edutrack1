package com.edutrack.model;

import java.time.LocalDate;

public class Student {

    private int       id;
    private String    name;
    private String    email;
    private String    course;
    private LocalDate enrolledDate;

    // Constructor for creating new student (no id yet)
    public Student(String name, String email,
                   String course, LocalDate enrolledDate) {
        this.name         = name;
        this.email        = email;
        this.course       = course;
        this.enrolledDate = enrolledDate;
    }

    // Constructor for reading from DB (has id)
    public Student(int id, String name, String email,
                   String course, LocalDate enrolledDate) {
        this.id           = id;
        this.name         = name;
        this.email        = email;
        this.course       = course;
        this.enrolledDate = enrolledDate;
    }

    // Getters
    public int       getId()           { return id; }
    public String    getName()         { return name; }
    public String    getEmail()        { return email; }
    public String    getCourse()       { return course; }
    public LocalDate getEnrolledDate() { return enrolledDate; }

    @Override
    public String toString() {
        return String.format("%-4d | %-20s | %-25s | %-15s | %s",
                id, name, email, course, enrolledDate);
    }
}