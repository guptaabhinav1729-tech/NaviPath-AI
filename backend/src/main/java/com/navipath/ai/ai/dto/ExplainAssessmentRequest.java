package com.navipath.ai.ai.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public class ExplainAssessmentRequest {

    @NotBlank(message = "Holland code is required")
    private String hollandCode;

    private Map<String, Integer> rawScores;

    public ExplainAssessmentRequest() {
    }

    public ExplainAssessmentRequest(String hollandCode, Map<String, Integer> rawScores) {
        this.hollandCode = hollandCode;
        this.rawScores = rawScores;
    }

    public String getHollandCode() {
        return hollandCode;
    }

    public void setHollandCode(String hollandCode) {
        this.hollandCode = hollandCode;
    }

    public Map<String, Integer> getRawScores() {
        return rawScores;
    }

    public void setRawScores(Map<String, Integer> rawScores) {
        this.rawScores = rawScores;
    }
}
