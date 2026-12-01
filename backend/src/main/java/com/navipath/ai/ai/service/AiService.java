package com.navipath.ai.ai.service;

import com.navipath.ai.ai.dto.*;

public interface AiService {

    AiExplanationDto explainAssessment(ExplainAssessmentRequest req);

    AiExplanationDto explainCareerMatch(ExplainCareerMatchRequest req);

    AiExplanationDto explainTransition(ExplainTransitionRequest req);

    AiExplanationDto explainSkillGap(ExplainSkillGapRequest req);
}
