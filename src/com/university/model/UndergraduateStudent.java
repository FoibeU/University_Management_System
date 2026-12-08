package com.university.model;

/** Undergraduate GPA = credit-weighted average of all graded courses. */
public class UndergraduateStudent extends Student {

    private int yearLevel;

    public UndergraduateStudent(int id, String firstName, String lastName, String email, int yearLevel) {
        super(id, firstName, lastName, email);
        setYearLevel(yearLevel);
    }

    @Override
    public double calculateGPA() {
        double totalPoints = 0;
        int totalCredits = 0;
        for (Enrollment e : getEnrollments()) {
            if (e.getGrade() == null) {
                continue;                               // not graded yet
            }
            totalPoints += e.getGrade() * e.getCourse().getCredits();
            totalCredits += e.getCourse().getCredits();
        }
        return totalCredits == 0 ? 0.0 : round(totalPoints / totalCredits);
    }

    @Override
    public String getRole() {
        return "Undergraduate";
    }

    public int getYearLevel() {
        return yearLevel;
    }

    public void setYearLevel(int yearLevel) {
        if (yearLevel < 1 || yearLevel > 4) {
            throw new IllegalArgumentException("Year level must be between 1 and 4");
        }
        this.yearLevel = yearLevel;
    }

    @Override
    public String toString() {
        return "Undergraduate[id=" + getId() + ", name=" + getFullName() + ", email=" + getEmail()
                + ", year=" + yearLevel + ", GPA=" + calculateGPA() + "]";
    }
}
