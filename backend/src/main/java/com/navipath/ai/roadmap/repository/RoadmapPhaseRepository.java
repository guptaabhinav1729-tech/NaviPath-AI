package com.navipath.ai.roadmap.repository;

import com.navipath.ai.roadmap.entity.RoadmapPhase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface RoadmapPhaseRepository extends JpaRepository<RoadmapPhase, Long> {
    List<RoadmapPhase> findByRoadmapIdOrderByPhaseOrderAsc(Long roadmapId);
    void deleteByRoadmapIdIn(Collection<Long> roadmapIds);
}
