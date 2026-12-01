package com.navipath.ai.learning.repository;

import com.navipath.ai.learning.entity.LearningResourceSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface LearningResourceSkillRepository extends JpaRepository<LearningResourceSkill, Long> {
    List<LearningResourceSkill> findByResourceId(Long resourceId);
    List<LearningResourceSkill> findByResourceIdInOrderByIdAsc(Collection<Long> resourceIds);
    List<LearningResourceSkill> findBySkillId(Long skillId);
}
