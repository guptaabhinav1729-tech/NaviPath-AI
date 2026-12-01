package com.navipath.ai.roadmap.repository;

import com.navipath.ai.roadmap.entity.RoadmapMilestone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface RoadmapMilestoneRepository extends JpaRepository<RoadmapMilestone, Long> {
    List<RoadmapMilestone> findByPhaseIdOrderByMilestoneOrderAsc(Long phaseId);
    List<RoadmapMilestone> findByPhaseIdInOrderByMilestoneOrderAsc(Collection<Long> phaseIds);
    void deleteByPhaseIdIn(Collection<Long> phaseIds);
}
