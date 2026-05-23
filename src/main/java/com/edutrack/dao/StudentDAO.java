package com.edutrack.dao;

import com.edutrack.model.Student;
import com.edutrack.util.DBConnection;
import com.edutrack.util.TablePrinter;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // ─────────────────────────────────────────
    // 1. ADD STUDENT
    // ─────────────────────────────────────────
    /**
     * Inserts a new student into the database.
     * Uses PreparedStatement to safely bind values.
     * Returns true if insert succeeded, false otherwise.
     */
    public boolean addStudent(Student student) {

        // The ? marks are placeholders — we fill them with setXXX() below
        // We never put values directly in SQL string — prevents SQL injection
        String sql = "INSERT INTO students (name, email, course, enrolled_date) " +
                "VALUES (?, ?, ?, ?)";

        // try-with-resources → auto closes conn and ps even if exception occurs
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Bind each ? in order (index starts at 1, not 0)
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getCourse());

            // LocalDate → java.sql.Date conversion required
            // because JDBC doesn't understand java.time.LocalDate directly
            ps.setDate(4, Date.valueOf(student.getEnrolledDate()));

            // executeUpdate() returns number of rows affected
            int rowsAffected = ps.executeUpdate();

            // If 1 row was inserted, it succeeded
            return rowsAffected == 1;

        } catch (SQLIntegrityConstraintViolationException e) {
            // This specific exception fires when email (UNIQUE) already exists
            TablePrinter.printError("Email already exists: " + student.getEmail());
            return false;

        } catch (SQLException e) {
            TablePrinter.printError("Failed to add student: " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────
    // 2. GET ALL STUDENTS
    // ─────────────────────────────────────────
    /**
     * Fetches every student from the DB.
     * Returns a List<Student> — empty list if none found (never null).
     * Returning empty list instead of null is best practice —
     * caller doesn't need to null-check, just check list.isEmpty().
     */
    public List<Student> getAllStudents() {

        // List to collect results — we add to this as we loop ResultSet
        List<Student> students = new ArrayList<>();

        String sql = "SELECT id, name, email, course, enrolled_date " +
                "FROM students " +
                "ORDER BY id ASC";

        try (Connection conn = DBConnection.getConnection();
             // No parameters needed → Statement is fine here
             // But we use PreparedStatement consistently — good habit
             PreparedStatement ps   = conn.prepareStatement(sql);
             ResultSet         rs   = ps.executeQuery()) {

            // rs.next() moves cursor to next row
            // returns false when no more rows → loop ends
            while (rs.next()) {

                // Build a Student object from the current row
                Student s = new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("course"),
                        // java.sql.Date → LocalDate conversion
                        rs.getDate("enrolled_date").toLocalDate()
                );
                students.add(s);
            }

        } catch (SQLException e) {
            TablePrinter.printError("Failed to fetch students: " + e.getMessage());
        }

        // Returns populated list, or empty list if no students or error
        return students;
    }

    // ─────────────────────────────────────────
    // 3. GET STUDENT BY ID
    // ─────────────────────────────────────────
    /**
     * Finds one specific student by their ID.
     * Returns Student object if found, null if not found.
     * Caller should always check for null before using result.
     */
    public Student getStudentById(int id) {

        String sql = "SELECT id, name, email, course, enrolled_date " +
                "FROM students WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);   // bind the id value to ?

            // executeQuery() always used for SELECT
            try (ResultSet rs = ps.executeQuery()) {

                // if() not while() — we expect max 1 row (id is primary key)
                if (rs.next()) {
                    return new Student(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("course"),
                            rs.getDate("enrolled_date").toLocalDate()
                    );
                }
            }

        } catch (SQLException e) {
            TablePrinter.printError("Failed to find student: " + e.getMessage());
        }

        // Returns null if no student found with that ID
        return null;
    }

    // ─────────────────────────────────────────
    // 4. SEARCH BY NAME
    // ─────────────────────────────────────────
    /**
     * Searches students whose name contains the search term.
     * Uses SQL LIKE with % wildcards for partial matching.
     * Example: search("ra") finds "Zara", "Rahul", "Pranav"
     */
    public List<Student> searchByName(String searchTerm) {

        List<Student> results = new ArrayList<>();

        // LIKE '?' doesn't work — you must build the % pattern in Java
        // then pass it as a full string to setString()
        String sql = "SELECT id, name, email, course, enrolled_date " +
                "FROM students WHERE name LIKE ? ORDER BY name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Add % wildcards around search term
            // % means "any characters before/after"
            // e.g. "%ra%" matches anything containing "ra"
            ps.setString(1, "%" + searchTerm + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new Student(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("course"),
                            rs.getDate("enrolled_date").toLocalDate()
                    ));
                }
            }

        } catch (SQLException e) {
            TablePrinter.printError("Search failed: " + e.getMessage());
        }

        return results;
    }

    // ─────────────────────────────────────────
    // 5. UPDATE STUDENT
    // ─────────────────────────────────────────
    /**
     * Updates name, email, and course for a student.
     * Identifies WHICH student to update using their id (WHERE clause).
     * Returns true if update succeeded.
     */
    public boolean updateStudent(Student student) {

        String sql = "UPDATE students SET name = ?, email = ?, course = ? " +
                "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Bind the new values
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getCourse());

            // Bind the WHERE condition — which student to update
            ps.setInt(4, student.getId());

            int rowsAffected = ps.executeUpdate();

            // If 0 rows affected → no student with that ID exists
            if (rowsAffected == 0) {
                TablePrinter.printWarning("No student found with ID: "
                        + student.getId());
                return false;
            }

            return true;

        } catch (SQLIntegrityConstraintViolationException e) {
            // Fires if new email already belongs to another student
            TablePrinter.printError("Email already taken: " + student.getEmail());
            return false;

        } catch (SQLException e) {
            TablePrinter.printError("Update failed: " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────
    // 6. DELETE STUDENT
    // ─────────────────────────────────────────
    /**
     * Deletes a student by ID.
     * IMPORTANT: In a real system you'd first check if student
     * has marks/attendance records and warn the user.
     * Here we handle the FK constraint error gracefully.
     */
    public boolean deleteStudent(int id) {

        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rowsAffected = ps.executeUpdate();

            if (rowsAffected == 0) {
                TablePrinter.printWarning("No student found with ID: " + id);
                return false;
            }

            return true;

        } catch (SQLIntegrityConstraintViolationException e) {
            // Fires when student has marks/attendance records
            // FK constraint prevents orphan data — this is correct DB behavior
            TablePrinter.printError(
                    "Cannot delete — student has marks or attendance records. " +
                            "Delete those first."
            );
            return false;

        } catch (SQLException e) {
            TablePrinter.printError("Delete failed: " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────
    // 7. GET TOTAL COUNT
    // ─────────────────────────────────────────
    /**
     * Returns total number of students in the system.
     * COUNT(*) returns one row with one column — so we use if(rs.next())
     * Returns 0 if something goes wrong (safe default).
     */
    public int getTotalCount() {

        String sql = "SELECT COUNT(*) AS total FROM students";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet         rs = ps.executeQuery()) {

            if (rs.next()) {
                // Read by column alias we defined: "total"
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            TablePrinter.printError("Count failed: " + e.getMessage());
        }

        return 0;
    }
}