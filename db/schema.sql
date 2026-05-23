-- Create and use database
CREATE DATABASE IF NOT EXISTS edutrack;
USE edutrack;

-- Students table
CREATE TABLE students (
    id             INT PRIMARY KEY AUTO_INCREMENT,
    name           VARCHAR(100) NOT NULL,
    email          VARCHAR(100) UNIQUE NOT NULL,
    course         VARCHAR(50)  NOT NULL,
    enrolled_date  DATE         NOT NULL
);

-- Subjects table
CREATE TABLE subjects (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    subject_name  VARCHAR(100) NOT NULL,
    max_marks     INT          NOT NULL DEFAULT 100
);

-- Marks table
CREATE TABLE marks (
    id                INT PRIMARY KEY AUTO_INCREMENT,
    student_id        INT  NOT NULL,
    subject_id        INT  NOT NULL,
    marks_obtained    INT  NOT NULL,
    exam_date         DATE NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

-- Attendance table
CREATE TABLE attendance (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    student_id  INT         NOT NULL,
    date        DATE        NOT NULL,
    status      CHAR(1)     NOT NULL CHECK (status IN ('P','A')),
    FOREIGN KEY (student_id) REFERENCES students(id)
);

-- Seed some subjects
INSERT INTO subjects (subject_name, max_marks) VALUES
    ('Mathematics',  100),
    ('Physics',      100),
    ('Chemistry',    100),
    ('English',      100),
    ('Computer Science', 100);