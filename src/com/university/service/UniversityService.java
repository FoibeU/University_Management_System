package com.university.service;

import com.university.dao.CourseDAO;
import com.university.dao.EnrollmentDAO;
import com.university.dao.StudentDAO;
import com.university.model.Course;
import com.university.model.Student;

import java.sql.SQLException;
import java.util.List;

/**
 * Business logic layer. The console app only talks to this class, and this class only talks
 * to the DAOs. No SQL here: that is the separation of concerns the DAO pattern gives us.
 */
public class UniversityService {

    private final StudentDAO studentDAO = new StudentDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    public Student addStudent(Student student) throws SQLException {
        return studentDAO.save(student);
    }

    public void removeStudent(int studentId) throws SQLException {
        if (!studentDAO.delete(studentId)) {
            throw new IllegalArgumentException("No student with id " + studentId);
        }
    }

    public List<Student> listStudents() throws SQLException {
        return studentDAO.findAll();
    }

    public List<Student> listStudentsWithCourses() throws SQLException {
        return studentDAO.findAllWithCourses();
    }

    public Course addCourse(Course course) throws SQLException {
        return courseDAO.save(course);
    }

    public void removeCourse(int courseId) throws SQLException {
        if (!courseDAO.delete(courseId)) {
            throw new IllegalArgumentException("No course with id " + courseId);
        }
    }

    public List<Course> listCourses() throws SQLException {
        return courseDAO.findAll();
    }

    public int countEnrolled(int courseId) throws SQLException {
        return enrollmentDAO.countByCourse(courseId);
    }

    /** Business rules: the student and course must exist, no double enrollment, course not full. */
    public void enroll(int studentId, int courseId) throws SQLException {
        Student student = studentDAO.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("No student with id " + studentId));
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("No course with id " + courseId));
        if (enrollmentDAO.exists(studentId, courseId)) {
            throw new IllegalStateException(student.getFullName() + " is already enrolled in " + course.getCode());
        }
        if (enrollmentDAO.countByCourse(courseId) >= course.getCapacity()) {
            throw new IllegalStateException(course.getCode() + " is full");
        }
        enrollmentDAO.enroll(studentId, courseId);
    }

    public void updateGrade(int studentId, int courseId, Double grade) throws SQLException {
        if (grade != null && (grade < 0.0 || grade > 4.0)) {
            throw new IllegalArgumentException("Grade must be between 0.0 and 4.0");
        }
        if (!enrollmentDAO.updateGrade(studentId, courseId, grade)) {
            throw new IllegalArgumentException("Student " + studentId + " is not enrolled in course " + courseId);
        }
    }

    public void unenroll(int studentId, int courseId) throws SQLException {
        if (!enrollmentDAO.delete(studentId, courseId)) {
            throw new IllegalArgumentException("Student " + studentId + " is not enrolled in course " + courseId);
        }
    }
}
