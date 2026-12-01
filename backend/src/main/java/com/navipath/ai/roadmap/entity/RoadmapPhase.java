package com.navipath.ai.roadmap.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "roadmap_phases", uniqueConstraints = {
    @UniqueConstraint(name = "uk_roadmap_phases_order", columnNames = {"roadmap_id", "phase_order"})
})
public class RoadmapPhase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "roadmap_id", nullable = false)
    private Long roadmapId;

    @Column(name = "phase_order", nullable = false)
    private Short phaseOrder = 1;

    @Column(name = "title", nullable = false, length = 140)
    private String title;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "estimated_hours")
    private Short estimatedHours;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public RoadmapPhase() {
    }

    public RoadmapPhase(Long roadmapId, Short phaseOrder, String title, String description, Short estimatedHours) {
        Instant now = Instant.now();
        this.roadmapId = roadmapId;
        this.phaseOrder = phaseOrder != null ? phaseOrder : (short) 1;
        this.title = title;
        this.description = description;
        this.estimatedHours = estimatedHours;
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.phaseOrder == null) this.phaseOrder = (short) 1;
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRoadmapId() { return roadmapId; }
    public void setRoadmapId(Long roadmapId) { this.roadmapId = roadmapId; }
    public Short getPhaseOrder() { return phaseOrder; }
    public void setPhaseOrder(Short phaseOrder) { this.phaseOrder = phaseOrder; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Short getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(Short estimatedHours) { this.estimatedHours = estimatedHours; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
