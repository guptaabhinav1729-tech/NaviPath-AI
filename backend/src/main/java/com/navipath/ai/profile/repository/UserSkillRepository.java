package com.navipath.ai.profile.repository;

import com.navipath.ai.profile.entity.UserSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {
    List<UserSkill> findByUserId(Long userId);
    Optional<UserSkill> findByUserIdAndNormalizedName(Long userId, String normalizedName);
    void deleteByUserId(Long userId);
}
