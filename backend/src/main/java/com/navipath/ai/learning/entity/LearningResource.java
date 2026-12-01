package com.navipath.ai.learning.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "learning_resources", indexes = {
    @Index(name = "idx_learning_resources_provider", columnList = "provider_id"),
    @Index(name = "idx_learning_resources_filter", columnList = "resource_type, difficulty_level, pricing_category, is_active")
})
public class LearningResource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provider_id", nullable = false)
    private Long providerId;

    @Column(name = "slug", nullable = false, unique = true, length = 120)
    private String slug;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "resource_type", nullable = false, length = 36)
    private ResourceType resourceType;

    @Column(name = "official_url", nullable = false, length = 600)
    private String officialUrl;

    @Column(name = "summary", nullable = false, length = 600)
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty_level", nullable = false, length = 24)
    private DifficultyLevel difficultyLevel = DifficultyLevel.BEGINNER;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_format", nullable = false, length = 32)
    private DeliveryFormat deliveryFormat = DeliveryFormat.SELF_PACED;

    @Column(name = "language", nullable = false, length = 40)
    private String language = "English";

    @Column(name = "estimated_duration_hours")
    private Short estimatedDurationHours;

    @Column(name = "prerequisites_text", length = 400)
    private String prerequisitesText;

    @Column(name = "eligibility_details", length = 400)
    private String eligibilityDetails;

    @Column(name = "has_certificate", nullable = false)
    private Boolean hasCertificate = Boolean.FALSE;

    @Enumerated(EnumType.STRING)
    @Column(name = "pricing_category", nullable = false, length = 32)
    private PricingCategory pricingCategory = PricingCategory.FREE;

    @Column(name = "verified_price", precision = 10, scale = 2)
    private BigDecimal verifiedPrice;

    @Column(name = "price_currency", length = 3)
    private String priceCurrency;

    @Column(name = "pricing_notes", length = 300)
    private String pricingNotes;

    @Column(name = "verification_date", nullable = false)
    private LocalDate verificationDate;

    @Column(name = "source_provenance", nullable = false, length = 200)
    private String sourceProvenance;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = Boolean.TRUE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public LearningResource() {
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.difficultyLevel == null) this.difficultyLevel = DifficultyLevel.BEGINNER;
        if (this.deliveryFormat == null) this.deliveryFormat = DeliveryFormat.SELF_PACED;
        if (this.pricingCategory == null) this.pricingCategory = PricingCategory.FREE;
        if (this.language == null) this.language = "English";
        if (this.hasCertificate == null) this.hasCertificate = Boolean.FALSE;
        if (this.isActive == null) this.isActive = Boolean.TRUE;
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProviderId() { return providerId; }
    public void setProviderId(Long providerId) { this.providerId = providerId; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public ResourceType getResourceType() { return resourceType; }
    public void setResourceType(ResourceType resourceType) { this.resourceType = resourceType; }
    public String getOfficialUrl() { return officialUrl; }
    public void setOfficialUrl(String officialUrl) { this.officialUrl = officialUrl; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public DifficultyLevel getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(DifficultyLevel difficultyLevel) { this.difficultyLevel = difficultyLevel; }
    public DeliveryFormat getDeliveryFormat() { return deliveryFormat; }
    public void setDeliveryFormat(DeliveryFormat deliveryFormat) { this.deliveryFormat = deliveryFormat; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public Short getEstimatedDurationHours() { return estimatedDurationHours; }
    public void setEstimatedDurationHours(Short estimatedDurationHours) { this.estimatedDurationHours = estimatedDurationHours; }
    public String getPrerequisitesText() { return prerequisitesText; }
    public void setPrerequisitesText(String prerequisitesText) { this.prerequisitesText = prerequisitesText; }
    public String getEligibilityDetails() { return eligibilityDetails; }
    public void setEligibilityDetails(String eligibilityDetails) { this.eligibilityDetails = eligibilityDetails; }
    public Boolean getHasCertificate() { return hasCertificate; }
    public void setHasCertificate(Boolean hasCertificate) { this.hasCertificate = hasCertificate; }
    public PricingCategory getPricingCategory() { return pricingCategory; }
    public void setPricingCategory(PricingCategory pricingCategory) { this.pricingCategory = pricingCategory; }
    public BigDecimal getVerifiedPrice() { return verifiedPrice; }
    public void setVerifiedPrice(BigDecimal verifiedPrice) { this.verifiedPrice = verifiedPrice; }
    public String getPriceCurrency() { return priceCurrency; }
    public void setPriceCurrency(String priceCurrency) { this.priceCurrency = priceCurrency; }
    public String getPricingNotes() { return pricingNotes; }
    public void setPricingNotes(String pricingNotes) { this.pricingNotes = pricingNotes; }
    public LocalDate getVerificationDate() { return verificationDate; }
    public void setVerificationDate(LocalDate verificationDate) { this.verificationDate = verificationDate; }
    public String getSourceProvenance() { return sourceProvenance; }
    public void setSourceProvenance(String sourceProvenance) { this.sourceProvenance = sourceProvenance; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
