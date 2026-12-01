package com.navipath.ai.assessment.repository;

import com.navipath.ai.assessment.entity.AssessmentResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssessmentResultRepository extends JpaRepository<AssessmentResult, Long> {
    Optional<AssessmentResult> findByAttemptId(Long attemptId);

    @Query("SELECT r FROM AssessmentResult r JOIN AssessmentAttempt a ON a.id = r.attemptId " +
           "WHERE a.userId = :userId AND a.status = com.navipath.ai.assessment.entity.AttemptStatus.COMPLETED " +
           "ORDER BY r.computedAt DESC")
    List<AssessmentResult> findCompletedByUserIdOrderByComputedAtDesc(@Param("userId") Long userId);
}
