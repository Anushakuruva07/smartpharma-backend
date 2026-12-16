
package com.pharmacy.smartpharmacybackend.auth;

public class UserStatusRequest {

    private boolean active;

    public UserStatusRequest() {
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

