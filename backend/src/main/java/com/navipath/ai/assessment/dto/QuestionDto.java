package com.navipath.ai.assessment.dto;

import com.navipath.ai.assessment.entity.AssessmentQuestion;

public class QuestionDto {

    private Long id;
    private String questionCode;
    private String dimension;
    private String promptText;
    private Integer displayOrder;

    public QuestionDto() {
    }

    public QuestionDto(Long id, String questionCode, String dimension, String promptText, Integer displayOrder) {
        this.id = id;
        this.questionCode = questionCode;
        this.dimension = dimension;
        this.promptText = promptText;
        this.displayOrder = displayOrder;
    }

    public static QuestionDto fromEntity(AssessmentQuestion entity) {
        if (entity == null) return null;
        return new QuestionDto(
                entity.getId(),
                entity.getQuestionCode(),
                entity.getDimension() != null ? entity.getDimension().name() : null,
                entity.getPromptText(),
                entity.getDisplayOrder() != null ? entity.getDisplayOrder().intValue() : null
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestionCode() {
        return questionCode;
    }

    public void setQuestionCode(String questionCode) {
        this.questionCode = questionCode;
    }

    public String getDimension() {
        return dimension;
    }

    public void setDimension(String dimension) {
        this.dimension = dimension;
    }

    public String getPromptText() {
        return promptText;
    }

    public void setPromptText(String promptText) {
        this.promptText = promptText;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}
