package com.navipath.ai.assessment.service;

import com.navipath.ai.assessment.entity.RiasecDimension;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RiasecScoringEngineTest {

    private final RiasecScoringEngine engine = new RiasecScoringEngine();

    @Test
    void computesDeterministicNormalizedScoresAndHollandCode() {
        Map<RiasecDimension, Integer> raw = new EnumMap<>(RiasecDimension.class);
        raw.put(RiasecDimension.I, 46); // (46-10)/40*100 = 90.00
        raw.put(RiasecDimension.R, 42); // 80.00
        raw.put(RiasecDimension.C, 34); // 60.00
        raw.put(RiasecDimension.A, 22); // 30.00
        raw.put(RiasecDimension.S, 18); // 20.00
        raw.put(RiasecDimension.E, 10); // 0.00

        RiasecScoringEngine.ScoringResult result = engine.calculate(raw);

        assertThat(result.getHollandCode()).isEqualTo("IRC");
        assertThat(result.isTieBreakerApplied()).isFalse();
        assertThat(result.getNormalizedScores().get("I")).isEqualByComparingTo(new BigDecimal("90.00"));
        assertThat(result.getNormalizedScores().get("R")).isEqualByComparingTo(new BigDecimal("80.00"));
        assertThat(result.getNormalizedScores().get("C")).isEqualByComparingTo(new BigDecimal("60.00"));
        assertThat(result.getNormalizedScores().get("E")).isEqualByComparingTo(new BigDecimal("0.00"));
    }

    @Test
    void breaksTiesDeterministicallyUsingCanonicalRiasecOrder() {
        Map<RiasecDimension, Integer> raw = new EnumMap<>(RiasecDimension.class);
        raw.put(RiasecDimension.R, 30);
        raw.put(RiasecDimension.I, 30);
        raw.put(RiasecDimension.A, 30);
        raw.put(RiasecDimension.S, 30);
        raw.put(RiasecDimension.E, 20);
        raw.put(RiasecDimension.C, 10);

        RiasecScoringEngine.ScoringResult result = engine.calculate(raw);

        assertThat(result.getHollandCode()).isEqualTo("RIA");
        assertThat(result.isTieBreakerApplied()).isTrue();
    }
}
