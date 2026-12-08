package com.university.model;

/** Links one student to one course. The grade is on a 4.0 scale and stays null until graded. */
public class Enrollment {

    private int id;
    private Student student;
    private Course course;
    private Double grade;

    public Enrollment(int id, Student student, Course course, Double grade) {
        this.id = id;
        this.student = student;
        this.course = course;
        setGrade(grade);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public Double getGrade() {
        return grade;
    }

    public void setGrade(Double grade) {
        if (grade != null && (grade < 0.0 || grade > 4.0)) {
            throw new IllegalArgumentException("Grade must be between 0.0 and 4.0");
        }
        this.grade = grade;
    }

    @Override
    public String toString() {
        return "Enrollment[student=" + student.getFullName() + ", course=" + course.getCode()
                + ", grade=" + (grade == null ? "not graded" : grade) + "]";
    }
}
