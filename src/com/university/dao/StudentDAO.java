package com.university.dao;

import com.university.db.DatabaseConnection;
import com.university.model.Course;
import com.university.model.Enrollment;
import com.university.model.GraduateStudent;
import com.university.model.Student;
import com.university.model.UndergraduateStudent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * All SQL for the students table.
 * Every query uses a PreparedStatement with ? placeholders, so user input is sent as data
 * and can never change the SQL itself (this is what prevents SQL injection).
 */
public class StudentDAO implements GenericDAO<Student> {

    @Override
    public Student save(Student student) throws SQLException {
        String sql = "INSERT INTO students (first_name, last_name, email, student_type, year_level, thesis_topic) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setStudentFields(ps, student);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    student.setId(keys.getInt(1));
                }
            }
            return student;
        }
    }

    @Override
    public Optional<Student> findById(int id) throws SQLException {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapStudent(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Student> findAll() throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapStudent(rs));
            }
        }
        return students;
    }

    @Override
    public boolean update(Student student) throws SQLException {
        String sql = "UPDATE students SET first_name = ?, last_name = ?, email = ?, student_type = ?, "
                   + "year_level = ?, thesis_topic = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setStudentFields(ps, student);
            ps.setInt(7, student.getId());
            return ps.executeUpdate() == 1;
        }
    }

    /** Deleting a student also deletes their enrollments (ON DELETE CASCADE). */
    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * JOIN query: every student with the courses they are enrolled in.
     * LEFT JOIN keeps students who have no courses yet.
     * The query returns one row per (student, course), so a Map groups the rows back into one Student each.
     */
    public List<Student> findAllWithCourses() throws SQLException {
        String sql = "SELECT s.*, e.id AS enrollment_id, e.grade, "
                   + "c.id AS course_id, c.code, c.title, c.credits, c.capacity "
                   + "FROM students s "
                   + "LEFT JOIN enrollments e ON e.student_id = s.id "
                   + "LEFT JOIN courses c ON c.id = e.course_id "
                   + "ORDER BY s.id, c.code";
        Map<Integer, Student> studentsById = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int studentId = rs.getInt("id");
                Student student = studentsById.get(studentId);
                if (student == null) {
                    student = mapStudent(rs);
                    studentsById.put(studentId, student);
                }
                int enrollmentId = rs.getInt("enrollment_id");
                if (!rs.wasNull()) {
                    Course course = new Course(rs.getInt("course_id"), rs.getString("code"),
                            rs.getString("title"), rs.getInt("credits"), rs.getInt("capacity"));
                    double grade = rs.getDouble("grade");
                    Double gradeOrNull = rs.wasNull() ? null : grade;
                    student.addEnrollment(new Enrollment(enrollmentId, student, course, gradeOrNull));
                }
            }
        }
        return new ArrayList<>(studentsById.values());
    }

    /** Creates the right subclass based on the student_type column. */
    private Student mapStudent(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String firstName = rs.getString("first_name");
        String lastName = rs.getString("last_name");
        String email = rs.getString("email");
        if ("GRADUATE".equals(rs.getString("student_type"))) {
            return new GraduateStudent(id, firstName, lastName, email, rs.getString("thesis_topic"));
        }
        return new UndergraduateStudent(id, firstName, lastName, email, rs.getInt("year_level"));
    }

    /** Fills placeholders 1 to 6, used by both INSERT and UPDATE. */
    private void setStudentFields(PreparedStatement ps, Student student) throws SQLException {
        ps.setString(1, student.getFirstName());
        ps.setString(2, student.getLastName());
        ps.setString(3, student.getEmail());
        if (student instanceof GraduateStudent) {
            ps.setString(4, "GRADUATE");
            ps.setNull(5, Types.INTEGER);
            ps.setString(6, ((GraduateStudent) student).getThesisTopic());
        } else {
            ps.setString(4, "UNDERGRADUATE");
            ps.setInt(5, ((UndergraduateStudent) student).getYearLevel());
            ps.setNull(6, Types.VARCHAR);
        }
    }
}
