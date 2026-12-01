package com.navipath.ai.ai.service;

import com.navipath.ai.ai.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GeminiAiServiceImplTest {

    @Test
    @SuppressWarnings("unchecked")
    void fallsBackDeterministicallyWhenAiDisabledOrModelMissing() {
        ObjectProvider<ChatModel> emptyProvider = mock(ObjectProvider.class);
        when(emptyProvider.getIfAvailable()).thenReturn(null);

        DeterministicFallbackAiService fallback = new DeterministicFallbackAiService();
        GeminiAiServiceImpl service = new GeminiAiServiceImpl(emptyProvider, fallback);
        ReflectionTestUtils.setField(service, "aiEnabled", false);
        ReflectionTestUtils.setField(service, "geminiModel", "gemini-2.5-flash");

        ExplainAssessmentRequest req = new ExplainAssessmentRequest();
        req.setHollandCode("IRC");
        req.setRawScores(Map.of("I", 46, "R", 42, "C", 34));

        AiExplanationDto dto = service.explainAssessment(req);

        assertThat(dto.isAiGenerated()).isFalse();
        assertThat(dto.getProvider()).isEqualTo("Deterministic Guidance Engine");
        assertThat(dto.getSummary()).contains("IRC");
    }

    @Test
    @SuppressWarnings("unchecked")
    void handlesExploratoryCareerMatchWithoutNullFormattingIssues() {
        ObjectProvider<ChatModel> provider = mock(ObjectProvider.class);
        DeterministicFallbackAiService fallback = new DeterministicFallbackAiService();
        GeminiAiServiceImpl service = new GeminiAiServiceImpl(provider, fallback);
        ReflectionTestUtils.setField(service, "aiEnabled", false);

        ExplainCareerMatchRequest req = new ExplainCareerMatchRequest("Quantum Policy Analyst", "IAR", null, 55.0);
        AiExplanationDto dto = service.explainCareerMatch(req);

        assertThat(dto.isAiGenerated()).isFalse();
        assertThat(dto.getSummary()).contains("Quantum Policy Analyst");
    }
}
