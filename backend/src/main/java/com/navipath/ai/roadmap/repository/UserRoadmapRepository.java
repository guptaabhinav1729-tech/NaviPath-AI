package com.navipath.ai.roadmap.repository;

import com.navipath.ai.roadmap.entity.RoadmapStatus;
import com.navipath.ai.roadmap.entity.UserRoadmap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRoadmapRepository extends JpaRepository<UserRoadmap, Long> {
    Optional<UserRoadmap> findFirstByCareerGoalIdAndRoadmapStatusOrderByVersionNumberDesc(Long careerGoalId, RoadmapStatus roadmapStatus);
    Optional<UserRoadmap> findFirstByCareerGoalIdInAndRoadmapStatusOrderByUpdatedAtDesc(Collection<Long> careerGoalIds, RoadmapStatus roadmapStatus);
    Optional<UserRoadmap> findFirstByCareerGoalIdInOrderByCreatedAtDesc(Collection<Long> careerGoalIds);
    List<UserRoadmap> findByCareerGoalIdOrderByVersionNumberDesc(Long careerGoalId);
    List<UserRoadmap> findByCareerGoalId(Long careerGoalId);
    void deleteByCareerGoalIdIn(Collection<Long> careerGoalIds);
}
