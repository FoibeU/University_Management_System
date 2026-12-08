package com.university.model;

/**
 * Graduate GPA is stricter: any grade below 3.0 (a B) is a fail for graduates,
 * so it counts as 0.0 in the average.
 */
public class GraduateStudent extends Student {

    private static final double PASS_MARK = 3.0;

    private String thesisTopic;

    public GraduateStudent(int id, String firstName, String lastName, String email, String thesisTopic) {
        super(id, firstName, lastName, email);
        setThesisTopic(thesisTopic);
    }

    @Override
    public double calculateGPA() {
        double totalPoints = 0;
        int totalCredits = 0;
        for (Enrollment e : getEnrollments()) {
            if (e.getGrade() == null) {
                continue;                               // not graded yet
            }
            double points = e.getGrade() >= PASS_MARK ? e.getGrade() : 0.0;
            totalPoints += points * e.getCourse().getCredits();
            totalCredits += e.getCourse().getCredits();
        }
        return totalCredits == 0 ? 0.0 : round(totalPoints / totalCredits);
    }

    @Override
    public String getRole() {
        return "Graduate";
    }

    public String getThesisTopic() {
        return thesisTopic;
    }

    public void setThesisTopic(String thesisTopic) {
        this.thesisTopic = (thesisTopic == null || thesisTopic.isBlank()) ? null : thesisTopic.trim();
    }

    @Override
    public String toString() {
        return "Graduate[id=" + getId() + ", name=" + getFullName() + ", email=" + getEmail()
                + ", thesis=" + (thesisTopic == null ? "-" : thesisTopic) + ", GPA=" + calculateGPA() + "]";
    }
}
