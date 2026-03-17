package com.compare.controller.web;

import com.compare.config.FeatureFlagConfig;
import com.compare.domain.QuoteRequest;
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
import static org.mockito.Mockito.*;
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
    void showQuoteForm_returnsQuoteFormView() throws Exception {
        mockMvc.perform(get("/quote"))
                .andExpect(status().isOk())
                .andExpect(view().name("quote-form"))
                .andExpect(model().attributeExists("quoteRequest"));
    }

    @Test
    void submitQuote_validRequest_returnsResultsView() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(false);
        when(quoteMapper.toQuoteRequest(any())).thenReturn(
                new QuoteRequest(30, 15000, "SW1A 1AA", 10000, 0, "comprehensive"));

        QuoteResult result = new QuoteResult();
        result.setProviderId(1L);
        result.setProviderName("TestProvider");
        result.setAnnualPrice(500.0);
        when(quoteService.getQuotes(any())).thenReturn(List.of(result));

        mockMvc.perform(post("/quote")
                        .param("driverAge", "30")
                        .param("carValue", "15000")
                        .param("postcode", "SW1A 1AA")
                        .param("annualMileage", "10000")
                        .param("claimsInLastFiveYears", "0")
                        .param("coverLevel", "comprehensive"))
                .andExpect(status().isOk())
                .andExpect(view().name("results"))
                .andExpect(model().attributeExists("results"))
                .andExpect(model().attributeExists("totalResults"))
                .andExpect(model().attribute("mapEnabled", false));
    }

    @Test
    void submitQuote_withMapEnabled_addsGeoAttributes() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);
        when(quoteMapper.toQuoteRequest(any())).thenReturn(
                new QuoteRequest(30, 15000, "SW1A 1AA", 10000, 0, "comprehensive"));
        when(quoteService.getQuotes(any())).thenReturn(List.of(new QuoteResult()));
        when(geocodingService.geocode("SW1A 1AA")).thenReturn(new GeoLocation(51.4613, -0.1685));

        mockMvc.perform(post("/quote")
                        .param("driverAge", "30")
                        .param("carValue", "15000")
                        .param("postcode", "SW1A 1AA")
                        .param("annualMileage", "10000")
                        .param("claimsInLastFiveYears", "0")
                        .param("coverLevel", "comprehensive"))
                .andExpect(status().isOk())
                .andExpect(view().name("results"))
                .andExpect(model().attribute("mapEnabled", true))
                .andExpect(model().attribute("userLat", 51.4613))
                .andExpect(model().attribute("userLng", -0.1685));
    }

    @Test
    void submitQuote_withMapEnabledButNullGeocode_noGeoAttributes() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);
        when(quoteMapper.toQuoteRequest(any())).thenReturn(
                new QuoteRequest(30, 15000, "XX1 1XX", 10000, 0, "comprehensive"));
        when(quoteService.getQuotes(any())).thenReturn(List.of(new QuoteResult()));
        when(geocodingService.geocode("XX1 1XX")).thenReturn(null);

        mockMvc.perform(post("/quote")
                        .param("driverAge", "30")
                        .param("carValue", "15000")
                        .param("postcode", "XX1 1XX")
                        .param("annualMileage", "10000")
                        .param("claimsInLastFiveYears", "0")
                        .param("coverLevel", "comprehensive"))
                .andExpect(status().isOk())
                .andExpect(view().name("results"))
                .andExpect(model().attributeDoesNotExist("userLat"))
                .andExpect(model().attributeDoesNotExist("userLng"));
    }

    @Test
    void submitQuote_invalidInput_returnsQuoteForm() throws Exception {
        mockMvc.perform(post("/quote")
                        .param("driverAge", "10")
                        .param("carValue", "15000")
                        .param("postcode", "SW1A 1AA")
                        .param("annualMileage", "10000")
                        .param("claimsInLastFiveYears", "0")
                        .param("coverLevel", "comprehensive"))
                .andExpect(status().isOk())
                .andExpect(view().name("quote-form"));
    }

    @Test
    void showApplicationPlaceholder_returnsView() throws Exception {
        mockMvc.perform(get("/apply"))
                .andExpect(status().isOk())
                .andExpect(view().name("application-placeholder"));
    }
}
