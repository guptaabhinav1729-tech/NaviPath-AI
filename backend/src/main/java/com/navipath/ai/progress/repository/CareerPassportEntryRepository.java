package com.navipath.ai.progress.repository;

import com.navipath.ai.progress.entity.CareerPassportEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CareerPassportEntryRepository extends JpaRepository<CareerPassportEntry, Long> {
    List<CareerPassportEntry> findByUserIdOrderByRecordedAtDesc(Long userId);
    boolean existsByUserIdAndRelatedMilestoneId(Long userId, Long relatedMilestoneId);
    void deleteByUserId(Long userId);
}
