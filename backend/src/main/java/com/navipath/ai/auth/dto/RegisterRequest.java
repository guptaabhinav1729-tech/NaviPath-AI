package com.navipath.ai.auth.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    @Size(max = 254, message = "Email must not exceed 254 characters")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    private String password;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
    private String fullName;

    @JsonAlias("preferredJourney")
    private String entryJourney;

    private Boolean privacyConsentAccepted;

    public RegisterRequest() {
    }

    public RegisterRequest(String email, String password, String fullName, String entryJourney) {
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.entryJourney = entryJourney;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEntryJourney() {
        return entryJourney;
    }

    public void setEntryJourney(String entryJourney) {
        this.entryJourney = entryJourney;
    }

    public Boolean getPrivacyConsentAccepted() {
        return privacyConsentAccepted;
    }

    public void setPrivacyConsentAccepted(Boolean privacyConsentAccepted) {
        this.privacyConsentAccepted = privacyConsentAccepted;
    }
}
