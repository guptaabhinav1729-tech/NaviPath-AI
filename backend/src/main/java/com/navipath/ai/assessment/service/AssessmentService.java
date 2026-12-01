package com.navipath.ai.assessment.service;

import com.navipath.ai.assessment.dto.*;
import com.navipath.ai.assessment.entity.*;
import com.navipath.ai.assessment.repository.*;
import com.navipath.ai.common.exception.BadRequestException;
import com.navipath.ai.common.exception.ConflictException;
import com.navipath.ai.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AssessmentService {

    private static final int EXPECTED_QUESTION_COUNT = 60;

    private final AssessmentQuestionRepository questionRepository;
    private final AssessmentAttemptRepository attemptRepository;
    private final AssessmentResponseRepository responseRepository;
    private final AssessmentDimensionScoreRepository dimensionScoreRepository;
    private final AssessmentResultRepository resultRepository;
    private final RiasecScoringEngine scoringEngine;

    public AssessmentService(AssessmentQuestionRepository questionRepository,
                             AssessmentAttemptRepository attemptRepository,
                             AssessmentResponseRepository responseRepository,
                             AssessmentDimensionScoreRepository dimensionScoreRepository,
                             AssessmentResultRepository resultRepository,
                             RiasecScoringEngine scoringEngine) {
        this.questionRepository = questionRepository;
        this.attemptRepository = attemptRepository;
        this.responseRepository = responseRepository;
        this.dimensionScoreRepository = dimensionScoreRepository;
        this.resultRepository = resultRepository;
        this.scoringEngine = scoringEngine;
    }

    @Transactional(readOnly = true)
    public List<QuestionDto> getQuestions() {
        return questionRepository.findByIsActiveTrueOrderByDisplayOrderAsc().stream()
                .map(QuestionDto::fromEntity)
                .toList();
    }

    @Transactional
    public AssessmentResultDto submitAssessment(Long userId, SubmitAssessmentRequest req) {
        if (req.getResponses() == null || req.getResponses().isEmpty()) {
            throw new BadRequestException("Responses list cannot be empty.");
        }

        if (req.getSubmissionToken() != null && !req.getSubmissionToken().isBlank()) {
            Optional<AssessmentAttempt> existing = attemptRepository.findBySubmissionToken(req.getSubmissionToken().trim());
            if (existing.isPresent()) {
                AssessmentAttempt existingAttempt = existing.get();
                if (!existingAttempt.getUserId().equals(userId)) {
                    throw new ConflictException("Submission token already used.");
                }
                if (existingAttempt.getStatus() == AttemptStatus.COMPLETED) {
                    return buildResultDto(existingAttempt);
                }
            }
        }

        List<AssessmentQuestion> activeQuestions = questionRepository.findByIsActiveTrueOrderByDisplayOrderAsc();
        Map<Long, AssessmentQuestion> questionMap = activeQuestions.stream()
                .collect(Collectors.toMap(AssessmentQuestion::getId, q -> q));

        Map<Long, Byte> deduplicatedRatings = new LinkedHashMap<>();
        for (SubmitAssessmentRequest.QuestionResponseItem item : req.getResponses()) {
            if (!questionMap.containsKey(item.getQuestionId())) {
                throw new BadRequestException("Unknown or inactive questionId: " + item.getQuestionId());
            }
            if (item.getRating() == null || item.getRating() < 1 || item.getRating() > 5) {
                throw new BadRequestException("Each rating must be between 1 and 5.");
            }
            if (deduplicatedRatings.containsKey(item.getQuestionId())) {
                throw new BadRequestException("Duplicate response for questionId: " + item.getQuestionId());
            }
            deduplicatedRatings.put(item.getQuestionId(), item.getRating().byteValue());
        }

        if (deduplicatedRatings.size() != activeQuestions.size() || activeQuestions.size() != EXPECTED_QUESTION_COUNT) {
            throw new BadRequestException("All " + activeQuestions.size() + " active RIASEC items must be answered before submitting.");
        }

        Map<RiasecDimension, Integer> dimensionSums = new EnumMap<>(RiasecDimension.class);
        for (RiasecDimension dim : RiasecDimension.values()) {
            dimensionSums.put(dim, 0);
        }

        Integer nextAttemptNumber = attemptRepository.findMaxAttemptNumberByUserId(userId) + 1;
        String token = (req.getSubmissionToken() != null && !req.getSubmissionToken().isBlank())
                ? req.getSubmissionToken().trim()
                : null;
        AssessmentAttempt attempt = attemptRepository.save(new AssessmentAttempt(userId, nextAttemptNumber, token));

        List<AssessmentResponse> responseEntities = new ArrayList<>(deduplicatedRatings.size());
        for (Map.Entry<Long, Byte> entry : deduplicatedRatings.entrySet()) {
            AssessmentQuestion q = questionMap.get(entry.getKey());
            byte val = entry.getValue();
            int effective = Boolean.TRUE.equals(q.getReverseScored()) ? (6 - val) : val;
            dimensionSums.put(q.getDimension(), dimensionSums.get(q.getDimension()) + effective);
            responseEntities.add(new AssessmentResponse(attempt.getId(), q.getId(), val));
        }
        responseRepository.saveAll(responseEntities);

        RiasecScoringEngine.ScoringResult scoringResult = scoringEngine.calculate(dimensionSums);

        Instant now = Instant.now();
        attempt.setAnsweredCount((short) responseEntities.size());
        attempt.setStatus(AttemptStatus.COMPLETED);
        attempt.setSubmittedAt(now);
        attemptRepository.save(attempt);

        List<AssessmentDimensionScore> dimScoreEntities = new ArrayList<>(6);
        List<RiasecScoringEngine.DimensionScore> ranked = scoringResult.getRankedScores();
        for (int i = 0; i < ranked.size(); i++) {
            RiasecScoringEngine.DimensionScore ds = ranked.get(i);
            dimScoreEntities.add(new AssessmentDimensionScore(
                    attempt.getId(),
                    ds.getDimension(),
                    (short) ds.getRawScore(),
                    ds.getNormalizedScore(),
                    (byte) (i + 1)
            ));
        }
        dimensionScoreRepository.saveAll(dimScoreEntities);

        String interpretation = buildInterpretation(scoringResult);
        AssessmentResult result = new AssessmentResult();
        result.setAttemptId(attempt.getId());
        result.setUserId(userId);
        result.setHollandCode(scoringResult.getHollandCode());
        result.setPrimaryDimension(scoringResult.getPrimaryDimension());
        result.setSecondaryDimension(scoringResult.getSecondaryDimension());
        result.setTertiaryDimension(scoringResult.getTertiaryDimension());
        result.setTieBreakerApplied(scoringResult.isTieBreakerApplied());
        result.setSummaryInterpretation(interpretation);
        result.setExploratoryDisclaimer(AssessmentResultDto.EXPLORATORY_DISCLAIMER);
        result.setComputedAt(now);
        resultRepository.save(result);

        return new AssessmentResultDto(
                attempt.getId(),
                result.getHollandCode(),
                scoringResult.getRawScores(),
                scoringResult.getNormalizedScores(),
                result.getTieBreakerApplied(),
                result.getSummaryInterpretation(),
                result.getExploratoryDisclaimer(),
                result.getComputedAt()
        );
    }

    @Transactional(readOnly = true)
    public AssessmentResultDto getLatestAssessment(Long userId) {
        AssessmentAttempt attempt = attemptRepository
                .findFirstByUserIdAndStatusOrderBySubmittedAtDesc(userId, AttemptStatus.COMPLETED)
                .orElseThrow(() -> new ResourceNotFoundException("No completed assessment found for this user."));
        return buildResultDto(attempt);
    }

    @Transactional(readOnly = true)
    public List<AssessmentHistoryItemDto> getAssessmentHistory(Long userId) {
        return attemptRepository.findByUserIdOrderByStartedAtDesc(userId).stream()
                .filter(a -> a.getStatus() == AttemptStatus.COMPLETED)
                .map(attempt -> {
                    AssessmentResult result = resultRepository.findByAttemptId(attempt.getId()).orElse(null);
                    List<AssessmentDimensionScore> scores = dimensionScoreRepository
                            .findByAttemptIdOrderByRankPositionAsc(attempt.getId());
                    Map<String, Integer> rawMap = new LinkedHashMap<>();
                    Map<String, BigDecimal> normMap = new LinkedHashMap<>();
                    for (AssessmentDimensionScore s : scores) {
                        rawMap.put(s.getDimension().name(), s.getRawScore().intValue());
                        normMap.put(s.getDimension().name(), s.getNormalizedScore());
                    }
                    return new AssessmentHistoryItemDto(
                            attempt.getId(),
                            attempt.getAttemptNumber(),
                            result != null ? result.getHollandCode() : null,
                            result != null ? result.getComputedAt() : attempt.getSubmittedAt(),
                            rawMap,
                            normMap
                    );
                })
                .toList();
    }

    private AssessmentResultDto buildResultDto(AssessmentAttempt attempt) {
        AssessmentResult result = resultRepository.findByAttemptId(attempt.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Assessment result missing for attempt: " + attempt.getId()));
        List<AssessmentDimensionScore> scores = dimensionScoreRepository
                .findByAttemptIdOrderByRankPositionAsc(attempt.getId());
        Map<String, Integer> rawMap = new LinkedHashMap<>();
        Map<String, BigDecimal> normMap = new LinkedHashMap<>();
        for (AssessmentDimensionScore s : scores) {
            rawMap.put(s.getDimension().name(), s.getRawScore().intValue());
            normMap.put(s.getDimension().name(), s.getNormalizedScore());
        }
        return new AssessmentResultDto(
                attempt.getId(),
                result.getHollandCode(),
                rawMap,
                normMap,
                result.getTieBreakerApplied(),
                result.getSummaryInterpretation(),
                result.getExploratoryDisclaimer(),
                result.getComputedAt()
        );
    }

    private String buildInterpretation(RiasecScoringEngine.ScoringResult scoringResult) {
        return String.format(
                "Top exploratory Holland Code %s led by %s (%s), %s (%s), and %s (%s).",
                scoringResult.getHollandCode(),
                scoringResult.getPrimaryDimension().getLabel(),
                scoringResult.getPrimaryDimension().name(),
                scoringResult.getSecondaryDimension().getLabel(),
                scoringResult.getSecondaryDimension().name(),
                scoringResult.getTertiaryDimension().getLabel(),
                scoringResult.getTertiaryDimension().name()
        );
    }
}
