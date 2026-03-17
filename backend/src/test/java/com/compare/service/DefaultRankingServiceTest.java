package com.compare.service;

import com.compare.config.RankingConfig;
import com.compare.domain.QuoteResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DefaultRankingServiceTest {

    private DefaultRankingService rankingService;

    @BeforeEach
    void setUp() {
        RankingConfig config = new RankingConfig();
        config.setPriceWeight(0.5);
        config.setRatingWeight(0.3);
        config.setFeatureWeight(0.2);
        rankingService = new DefaultRankingService(config);
    }

    @Test
    void shouldReturnEmptyListForEmptyInput() {
        List<QuoteResult> results = rankingService.rank(new ArrayList<>());
        assertTrue(results.isEmpty());
    }

    @Test
    void shouldMarkCheapestAsBestPrice() {
        List<QuoteResult> results = createSampleResults();
        List<QuoteResult> ranked = rankingService.rank(results);

        long bestPriceCount = ranked.stream().filter(QuoteResult::getIsBestPrice).count();
        assertEquals(1, bestPriceCount, "Exactly one result should be marked as best price");

        QuoteResult bestPrice = ranked.stream().filter(QuoteResult::getIsBestPrice).findFirst().orElseThrow();
        double minPrice = ranked.stream().mapToDouble(QuoteResult::getAnnualPrice).min().orElse(0);
        assertEquals(minPrice, bestPrice.getAnnualPrice(), "Best price should be the cheapest");
    }

    @Test
    void shouldMarkFirstRankedAsRecommended() {
        List<QuoteResult> results = createSampleResults();
        List<QuoteResult> ranked = rankingService.rank(results);

        assertTrue(ranked.get(0).getIsRecommended(), "First result should be recommended");
        long recommendedCount = ranked.stream().filter(QuoteResult::getIsRecommended).count();
        assertEquals(1, recommendedCount, "Exactly one result should be recommended");
    }

    @Test
    void shouldAssignScores() {
        List<QuoteResult> results = createSampleResults();
        List<QuoteResult> ranked = rankingService.rank(results);

        for (QuoteResult r : ranked) {
            assertTrue(r.getScore() >= 0 && r.getScore() <= 1.0,
                    "Score should be between 0 and 1: " + r.getScore());
        }
    }

    @Test
    void shouldSortByScoreDescending() {
        List<QuoteResult> results = createSampleResults();
        List<QuoteResult> ranked = rankingService.rank(results);

        for (int i = 0; i < ranked.size() - 1; i++) {
            assertTrue(ranked.get(i).getScore() >= ranked.get(i + 1).getScore(),
                    "Results should be sorted by score descending");
        }
    }

    @Test
    void shouldHandleSingleResult() {
        QuoteResult result = new QuoteResult(1L, "Solo", 0, 500, 4.0,
                "Feature1,Feature2", null, null, null, null);

        List<QuoteResult> ranked = rankingService.rank(new ArrayList<>(List.of(result)));

        assertEquals(1, ranked.size());
        assertTrue(ranked.get(0).getIsBestPrice());
        assertTrue(ranked.get(0).getIsRecommended());
    }

    private List<QuoteResult> createSampleResults() {
        List<QuoteResult> results = new ArrayList<>();

        results.add(new QuoteResult(1L, "CheapCo", 35, 400, 3.5,
                "Feature1,Feature2", null, null, null, null));

        results.add(new QuoteResult(2L, "PremiumCo", 61.25, 700, 4.8,
                "Feature1,Feature2,Feature3,Feature4,Feature5", null, null, null, null));

        results.add(new QuoteResult(3L, "MidCo", 48.13, 550, 4.0,
                "Feature1,Feature2,Feature3", null, null, null, null));

        return results;
    }
}
