package com.navipath.ai.profile.repository;

import com.navipath.ai.profile.entity.UserEducation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserEducationRepository extends JpaRepository<UserEducation, Long> {
    List<UserEducation> findByUserIdOrderByStartYearDesc(Long userId);
    void deleteByUserId(Long userId);
}
