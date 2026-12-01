package com.navipath.ai.auth.dto;

import com.navipath.ai.auth.entity.User;
import java.time.Instant;

public class UserDto {

    private Long id;
    private String email;
    private String fullName;
    private String activeJourney;
    private String preferredJourney;
    private String accountStatus;
    private Boolean privacyConsentAccepted;
    private Instant createdAt;

    public UserDto() {
    }

    public UserDto(Long id, String email, String fullName, String activeJourney,
                   String accountStatus, Boolean privacyConsentAccepted, Instant createdAt) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.activeJourney = activeJourney;
        this.preferredJourney = activeJourney;
        this.accountStatus = accountStatus;
        this.privacyConsentAccepted = privacyConsentAccepted;
        this.createdAt = createdAt;
    }

    public static UserDto fromEntity(User user) {
        if (user == null) return null;
        String journey = user.getActiveJourney() != null ? user.getActiveJourney().name() : null;
        String status = user.getAccountStatus() != null ? user.getAccountStatus().name() : null;
        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                journey,
                status,
                user.getPrivacyConsentAccepted(),
                user.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getActiveJourney() {
        return activeJourney;
    }

    public void setActiveJourney(String activeJourney) {
        this.activeJourney = activeJourney;
        this.preferredJourney = activeJourney;
    }

    public String getPreferredJourney() {
        return preferredJourney;
    }

    public void setPreferredJourney(String preferredJourney) {
        this.preferredJourney = preferredJourney;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public Boolean getPrivacyConsentAccepted() {
        return privacyConsentAccepted;
    }

    public void setPrivacyConsentAccepted(Boolean privacyConsentAccepted) {
        this.privacyConsentAccepted = privacyConsentAccepted;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
