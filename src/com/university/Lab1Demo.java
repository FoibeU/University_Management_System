package com.university;

import com.university.model.Course;
import com.university.model.GraduateStudent;
import com.university.model.Instructor;
import com.university.model.Student;
import com.university.model.UndergraduateStudent;
import com.university.service.UniversityRegistry;

/** Runs Lab 1 without a database. */
public class Lab1Demo {

    public static void main(String[] args) {
        UniversityRegistry registry = new UniversityRegistry();

        Instructor instructor = new Instructor(1, "Jean", "Habimana", "j.habimana@university.rw", "Computer Science");
        Course java = new Course(1, "CS101", "Introduction to Java", 4, 30);
        Course math = new Course(2, "MA110", "Discrete Mathematics", 3, 30);
        registry.addCourse(java);
        registry.addCourse(math);
        System.out.println("Add CS101 again? " + registry.addCourse(new Course(3, "CS101", "Copy", 4, 30)));

        registry.assignInstructor(java, instructor);
        registry.assignInstructor(math, instructor);

        Student aline = new UndergraduateStudent(1, "Aline", "Uwase", "aline@student.rw", 2);
        Student diane = new GraduateStudent(2, "Diane", "Ingabire", "diane@student.rw", "Machine learning");
        registry.addStudent(aline);
        registry.addStudent(diane);

        // Both students get the same grades: A (4.0) in CS101 and C+ (2.3) in MA110
        registry.enroll(aline, java).setGrade(4.0);
        registry.enroll(aline, math).setGrade(2.3);
        registry.enroll(diane, java).setGrade(4.0);
        registry.enroll(diane, math).setGrade(2.3);

        System.out.println("\nSame grades, different GPA (polymorphism):");
        for (Student s : registry.getStudentsByGpa()) {
            System.out.println("  " + s);
        }

        System.out.println("\nMA110 roster:");
        for (Student s : registry.getRoster(math)) {
            System.out.println("  " + s.getFullName());
        }

        System.out.println("\nCourses taught by " + instructor.getFullName() + ":");
        for (Course c : registry.getCoursesTaughtBy(instructor)) {
            System.out.println("  " + c);
        }
    }
}
