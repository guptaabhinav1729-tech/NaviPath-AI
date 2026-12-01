package com.navipath.ai.learning.repository;

import com.navipath.ai.learning.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LearningResourceRepository extends JpaRepository<LearningResource, Long> {

    Optional<LearningResource> findBySlug(String slug);

    List<LearningResource> findByIsActiveTrueOrderByIdAsc();

    @Query("""
            SELECT DISTINCT r FROM LearningResource r
            LEFT JOIN LearningProvider p ON r.providerId = p.id
            WHERE r.isActive = true
              AND (:skillId IS NULL OR EXISTS (
                  SELECT lrs.id FROM LearningResourceSkill lrs
                  WHERE lrs.resourceId = r.id AND lrs.skillId = :skillId
              ))
              AND (:difficulty IS NULL OR r.difficultyLevel = :difficulty)
              AND (:pricing IS NULL OR r.pricingCategory = :pricing)
              AND (:resourceType IS NULL OR r.resourceType = :resourceType)
              AND (:search IS NULL
                   OR LOWER(r.title) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(r.summary) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY r.id ASC
            """)
    List<LearningResource> filterResources(@Param("skillId") Long skillId,
                                           @Param("difficulty") DifficultyLevel difficulty,
                                           @Param("pricing") PricingCategory pricing,
                                           @Param("resourceType") ResourceType resourceType,
                                           @Param("search") String search);
}
