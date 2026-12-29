package com.example.goodphone.data.model;

/** Account as returned by the backend. */
public class User {
    public static final String ROLE_ADMIN = "admin";

    public String id;
    public String email;
    public String firstName;
    public String lastName;
    public String phone;
    public String role;
    public String createdAt;

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    /** Vietnamese order: family name first. */
    public String fullName() {
        String last = lastName == null ? "" : lastName.trim();
        String first = firstName == null ? "" : firstName.trim();
        return (last + " " + first).trim();
    }
}
