package com.navipath.ai.roadmap.repository;

import com.navipath.ai.roadmap.entity.MilestoneCompletionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface MilestoneCompletionRecordRepository extends JpaRepository<MilestoneCompletionRecord, Long> {
    Optional<MilestoneCompletionRecord> findByMilestoneId(Long milestoneId);
    void deleteByMilestoneIdIn(Collection<Long> milestoneIds);
}
