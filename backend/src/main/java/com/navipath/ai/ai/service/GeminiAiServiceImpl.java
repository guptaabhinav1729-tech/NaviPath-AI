package com.navipath.ai.ai.service;

import com.navipath.ai.ai.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Primary
public class GeminiAiServiceImpl implements AiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiAiServiceImpl.class);

    private final ObjectProvider<ChatModel> chatModelProvider;
    private final DeterministicFallbackAiService fallbackService;

    @Value("${ai.gemini.enabled:false}")
    private boolean aiEnabled;

    @Value("${ai.gemini.model:gemini-3-flash-preview}")
    private String geminiModel;

    @Value("${ai.gemini.api-key:}")
    private String geminiApiKey;

    public GeminiAiServiceImpl(ObjectProvider<ChatModel> chatModelProvider,
                               DeterministicFallbackAiService fallbackService) {
        this.chatModelProvider = chatModelProvider;
        this.fallbackService = fallbackService;
    }

    @Override
    public AiExplanationDto explainAssessment(ExplainAssessmentRequest req) {
        if (!isAiAvailable()) {
            return fallbackService.explainAssessment(req);
        }

        try {
            ChatModel chatModel = chatModelProvider.getIfAvailable();
            if (chatModel == null) {
                return fallbackService.explainAssessment(req);
            }

            // Data minimization: prompt includes only Holland Code and scores, zero PII
            String systemPrompt = "You are NaviPath AI's expert career psychologist. Provide a concise, encouraging 2-sentence summary of Holland Code: " + req.getHollandCode() + ". Format response as clear text.";
            ChatResponse response = chatModel.call(new Prompt(systemPrompt));
            String output = response.getResult().getOutput().getText();

            AiExplanationDto base = fallbackService.explainAssessment(req);
            base.setSummary(output.trim());
            base.setAiGenerated(true);
            base.setProvider("Google Gemini (" + geminiModel + ")");
            return base;
        } catch (Exception e) {
            log.warn("Gemini API call failed or timed out for assessment explanation. Gracefully falling back to deterministic explanation: {}", e.getMessage());
            return fallbackService.explainAssessment(req);
        }
    }

    @Override
    public AiExplanationDto explainCareerMatch(ExplainCareerMatchRequest req) {
        if (!isAiAvailable()) {
            return fallbackService.explainCareerMatch(req);
        }

        try {
            ChatModel chatModel = chatModelProvider.getIfAvailable();
            if (chatModel == null) {
                return fallbackService.explainCareerMatch(req);
            }

            String interestText = req.getInterestCompatibility() != null
                    ? String.format("%.1f%%", req.getInterestCompatibility())
                    : "exploratory (not numerically scored)";
            double readinessVal = req.getSkillReadiness() != null ? req.getSkillReadiness() : 0.0;
            String prompt = String.format(
                    "Explain why career role '%s' aligns with interest compatibility %s and skill readiness %.1f%% in 2 concise sentences.",
                    req.getRoleTitle(), interestText, readinessVal
            );
            ChatResponse response = chatModel.call(new Prompt(prompt));
            String output = response.getResult().getOutput().getText();

            AiExplanationDto base = fallbackService.explainCareerMatch(req);
            base.setSummary(output.trim());
            base.setAiGenerated(true);
            base.setProvider("Google Gemini (" + geminiModel + ")");
            return base;
        } catch (Exception e) {
            log.warn("Gemini API call failed for career match explanation: {}", e.getMessage());
            return fallbackService.explainCareerMatch(req);
        }
    }

    @Override
    public AiExplanationDto explainTransition(ExplainTransitionRequest req) {
        if (!isAiAvailable()) {
            return fallbackService.explainTransition(req);
        }

        try {
            ChatModel chatModel = chatModelProvider.getIfAvailable();
            if (chatModel == null) {
                return fallbackService.explainTransition(req);
            }

            String prompt = String.format(
                    "Explain the transition path from '%s' to '%s' focusing on transferable skills and key gap closure in 2 sentences.",
                    req.getFromRole(), req.getToRole()
            );
            ChatResponse response = chatModel.call(new Prompt(prompt));
            String output = response.getResult().getOutput().getText();

            AiExplanationDto base = fallbackService.explainTransition(req);
            base.setSummary(output.trim());
            base.setAiGenerated(true);
            base.setProvider("Google Gemini (" + geminiModel + ")");
            return base;
        } catch (Exception e) {
            log.warn("Gemini API call failed for transition explanation: {}", e.getMessage());
            return fallbackService.explainTransition(req);
        }
    }

    @Override
    public AiExplanationDto explainSkillGap(ExplainSkillGapRequest req) {
        if (!isAiAvailable()) {
            return fallbackService.explainSkillGap(req);
        }

        try {
            ChatModel chatModel = chatModelProvider.getIfAvailable();
            if (chatModel == null) {
                return fallbackService.explainSkillGap(req);
            }

            String prompt = String.format(
                    "Provide 2 actionable sentences on how to advance skill '%s' from level %d/4 to target level %d/4.",
                    req.getSkillName(), req.getCurrentProficiency(), req.getTargetProficiency()
            );
            ChatResponse response = chatModel.call(new Prompt(prompt));
            String output = response.getResult().getOutput().getText();

            AiExplanationDto base = fallbackService.explainSkillGap(req);
            base.setSummary(output.trim());
            base.setAiGenerated(true);
            base.setProvider("Google Gemini (" + geminiModel + ")");
            return base;
        } catch (Exception e) {
            log.warn("Gemini API call failed for skill gap explanation: {}", e.getMessage());
            return fallbackService.explainSkillGap(req);
        }
    }

    private boolean isAiAvailable() {
        return aiEnabled && geminiApiKey != null && !geminiApiKey.isBlank() && !"your_gemini_api_key_here".equals(geminiApiKey);
    }
}
