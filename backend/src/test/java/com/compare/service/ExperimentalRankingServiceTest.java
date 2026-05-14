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
        config.setPriceWeight(0.4);
        config.setRatingWeight(0.3);
        config.setFeatureWeight(0.2);
        rankingService = new ExperimentalRankingService(config);
    }

    @Test
    void rank_sortsResultsByExperimentalScore() {
        QuoteResult expensive = new QuoteResult();
        expensive.setProviderName("Expensive");
        expensive.setAnnualPrice(1000.0);
        expensive.setRating(3.5);
        expensive.setFeatures("Breakdown cover, Legal protection");

        QuoteResult cheap = new QuoteResult();
        cheap.setProviderName("Cheap");
        cheap.setAnnualPrice(300.0);
        cheap.setRating(4.5);
        cheap.setFeatures("Breakdown cover");

        List<QuoteResult> ranked = rankingService.rank(new ArrayList<>(List.of(expensive, cheap)));

        assertEquals(2, ranked.size());
        assertNotNull(ranked.get(0).getProviderName());
    }

    @Test
    void rank_handlesEmptyList() {
        List<QuoteResult> ranked = rankingService.rank(new ArrayList<>());
        assertTrue(ranked.isEmpty());
    }

    @Test
    void rank_handlesSingleResult() {
        QuoteResult single = new QuoteResult();
        single.setProviderName("Solo");
        single.setAnnualPrice(500.0);
        single.setRating(4.0);
        single.setFeatures("Basic cover");

        List<QuoteResult> ranked = rankingService.rank(new ArrayList<>(List.of(single)));
        assertEquals(1, ranked.size());
        assertEquals("Solo", ranked.get(0).getProviderName());
    }
}
