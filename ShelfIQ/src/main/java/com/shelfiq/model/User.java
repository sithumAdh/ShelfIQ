
package com.shelfiq.model;

public class User {

    private int userId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String role;

    public User(
            int userId,
            String fullName,
            String email,
            String phoneNumber,
            String role) {

        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.role = role;
    }

    public int getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getRole() {
        return role;
    }
}
