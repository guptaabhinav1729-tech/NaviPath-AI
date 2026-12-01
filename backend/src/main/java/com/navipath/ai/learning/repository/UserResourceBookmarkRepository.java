package com.navipath.ai.learning.repository;

import com.navipath.ai.learning.entity.ResourceCompletionStatus;
import com.navipath.ai.learning.entity.UserResourceBookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserResourceBookmarkRepository extends JpaRepository<UserResourceBookmark, Long> {
    List<UserResourceBookmark> findByUserIdAndIsBookmarkedTrueOrderByBookmarkedAtDesc(Long userId);
    List<UserResourceBookmark> findByUserIdAndIsBookmarkedTrueOrderByUpdatedAtDesc(Long userId);
    List<UserResourceBookmark> findByUserIdOrderByBookmarkedAtDesc(Long userId);
    List<UserResourceBookmark> findByUserIdOrderByUpdatedAtDesc(Long userId);
    Optional<UserResourceBookmark> findByUserIdAndResourceId(Long userId, Long resourceId);
    long countByUserIdAndIsBookmarkedTrue(Long userId);
    long countByUserIdAndCompletionStatus(Long userId, ResourceCompletionStatus completionStatus);
    void deleteByUserIdAndResourceId(Long userId, Long resourceId);
    void deleteByUserId(Long userId);
    boolean existsByUserIdAndResourceIdAndIsBookmarkedTrue(Long userId, Long resourceId);
}
