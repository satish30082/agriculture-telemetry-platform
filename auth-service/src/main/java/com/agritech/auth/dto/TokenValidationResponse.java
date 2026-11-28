package com.agritech.auth.dto;

public class TokenValidationResponse {

    private boolean valid;
    private Long userId;
    private String email;
    private String fullName;
    private String role;

    public TokenValidationResponse() {
    }

    public TokenValidationResponse(boolean valid, Long userId, String email, String fullName, String role) {
        this.valid = valid;
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
