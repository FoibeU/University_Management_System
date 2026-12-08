package com.university.model;

/** An instructor. Inherits id, name and email from Person. */
public class Instructor extends Person {

    private String department;

    public Instructor(int id, String firstName, String lastName, String email, String department) {
        super(id, firstName, lastName, email);
        setDepartment(department);
    }

    @Override
    public String getRole() {
        return "Instructor";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department cannot be empty");
        }
        this.department = department.trim();
    }

    @Override
    public String toString() {
        return "Instructor[id=" + getId() + ", name=" + getFullName() + ", email=" + getEmail()
                + ", department=" + department + "]";
    }
}
