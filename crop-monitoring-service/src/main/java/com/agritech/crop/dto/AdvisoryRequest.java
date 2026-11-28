package com.agritech.crop.dto;

import jakarta.validation.constraints.Email;

public class AdvisoryRequest {

    private String additionalNotes;

    @Email(message = "Override email must be a valid email address")
    private String overrideEmail;

    public String getAdditionalNotes() {
        return additionalNotes;
    }

    public void setAdditionalNotes(String additionalNotes) {
        this.additionalNotes = additionalNotes;
    }

    public String getOverrideEmail() {
        return overrideEmail;
    }

    public void setOverrideEmail(String overrideEmail) {
        this.overrideEmail = overrideEmail;
    }
}
