package com.compare.controller.api;

import com.compare.config.FeatureFlagConfig;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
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
    void getProviderLocations_returnsNotFound_whenMapDisabled() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(false);

        mockMvc.perform(get("/api/map/providers"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProviderLocations_returnsAllLocations_whenMapEnabled() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);
        when(providerService.getAllProviders()).thenReturn(List.of(new Provider()));

        ProviderLocationDto locDto = new ProviderLocationDto();
        locDto.setName("Prov1");
        locDto.setLatitude(51.5);
        locDto.setLongitude(-0.1);
        when(providerMapper.toLocationDtoList(anyList())).thenReturn(List.of(locDto));

        mockMvc.perform(get("/api/map/providers"))
                .andExpect(status().isOk());
    }

    @Test
    void getProviderLocations_filtersWithPostcodeAndRadius() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);
        when(providerService.getAllProviders()).thenReturn(List.of());

        ProviderLocationDto locDto = new ProviderLocationDto();
        locDto.setName("Prov1");
        locDto.setLatitude(51.5);
        locDto.setLongitude(-0.1);
        when(providerMapper.toLocationDtoList(anyList())).thenReturn(new java.util.ArrayList<>(List.of(locDto)));
        when(geocodingService.geocode("SW1A")).thenReturn(new GeoLocation(51.5, -0.13));

        mockMvc.perform(get("/api/map/providers")
                        .param("postcode", "SW1A")
                        .param("radius", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void getProviderLocations_postcodeWithNullGeocode() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);
        when(providerService.getAllProviders()).thenReturn(List.of());

        ProviderLocationDto locDto = new ProviderLocationDto();
        locDto.setName("Prov1");
        locDto.setLatitude(51.5);
        locDto.setLongitude(-0.1);
        when(providerMapper.toLocationDtoList(anyList())).thenReturn(new java.util.ArrayList<>(List.of(locDto)));
        when(geocodingService.geocode("INVALID")).thenReturn(null);

        mockMvc.perform(get("/api/map/providers")
                        .param("postcode", "INVALID")
                        .param("radius", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void geocodePostcode_returnsNotFound_whenMapDisabled() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(false);

        mockMvc.perform(get("/api/map/geocode").param("postcode", "SW1A"))
                .andExpect(status().isNotFound());
    }

    @Test
    void geocodePostcode_returnsBadRequest_whenBlankPostcode() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);

        mockMvc.perform(get("/api/map/geocode").param("postcode", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void geocodePostcode_returnsBadRequest_whenGeocodeReturnsNull() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);
        when(geocodingService.geocode("INVALID")).thenReturn(null);

        mockMvc.perform(get("/api/map/geocode").param("postcode", "INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void geocodePostcode_returnsOk_withValidPostcode() throws Exception {
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);
        when(geocodingService.geocode("SW1A")).thenReturn(new GeoLocation(51.5, -0.13));

        mockMvc.perform(get("/api/map/geocode").param("postcode", "SW1A"))
                .andExpect(status().isOk());
    }
}
