package com.navipath.ai.career.repository;

import com.navipath.ai.career.entity.RoleSkillRequirement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoleSkillRequirementRepository extends JpaRepository<RoleSkillRequirement, Long> {
    List<RoleSkillRequirement> findByRoleId(Long roleId);
    List<RoleSkillRequirement> findByRoleIdOrderByPrerequisiteOrderAsc(Long roleId);
}
