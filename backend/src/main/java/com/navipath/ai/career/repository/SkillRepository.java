package com.navipath.ai.career.repository;

import com.navipath.ai.career.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {
    Optional<Skill> findBySlug(String slug);
    Optional<Skill> findByNameIgnoreCase(String name);
    List<Skill> findByIsActiveTrueOrderByNameAsc();
}
