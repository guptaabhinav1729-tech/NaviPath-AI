package com.navipath.ai.auth.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email", nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(name = "active_journey", length = 24)
    private JourneyType activeJourney;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 24)
    private AccountStatus accountStatus = AccountStatus.ACTIVE;

    @Column(name = "privacy_consent_accepted", nullable = false)
    private Boolean privacyConsentAccepted = Boolean.FALSE;

    @Column(name = "privacy_consent_at")
    private Instant privacyConsentAt;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public User() {
    }

    public User(String email, String passwordHash, String fullName, JourneyType activeJourney, boolean privacyConsentAccepted) {
        Instant now = Instant.now();
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.activeJourney = activeJourney;
        this.accountStatus = AccountStatus.ACTIVE;
        this.privacyConsentAccepted = privacyConsentAccepted;
        this.privacyConsentAt = privacyConsentAccepted ? now : null;
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        if (this.updatedAt == null) {
            this.updatedAt = now;
        }
        if (this.accountStatus == null) {
            this.accountStatus = AccountStatus.ACTIVE;
        }
        if (this.privacyConsentAccepted == null) {
            this.privacyConsentAccepted = Boolean.FALSE;
        }
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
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

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public JourneyType getActiveJourney() {
        return activeJourney;
    }

    public void setActiveJourney(JourneyType activeJourney) {
        this.activeJourney = activeJourney;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(AccountStatus accountStatus) {
        this.accountStatus = accountStatus;
    }

    public Boolean getPrivacyConsentAccepted() {
        return privacyConsentAccepted;
    }

    public void setPrivacyConsentAccepted(Boolean privacyConsentAccepted) {
        this.privacyConsentAccepted = privacyConsentAccepted;
    }

    public Instant getPrivacyConsentAt() {
        return privacyConsentAt;
    }

    public void setPrivacyConsentAt(Instant privacyConsentAt) {
        this.privacyConsentAt = privacyConsentAt;
    }

    public Instant getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(Instant lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
