
package com.pharmacy.smartpharmacybackend.auth;

public class UserResponse {

    private Long id;
    private String fullName;
    private String email;
    private String role;
    private boolean active;

    public UserResponse() {
    }

    public UserResponse(User user) {
        this.id = user.getId();
        this.fullName = user.getFullName();
        this.email = user.getEmail();
        this.role = user.getRole();
        this.active = user.isActive();
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }
}

