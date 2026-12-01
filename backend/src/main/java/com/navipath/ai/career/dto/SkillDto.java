package com.navipath.ai.career.dto;

import com.navipath.ai.career.entity.Skill;

public class SkillDto {
    private Long id;
    private String slug;
    private String name;
    private String skillCategory;
    private String description;

    public SkillDto() {
    }

    public static SkillDto fromEntity(Skill skill) {
        if (skill == null) return null;
        SkillDto dto = new SkillDto();
        dto.setId(skill.getId());
        dto.setSlug(skill.getSlug());
        dto.setName(skill.getName());
        dto.setSkillCategory(skill.getSkillCategory() != null ? skill.getSkillCategory().name() : null);
        dto.setDescription(skill.getDescription());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSkillCategory() { return skillCategory; }
    public void setSkillCategory(String skillCategory) { this.skillCategory = skillCategory; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
