package com.sias.model;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * StudentDAO – all database operations for Student entities.
 * Follows Repository / DAO pattern; no SQL leaks into Controller or View.
 */
public class StudentDAO {

    private static final Logger LOGGER = Logger.getLogger(StudentDAO.class.getName());
    private final DatabaseConnection dbPool;

    public StudentDAO() throws SQLException {
        this.dbPool = DatabaseConnection.getInstance();
    }

    // ── CREATE ────────────────────────────────────────────────

    public boolean addStudent(Student s) {
        String sql = """
            INSERT INTO students
              (student_id, first_name, last_name, email, phone,
               date_of_birth, gender, address, department_id, course,
               year_of_study, enrollment_date, cgpa, status, photo_path)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            """;
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                bindStudentParams(ps, s);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) s.setId(keys.getInt(1));
                    }
                    logAudit(conn, "INSERT", "students", s.getId(), "Added student: " + s.getFullName());
                    return true;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "addStudent failed", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return false;
    }

    // ── READ (single) ─────────────────────────────────────────

    public Student getStudentById(int id) {
        String sql = buildSelectBase() + " WHERE s.id = ?";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "getStudentById failed", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return null;
    }

    public Student getStudentByStudentId(String studentId) {
        String sql = buildSelectBase() + " WHERE s.student_id = ?";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "getStudentByStudentId failed", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return null;
    }

    // ── READ (all / filtered) ─────────────────────────────────

    public List<Student> getAllStudents() {
        return queryStudents(buildSelectBase() + " ORDER BY s.last_name, s.first_name");
    }

    /**
     * Instant full-text search across id, name, email, phone, department, course, status.
     */
    public List<Student> searchStudents(String keyword) {
        String like = "%" + keyword.trim() + "%";
        String sql  = buildSelectBase() + """
             WHERE  s.student_id  LIKE ?
                OR  s.first_name  LIKE ?
                OR  s.last_name   LIKE ?
                OR  s.email       LIKE ?
                OR  s.phone       LIKE ?
                OR  d.name        LIKE ?
                OR  s.course      LIKE ?
                OR  s.status      LIKE ?
             ORDER BY s.last_name, s.first_name
            """;
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (int i = 1; i <= 8; i++) ps.setString(i, like);
                try (ResultSet rs = ps.executeQuery()) {
                    return collectRows(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "searchStudents failed", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return new ArrayList<>();
    }

    public List<Student> filterStudents(String department, String status, String year) {
        StringBuilder sql = new StringBuilder(buildSelectBase() + " WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (department != null && !department.isEmpty() && !department.equals("All")) {
            sql.append(" AND d.name = ?"); params.add(department);
        }
        if (status != null && !status.isEmpty() && !status.equals("All")) {
            sql.append(" AND s.status = ?"); params.add(status);
        }
        if (year != null && !year.isEmpty() && !year.equals("All")) {
            sql.append(" AND s.year_of_study = ?"); params.add(Integer.parseInt(year));
        }
        sql.append(" ORDER BY s.last_name, s.first_name");
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    if (params.get(i) instanceof Integer) ps.setInt(i + 1, (Integer) params.get(i));
                    else ps.setString(i + 1, (String) params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    return collectRows(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "filterStudents failed", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return new ArrayList<>();
    }

    // ── UPDATE ────────────────────────────────────────────────

    public boolean updateStudent(Student s) {
        String sql = """
            UPDATE students SET
              first_name=?, last_name=?, email=?, phone=?,
              date_of_birth=?, gender=?, address=?, department_id=?,
              course=?, year_of_study=?, enrollment_date=?, cgpa=?,
              status=?, photo_path=?
            WHERE id=?
            """;
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1,  s.getFirstName());
                ps.setString(2,  s.getLastName());
                ps.setString(3,  s.getEmail());
                ps.setString(4,  s.getPhone());
                ps.setDate(5,    s.getDateOfBirth());
                ps.setString(6,  s.getGender());
                ps.setString(7,  s.getAddress());
                ps.setInt(8,     s.getDepartmentId());
                ps.setString(9,  s.getCourse());
                ps.setInt(10,    s.getYearOfStudy());
                ps.setDate(11,   s.getEnrollmentDate());
                ps.setDouble(12, s.getCgpa());
                ps.setString(13, s.getStatus());
                ps.setString(14, s.getPhotoPath());
                ps.setInt(15,    s.getId());
                boolean ok = ps.executeUpdate() > 0;
                if (ok) logAudit(conn, "UPDATE", "students", s.getId(), "Updated: " + s.getFullName());
                return ok;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "updateStudent failed", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return false;
    }

    // ── DELETE ────────────────────────────────────────────────

    public boolean deleteStudent(int id) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM students WHERE id=?")) {
                ps.setInt(1, id);
                boolean ok = ps.executeUpdate() > 0;
                if (ok) logAudit(conn, "DELETE", "students", id, "Deleted student id=" + id);
                return ok;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "deleteStudent failed", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return false;
    }

    public boolean studentIdExists(String studentId) {
        String sql = "SELECT 1 FROM students WHERE student_id=?";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, studentId);
                try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "studentIdExists failed", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return false;
    }

    // ── Statistics / Dashboard ────────────────────────────────

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            String sql = """
                SELECT
                  COUNT(*)                                   AS total,
                  SUM(status='Active')                       AS active,
                  SUM(status='Graduated')                    AS graduated,
                  SUM(status='Inactive' OR status='Suspended') AS inactive,
                  ROUND(AVG(cgpa),2)                         AS avg_cgpa,
                  SUM(gender='Male')                         AS males,
                  SUM(gender='Female')                       AS females
                FROM students
                """;
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                if (rs.next()) {
                    stats.put("total",     rs.getInt("total"));
                    stats.put("active",    rs.getInt("active"));
                    stats.put("graduated", rs.getInt("graduated"));
                    stats.put("inactive",  rs.getInt("inactive"));
                    stats.put("avg_cgpa",  rs.getDouble("avg_cgpa"));
                    stats.put("males",     rs.getInt("males"));
                    stats.put("females",   rs.getInt("females"));
                }
            }
            // Per-department counts
            String deptSql = """
                SELECT d.name, COUNT(s.id) AS cnt
                FROM departments d LEFT JOIN students s ON d.id=s.department_id
                GROUP BY d.name ORDER BY cnt DESC
                """;
            Map<String, Integer> deptMap = new HashMap<>();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(deptSql)) {
                while (rs.next()) deptMap.put(rs.getString("name"), rs.getInt("cnt"));
            }
            stats.put("byDepartment", deptMap);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "getDashboardStats failed", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return stats;
    }

    // ── Departments ───────────────────────────────────────────

    public Map<Integer, String> getDepartments() {
        Map<Integer, String> map = new java.util.LinkedHashMap<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id, name FROM departments ORDER BY name")) {
                while (rs.next()) map.put(rs.getInt("id"), rs.getString("name"));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "getDepartments failed", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return map;
    }

    // ── Auto-generate student ID ──────────────────────────────

    public String generateNextStudentId() {
        String sql = "SELECT MAX(CAST(SUBSTRING(student_id,4) AS UNSIGNED)) FROM students WHERE student_id LIKE 'SID%'";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                if (rs.next()) {
                    long max = rs.getLong(1);
                    return String.format("SID%05d", max + 1);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "generateNextStudentId failed", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return "SID00001";
    }

    // ── Private helpers ───────────────────────────────────────

    private String buildSelectBase() {
        return """
            SELECT s.*, d.name AS dept_name
            FROM students s
            LEFT JOIN departments d ON s.department_id = d.id
            """;
    }

    private void bindStudentParams(PreparedStatement ps, Student s) throws SQLException {
        ps.setString(1,  s.getStudentId());
        ps.setString(2,  s.getFirstName());
        ps.setString(3,  s.getLastName());
        ps.setString(4,  s.getEmail());
        ps.setString(5,  s.getPhone());
        ps.setDate(6,    s.getDateOfBirth());
        ps.setString(7,  s.getGender());
        ps.setString(8,  s.getAddress());
        ps.setInt(9,     s.getDepartmentId());
        ps.setString(10, s.getCourse());
        ps.setInt(11,    s.getYearOfStudy());
        ps.setDate(12,   s.getEnrollmentDate());
        ps.setDouble(13, s.getCgpa());
        ps.setString(14, s.getStatus());
        ps.setString(15, s.getPhotoPath());
    }

    private List<Student> queryStudents(String sql) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                return collectRows(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "queryStudents failed", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return new ArrayList<>();
    }

    private List<Student> collectRows(ResultSet rs) throws SQLException {
        List<Student> list = new ArrayList<>();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setStudentId(rs.getString("student_id"));
        s.setFirstName(rs.getString("first_name"));
        s.setLastName(rs.getString("last_name"));
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));
        s.setDateOfBirth(rs.getDate("date_of_birth"));
        s.setGender(rs.getString("gender"));
        s.setAddress(rs.getString("address"));
        s.setDepartmentId(rs.getInt("department_id"));
        s.setDepartmentName(rs.getString("dept_name"));
        s.setCourse(rs.getString("course"));
        s.setYearOfStudy(rs.getInt("year_of_study"));
        s.setEnrollmentDate(rs.getDate("enrollment_date"));
        s.setCgpa(rs.getDouble("cgpa"));
        s.setStatus(rs.getString("status"));
        s.setPhotoPath(rs.getString("photo_path"));
        return s;
    }

    private void logAudit(Connection conn, String action, String table, int recordId, String desc) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO audit_log(action,table_name,record_id,description) VALUES(?,?,?,?)")) {
            ps.setString(1, action);
            ps.setString(2, table);
            ps.setInt(3, recordId);
            ps.setString(4, desc);
            ps.executeUpdate();
        } catch (SQLException ignored) {}
    }
}
