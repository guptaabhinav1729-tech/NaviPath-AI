package com.navipath.ai.career.repository;

import com.navipath.ai.career.entity.CareerDomain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CareerDomainRepository extends JpaRepository<CareerDomain, Long> {
    List<CareerDomain> findBySectorId(Long sectorId);
    List<CareerDomain> findBySectorIdAndIsActiveTrueOrderByDisplayOrderAsc(Long sectorId);
    List<CareerDomain> findByIsActiveTrueOrderBySectorIdAscDisplayOrderAsc();
    Optional<CareerDomain> findBySlug(String slug);
}
