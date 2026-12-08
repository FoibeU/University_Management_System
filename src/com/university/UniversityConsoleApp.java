package com.university;

import com.university.db.DatabaseConnection;
import com.university.model.Course;
import com.university.model.Enrollment;
import com.university.model.GraduateStudent;
import com.university.model.Student;
import com.university.model.UndergraduateStudent;
import com.university.service.UniversityService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/** Lab 3: console application that combines Lab 1 (model) and Lab 2 (database). */
public class UniversityConsoleApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final UniversityService service = new UniversityService();

    public static void main(String[] args) {
        // Check the database before showing the menu
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("Connected to the database.");
        } catch (SQLException e) {
            System.out.println("Cannot connect to the database: " + e.getMessage());
            System.out.println("Check that PostgreSQL is running and that your .env file has the right password.");
            return;
        }

        while (true) {
            printMenu();
            int choice = readInt("Choose: ");
            if (choice == 0) {
                System.out.println("Goodbye!");
                return;
            }
            try {
                switch (choice) {
                    case 1: addStudent(); break;
                    case 2: removeStudent(); break;
                    case 3: listStudents(); break;
                    case 4: addCourse(); break;
                    case 5: removeCourse(); break;
                    case 6: listCourses(); break;
                    case 7: enrollStudent(); break;
                    case 8: viewStudentsWithCourses(); break;
                    case 9: updateGrade(); break;
                    case 10: removeFromCourse(); break;
                    default: System.out.println("Unknown option, choose a number from the menu.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                // invalid values (bad email, grade out of range...) and broken rules (course full...)
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + describe(e));
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("===== University Management =====");
        System.out.println("1. Add student");
        System.out.println("2. Remove student");
        System.out.println("3. List students");
        System.out.println("4. Add course");
        System.out.println("5. Remove course");
        System.out.println("6. List courses");
        System.out.println("7. Enroll student in course");
        System.out.println("8. View students with their courses");
        System.out.println("9. Update enrollment grade");
        System.out.println("10. Remove student from course");
        System.out.println("0. Exit");
    }

    // ---------- safe input ----------

    /** Keeps asking until the user types a whole number. */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("'" + text + "' is not a number, please try again.");
            }
        }
    }

    /** Keeps asking until the user types something. */
    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    /** Turns PostgreSQL error codes into messages a user understands. */
    private static String describe(SQLException e) {
        String code = e.getSQLState();
        if ("23505".equals(code)) {
            return "this record already exists (the email or course code is already used).";
        }
        if ("23503".equals(code)) {
            return "the student or course does not exist.";
        }
        if ("23514".equals(code)) {
            return "a value is outside the allowed range.";
        }
        return e.getMessage();
    }

    // ---------- students ----------

    private static void addStudent() throws SQLException {
        String firstName = readText("First name: ");
        String lastName = readText("Last name: ");
        String email = readText("Email: ");
        int type = readInt("Type (1 = undergraduate, 2 = graduate): ");

        Student student;
        if (type == 2) {
            System.out.print("Thesis topic (optional): ");
            student = new GraduateStudent(0, firstName, lastName, email, scanner.nextLine());
        } else if (type == 1) {
            int year = readInt("Year level (1-4): ");
            student = new UndergraduateStudent(0, firstName, lastName, email, year);
        } else {
            throw new IllegalArgumentException("Type must be 1 or 2");
        }
        service.addStudent(student);
        System.out.println("Saved: " + student);
    }

    private static void removeStudent() throws SQLException {
        int id = readInt("Student ID: ");
        service.removeStudent(id);
        System.out.println("Student removed.");
    }

    private static void listStudents() throws SQLException {
        List<Student> students = service.listStudents();
        if (students.isEmpty()) {
            System.out.println("No students yet.");
        }
        for (Student s : students) {
            System.out.println(s.getId() + "  " + s.getFullName() + "  " + s.getEmail() + "  " + s.getRole());
        }
    }

    // ---------- courses ----------

    private static void addCourse() throws SQLException {
        String code = readText("Code (e.g. CS101): ");
        String title = readText("Title: ");
        int credits = readInt("Credits: ");
        int capacity = readInt("Capacity: ");

        Course course = new Course(0, code, title, credits, capacity);
        service.addCourse(course);
        System.out.println("Saved: " + course);
    }

    private static void removeCourse() throws SQLException {
        int id = readInt("Course ID: ");
        service.removeCourse(id);
        System.out.println("Course removed.");
    }

    private static void listCourses() throws SQLException {
        List<Course> courses = service.listCourses();
        if (courses.isEmpty()) {
            System.out.println("No courses yet.");
        }
        for (Course c : courses) {
            System.out.println(c.getId() + "  " + c.getCode() + "  " + c.getTitle() + "  " + c.getCredits()
                    + " credits  " + service.countEnrolled(c.getId()) + "/" + c.getCapacity() + " enrolled");
        }
    }

    // ---------- enrollments ----------

    private static void enrollStudent() throws SQLException {
        int studentId = readInt("Student ID: ");
        int courseId = readInt("Course ID: ");
        service.enroll(studentId, courseId);
        System.out.println("Student enrolled.");
    }

    /** Uses the JOIN query in StudentDAO.findAllWithCourses(). */
    private static void viewStudentsWithCourses() throws SQLException {
        List<Student> students = service.listStudentsWithCourses();
        for (Student s : students) {
            System.out.println("\n" + s.getId() + "  " + s.getFullName() + " (" + s.getRole() + ")  GPA: " + s.calculateGPA());
            if (s.getEnrollments().isEmpty()) {
                System.out.println("     no courses yet");
            }
            for (Enrollment e : s.getEnrollments()) {
                System.out.println("     " + e.getCourse().getCode() + "  " + e.getCourse().getTitle()
                        + "  grade: " + (e.getGrade() == null ? "not graded" : e.getGrade()));
            }
        }
    }

    /** Update enrollment: records or changes a student's grade in a course. */
    private static void updateGrade() throws SQLException {
        int studentId = readInt("Student ID: ");
        int courseId = readInt("Course ID: ");
        String text = readText("Grade from 0.0 to 4.0 (or 'none' to clear): ");
        Double grade;
        if (text.equalsIgnoreCase("none")) {
            grade = null;
        } else {
            try {
                grade = Double.parseDouble(text);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("'" + text + "' is not a valid grade");
            }
        }
        service.updateGrade(studentId, courseId, grade);
        System.out.println("Grade updated.");
    }

    /** Removes a student from one course without deleting the student. */
    private static void removeFromCourse() throws SQLException {
        int studentId = readInt("Student ID: ");
        int courseId = readInt("Course ID: ");
        service.unenroll(studentId, courseId);
        System.out.println("Student removed from the course.");
    }
}
