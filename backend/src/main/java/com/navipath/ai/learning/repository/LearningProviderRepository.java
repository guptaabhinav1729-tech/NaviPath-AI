package com.navipath.ai.learning.repository;

import com.navipath.ai.learning.entity.LearningProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LearningProviderRepository extends JpaRepository<LearningProvider, Long> {
    List<LearningProvider> findByIsActiveTrueOrderByNameAsc();
}
