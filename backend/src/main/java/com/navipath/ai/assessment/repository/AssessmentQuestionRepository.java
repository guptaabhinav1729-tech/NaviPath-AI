package com.navipath.ai.assessment.repository;

import com.navipath.ai.assessment.entity.AssessmentQuestion;
import com.navipath.ai.assessment.entity.RiasecDimension;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssessmentQuestionRepository extends JpaRepository<AssessmentQuestion, Long> {
    List<AssessmentQuestion> findByIsActiveTrueOrderByDisplayOrderAsc();
    List<AssessmentQuestion> findByDimensionAndIsActiveTrueOrderByDisplayOrderAsc(RiasecDimension dimension);
}
