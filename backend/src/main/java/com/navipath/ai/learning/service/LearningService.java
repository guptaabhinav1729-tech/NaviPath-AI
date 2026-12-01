package com.navipath.ai.learning.service;

import com.navipath.ai.career.entity.Skill;
import com.navipath.ai.career.repository.SkillRepository;
import com.navipath.ai.common.exception.BadRequestException;
import com.navipath.ai.common.exception.ResourceNotFoundException;
import com.navipath.ai.learning.dto.BookmarkRequest;
import com.navipath.ai.learning.dto.LearningResourceDto;
import com.navipath.ai.learning.entity.*;
import com.navipath.ai.learning.repository.LearningProviderRepository;
import com.navipath.ai.learning.repository.LearningResourceRepository;
import com.navipath.ai.learning.repository.LearningResourceSkillRepository;
import com.navipath.ai.learning.repository.UserResourceBookmarkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LearningService {

    private final LearningResourceRepository resourceRepository;
    private final LearningProviderRepository providerRepository;
    private final LearningResourceSkillRepository resourceSkillRepository;
    private final UserResourceBookmarkRepository bookmarkRepository;
    private final SkillRepository skillRepository;

    public LearningService(LearningResourceRepository resourceRepository,
                           LearningProviderRepository providerRepository,
                           LearningResourceSkillRepository resourceSkillRepository,
                           UserResourceBookmarkRepository bookmarkRepository,
                           SkillRepository skillRepository) {
        this.resourceRepository = resourceRepository;
        this.providerRepository = providerRepository;
        this.resourceSkillRepository = resourceSkillRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.skillRepository = skillRepository;
    }

    @Transactional(readOnly = true)
    public List<LearningResourceDto> searchResources(
            Long userId,
            Long skillId,
            String difficulty,
            String pricing,
            String resourceType,
            String search) {
        DifficultyLevel normDiff = parseEnum(DifficultyLevel.class, difficulty, "difficulty");
        PricingCategory normPricing = parseEnum(PricingCategory.class, pricing, "pricing");
        ResourceType normType = parseEnum(ResourceType.class, resourceType, "resourceType");
        String normSearch = normalizeBlank(search);

        List<LearningResource> resources = resourceRepository.filterResources(
                skillId, normDiff, normPricing, normType, normSearch);
        return mapToDtos(userId, resources, skillId);
    }

    @Transactional
    public void addBookmark(Long userId, BookmarkRequest req) {
        LearningResource resource = resourceRepository.findById(req.getResourceId())
                .filter(r -> Boolean.TRUE.equals(r.getIsActive()))
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + req.getResourceId()));

        Optional<UserResourceBookmark> existing = bookmarkRepository.findByUserIdAndResourceId(userId, resource.getId());
        if (existing.isPresent()) {
            UserResourceBookmark bookmark = existing.get();
            bookmark.setIsBookmarked(Boolean.TRUE);
            if (bookmark.getBookmarkedAt() == null) {
                bookmark.setBookmarkedAt(Instant.now());
            }
            if (req.getNotes() != null) {
                bookmark.setUserNotes(trimToMax(req.getNotes(), 500));
            }
            bookmarkRepository.save(bookmark);
        } else {
            bookmarkRepository.save(new UserResourceBookmark(userId, resource.getId(), trimToMax(req.getNotes(), 500)));
        }
    }

    @Transactional
    public void removeBookmark(Long userId, Long resourceId) {
        Optional<UserResourceBookmark> existing = bookmarkRepository.findByUserIdAndResourceId(userId, resourceId);
        if (existing.isPresent()) {
            UserResourceBookmark bookmark = existing.get();
            if (bookmark.getCompletionStatus() == ResourceCompletionStatus.NOT_STARTED) {
                bookmarkRepository.delete(bookmark);
            } else {
                bookmark.setIsBookmarked(Boolean.FALSE);
                bookmark.setBookmarkedAt(null);
                bookmarkRepository.save(bookmark);
            }
        }
    }

    @Transactional
    public void updateCompletionStatus(Long userId, Long resourceId, String completionStatus) {
        if (!resourceRepository.existsById(resourceId)) {
            throw new ResourceNotFoundException("Resource not found with id: " + resourceId);
        }
        ResourceCompletionStatus parsed = parseEnum(ResourceCompletionStatus.class, completionStatus, "completionStatus");
        if (parsed == null) {
            throw new BadRequestException("Invalid completionStatus. Allowed: NOT_STARTED, IN_PROGRESS, MANUALLY_COMPLETED.");
        }

        UserResourceBookmark entry = bookmarkRepository.findByUserIdAndResourceId(userId, resourceId)
                .orElseGet(() -> {
                    UserResourceBookmark created = new UserResourceBookmark(userId, resourceId, null);
                    created.setIsBookmarked(Boolean.FALSE);
                    created.setBookmarkedAt(null);
                    return created;
                });

        entry.setCompletionStatus(parsed);
        if (parsed == ResourceCompletionStatus.MANUALLY_COMPLETED) {
            entry.setManuallyCompletedAt(Instant.now());
        } else {
            entry.setManuallyCompletedAt(null);
        }
        bookmarkRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public List<LearningResourceDto> getUserBookmarks(Long userId) {
        List<UserResourceBookmark> bookmarks = bookmarkRepository.findByUserIdAndIsBookmarkedTrueOrderByUpdatedAtDesc(userId);
        List<Long> resourceIds = bookmarks.stream().map(UserResourceBookmark::getResourceId).toList();
        if (resourceIds.isEmpty()) {
            return List.of();
        }
        Map<Long, LearningResource> resourceMap = resourceRepository.findAllById(resourceIds).stream()
                .collect(Collectors.toMap(LearningResource::getId, r -> r));

        List<LearningResource> ordered = new ArrayList<>();
        for (UserResourceBookmark b : bookmarks) {
            LearningResource r = resourceMap.get(b.getResourceId());
            if (r != null) ordered.add(r);
        }
        return mapToDtos(userId, ordered, null);
    }

    private List<LearningResourceDto> mapToDtos(Long userId, List<LearningResource> resources, Long filteredSkillId) {
        if (resources.isEmpty()) return List.of();

        List<Long> resourceIds = resources.stream().map(LearningResource::getId).toList();
        Map<Long, LearningProvider> providers = providerRepository.findAll().stream()
                .collect(Collectors.toMap(LearningProvider::getId, p -> p));
        Map<Long, String> skillNames = skillRepository.findAll().stream()
                .collect(Collectors.toMap(Skill::getId, Skill::getName));
        Map<Long, List<LearningResourceSkill>> skillsByResource = resourceSkillRepository
                .findByResourceIdInOrderByIdAsc(resourceIds).stream()
                .collect(Collectors.groupingBy(LearningResourceSkill::getResourceId));

        Map<Long, UserResourceBookmark> userBookmarkMap = new HashMap<>();
        if (userId != null) {
            for (UserResourceBookmark b : bookmarkRepository.findByUserIdOrderByUpdatedAtDesc(userId)) {
                userBookmarkMap.put(b.getResourceId(), b);
            }
        }

        return resources.stream().map(r -> {
            LearningProvider provider = providers.get(r.getProviderId());
            List<LearningResourceSkill> linkedSkills = skillsByResource.getOrDefault(r.getId(), List.of());
            List<Long> skillIds = linkedSkills.stream().map(LearningResourceSkill::getSkillId).toList();

            LearningResourceSkill primarySkillLink = pickPrimarySkill(linkedSkills, filteredSkillId);
            Long primarySkillId = primarySkillLink != null ? primarySkillLink.getSkillId() : null;
            String primarySkillName = primarySkillId != null ? skillNames.getOrDefault(primarySkillId, "General Skill") : "General Skill";

            UserResourceBookmark ub = userBookmarkMap.get(r.getId());
            boolean bookmarked = ub != null && Boolean.TRUE.equals(ub.getIsBookmarked());
            String completionStatus = ub != null && ub.getCompletionStatus() != null
                    ? ub.getCompletionStatus().name()
                    : ResourceCompletionStatus.NOT_STARTED.name();

            return LearningResourceDto.fromEntity(r, provider, primarySkillId, primarySkillName, skillIds, bookmarked, completionStatus);
        }).toList();
    }

    private LearningResourceSkill pickPrimarySkill(List<LearningResourceSkill> links, Long preferredSkillId) {
        if (links.isEmpty()) return null;
        if (preferredSkillId != null) {
            for (LearningResourceSkill link : links) {
                if (preferredSkillId.equals(link.getSkillId())) return link;
            }
        }
        for (LearningResourceSkill link : links) {
            if (link.getCoverageStrength() == CoverageStrength.PRIMARY) return link;
        }
        return links.get(0);
    }

    private <E extends Enum<E>> E parseEnum(Class<E> enumType, String raw, String fieldName) {
        String norm = normalizeBlank(raw);
        if (norm == null) return null;
        try {
            return Enum.valueOf(enumType, norm.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid " + fieldName + " value: " + raw);
        }
    }

    private String normalizeBlank(String input) {
        return (input == null || input.isBlank()) ? null : input.trim();
    }

    private String trimToMax(String input, int maxLen) {
        String norm = normalizeBlank(input);
        if (norm == null) return null;
        return norm.length() <= maxLen ? norm : norm.substring(0, maxLen);
    }
}
