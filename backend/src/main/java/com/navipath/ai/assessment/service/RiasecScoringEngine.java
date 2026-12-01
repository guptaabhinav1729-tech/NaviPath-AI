package com.navipath.ai.assessment.service;

import com.navipath.ai.assessment.entity.RiasecDimension;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Component
public class RiasecScoringEngine {

    public static class DimensionScore implements Comparable<DimensionScore> {
        private final RiasecDimension dimension;
        private final int rawScore;
        private final BigDecimal normalizedScore;

        public DimensionScore(RiasecDimension dimension, int rawScore) {
            this.dimension = dimension;
            this.rawScore = rawScore;
            double scaled = ((rawScore - 10) / 40.0) * 100.0;
            double bounded = Math.max(0.0, Math.min(100.0, scaled));
            this.normalizedScore = BigDecimal.valueOf(bounded).setScale(2, RoundingMode.HALF_UP);
        }

        public RiasecDimension getDimension() {
            return dimension;
        }

        public int getRawScore() {
            return rawScore;
        }

        public BigDecimal getNormalizedScore() {
            return normalizedScore;
        }

        @Override
        public int compareTo(DimensionScore other) {
            // Descending normalized score, then canonical R -> I -> A -> S -> E -> C precedence (DATABASE_SCHEMA.md)
            int cmp = other.normalizedScore.compareTo(this.normalizedScore);
            if (cmp != 0) {
                return cmp;
            }
            return Integer.compare(this.dimension.getCanonicalOrder(), other.dimension.getCanonicalOrder());
        }
    }

    public static class ScoringResult {
        private final String hollandCode;
        private final RiasecDimension primaryDimension;
        private final RiasecDimension secondaryDimension;
        private final RiasecDimension tertiaryDimension;
        private final boolean tieBreakerApplied;
        private final List<DimensionScore> rankedScores;
        private final Map<String, Integer> rawScores;
        private final Map<String, BigDecimal> normalizedScores;

        public ScoringResult(String hollandCode,
                             RiasecDimension primaryDimension,
                             RiasecDimension secondaryDimension,
                             RiasecDimension tertiaryDimension,
                             boolean tieBreakerApplied,
                             List<DimensionScore> rankedScores,
                             Map<String, Integer> rawScores,
                             Map<String, BigDecimal> normalizedScores) {
            this.hollandCode = hollandCode;
            this.primaryDimension = primaryDimension;
            this.secondaryDimension = secondaryDimension;
            this.tertiaryDimension = tertiaryDimension;
            this.tieBreakerApplied = tieBreakerApplied;
            this.rankedScores = rankedScores;
            this.rawScores = rawScores;
            this.normalizedScores = normalizedScores;
        }

        public String getHollandCode() {
            return hollandCode;
        }

        public RiasecDimension getPrimaryDimension() {
            return primaryDimension;
        }

        public RiasecDimension getSecondaryDimension() {
            return secondaryDimension;
        }

        public RiasecDimension getTertiaryDimension() {
            return tertiaryDimension;
        }

        public boolean isTieBreakerApplied() {
            return tieBreakerApplied;
        }

        public List<DimensionScore> getRankedScores() {
            return rankedScores;
        }

        public Map<String, Integer> getRawScores() {
            return rawScores;
        }

        public Map<String, BigDecimal> getNormalizedScores() {
            return normalizedScores;
        }
    }

    public ScoringResult calculate(Map<RiasecDimension, Integer> dimensionRawSums) {
        List<DimensionScore> scores = new ArrayList<>();
        for (RiasecDimension dim : RiasecDimension.values()) {
            scores.add(new DimensionScore(dim, dimensionRawSums.getOrDefault(dim, 10)));
        }

        Collections.sort(scores);

        boolean tieBreakerApplied =
                scores.get(2).getNormalizedScore().compareTo(scores.get(3).getNormalizedScore()) == 0
                || scores.get(0).getNormalizedScore().compareTo(scores.get(1).getNormalizedScore()) == 0
                || scores.get(1).getNormalizedScore().compareTo(scores.get(2).getNormalizedScore()) == 0;

        RiasecDimension primary = scores.get(0).getDimension();
        RiasecDimension secondary = scores.get(1).getDimension();
        RiasecDimension tertiary = scores.get(2).getDimension();
        String hollandCode = primary.name() + secondary.name() + tertiary.name();

        Map<String, Integer> rawMap = new LinkedHashMap<>();
        Map<String, BigDecimal> normMap = new LinkedHashMap<>();
        for (DimensionScore ds : scores) {
            rawMap.put(ds.getDimension().name(), ds.getRawScore());
            normMap.put(ds.getDimension().name(), ds.getNormalizedScore());
        }

        return new ScoringResult(
                hollandCode,
                primary,
                secondary,
                tertiary,
                tieBreakerApplied,
                Collections.unmodifiableList(scores),
                rawMap,
                normMap
        );
    }
}
