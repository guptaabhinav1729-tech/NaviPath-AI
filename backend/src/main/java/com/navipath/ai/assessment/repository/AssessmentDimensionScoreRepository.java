package com.navipath.ai.assessment.repository;

import com.navipath.ai.assessment.entity.AssessmentDimensionScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssessmentDimensionScoreRepository extends JpaRepository<AssessmentDimensionScore, Long> {
    List<AssessmentDimensionScore> findByAttemptIdOrderByRankPositionAsc(Long attemptId);
}
