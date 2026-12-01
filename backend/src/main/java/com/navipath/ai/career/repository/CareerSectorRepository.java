package com.navipath.ai.career.repository;

import com.navipath.ai.career.entity.CareerSector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CareerSectorRepository extends JpaRepository<CareerSector, Long> {
    Optional<CareerSector> findBySlug(String slug);
    List<CareerSector> findByIsActiveTrueOrderByDisplayOrderAsc();
}
