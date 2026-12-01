package com.navipath.ai.learning.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_resource_bookmarks", indexes = {
    @Index(name = "idx_user_res_bookmark_status", columnList = "user_id, is_bookmarked, completion_status")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_user_res_bookmark", columnNames = {"user_id", "resource_id"})
})
public class UserResourceBookmark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "resource_id", nullable = false)
    private Long resourceId;

    @Column(name = "is_bookmarked", nullable = false)
    private Boolean isBookmarked = Boolean.TRUE;

    @Enumerated(EnumType.STRING)
    @Column(name = "completion_status", nullable = false, length = 24)
    private ResourceCompletionStatus completionStatus = ResourceCompletionStatus.NOT_STARTED;

    @Column(name = "bookmarked_at")
    private Instant bookmarkedAt;

    @Column(name = "manually_completed_at")
    private Instant manuallyCompletedAt;

    @Column(name = "user_notes", length = 500)
    private String userNotes;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public UserResourceBookmark() {
    }

    public UserResourceBookmark(Long userId, Long resourceId, String userNotes) {
        Instant now = Instant.now();
        this.userId = userId;
        this.resourceId = resourceId;
        this.isBookmarked = Boolean.TRUE;
        this.completionStatus = ResourceCompletionStatus.NOT_STARTED;
        this.bookmarkedAt = now;
        this.userNotes = userNotes;
        this.updatedAt = now;
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.isBookmarked == null) this.isBookmarked = Boolean.TRUE;
        if (this.completionStatus == null) this.completionStatus = ResourceCompletionStatus.NOT_STARTED;
        if (Boolean.TRUE.equals(this.isBookmarked) && this.bookmarkedAt == null) this.bookmarkedAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getResourceId() { return resourceId; }
    public void setResourceId(Long resourceId) { this.resourceId = resourceId; }
    public Boolean getIsBookmarked() { return isBookmarked; }
    public void setIsBookmarked(Boolean isBookmarked) { this.isBookmarked = isBookmarked; }
    public ResourceCompletionStatus getCompletionStatus() { return completionStatus; }
    public void setCompletionStatus(ResourceCompletionStatus completionStatus) { this.completionStatus = completionStatus; }
    public Instant getBookmarkedAt() { return bookmarkedAt; }
    public void setBookmarkedAt(Instant bookmarkedAt) { this.bookmarkedAt = bookmarkedAt; }
    public Instant getManuallyCompletedAt() { return manuallyCompletedAt; }
    public void setManuallyCompletedAt(Instant manuallyCompletedAt) { this.manuallyCompletedAt = manuallyCompletedAt; }
    public String getUserNotes() { return userNotes; }
    public void setUserNotes(String userNotes) { this.userNotes = userNotes; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
