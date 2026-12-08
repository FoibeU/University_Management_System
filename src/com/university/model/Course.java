package com.university.model;

/** A course, for example CS101. A course HAS an instructor (it is not a Person). */
public class Course {

    private int id;
    private String code;
    private String title;
    private int credits;
    private int capacity;
    private Instructor instructor;

    public Course(int id, String code, String title, int credits, int capacity) {
        this.id = id;
        setCode(code);
        setTitle(title);
        setCredits(credits);
        setCapacity(capacity);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        if (code == null || !code.trim().matches("[A-Za-z]{2,4}\\d{3}")) {
            throw new IllegalArgumentException("Course code must look like CS101");
        }
        this.code = code.trim().toUpperCase();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Course title cannot be empty");
        }
        this.title = title.trim();
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        if (credits < 1 || credits > 10) {
            throw new IllegalArgumentException("Credits must be between 1 and 10");
        }
        this.credits = credits;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1");
        }
        this.capacity = capacity;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    /** Course codes are unique, so they decide equality (needed for Set and Map keys). */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        return code.equals(((Course) o).code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return "Course[id=" + id + ", code=" + code + ", title=" + title + ", credits=" + credits
                + ", capacity=" + capacity + ", instructor="
                + (instructor == null ? "unassigned" : instructor.getFullName()) + "]";
    }
}
