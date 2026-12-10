package com.time.usermanagement.dto;

import com.time.usermanagement.model.UserRole;

/**
 * Request payload for creating or updating a user.
 */
public class UserRequestDto {

    private String fullName;
    private String email;
    private String phone;
    private UserRole role;
    private Boolean active;

    public UserRequestDto() {
    }

    public UserRequestDto(String fullName, String email, String phone, UserRole role, Boolean active) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.active = active;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
