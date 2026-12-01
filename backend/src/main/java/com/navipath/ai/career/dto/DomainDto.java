package com.navipath.ai.career.dto;

import com.navipath.ai.career.entity.CareerDomain;

public class DomainDto {
    private Long id;
    private Long sectorId;
    private String slug;
    private String name;
    private String description;
    private Short displayOrder;

    public DomainDto() {
    }

    public DomainDto(Long id, Long sectorId, String slug, String name, String description, Short displayOrder) {
        this.id = id;
        this.sectorId = sectorId;
        this.slug = slug;
        this.name = name;
        this.description = description;
        this.displayOrder = displayOrder;
    }

    public static DomainDto fromEntity(CareerDomain entity) {
        if (entity == null) return null;
        return new DomainDto(entity.getId(), entity.getSectorId(), entity.getSlug(), entity.getName(), entity.getDescription(), entity.getDisplayOrder());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSectorId() {
        return sectorId;
    }

    public void setSectorId(Long sectorId) {
        this.sectorId = sectorId;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Short getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Short displayOrder) {
        this.displayOrder = displayOrder;
    }
}
