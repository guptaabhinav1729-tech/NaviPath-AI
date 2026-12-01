package com.navipath.ai.ai.dto;

import java.util.List;

public class AiExplanationDto {

    private String topic;
    private String summary;
    private List<String> keyStrengths;
    private List<String> growthOpportunities;
    private List<String> actionableAdvice;
    private boolean isAiGenerated;
    private String provider; // "Google Gemini (gemini-1.5-flash)" or "Deterministic Fallback Engine"

    public AiExplanationDto() {
    }

    public AiExplanationDto(String topic, String summary, List<String> keyStrengths,
                            List<String> growthOpportunities, List<String> actionableAdvice,
                            boolean isAiGenerated, String provider) {
        this.topic = topic;
        this.summary = summary;
        this.keyStrengths = keyStrengths;
        this.growthOpportunities = growthOpportunities;
        this.actionableAdvice = actionableAdvice;
        this.isAiGenerated = isAiGenerated;
        this.provider = provider;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<String> getKeyStrengths() {
        return keyStrengths;
    }

    public void setKeyStrengths(List<String> keyStrengths) {
        this.keyStrengths = keyStrengths;
    }

    public List<String> getGrowthOpportunities() {
        return growthOpportunities;
    }

    public void setGrowthOpportunities(List<String> growthOpportunities) {
        this.growthOpportunities = growthOpportunities;
    }

    public List<String> getActionableAdvice() {
        return actionableAdvice;
    }

    public void setActionableAdvice(List<String> actionableAdvice) {
        this.actionableAdvice = actionableAdvice;
    }

    public boolean isAiGenerated() {
        return isAiGenerated;
    }

    public void setAiGenerated(boolean aiGenerated) {
        isAiGenerated = aiGenerated;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }
}
