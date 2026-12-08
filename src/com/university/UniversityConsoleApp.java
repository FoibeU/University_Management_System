package com.university;

import com.university.model.Course;
import com.university.model.Enrollment;
import com.university.model.GraduateStudent;
import com.university.model.Student;
import com.university.model.UndergraduateStudent;
import com.university.service.UniversityService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/** Lab 3: console application that combines Lab 1 (model) and Lab 2 (database). */
public class UniversityConsoleApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final UniversityService service = new UniversityService();

    public static void main(String[] args) throws SQLException {
        while (true) {
            printMenu();
            int choice = Integer.parseInt(scanner.nextLine().trim());
            switch (choice) {
                case 1: addStudent(); break;
                case 2: removeStudent(); break;
                case 3: listStudents(); break;
                case 4: addCourse(); break;
                case 5: removeCourse(); break;
                case 6: listCourses(); break;
                case 7: enrollStudent(); break;
                case 8: viewStudentsWithCourses(); break;
                case 0:
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Unknown option");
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
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    private static void addStudent() throws SQLException {
        System.out.print("First name: ");
        String firstName = scanner.nextLine();
        System.out.print("Last name: ");
        String lastName = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Type (1 = undergraduate, 2 = graduate): ");
        int type = Integer.parseInt(scanner.nextLine().trim());

        Student student;
        if (type == 2) {
            System.out.print("Thesis topic: ");
            student = new GraduateStudent(0, firstName, lastName, email, scanner.nextLine());
        } else {
            System.out.print("Year level (1-4): ");
            int year = Integer.parseInt(scanner.nextLine().trim());
            student = new UndergraduateStudent(0, firstName, lastName, email, year);
        }
        service.addStudent(student);
        System.out.println("Saved: " + student);
    }

    private static void removeStudent() throws SQLException {
        System.out.print("Student ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        service.removeStudent(id);
        System.out.println("Student removed.");
    }

    private static void listStudents() throws SQLException {
        for (Student s : service.listStudents()) {
            System.out.println(s.getId() + "  " + s.getFullName() + "  " + s.getEmail() + "  " + s.getRole());
        }
    }

    private static void addCourse() throws SQLException {
        System.out.print("Code (e.g. CS101): ");
        String code = scanner.nextLine();
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Credits: ");
        int credits = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Capacity: ");
        int capacity = Integer.parseInt(scanner.nextLine().trim());

        Course course = new Course(0, code, title, credits, capacity);
        service.addCourse(course);
        System.out.println("Saved: " + course);
    }

    private static void removeCourse() throws SQLException {
        System.out.print("Course ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        service.removeCourse(id);
        System.out.println("Course removed.");
    }

    private static void listCourses() throws SQLException {
        for (Course c : service.listCourses()) {
            System.out.println(c.getId() + "  " + c.getCode() + "  " + c.getTitle() + "  " + c.getCredits()
                    + " credits  " + service.countEnrolled(c.getId()) + "/" + c.getCapacity() + " enrolled");
        }
    }

    private static void enrollStudent() throws SQLException {
        System.out.print("Student ID: ");
        int studentId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Course ID: ");
        int courseId = Integer.parseInt(scanner.nextLine().trim());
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
}
