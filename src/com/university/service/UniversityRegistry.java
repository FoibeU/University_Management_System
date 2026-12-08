package com.university.service;

import com.university.model.Course;
import com.university.model.Enrollment;
import com.university.model.Instructor;
import com.university.model.Student;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Lab 1 in-memory university, built with Java collections:
 *   List<Student>              enrolled students, in the order they were added
 *   Set<Course>                courses; a Set does not allow the same course twice
 *   Map<Course, Set<Student>>  course rosters: which students are in each course
 *   Map<Course, Instructor>    instructor assignments: who teaches each course
 */
public class UniversityRegistry {

    private final List<Student> students = new ArrayList<>();
    private final Set<Course> courses = new LinkedHashSet<>();
    private final Map<Course, Set<Student>> rosters = new HashMap<>();
    private final Map<Course, Instructor> instructorAssignments = new HashMap<>();

    public void addStudent(Student student) {
        if (students.contains(student)) {
            throw new IllegalArgumentException("Student already exists: " + student.getEmail());
        }
        students.add(student);
    }

    /** @return false if the course was already added */
    public boolean addCourse(Course course) {
        boolean added = courses.add(course);
        if (added) {
            rosters.put(course, new LinkedHashSet<>());
        }
        return added;
    }

    public void assignInstructor(Course course, Instructor instructor) {
        instructorAssignments.put(course, instructor);
        course.setInstructor(instructor);
    }

    public Enrollment enroll(Student student, Course course) {
        Set<Student> roster = rosters.get(course);
        if (roster == null) {
            throw new IllegalArgumentException("Unknown course: " + course.getCode());
        }
        if (roster.size() >= course.getCapacity()) {
            throw new IllegalStateException(course.getCode() + " is full");
        }
        if (!roster.add(student)) {
            throw new IllegalStateException(student.getFullName() + " is already in " + course.getCode());
        }
        Enrollment enrollment = new Enrollment(0, student, course, null);
        student.addEnrollment(enrollment);
        return enrollment;
    }

    public List<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public Set<Course> getCourses() {
        return new LinkedHashSet<>(courses);
    }

    public Set<Student> getRoster(Course course) {
        return new LinkedHashSet<>(rosters.get(course));
    }

    public Instructor getInstructor(Course course) {
        return instructorAssignments.get(course);
    }

    /** All courses taught by one instructor (searches the Map's entries). */
    public List<Course> getCoursesTaughtBy(Instructor instructor) {
        List<Course> result = new ArrayList<>();
        for (Map.Entry<Course, Instructor> entry : instructorAssignments.entrySet()) {
            if (entry.getValue().equals(instructor)) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    /** Students from highest to lowest GPA. Each student uses its own calculateGPA(). */
    public List<Student> getStudentsByGpa() {
        List<Student> sorted = new ArrayList<>(students);
        sorted.sort((a, b) -> Double.compare(b.calculateGPA(), a.calculateGPA()));
        return sorted;
    }
}
