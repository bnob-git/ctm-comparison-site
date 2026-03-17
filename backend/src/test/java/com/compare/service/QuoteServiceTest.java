package com.compare.service;

import com.compare.config.FeatureFlagConfig;
import com.compare.domain.CoverageOption;
import com.compare.domain.Provider;
import com.compare.domain.QuoteRequest;
import com.compare.domain.QuoteResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuoteServiceTest {

    @Mock
    private ProviderService providerService;

    @Mock
    private PricingEngine pricingEngine;

    @Mock
    private RankingService defaultRankingService;

    @Mock
    private RankingService experimentalRankingService;

    private FeatureFlagConfig featureFlagConfig;

    private QuoteService quoteService;

    @BeforeEach
    void setUp() {
        featureFlagConfig = new FeatureFlagConfig();
        quoteService = new QuoteService(providerService, pricingEngine,
                defaultRankingService, experimentalRankingService, featureFlagConfig);
    }

    @Test
    void getQuotes_usesDefaultRankingWhenExperimentalDisabled() {
        featureFlagConfig.setExperimentalRanking(false);

        List<Provider> providers = List.of(createProvider());
        List<QuoteResult> pricedResults = List.of(createQuoteResult());
        List<QuoteResult> rankedResults = List.of(createQuoteResult());

        when(providerService.getAllProviders()).thenReturn(providers);
        when(pricingEngine.calculateQuotes(any(), any())).thenReturn(pricedResults);
        when(defaultRankingService.rank(any())).thenReturn(rankedResults);

        List<QuoteResult> results = quoteService.getQuotes(createQuoteRequest());

        assertNotNull(results);
        assertEquals(1, results.size());
        verify(defaultRankingService).rank(any());
        verify(experimentalRankingService, never()).rank(any());
    }

    @Test
    void getQuotes_usesExperimentalRankingWhenEnabled() {
        featureFlagConfig.setExperimentalRanking(true);

        List<Provider> providers = List.of(createProvider());
        List<QuoteResult> pricedResults = List.of(createQuoteResult());
        List<QuoteResult> rankedResults = List.of(createQuoteResult());

        when(providerService.getAllProviders()).thenReturn(providers);
        when(pricingEngine.calculateQuotes(any(), any())).thenReturn(pricedResults);
        when(experimentalRankingService.rank(any())).thenReturn(rankedResults);

        List<QuoteResult> results = quoteService.getQuotes(createQuoteRequest());

        assertNotNull(results);
        verify(experimentalRankingService).rank(any());
        verify(defaultRankingService, never()).rank(any());
    }

    @Test
    void getQuotes_returnsEmptyWhenNoProviders() {
        when(providerService.getAllProviders()).thenReturn(List.of());
        when(pricingEngine.calculateQuotes(any(), any())).thenReturn(List.of());
        when(defaultRankingService.rank(any())).thenReturn(List.of());

        List<QuoteResult> results = quoteService.getQuotes(createQuoteRequest());

        assertTrue(results.isEmpty());
    }

    private Provider createProvider() {
        Provider p = new Provider("TestProvider", 300, 1.0, 30, 4.0,
                "Feature1", "Excl1", "Assume1");
        p.setId(1L);
        p.addCoverageOption(new CoverageOption("comprehensive", 1.5, "Full"));
        return p;
    }

    private QuoteResult createQuoteResult() {
        QuoteResult r = new QuoteResult();
        r.setProviderId(1L);
        r.setProviderName("TestProvider");
        r.setAnnualPrice(500.0);
        r.setMonthlyPrice(43.75);
        r.setRating(4.0);
        return r;
    }

    private QuoteRequest createQuoteRequest() {
        return new QuoteRequest(30, 15000, "SW1A 1AA", 10000, 0, "comprehensive");
    }
}
