package com.compare.controller.web;

import com.compare.config.FeatureFlagConfig;
import com.compare.config.RankingConfig;
import com.compare.domain.Provider;
import com.compare.service.ProviderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProviderService providerService;

    @MockBean
    private FeatureFlagConfig featureFlagConfig;

    @MockBean
    private RankingConfig rankingConfig;

    @Test
    void adminPage_returnsAdminView() throws Exception {
        when(providerService.getAllProviders()).thenReturn(List.of(new Provider()));
        when(featureFlagConfig.isExperimentalRanking()).thenReturn(false);
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin"))
                .andExpect(model().attributeExists("providers", "experimentalRanking", "mapEnabled", "rankingConfig"));
    }

    @Test
    void toggleRanking_enabled_redirectsToAdmin() throws Exception {
        mockMvc.perform(post("/admin/toggle-ranking").param("enabled", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));

        verify(featureFlagConfig).setExperimentalRanking(true);
    }

    @Test
    void toggleRanking_disabled_redirectsToAdmin() throws Exception {
        mockMvc.perform(post("/admin/toggle-ranking").param("enabled", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));

        verify(featureFlagConfig).setExperimentalRanking(false);
    }

    @Test
    void toggleMap_enabled_redirectsToAdmin() throws Exception {
        mockMvc.perform(post("/admin/toggle-map").param("enabled", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));

        verify(featureFlagConfig).setMapEnabled(true);
    }

    @Test
    void toggleMap_disabled_redirectsToAdmin() throws Exception {
        mockMvc.perform(post("/admin/toggle-map").param("enabled", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));

        verify(featureFlagConfig).setMapEnabled(false);
    }
}
