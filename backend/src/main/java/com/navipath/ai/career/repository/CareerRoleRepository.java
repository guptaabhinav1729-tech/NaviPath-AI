package com.navipath.ai.career.repository;

import com.navipath.ai.career.entity.CareerRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CareerRoleRepository extends JpaRepository<CareerRole, Long> {
    List<CareerRole> findByDomainIdAndIsActiveTrue(Long domainId);
    Optional<CareerRole> findBySlug(String slug);

    @Query("SELECT r FROM CareerRole r WHERE r.isActive = true " +
           "AND (:domainId IS NULL OR r.domainId = :domainId) " +
           "AND (:search IS NULL OR LOWER(r.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(r.shortSummary) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<CareerRole> searchRoles(@Param("domainId") Long domainId, @Param("search") String search);
}
