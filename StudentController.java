package com.sias.controller;

import com.sias.model.Student;
import com.sias.model.StudentDAO;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * StudentController – orchestrates business logic between View and Model.
 * All validation lives here; the View only calls controller methods.
 */
public class StudentController {

    private static final Logger LOGGER = Logger.getLogger(StudentController.class.getName());
    private final StudentDAO dao;

    public StudentController() throws SQLException {
        this.dao = new StudentDAO();
    }

    // ── CRUD operations ───────────────────────────────────────

    /**
     * Validate, then add a new student.
     * @return null on success, or an error message string.
     */
    public String addStudent(Student s) {
        String err = validate(s, true);
        if (err != null) return err;
        return dao.addStudent(s) ? null : "Database error: Could not add student.";
    }

    /**
     * Validate, then update an existing student.
     * @return null on success, or an error message string.
     */
    public String updateStudent(Student s) {
        String err = validate(s, false);
        if (err != null) return err;
        return dao.updateStudent(s) ? null : "Database error: Could not update student.";
    }

    public boolean deleteStudent(int id) {
        return dao.deleteStudent(id);
    }

    // ── Retrieval ─────────────────────────────────────────────

    public List<Student> getAllStudents() {
        return dao.getAllStudents();
    }

    public Student getStudentById(int id) {
        return dao.getStudentById(id);
    }

    public List<Student> searchStudents(String keyword) {
        if (keyword == null || keyword.isBlank()) return dao.getAllStudents();
        return dao.searchStudents(keyword);
    }

    public List<Student> filterStudents(String department, String status, String year) {
        return dao.filterStudents(department, status, year);
    }

    public Map<Integer, String> getDepartments() {
        return dao.getDepartments();
    }

    public Map<String, Object> getDashboardStats() {
        return dao.getDashboardStats();
    }

    public String generateNextStudentId() {
        return dao.generateNextStudentId();
    }

    // ── Business validation ───────────────────────────────────

    private String validate(Student s, boolean isNew) {
        if (s.getStudentId() == null || s.getStudentId().isBlank())
            return "Student ID is required.";
        if (!s.getStudentId().matches("[A-Za-z0-9_-]{3,20}"))
            return "Student ID must be 3–20 alphanumeric characters.";
        if (isNew && dao.studentIdExists(s.getStudentId()))
            return "Student ID \"" + s.getStudentId() + "\" already exists.";

        if (s.getFirstName() == null || s.getFirstName().isBlank())
            return "First name is required.";
        if (s.getLastName() == null || s.getLastName().isBlank())
            return "Last name is required.";

        if (s.getEmail() == null || s.getEmail().isBlank())
            return "Email is required.";
        if (!s.getEmail().matches("^[\\w.+%-]+@[\\w.-]+\\.[a-zA-Z]{2,}$"))
            return "Invalid email address format.";

        if (s.getPhone() != null && !s.getPhone().isBlank()
                && !s.getPhone().matches("[+\\d\\s()-]{7,20}"))
            return "Invalid phone number format.";

        if (s.getDepartmentId() <= 0)
            return "Please select a department.";

        if (s.getCgpa() < 0.0 || s.getCgpa() > 4.0)
            return "CGPA must be between 0.00 and 4.00.";

        if (s.getYearOfStudy() < 1 || s.getYearOfStudy() > 6)
            return "Year of study must be 1–6.";

        if (s.getDateOfBirth() != null) {
            Date today = new Date(System.currentTimeMillis());
            if (s.getDateOfBirth().after(today))
                return "Date of birth cannot be in the future.";
        }
        return null;
    }
}
