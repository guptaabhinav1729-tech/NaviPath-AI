package com.navipath.ai.assessment.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public class SubmitAssessmentRequest {

    @Size(max = 64, message = "Submission token must not exceed 64 characters")
    private String submissionToken;

    @NotEmpty(message = "Responses list cannot be empty")
    @Valid
    private List<QuestionResponseItem> responses;

    public SubmitAssessmentRequest() {
    }

    public SubmitAssessmentRequest(String submissionToken, List<QuestionResponseItem> responses) {
        this.submissionToken = submissionToken;
        this.responses = responses;
    }

    public String getSubmissionToken() {
        return submissionToken;
    }

    public void setSubmissionToken(String submissionToken) {
        this.submissionToken = submissionToken;
    }

    public List<QuestionResponseItem> getResponses() {
        return responses;
    }

    public void setResponses(List<QuestionResponseItem> responses) {
        this.responses = responses;
    }

    public static class QuestionResponseItem {
        @NotNull(message = "Question ID is required")
        private Long questionId;

        @NotNull(message = "Rating is required (1 to 5)")
        @Min(value = 1, message = "Rating must be between 1 and 5")
        @Max(value = 5, message = "Rating must be between 1 and 5")
        private Integer rating;

        public QuestionResponseItem() {
        }

        public QuestionResponseItem(Long questionId, Integer rating) {
            this.questionId = questionId;
            this.rating = rating;
        }

        public Long getQuestionId() {
            return questionId;
        }

        public void setQuestionId(Long questionId) {
            this.questionId = questionId;
        }

        public Integer getRating() {
            return rating;
        }

        public void setRating(Integer rating) {
            this.rating = rating;
        }
    }
}
