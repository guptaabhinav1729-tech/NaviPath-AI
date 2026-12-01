package com.navipath.ai.learning.dto;

import com.navipath.ai.learning.entity.LearningProvider;
import com.navipath.ai.learning.entity.LearningResource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class LearningResourceDto {
    private Long id;
    private String slug;
    private Long providerId;
    private String title;
    private String provider;
    private String providerType;
    private String providerWebsiteUrl;
    private String resourceType;
    private String officialUrl;
    private String summary;
    private Long skillId;
    private String skillName;
    private List<Long> skillIds;
    private String difficultyLevel;
    private String deliveryFormat;
    private String language;
    private Integer estimatedHours;
    private String prerequisitesText;
    private String eligibilityDetails;
    private Boolean hasCertificate;
    private String pricingCategory;
    private BigDecimal priceAmount;
    private String currency;
    private String pricingNotes;
    private LocalDate verificationDate;
    private String sourceProvenance;
    private boolean isVerified;
    private boolean isBookmarked;
    private String completionStatus;

    public LearningResourceDto() {
    }

    public static LearningResourceDto fromEntity(
            LearningResource entity,
            LearningProvider provider,
            Long primarySkillId,
            String primarySkillName,
            List<Long> skillIds,
            boolean isBookmarked,
            String completionStatus) {
        if (entity == null) return null;
        LearningResourceDto dto = new LearningResourceDto();
        dto.setId(entity.getId());
        dto.setSlug(entity.getSlug());
        dto.setProviderId(entity.getProviderId());
        dto.setTitle(entity.getTitle());
        if (provider != null) {
            dto.setProvider(provider.getName());
            dto.setProviderType(provider.getProviderType() != null ? provider.getProviderType().name() : null);
            dto.setProviderWebsiteUrl(provider.getOfficialWebsiteUrl());
        } else {
            dto.setProvider("Verified Provider");
        }
        dto.setResourceType(entity.getResourceType() != null ? entity.getResourceType().name() : null);
        dto.setOfficialUrl(entity.getOfficialUrl());
        dto.setSummary(entity.getSummary());
        dto.setSkillId(primarySkillId);
        dto.setSkillName(primarySkillName);
        dto.setSkillIds(skillIds);
        dto.setDifficultyLevel(entity.getDifficultyLevel() != null ? entity.getDifficultyLevel().name() : null);
        dto.setDeliveryFormat(entity.getDeliveryFormat() != null ? entity.getDeliveryFormat().name() : null);
        dto.setLanguage(entity.getLanguage());
        dto.setEstimatedHours(entity.getEstimatedDurationHours() != null ? entity.getEstimatedDurationHours().intValue() : null);
        dto.setPrerequisitesText(entity.getPrerequisitesText());
        dto.setEligibilityDetails(entity.getEligibilityDetails());
        dto.setHasCertificate(entity.getHasCertificate());
        dto.setPricingCategory(entity.getPricingCategory() != null ? entity.getPricingCategory().name() : null);
        dto.setPriceAmount(entity.getVerifiedPrice());
        dto.setCurrency(entity.getPriceCurrency());
        dto.setPricingNotes(entity.getPricingNotes());
        dto.setVerificationDate(entity.getVerificationDate());
        dto.setSourceProvenance(entity.getSourceProvenance());
        dto.setVerified(Boolean.TRUE.equals(entity.getIsActive()) && entity.getVerificationDate() != null);
        dto.setBookmarked(isBookmarked);
        dto.setCompletionStatus(completionStatus != null ? completionStatus : "NOT_STARTED");
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public Long getProviderId() { return providerId; }
    public void setProviderId(Long providerId) { this.providerId = providerId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public String getProviderType() { return providerType; }
    public void setProviderType(String providerType) { this.providerType = providerType; }
    public String getProviderWebsiteUrl() { return providerWebsiteUrl; }
    public void setProviderWebsiteUrl(String providerWebsiteUrl) { this.providerWebsiteUrl = providerWebsiteUrl; }
    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }
    public String getOfficialUrl() { return officialUrl; }
    public void setOfficialUrl(String officialUrl) { this.officialUrl = officialUrl; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public Long getSkillId() { return skillId; }
    public void setSkillId(Long skillId) { this.skillId = skillId; }
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    public List<Long> getSkillIds() { return skillIds; }
    public void setSkillIds(List<Long> skillIds) { this.skillIds = skillIds; }
    public String getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(String difficultyLevel) { this.difficultyLevel = difficultyLevel; }
    public String getDeliveryFormat() { return deliveryFormat; }
    public void setDeliveryFormat(String deliveryFormat) { this.deliveryFormat = deliveryFormat; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public Integer getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(Integer estimatedHours) { this.estimatedHours = estimatedHours; }
    public String getPrerequisitesText() { return prerequisitesText; }
    public void setPrerequisitesText(String prerequisitesText) { this.prerequisitesText = prerequisitesText; }
    public String getEligibilityDetails() { return eligibilityDetails; }
    public void setEligibilityDetails(String eligibilityDetails) { this.eligibilityDetails = eligibilityDetails; }
    public Boolean getHasCertificate() { return hasCertificate; }
    public void setHasCertificate(Boolean hasCertificate) { this.hasCertificate = hasCertificate; }
    public String getPricingCategory() { return pricingCategory; }
    public void setPricingCategory(String pricingCategory) { this.pricingCategory = pricingCategory; }
    public BigDecimal getPriceAmount() { return priceAmount; }
    public void setPriceAmount(BigDecimal priceAmount) { this.priceAmount = priceAmount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getPricingNotes() { return pricingNotes; }
    public void setPricingNotes(String pricingNotes) { this.pricingNotes = pricingNotes; }
    public LocalDate getVerificationDate() { return verificationDate; }
    public void setVerificationDate(LocalDate verificationDate) { this.verificationDate = verificationDate; }
    public String getSourceProvenance() { return sourceProvenance; }
    public void setSourceProvenance(String sourceProvenance) { this.sourceProvenance = sourceProvenance; }
    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean verified) { isVerified = verified; }
    public boolean isBookmarked() { return isBookmarked; }
    public void setBookmarked(boolean bookmarked) { isBookmarked = bookmarked; }
    public String getCompletionStatus() { return completionStatus; }
    public void setCompletionStatus(String completionStatus) { this.completionStatus = completionStatus; }
}
