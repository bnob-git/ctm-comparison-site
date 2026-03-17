package com.compare.service;

import com.compare.config.RankingConfig;
import com.compare.domain.QuoteResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExperimentalRankingServiceTest {

    private ExperimentalRankingService rankingService;

    @BeforeEach
    void setUp() {
        RankingConfig config = new RankingConfig();
        config.setPriceWeight(0.5);
        config.setRatingWeight(0.3);
        config.setFeatureWeight(0.2);
        rankingService = new ExperimentalRankingService(config);
    }

    @Test
    void rank_returnsEmptyForEmptyInput() {
        List<QuoteResult> results = rankingService.rank(new ArrayList<>());
        assertTrue(results.isEmpty());
    }

    @Test
    void rank_assignsScoresAndSortsDescending() {
        List<QuoteResult> results = createSampleResults();
        List<QuoteResult> ranked = rankingService.rank(results);

        for (int i = 0; i < ranked.size() - 1; i++) {
            assertTrue(ranked.get(i).getScore() >= ranked.get(i + 1).getScore());
        }
    }

    @Test
    void rank_marksBestPriceAndRecommended() {
        List<QuoteResult> results = createSampleResults();
        List<QuoteResult> ranked = rankingService.rank(results);

        long bestPriceCount = ranked.stream().filter(QuoteResult::getIsBestPrice).count();
        assertEquals(1, bestPriceCount);

        assertTrue(ranked.get(0).getIsRecommended());
    }

    @Test
    void rank_valueForMoneyFavorsHighRatingLowPrice() {
        QuoteResult goodValue = createResult(1L, "GoodValue", 300.0, 4.8, "F1,F2,F3");
        QuoteResult poorValue = createResult(2L, "PoorValue", 800.0, 3.0, "F1,F2,F3");

        List<QuoteResult> results = new ArrayList<>(List.of(goodValue, poorValue));
        List<QuoteResult> ranked = rankingService.rank(results);

        assertEquals("GoodValue", ranked.get(0).getProviderName(),
                "High-rating, low-price provider should rank first");
    }

    @Test
    void rank_singleResult() {
        QuoteResult r = createResult(1L, "Solo", 500.0, 4.0, "F1,F2");
        List<QuoteResult> ranked = rankingService.rank(new ArrayList<>(List.of(r)));

        assertEquals(1, ranked.size());
        assertTrue(ranked.get(0).getIsBestPrice());
        assertTrue(ranked.get(0).getIsRecommended());
    }

    @Test
    void calculateScore_includesValueForMoneyComponent() {
        QuoteResult r1 = createResult(1L, "Cheap", 200.0, 4.5, "F1");
        QuoteResult r2 = createResult(2L, "Expensive", 600.0, 4.5, "F1");

        List<QuoteResult> results = new ArrayList<>(List.of(r1, r2));
        List<QuoteResult> ranked = rankingService.rank(results);

        // Cheap provider with same rating should score higher due to value-for-money
        assertEquals("Cheap", ranked.get(0).getProviderName());
    }

    private List<QuoteResult> createSampleResults() {
        List<QuoteResult> results = new ArrayList<>();
        results.add(createResult(1L, "CheapCo", 400, 3.5, "F1,F2"));
        results.add(createResult(2L, "PremiumCo", 700, 4.8, "F1,F2,F3,F4,F5"));
        results.add(createResult(3L, "MidCo", 550, 4.0, "F1,F2,F3"));
        return results;
    }

    private QuoteResult createResult(Long id, String name, double price, double rating, String features) {
        QuoteResult r = new QuoteResult();
        r.setProviderId(id);
        r.setProviderName(name);
        r.setAnnualPrice(price);
        r.setMonthlyPrice(price / 12.0);
        r.setRating(rating);
        r.setFeatures(features);
        r.setCoverLevel("comprehensive");
        return r;
    }
}
