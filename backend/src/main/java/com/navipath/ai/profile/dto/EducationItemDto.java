package com.navipath.ai.profile.dto;

import com.navipath.ai.profile.entity.UserEducation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EducationItemDto {

    private Long id;

    @NotBlank(message = "Institution name is required")
    @Size(max = 160)
    private String institutionName;

    @NotBlank(message = "Degree or qualification is required")
    @Size(max = 120)
    private String degreeOrQualification;

    @Size(max = 120)
    private String fieldOfStudy;

    @NotBlank(message = "Education level is required")
    private String educationLevel;

    @Min(1950)
    @Max(2100)
    private Short startYear;

    @Min(1950)
    @Max(2100)
    private Short endYear;

    private Boolean isCurrent;

    @Size(max = 40)
    private String gradeOrScore;

    public EducationItemDto() {
    }

    public static EducationItemDto fromEntity(UserEducation entity) {
        if (entity == null) return null;
        EducationItemDto dto = new EducationItemDto();
        dto.setId(entity.getId());
        dto.setInstitutionName(entity.getInstitutionName());
        dto.setDegreeOrQualification(entity.getDegreeOrQualification());
        dto.setFieldOfStudy(entity.getFieldOfStudy());
        dto.setEducationLevel(entity.getEducationLevel() != null ? entity.getEducationLevel().name() : null);
        dto.setStartYear(entity.getStartYear());
        dto.setEndYear(entity.getEndYear());
        dto.setIsCurrent(entity.getIsCurrent());
        dto.setGradeOrScore(entity.getGradeOrScore());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getEducationLevel() {
        return educationLevel;
    }

    public void setEducationLevel(String educationLevel) {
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
}
