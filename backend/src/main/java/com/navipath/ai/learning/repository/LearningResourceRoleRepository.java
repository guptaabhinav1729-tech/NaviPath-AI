package com.navipath.ai.learning.repository;

import com.navipath.ai.learning.entity.LearningResourceRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LearningResourceRoleRepository extends JpaRepository<LearningResourceRole, Long> {
    List<LearningResourceRole> findByRoleIdOrderByRelevancePriorityAsc(Long roleId);
    List<LearningResourceRole> findByResourceId(Long resourceId);
}
