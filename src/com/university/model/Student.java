package com.university.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A student. It is abstract because a real student is either an
 * UndergraduateStudent or a GraduateStudent, and each one calculates GPA differently.
 */
public abstract class Student extends Person {

    private final List<Enrollment> enrollments = new ArrayList<>();

    public Student(int id, String firstName, String lastName, String email) {
        super(id, firstName, lastName, email);
    }
    public abstract double calculateGPA();

    public void addEnrollment(Enrollment enrollment) {
        enrollments.add(enrollment);
    }
    public List<Enrollment> getEnrollments() {
        return new ArrayList<>(enrollments);
    }

    protected double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return getRole() + "[id=" + getId() + ", name=" + getFullName() + ", email=" + getEmail()
                + ", courses=" + enrollments.size() + ", GPA=" + calculateGPA() + "]";
    }
}
