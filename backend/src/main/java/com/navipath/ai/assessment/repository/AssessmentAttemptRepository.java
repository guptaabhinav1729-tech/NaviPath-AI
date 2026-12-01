package com.navipath.ai.assessment.repository;

import com.navipath.ai.assessment.entity.AssessmentAttempt;
import com.navipath.ai.assessment.entity.AttemptStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssessmentAttemptRepository extends JpaRepository<AssessmentAttempt, Long> {
    List<AssessmentAttempt> findByUserIdOrderByStartedAtDesc(Long userId);
    Optional<AssessmentAttempt> findFirstByUserIdAndStatusOrderBySubmittedAtDesc(Long userId, AttemptStatus status);
    Optional<AssessmentAttempt> findBySubmissionToken(String submissionToken);

    @Query("SELECT COALESCE(MAX(a.attemptNumber), 0) FROM AssessmentAttempt a WHERE a.userId = :userId")
    Integer findMaxAttemptNumberByUserId(@Param("userId") Long userId);
}
