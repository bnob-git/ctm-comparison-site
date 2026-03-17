package com.compare.controller;

import com.compare.config.FeatureFlagConfig;
import com.compare.controller.api.MapApiController;
import com.compare.domain.Provider;
import com.compare.dto.ProviderLocationDto;
import com.compare.mapper.ProviderMapper;
import com.compare.service.GeocodingService;
import com.compare.service.GeocodingService.GeoLocation;
import com.compare.service.ProviderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MapApiController.class)
class MapApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProviderService providerService;

    @MockBean
    private ProviderMapper providerMapper;

    @MockBean
    private GeocodingService geocodingService;

    @MockBean
    private FeatureFlagConfig featureFlagConfig;

    @Test
    void getProviderLocations_mapDisabled_returns404() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(false);

        mockMvc.perform(get("/api/map/providers"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProviderLocations_mapEnabled_returnsLocations() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);

        ProviderLocationDto loc = new ProviderLocationDto();
        loc.setId(1L);
        loc.setName("TestProvider");
        loc.setLatitude(51.5);
        loc.setLongitude(-0.1);

        when(providerService.getAllProviders()).thenReturn(List.of(new Provider()));
        when(providerMapper.toLocationDtoList(any())).thenReturn(List.of(loc));

        mockMvc.perform(get("/api/map/providers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("TestProvider"));
    }

    @Test
    void getProviderLocations_withPostcodeAndRadius_filtersResults() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);

        ProviderLocationDto nearLoc = new ProviderLocationDto();
        nearLoc.setId(1L);
        nearLoc.setName("NearProvider");
        nearLoc.setLatitude(51.51);
        nearLoc.setLongitude(-0.12);

        ProviderLocationDto farLoc = new ProviderLocationDto();
        farLoc.setId(2L);
        farLoc.setName("FarProvider");
        farLoc.setLatitude(53.48);
        farLoc.setLongitude(-2.24);

        when(providerService.getAllProviders()).thenReturn(List.of());
        when(providerMapper.toLocationDtoList(any())).thenReturn(
                new ArrayList<>(List.of(nearLoc, farLoc)));
        when(geocodingService.geocode("SW1A 1AA")).thenReturn(new GeoLocation(51.5074, -0.1278));

        mockMvc.perform(get("/api/map/providers")
                        .param("postcode", "SW1A 1AA")
                        .param("radius", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("NearProvider"));
    }

    @Test
    void getProviderLocations_withPostcodeButNullGeocode_returnsAll() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);

        ProviderLocationDto loc = new ProviderLocationDto();
        loc.setId(1L);
        loc.setName("Provider1");
        loc.setLatitude(51.5);
        loc.setLongitude(-0.1);

        when(providerService.getAllProviders()).thenReturn(List.of());
        when(providerMapper.toLocationDtoList(any())).thenReturn(new ArrayList<>(List.of(loc)));
        when(geocodingService.geocode(anyString())).thenReturn(null);

        mockMvc.perform(get("/api/map/providers")
                        .param("postcode", "XX1 1XX")
                        .param("radius", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Provider1"));
    }

    @Test
    void geocodePostcode_mapDisabled_returns404() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(false);

        mockMvc.perform(get("/api/map/geocode").param("postcode", "SW1A 1AA"))
                .andExpect(status().isNotFound());
    }

    @Test
    void geocodePostcode_validPostcode_returnsCoords() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);
        when(geocodingService.geocode("SW1A 1AA")).thenReturn(new GeoLocation(51.4613, -0.1685));

        mockMvc.perform(get("/api/map/geocode").param("postcode", "SW1A 1AA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.latitude").value(51.4613))
                .andExpect(jsonPath("$.longitude").value(-0.1685));
    }

    @Test
    void geocodePostcode_emptyPostcode_returnsBadRequest() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);

        mockMvc.perform(get("/api/map/geocode").param("postcode", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Postcode is required"));
    }

    @Test
    void geocodePostcode_nullGeocode_returnsBadRequest() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);
        when(geocodingService.geocode(anyString())).thenReturn(null);

        mockMvc.perform(get("/api/map/geocode").param("postcode", "   "))
                .andExpect(status().isBadRequest());
    }
}
