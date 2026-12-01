package com.navipath.ai.ai.service;

import com.navipath.ai.ai.dto.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DeterministicFallbackAiService {

    public AiExplanationDto explainAssessment(ExplainAssessmentRequest req) {
        String code = req.getHollandCode() != null ? req.getHollandCode().toUpperCase() : "IRC";
        String summary = "Your Holland Code is " + code + ". Individuals with this profile combine strong analytical inquiry, structured problem-solving, and practical technical execution.";

        List<String> strengths = new ArrayList<>();
        strengths.add("Empirical reasoning and systematic breakdown of complex challenges.");
        strengths.add("Comfort with data, logical frameworks, and reproducible workflows.");
        strengths.add("Capacity for independent deep focus and technical synthesis.");

        List<String> growth = new ArrayList<>();
        growth.add("Balancing deep analytical perfection with rapid stakeholder communication.");
        growth.add("Exploring cross-disciplinary collaboration beyond technical domains.");

        List<String> advice = new ArrayList<>();
        advice.add("Prioritize career domains emphasizing analytical depth, engineering rigor, and empirical data.");
        advice.add("Seek hands-on projects where theoretical logic translates into working systems.");

        return new AiExplanationDto(
                "Assessment Explanation (" + code + ")",
                summary,
                strengths,
                growth,
                advice,
                false,
                "Deterministic Guidance Engine"
        );
    }

    public AiExplanationDto explainCareerMatch(ExplainCareerMatchRequest req) {
        String title = req.getRoleTitle();
        double interest = req.getInterestCompatibility() != null ? req.getInterestCompatibility() : 75.0;
        double readiness = req.getSkillReadiness() != null ? req.getSkillReadiness() : 60.0;

        String summary = String.format(
                "Analysis for %s indicates %.1f%% interest affinity and %.1f%% skill readiness coverage against standard industry requirements.",
                title, interest, readiness
        );

        List<String> strengths = List.of(
                "Alignment with core occupational tasks and problem-solving patterns.",
                "Transferable foundational competencies reduce initial training time."
        );

        List<String> growth = List.of(
                "Deepening specific advanced tooling and system integration standards.",
                "Demonstrating end-to-end practical project execution."
        );

        List<String> advice = List.of(
                "Focus on the top mandatory skills required by this role.",
                "Complete a verified milestone roadmap to close identified gaps systematically."
        );

        return new AiExplanationDto(
                "Career Match Rationale: " + title,
                summary,
                strengths,
                growth,
                advice,
                false,
                "Deterministic Guidance Engine"
        );
    }

    public AiExplanationDto explainTransition(ExplainTransitionRequest req) {
        int transferableCount = req.getTransferableSkills() != null ? req.getTransferableSkills().size() : 0;
        int missingCount = req.getMissingSkills() != null ? req.getMissingSkills().size() : 0;

        String summary = String.format(
                "Transitioning from %s to %s leverages %d transferable skill(s) while addressing %d targeted gap(s).",
                req.getFromRole(), req.getToRole(), transferableCount, missingCount
        );

        List<String> strengths = List.of(
                "Existing domain experience provides cognitive scaffolding for adjacent technologies.",
                "Foundational problem-solving capabilities directly carry over."
        );

        List<String> growth = List.of(
                "Mastering specialized tools and frameworks unique to " + req.getToRole(),
                "Building a tangible portfolio demonstrating target role competencies."
        );

        List<String> advice = List.of(
                "Prioritize the prerequisite skills before tackling advanced elective topics.",
                "Dedicate regular weekly hours to practical implementation projects."
        );

        return new AiExplanationDto(
                "Career Transition Analysis (" + req.getFromRole() + " → " + req.getToRole() + ")",
                summary,
                strengths,
                growth,
                advice,
                false,
                "Deterministic Guidance Engine"
        );
    }

    public AiExplanationDto explainSkillGap(ExplainSkillGapRequest req) {
        int current = req.getCurrentProficiency();
        int target = req.getTargetProficiency();
        String skill = req.getSkillName();

        String summary = String.format(
                "Skill gap progression for '%s': Current proficiency is Level %d/4, target requirement is Level %d/4.",
                skill, current, target
        );

        List<String> strengths = List.of(
                current > 0 ? "Existing familiarity provides a solid baseline for accelerated progression." : "Fresh learning opportunity without legacy preconceptions."
        );

        List<String> growth = List.of(
                "Progressing from conceptual understanding to independent practical application."
        );

        List<String> advice = List.of(
                "Study verified tutorials, implement reference exercises, and verify understanding with code/projects."
        );

        return new AiExplanationDto(
                "Skill Gap Breakdown: " + skill,
                summary,
                strengths,
                growth,
                advice,
                false,
                "Deterministic Guidance Engine"
        );
    }
}
