package com.navipath.ai.goal.dto;

import com.navipath.ai.goal.entity.UserGoal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class GoalDto {
    private Long id;
    private Long userId;
    private Long targetRoleId;
    private String targetRoleTitle;
    private String status;
    private String goalStatus;
    private String goalType;
    private LocalDate targetDate;
    private Integer targetTimelineMonths;
    private String notes;
    private Instant activatedAt;
    private Instant pausedAt;
    private Instant createdAt;
    private Instant updatedAt;

    public GoalDto() {
    }

    public static GoalDto fromEntity(UserGoal goal, String roleTitle) {
        if (goal == null) return null;
        GoalDto dto = new GoalDto();
        dto.setId(goal.getId());
        dto.setUserId(goal.getUserId());
        dto.setTargetRoleId(goal.getRoleId());
        dto.setTargetRoleTitle(roleTitle);
        String gStatus = goal.getGoalStatus() != null ? goal.getGoalStatus().name() : null;
        dto.setStatus(gStatus);
        dto.setGoalStatus(gStatus);
        dto.setGoalType(goal.getGoalType() != null ? goal.getGoalType().name() : null);
        dto.setTargetDate(goal.getTargetDate());
        if (goal.getTargetDate() != null) {
            long months = Math.max(1, ChronoUnit.MONTHS.between(LocalDate.now(), goal.getTargetDate()));
            dto.setTargetTimelineMonths((int) months);
        }
        dto.setNotes(goal.getNotes());
        dto.setActivatedAt(goal.getActivatedAt());
        dto.setPausedAt(goal.getPausedAt());
        dto.setCreatedAt(goal.getCreatedAt());
        dto.setUpdatedAt(goal.getUpdatedAt());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getTargetRoleId() { return targetRoleId; }
    public void setTargetRoleId(Long targetRoleId) { this.targetRoleId = targetRoleId; }
    public String getTargetRoleTitle() { return targetRoleTitle; }
    public void setTargetRoleTitle(String targetRoleTitle) { this.targetRoleTitle = targetRoleTitle; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getGoalStatus() { return goalStatus; }
    public void setGoalStatus(String goalStatus) { this.goalStatus = goalStatus; }
    public String getGoalType() { return goalType; }
    public void setGoalType(String goalType) { this.goalType = goalType; }
    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }
    public Integer getTargetTimelineMonths() { return targetTimelineMonths; }
    public void setTargetTimelineMonths(Integer targetTimelineMonths) { this.targetTimelineMonths = targetTimelineMonths; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Instant getActivatedAt() { return activatedAt; }
    public void setActivatedAt(Instant activatedAt) { this.activatedAt = activatedAt; }
    public Instant getPausedAt() { return pausedAt; }
    public void setPausedAt(Instant pausedAt) { this.pausedAt = pausedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
