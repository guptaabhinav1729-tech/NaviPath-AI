package com.navipath.ai.learning.service;

import com.navipath.ai.career.repository.SkillRepository;
import com.navipath.ai.common.exception.BadRequestException;
import com.navipath.ai.learning.dto.BookmarkRequest;
import com.navipath.ai.learning.entity.LearningResource;
import com.navipath.ai.learning.entity.ResourceCompletionStatus;
import com.navipath.ai.learning.entity.UserResourceBookmark;
import com.navipath.ai.learning.repository.LearningProviderRepository;
import com.navipath.ai.learning.repository.LearningResourceRepository;
import com.navipath.ai.learning.repository.LearningResourceSkillRepository;
import com.navipath.ai.learning.repository.UserResourceBookmarkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LearningServiceTest {

    private LearningResourceRepository resourceRepository;
    private LearningProviderRepository providerRepository;
    private LearningResourceSkillRepository resourceSkillRepository;
    private UserResourceBookmarkRepository bookmarkRepository;
    private SkillRepository skillRepository;
    private LearningService learningService;

    @BeforeEach
    void setUp() {
        resourceRepository = Mockito.mock(LearningResourceRepository.class);
        providerRepository = Mockito.mock(LearningProviderRepository.class);
        resourceSkillRepository = Mockito.mock(LearningResourceSkillRepository.class);
        bookmarkRepository = Mockito.mock(UserResourceBookmarkRepository.class);
        skillRepository = Mockito.mock(SkillRepository.class);
        learningService = new LearningService(
                resourceRepository, providerRepository, resourceSkillRepository, bookmarkRepository, skillRepository);
    }

    @Test
    void removeBookmarkPreservesManualCompletionStateWhenAlreadyStartedOrCompleted() {
        UserResourceBookmark completedRow = new UserResourceBookmark(1L, 42L, "Useful docs");
        completedRow.setCompletionStatus(ResourceCompletionStatus.MANUALLY_COMPLETED);
        when(bookmarkRepository.findByUserIdAndResourceId(1L, 42L)).thenReturn(Optional.of(completedRow));

        learningService.removeBookmark(1L, 42L);

        assertThat(completedRow.getIsBookmarked()).isFalse();
        assertThat(completedRow.getCompletionStatus()).isEqualTo(ResourceCompletionStatus.MANUALLY_COMPLETED);
        verify(bookmarkRepository).save(completedRow);
        verify(bookmarkRepository, never()).delete(any());
    }

    @Test
    void addBookmarkReenablesExistingUnbookmarkedCompletionRow() {
        LearningResource resource = new LearningResource();
        resource.setId(42L);
        resource.setIsActive(Boolean.TRUE);
        when(resourceRepository.findById(42L)).thenReturn(Optional.of(resource));

        UserResourceBookmark existing = new UserResourceBookmark(1L, 42L, null);
        existing.setIsBookmarked(Boolean.FALSE);
        existing.setCompletionStatus(ResourceCompletionStatus.IN_PROGRESS);
        when(bookmarkRepository.findByUserIdAndResourceId(1L, 42L)).thenReturn(Optional.of(existing));

        learningService.addBookmark(1L, new BookmarkRequest(42L, "Re-saved"));

        assertThat(existing.getIsBookmarked()).isTrue();
        assertThat(existing.getUserNotes()).isEqualTo("Re-saved");
        verify(bookmarkRepository).save(existing);
    }

    @Test
    void searchResourcesRejectsUnknownFilterEnums() {
        assertThatThrownBy(() -> learningService.searchResources(1L, null, "EXPERT_ONLY", null, null, null))
                .isInstanceOf(BadRequestException.class);
    }
}
