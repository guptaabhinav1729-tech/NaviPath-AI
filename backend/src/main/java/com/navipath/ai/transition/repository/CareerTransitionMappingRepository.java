package com.navipath.ai.transition.repository;

import com.navipath.ai.transition.entity.CareerTransitionMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CareerTransitionMappingRepository extends JpaRepository<CareerTransitionMapping, Long> {
    Optional<CareerTransitionMapping> findBySourceRoleIdAndTargetRoleId(Long sourceRoleId, Long targetRoleId);
    List<CareerTransitionMapping> findBySourceRoleId(Long sourceRoleId);
    List<CareerTransitionMapping> findByTargetRoleId(Long targetRoleId);
    List<CareerTransitionMapping> findByIsFeaturedTrue();
}
