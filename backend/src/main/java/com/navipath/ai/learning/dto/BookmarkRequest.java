package com.navipath.ai.learning.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BookmarkRequest {

    @NotNull(message = "Resource ID is required")
    private Long resourceId;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;

    public BookmarkRequest() {
    }

    public BookmarkRequest(Long resourceId, String notes) {
        this.resourceId = resourceId;
        this.notes = notes;
    }

    public Long getResourceId() {
        return resourceId;
    }

    public void setResourceId(Long resourceId) {
        this.resourceId = resourceId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
