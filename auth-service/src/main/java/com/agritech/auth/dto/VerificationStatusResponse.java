package com.agritech.auth.dto;

public class VerificationStatusResponse {

    private String email;
    private boolean verified;
    private String message;

    public VerificationStatusResponse() {
    }

    public VerificationStatusResponse(String email, boolean verified, String message) {
        this.email = email;
        this.verified = verified;
        this.message = message;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
