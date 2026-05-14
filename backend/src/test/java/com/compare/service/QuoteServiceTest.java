package com.compare.service;

import com.compare.config.FeatureFlagConfig;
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
import static org.mockito.ArgumentMatchers.anyList;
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

    @Mock
    private FeatureFlagConfig featureFlagConfig;

    private QuoteService quoteService;

    @BeforeEach
    void setUp() {
        quoteService = new QuoteService(providerService, pricingEngine,
                defaultRankingService, experimentalRankingService, featureFlagConfig);
    }

    @Test
    void getQuotes_usesDefaultRanking_whenExperimentalDisabled() {
        QuoteRequest request = new QuoteRequest();
        request.setDriverAge(30);
        request.setCarValue(15000);
        request.setAnnualMileage(10000);
        request.setClaimsInLastFiveYears(0);
        request.setCoverLevel("comprehensive");
        request.setPostcode("SW1A");

        Provider provider = new Provider();
        provider.setName("TestProvider");
        List<Provider> providers = List.of(provider);

        QuoteResult result = new QuoteResult();
        result.setProviderName("TestProvider");
        result.setAnnualPrice(500.0);
        List<QuoteResult> results = List.of(result);

        when(providerService.getAllProviders()).thenReturn(providers);
        when(pricingEngine.calculateQuotes(any(), anyList())).thenReturn(results);
        when(featureFlagConfig.isExperimentalRanking()).thenReturn(false);
        when(defaultRankingService.rank(anyList())).thenReturn(results);

        List<QuoteResult> output = quoteService.getQuotes(request);

        assertNotNull(output);
        assertEquals(1, output.size());
        verify(defaultRankingService).rank(anyList());
        verify(experimentalRankingService, never()).rank(anyList());
    }

    @Test
    void getQuotes_usesExperimentalRanking_whenEnabled() {
        QuoteRequest request = new QuoteRequest();
        request.setDriverAge(25);
        request.setCarValue(20000);
        request.setAnnualMileage(8000);
        request.setClaimsInLastFiveYears(1);
        request.setCoverLevel("third_party");
        request.setPostcode("M1");

        when(providerService.getAllProviders()).thenReturn(List.of());
        when(pricingEngine.calculateQuotes(any(), anyList())).thenReturn(List.of());
        when(featureFlagConfig.isExperimentalRanking()).thenReturn(true);
        when(experimentalRankingService.rank(anyList())).thenReturn(List.of());

        List<QuoteResult> output = quoteService.getQuotes(request);

        assertNotNull(output);
        verify(experimentalRankingService).rank(anyList());
        verify(defaultRankingService, never()).rank(anyList());
    }
}
