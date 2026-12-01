import { useCallback, useEffect, useMemo, useState } from 'react';
import { JourneyContext } from './contexts';
import { useAuth } from '../hooks/useAuth';
import {
  profileService,
  assessmentService,
  careerService,
  goalService,
  learningService,
  roadmapService,
} from '../services/apiServices';

const INITIAL_PROFILE = {
  personaType: 'STUDENT', // 'STUDENT' | 'PROFESSIONAL'
  onboardingCompleted: false,
  consentAccepted: false,
  educationLevel: '',
  academicDiscipline: '',
  interestsSummary: '',
  workPreferences: {
    environment: 'Hybrid',
    collaborationStyle: 'Balanced team & solo work',
  },
  careerAspirations: '',
  practicalConstraints: {
    weeklyHours: 8,
    budgetTier: 'FREE_ONLY',
    learningMode: 'Self-Paced Online',
    locationPreference: '',
    language: 'English',
  },
  professionalHistory: {
    currentProfession: '',
    industry: '',
    experienceYears: '',
    responsibilities: '',
    certifications: '',
    projectsSummary: '',
  },
  // Explicit 0–4 self-reported skills map { [skillId]: level }; never inferred from job titles
  skills: {},
  weeklyHours: 8,
  updatedAt: null,
};

function JourneyStateScope({ children, selectedJourney, setSelectedJourney }) {
  const { isLiveAuthenticated, isFixtureMode } = useAuth();
  const [profile, setProfile] = useState(INITIAL_PROFILE);
  const [riasecResponses, setRiasecResponses] = useState({});
  const [riasecResult, setRiasecResult] = useState(null);
  const [activeGoalId, setActiveGoalId] = useState(null);
  const [activeGoalRole, setActiveGoalRole] = useState(null);
  const [activeRoadmap, setActiveRoadmap] = useState(null);
  const [pastGoalIds, setPastGoalIds] = useState([]);
  const [comparisonIds, setComparisonIds] = useState([]);
  const [bookmarkedResourceIds, setBookmarkedResourceIds] = useState([]);
  const [completedResourceIds, setCompletedResourceIds] = useState([]);
  const [completedMilestoneIds, setCompletedMilestoneIds] = useState([]);
  const [practicalProjects, setPracticalProjects] = useState([]);
  const [hydrationLoading, setHydrationLoading] = useState(false);
  const [hydrationError, setHydrationError] = useState(null);

  const activeJourney = selectedJourney || 'DISCOVER';

  // Hydrate user data from backend when live-authenticated
  useEffect(() => {
    if (!isLiveAuthenticated) return;
    let active = true;

    async function hydrateLiveData() {
      setHydrationLoading(true);
      setHydrationError(null);
      try {
        const [profileRes, skillsRes, latestAssessment, activeGoal, bookmarks, roadmapRes] =
          await Promise.allSettled([
            profileService.getProfile(),
            profileService.getSkills(),
            assessmentService.getLatestAssessment(),
            goalService.getActiveGoal(),
            learningService.getBookmarks(),
            roadmapService.getActiveRoadmap(),
          ]);

        if (!active) return;

        if (profileRes.status === 'fulfilled' && profileRes.value) {
          const bp = profileRes.value;
          setProfile((prev) => ({
            ...prev,
            headline: bp.headline || prev.headline,
            educationLevel: bp.highestEducationLevel || prev.educationLevel,
            academicDiscipline: bp.primaryDiscipline || prev.academicDiscipline,
            careerAspirations: bp.careerAspirationSummary || prev.careerAspirations,
            weeklyHours: bp.weeklyHoursAvailable || prev.weeklyHours,
            onboardingCompleted: bp.onboardingCompleted ?? prev.onboardingCompleted,
            practicalConstraints: {
              ...prev.practicalConstraints,
              weeklyHours: bp.weeklyHoursAvailable || prev.practicalConstraints.weeklyHours,
              learningMode: bp.learningModePref || prev.practicalConstraints.learningMode,
            },
            professionalHistory: {
              ...prev.professionalHistory,
              currentProfession: bp.currentRoleTitle || prev.professionalHistory.currentProfession,
              industry: bp.currentIndustry || prev.professionalHistory.industry,
              experienceYears:
                bp.totalExperienceYears != null
                  ? String(bp.totalExperienceYears)
                  : prev.professionalHistory.experienceYears,
            },
          }));
        }

        if (skillsRes.status === 'fulfilled' && Array.isArray(skillsRes.value)) {
          const skillsMap = {};
          for (const s of skillsRes.value) {
            const key = s.skillId || s.normalizedName || s.skillName;
            if (key) {
              skillsMap[key] = s.proficiencyLevel != null ? s.proficiencyLevel : 0;
            }
          }
          if (Object.keys(skillsMap).length > 0) {
            setProfile((prev) => ({
              ...prev,
              skills: { ...prev.skills, ...skillsMap },
            }));
          }
        }

        if (latestAssessment.status === 'fulfilled' && latestAssessment.value) {
          setRiasecResult(latestAssessment.value);
        }

        if (activeGoal.status === 'fulfilled' && activeGoal.value?.targetRoleId) {
          setActiveGoalId(activeGoal.value.targetRoleId);
        }

        if (bookmarks.status === 'fulfilled' && Array.isArray(bookmarks.value)) {
          setBookmarkedResourceIds(bookmarks.value.map((b) => b.id || b.resourceId));
        }

        if (roadmapRes.status === 'fulfilled' && roadmapRes.value) {
          setActiveRoadmap(roadmapRes.value);
          if (Array.isArray(roadmapRes.value.milestones)) {
            const completedIds = roadmapRes.value.milestones
              .filter((m) => m.completed)
              .map((m) => m.id);
            setCompletedMilestoneIds(completedIds);
          }
        }

        const allRejected = [profileRes, skillsRes, latestAssessment, activeGoal, bookmarks, roadmapRes]
          .every((r) => r.status === 'rejected');
        if (allRejected) {
          setHydrationError('Backend service unreachable at port 9091. Could not load persistent data.');
        }
      } catch (err) {
        setHydrationError(err?.message || 'Failed to connect to backend.');
      } finally {
        if (active) setHydrationLoading(false);
      }
    }

    hydrateLiveData();

    return () => {
      active = false;
    };
  }, [isLiveAuthenticated]);

  // Fetch active goal role details when activeGoalId changes
  useEffect(() => {
    let active = true;

    async function loadGoalRole() {
      if (!activeGoalId) {
        setActiveGoalRole(null);
        return;
      }

      if (isLiveAuthenticated) {
        try {
          const role = await careerService.getRole(activeGoalId);
          if (active && role) setActiveGoalRole(role);
        } catch (err) {
          console.warn('Could not fetch active goal role details from backend:', err?.message);
        }
        return;
      }

      if (import.meta.env.DEV && isFixtureMode) {
        const { getCareerRolesFixture, buildBasicRoadmapForRole } = await import(
          '../services/domainAdapters'
        );
        if (!active) return;
        const r = getCareerRolesFixture().find((item) => item.id === activeGoalId) || null;
        setActiveGoalRole(r);
        if (r) {
          setActiveRoadmap(buildBasicRoadmapForRole(r, profile.skills));
        }
      }
    }

    loadGoalRole();

    return () => {
      active = false;
    };
  }, [activeGoalId, isLiveAuthenticated, isFixtureMode, profile.skills]);

  const saveProfile = useCallback(
    async (nextProfileData) => {
      const merged = {
        ...profile,
        ...nextProfileData,
        practicalConstraints: {
          ...profile.practicalConstraints,
          ...(nextProfileData.practicalConstraints || {}),
        },
        professionalHistory: {
          ...profile.professionalHistory,
          ...(nextProfileData.professionalHistory || {}),
        },
        workPreferences: {
          ...profile.workPreferences,
          ...(nextProfileData.workPreferences || {}),
        },
        weeklyHours: Number(
          nextProfileData?.practicalConstraints?.weeklyHours ?? profile.weeklyHours ?? 8,
        ),
        onboardingCompleted: true,
        updatedAt: new Date().toISOString(),
      };

      if (isLiveAuthenticated) {
        await profileService.updateProfile({
          journeyType: nextProfileData.journey || activeJourney,
          personaStage: merged.personaType,
          headline: merged.headline,
          currentRoleTitle: merged.professionalHistory?.currentProfession,
          currentIndustry: merged.professionalHistory?.industry,
          totalExperienceYears: merged.professionalHistory?.experienceYears
            ? parseFloat(merged.professionalHistory.experienceYears)
            : 0,
          highestEducationLevel: merged.educationLevel,
          primaryDiscipline: merged.academicDiscipline,
          careerAspirationSummary: merged.careerAspirations,
          weeklyHoursAvailable: merged.weeklyHours,
          learningModePref: merged.practicalConstraints?.learningMode,
          onboardingCompleted: true,
          consentAccepted: true,
        });

        if (merged.skills && Object.keys(merged.skills).length > 0) {
          const skillItems = Object.entries(merged.skills).map(([skillId, level]) => ({
            skillName: String(skillId),
            proficiencyLevel: Number(level),
          }));
          await profileService.updateSkills(skillItems);
        }

        setProfile(merged);
        if (nextProfileData.journey) {
          setSelectedJourney(nextProfileData.journey);
        }
        return merged;
      }

      if (import.meta.env.DEV && isFixtureMode) {
        setProfile(merged);
        if (nextProfileData.journey) {
          setSelectedJourney(nextProfileData.journey);
        }
        return merged;
      }

      throw new Error('Saving profile requires an active backend session.');
    },
    [profile, setSelectedJourney, isLiveAuthenticated, isFixtureMode, activeJourney],
  );

  const setSkillLevel = useCallback((skillId, level) => {
    const clamped = Math.max(0, Math.min(4, Number(level)));
    setProfile((prev) => ({
      ...prev,
      skills: {
        ...prev.skills,
        [skillId]: clamped,
      },
      updatedAt: new Date().toISOString(),
    }));
  }, []);

  const updateRiasecAnswer = useCallback((questionId, score) => {
    setRiasecResponses((prev) => ({
      ...prev,
      [questionId]: Number(score),
    }));
  }, []);

  const submitRiasecAssessment = useCallback(
    async (responsesOverride) => {
      const effectiveResponses = responsesOverride || riasecResponses;

      if (isLiveAuthenticated) {
        const responseList = Object.entries(effectiveResponses).map(([qId, rating]) => ({
          questionId: Number(qId),
          rating: Number(rating),
        }));
        const submissionToken = `sub-${Date.now()}-${Math.random().toString(36).substring(2, 9)}`;
        const result = await assessmentService.submitAssessment({
          submissionToken,
          responses: responseList,
        });
        if (result) {
          setRiasecResult(result);
          return result;
        }
      }

      if (import.meta.env.DEV && isFixtureMode) {
        const { computeRiasecScoresFromResponses } = await import('../services/domainAdapters');
        const computed = computeRiasecScoresFromResponses(effectiveResponses);
        setRiasecResult(computed);
        return computed;
      }

      throw new Error('Assessment submission requires an active backend session.');
    },
    [riasecResponses, isLiveAuthenticated, isFixtureMode],
  );

  const selectActiveGoal = useCallback(
    async (roleId) => {
      if (!roleId) return;

      if (isLiveAuthenticated) {
        await goalService.setGoal({ targetRoleId: Number(roleId) });
        try {
          const generated = await roadmapService.generateRoadmap({ targetRoleId: Number(roleId) });
          if (generated) setActiveRoadmap(generated);
        } catch (rmErr) {
          console.warn('Roadmap auto-generation deferred:', rmErr?.message);
        }
        if (activeGoalId && activeGoalId !== roleId) {
          setPastGoalIds((prev) => (prev.includes(activeGoalId) ? prev : [...prev, activeGoalId]));
        }
        setActiveGoalId(roleId);
        return;
      }

      if (import.meta.env.DEV && isFixtureMode) {
        if (activeGoalId && activeGoalId !== roleId) {
          setPastGoalIds((prev) => (prev.includes(activeGoalId) ? prev : [...prev, activeGoalId]));
        }
        setActiveGoalId(roleId);
        return;
      }

      throw new Error('Setting an active goal requires an active backend session.');
    },
    [activeGoalId, isLiveAuthenticated, isFixtureMode],
  );

  const toggleComparisonRole = useCallback((roleId) => {
    setComparisonIds((prev) => {
      if (prev.includes(roleId)) {
        return prev.filter((id) => id !== roleId);
      }
      if (prev.length >= 3) {
        return prev;
      }
      return [...prev, roleId];
    });
  }, []);

  const toggleBookmarkResource = useCallback(
    async (resourceId) => {
      const isBookmarked = bookmarkedResourceIds.includes(resourceId);

      if (isLiveAuthenticated) {
        if (isBookmarked) {
          await learningService.removeBookmark(resourceId);
          setBookmarkedResourceIds((prev) => prev.filter((id) => id !== resourceId));
        } else {
          await learningService.addBookmark({ resourceId: Number(resourceId) });
          setBookmarkedResourceIds((prev) => [...prev, resourceId]);
        }
        return;
      }

      if (import.meta.env.DEV && isFixtureMode) {
        setBookmarkedResourceIds((prev) =>
          isBookmarked ? prev.filter((id) => id !== resourceId) : [...prev, resourceId],
        );
        return;
      }

      throw new Error('Bookmarking resources requires an active backend session.');
    },
    [bookmarkedResourceIds, isLiveAuthenticated, isFixtureMode],
  );

  const toggleCompletedResource = useCallback((resourceId) => {
    setCompletedResourceIds((prev) =>
      prev.includes(resourceId) ? prev.filter((id) => id !== resourceId) : [...prev, resourceId],
    );
  }, []);

  const toggleCompletedMilestone = useCallback(
    async (milestoneId) => {
      const isCompleted = completedMilestoneIds.includes(milestoneId);

      if (isLiveAuthenticated) {
        if (!isCompleted) {
          await roadmapService.completeMilestone(milestoneId);
          setCompletedMilestoneIds((prev) => [...prev, milestoneId]);
        }
        return;
      }

      if (import.meta.env.DEV && isFixtureMode) {
        setCompletedMilestoneIds((prev) =>
          isCompleted ? prev.filter((id) => id !== milestoneId) : [...prev, milestoneId],
        );
        return;
      }

      throw new Error('Updating roadmap milestones requires an active backend session.');
    },
    [completedMilestoneIds, isLiveAuthenticated, isFixtureMode],
  );

  const addPracticalProject = useCallback(({ title, roleTitle, summary, evidenceUrl }) => {
    if (!title?.trim()) return;
    setPracticalProjects((prev) => [
      {
        id: `proj-${Date.now().toString(36)}`,
        title: title.trim(),
        roleTitle: roleTitle || 'General Portfolio',
        summary: summary?.trim() || '',
        evidenceUrl: evidenceUrl?.trim() || '',
        recordedAt: new Date().toISOString(),
      },
      ...prev,
    ]);
  }, []);

  const value = useMemo(
    () => ({
      activeJourney,
      setActiveJourney: setSelectedJourney,
      profile,
      saveProfile,
      setSkillLevel,
      riasecResponses,
      updateRiasecAnswer,
      riasecResult,
      submitRiasecAssessment,
      activeGoalId,
      activeGoalRole,
      activeRoadmap,
      pastGoalIds,
      selectActiveGoal,
      comparisonIds,
      toggleComparisonRole,
      bookmarkedResourceIds,
      toggleBookmarkResource,
      completedResourceIds,
      toggleCompletedResource,
      completedMilestoneIds,
      toggleCompletedMilestone,
      practicalProjects,
      addPracticalProject,
      hydrationLoading,
      hydrationError,
    }),
    [
      activeJourney,
      setSelectedJourney,
      profile,
      saveProfile,
      setSkillLevel,
      riasecResponses,
      updateRiasecAnswer,
      riasecResult,
      submitRiasecAssessment,
      activeGoalId,
      activeGoalRole,
      activeRoadmap,
      pastGoalIds,
      selectActiveGoal,
      comparisonIds,
      toggleComparisonRole,
      bookmarkedResourceIds,
      toggleBookmarkResource,
      completedResourceIds,
      toggleCompletedResource,
      completedMilestoneIds,
      toggleCompletedMilestone,
      practicalProjects,
      addPracticalProject,
      hydrationLoading,
      hydrationError,
    ],
  );

  return <JourneyContext.Provider value={value}>{children}</JourneyContext.Provider>;
}

export function JourneyProvider({ children }) {
  const { user, isAuthenticated, selectedJourney, setSelectedJourney } = useAuth();
  const scopeKey = user?.id || (isAuthenticated ? 'authenticated' : 'guest');

  return (
    <JourneyStateScope
      key={scopeKey}
      selectedJourney={selectedJourney}
      setSelectedJourney={setSelectedJourney}
    >
      {children}
    </JourneyStateScope>
  );
}
