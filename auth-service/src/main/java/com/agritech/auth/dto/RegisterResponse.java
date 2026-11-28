package com.agritech.auth.dto;

import java.time.LocalDateTime;

public class RegisterResponse {

    private Long userId;
    private String fullName;
    private String email;
    private boolean verified;
    private String otpCode;
    private LocalDateTime otpExpiresAt;
    private String message;

    public RegisterResponse() {
    }

    public RegisterResponse(Long userId, String fullName, String email, boolean verified,
                            String otpCode, LocalDateTime otpExpiresAt, String message) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.verified = verified;
        this.otpCode = otpCode;
        this.otpExpiresAt = otpExpiresAt;
        this.message = message;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public String getOtpCode() {
        return otpCode;
    }

    public void setOtpCode(String otpCode) {
        this.otpCode = otpCode;
    }

    public LocalDateTime getOtpExpiresAt() {
        return otpExpiresAt;
    }

    public void setOtpExpiresAt(LocalDateTime otpExpiresAt) {
        this.otpExpiresAt = otpExpiresAt;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
