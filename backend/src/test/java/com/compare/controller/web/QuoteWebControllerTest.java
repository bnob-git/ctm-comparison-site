package com.compare.controller.web;

import com.compare.config.FeatureFlagConfig;
import com.compare.domain.QuoteResult;
import com.compare.mapper.QuoteMapper;
import com.compare.service.GeocodingService;
import com.compare.service.GeocodingService.GeoLocation;
import com.compare.service.QuoteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(QuoteWebController.class)
class QuoteWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private QuoteService quoteService;

    @MockBean
    private QuoteMapper quoteMapper;

    @MockBean
    private GeocodingService geocodingService;

    @MockBean
    private FeatureFlagConfig featureFlagConfig;

    @Test
    void showQuoteForm_returnsFormView() throws Exception {
        mockMvc.perform(get("/quote"))
                .andExpect(status().isOk())
                .andExpect(view().name("quote-form"))
                .andExpect(model().attributeExists("quoteRequest"));
    }

    @Test
    void submitQuote_withValidData_returnsResults() throws Exception {
        QuoteResult result = new QuoteResult();
        result.setProviderName("TestProvider");
        result.setAnnualPrice(500.0);
        result.setRating(4.5);

        when(quoteMapper.toQuoteRequest(any())).thenReturn(new com.compare.domain.QuoteRequest());
        when(quoteService.getQuotes(any())).thenReturn(List.of(result));
        when(featureFlagConfig.isMapEnabled()).thenReturn(false);

        mockMvc.perform(post("/quote")
                        .param("driverAge", "30")
                        .param("carValue", "15000")
                        .param("annualMileage", "10000")
                        .param("claimsInLastFiveYears", "0")
                        .param("coverLevel", "comprehensive")
                        .param("postcode", "SW1A 1AA"))
                .andExpect(status().isOk())
                .andExpect(view().name("results"))
                .andExpect(model().attributeExists("results", "totalResults"));
    }

    @Test
    void submitQuote_withValidData_andMapEnabled() throws Exception {
        QuoteResult result = new QuoteResult();
        result.setProviderName("TestProvider");
        result.setAnnualPrice(500.0);

        when(quoteMapper.toQuoteRequest(any())).thenReturn(new com.compare.domain.QuoteRequest());
        when(quoteService.getQuotes(any())).thenReturn(List.of(result));
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);
        when(geocodingService.geocode("SW1A 1AA")).thenReturn(new GeoLocation(51.5, -0.13));

        mockMvc.perform(post("/quote")
                        .param("driverAge", "30")
                        .param("carValue", "15000")
                        .param("annualMileage", "10000")
                        .param("claimsInLastFiveYears", "0")
                        .param("coverLevel", "comprehensive")
                        .param("postcode", "SW1A 1AA"))
                .andExpect(status().isOk())
                .andExpect(view().name("results"))
                .andExpect(model().attributeExists("userLat", "userLng"));
    }

    @Test
    void submitQuote_mapEnabled_nullGeocode() throws Exception {
        when(quoteMapper.toQuoteRequest(any())).thenReturn(new com.compare.domain.QuoteRequest());
        when(quoteService.getQuotes(any())).thenReturn(List.of());
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);
        when(geocodingService.geocode("EC1A 1BB")).thenReturn(null);

        mockMvc.perform(post("/quote")
                        .param("driverAge", "30")
                        .param("carValue", "15000")
                        .param("annualMileage", "10000")
                        .param("claimsInLastFiveYears", "0")
                        .param("coverLevel", "comprehensive")
                        .param("postcode", "EC1A 1BB"))
                .andExpect(status().isOk())
                .andExpect(view().name("results"))
                .andExpect(model().attributeDoesNotExist("userLat"));
    }

    @Test
    void showApplicationPlaceholder_returnsPlaceholderView() throws Exception {
        mockMvc.perform(get("/apply"))
                .andExpect(status().isOk())
                .andExpect(view().name("application-placeholder"));
    }
}
