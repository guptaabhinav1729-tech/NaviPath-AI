package com.navipath.ai.profile.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_educations", indexes = {
    @Index(name = "idx_user_educations_user_id", columnList = "user_id")
})
public class UserEducation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "institution_name", nullable = false, length = 160)
    private String institutionName;

    @Column(name = "degree_or_qualification", nullable = false, length = 120)
    private String degreeOrQualification;

    @Column(name = "field_of_study", length = 120)
    private String fieldOfStudy;

    @Enumerated(EnumType.STRING)
    @Column(name = "education_level", nullable = false, length = 48)
    private EducationLevel educationLevel;

    @Column(name = "start_year")
    private Short startYear;

    @Column(name = "end_year")
    private Short endYear;

    @Column(name = "is_current", nullable = false)
    private Boolean isCurrent = Boolean.FALSE;

    @Column(name = "grade_or_score", length = 40)
    private String gradeOrScore;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public UserEducation() {
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
        if (this.isCurrent == null) this.isCurrent = Boolean.FALSE;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getInstitutionName() {
        return institutionName;
    }

    public void setInstitutionName(String institutionName) {
        this.institutionName = institutionName;
    }

    public String getDegreeOrQualification() {
        return degreeOrQualification;
    }

    public void setDegreeOrQualification(String degreeOrQualification) {
        this.degreeOrQualification = degreeOrQualification;
    }

    public String getFieldOfStudy() {
        return fieldOfStudy;
    }

    public void setFieldOfStudy(String fieldOfStudy) {
        this.fieldOfStudy = fieldOfStudy;
    }

    public EducationLevel getEducationLevel() {
        return educationLevel;
    }

    public void setEducationLevel(EducationLevel educationLevel) {
        this.educationLevel = educationLevel;
    }

    public Short getStartYear() {
        return startYear;
    }

    public void setStartYear(Short startYear) {
        this.startYear = startYear;
    }

    public Short getEndYear() {
        return endYear;
    }

    public void setEndYear(Short endYear) {
        this.endYear = endYear;
    }

    public Boolean getIsCurrent() {
        return isCurrent;
    }

    public void setIsCurrent(Boolean isCurrent) {
        this.isCurrent = isCurrent;
    }

    public String getGradeOrScore() {
        return gradeOrScore;
    }

    public void setGradeOrScore(String gradeOrScore) {
        this.gradeOrScore = gradeOrScore;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
