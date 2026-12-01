package com.navipath.ai.career.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "career_roles")
public class CareerRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "domain_id", nullable = false)
    private Long domainId;

    @Column(name = "slug", nullable = false, unique = true, length = 100)
    private String slug;

    @Column(name = "title", nullable = false, length = 140)
    private String title;

    @Column(name = "short_summary", nullable = false, length = 400)
    private String shortSummary;

    @Column(name = "role_overview", nullable = false, length = 2500)
    private String roleOverview;

    @Enumerated(EnumType.STRING)
    @Column(name = "support_tier", nullable = false, length = 24)
    private SupportTier supportTier;

    @Column(name = "entry_level_friendly", nullable = false)
    private Boolean entryLevelFriendly = Boolean.FALSE;

    @Enumerated(EnumType.STRING)
    @Column(name = "typical_education_level", nullable = false, length = 48)
    private RoleEducationLevel typicalEducationLevel;

    @Column(name = "recommended_weekly_hours")
    private Byte recommendedWeeklyHours;

    @Enumerated(EnumType.STRING)
    @Column(name = "typical_work_mode", nullable = false, length = 24)
    private RoleWorkMode typicalWorkMode = RoleWorkMode.HYBRID;

    @Column(name = "primary_holland_code", length = 3)
    private String primaryHollandCode;

    @Column(name = "provenance_source", nullable = false, length = 160)
    private String provenanceSource;

    @Column(name = "provenance_license", nullable = false, length = 120)
    private String provenanceLicense;

    @Column(name = "verified_at", nullable = false)
    private LocalDate verifiedAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = Boolean.TRUE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public CareerRole() {
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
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

    public Long getDomainId() {
        return domainId;
    }

    public void setDomainId(Long domainId) {
        this.domainId = domainId;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getShortSummary() {
        return shortSummary;
    }

    public void setShortSummary(String shortSummary) {
        this.shortSummary = shortSummary;
    }

    public String getRoleOverview() {
        return roleOverview;
    }

    public void setRoleOverview(String roleOverview) {
        this.roleOverview = roleOverview;
    }

    public SupportTier getSupportTier() {
        return supportTier;
    }

    public void setSupportTier(SupportTier supportTier) {
        this.supportTier = supportTier;
    }

    public Boolean getEntryLevelFriendly() {
        return entryLevelFriendly;
    }

    public void setEntryLevelFriendly(Boolean entryLevelFriendly) {
        this.entryLevelFriendly = entryLevelFriendly;
    }

    public RoleEducationLevel getTypicalEducationLevel() {
        return typicalEducationLevel;
    }

    public void setTypicalEducationLevel(RoleEducationLevel typicalEducationLevel) {
        this.typicalEducationLevel = typicalEducationLevel;
    }

    public Byte getRecommendedWeeklyHours() {
        return recommendedWeeklyHours;
    }

    public void setRecommendedWeeklyHours(Byte recommendedWeeklyHours) {
        this.recommendedWeeklyHours = recommendedWeeklyHours;
    }

    public RoleWorkMode getTypicalWorkMode() {
        return typicalWorkMode;
    }

    public void setTypicalWorkMode(RoleWorkMode typicalWorkMode) {
        this.typicalWorkMode = typicalWorkMode;
    }

    public String getPrimaryHollandCode() {
        return primaryHollandCode;
    }

    public void setPrimaryHollandCode(String primaryHollandCode) {
        this.primaryHollandCode = primaryHollandCode;
    }

    public String getProvenanceSource() {
        return provenanceSource;
    }

    public void setProvenanceSource(String provenanceSource) {
        this.provenanceSource = provenanceSource;
    }

    public String getProvenanceLicense() {
        return provenanceLicense;
    }

    public void setProvenanceLicense(String provenanceLicense) {
        this.provenanceLicense = provenanceLicense;
    }

    public LocalDate getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDate verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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
