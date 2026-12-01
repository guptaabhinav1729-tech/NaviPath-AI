package com.navipath.ai.learning.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "learning_resource_roles", indexes = {
    @Index(name = "idx_res_roles_role", columnList = "role_id, relevance_priority")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_res_role_pair", columnNames = {"resource_id", "role_id"})
})
public class LearningResourceRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "resource_id", nullable = false)
    private Long resourceId;

    @Column(name = "role_id", nullable = false)
    private Long roleId;

    @Column(name = "relevance_priority", nullable = false)
    private Short relevancePriority = 1;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public LearningResourceRole() {
    }

    @PrePersist
    public void onCreate() {
        if (this.relevancePriority == null) this.relevancePriority = (short) 1;
        if (this.createdAt == null) this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getResourceId() { return resourceId; }
    public void setResourceId(Long resourceId) { this.resourceId = resourceId; }
    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }
    public Short getRelevancePriority() { return relevancePriority; }
    public void setRelevancePriority(Short relevancePriority) { this.relevancePriority = relevancePriority; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
