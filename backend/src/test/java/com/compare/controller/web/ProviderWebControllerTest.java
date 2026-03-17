package com.compare.controller.web;

import com.compare.config.FeatureFlagConfig;
import com.compare.domain.Provider;
import com.compare.service.ProviderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProviderWebController.class)
class ProviderWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProviderService providerService;

    @MockBean
    private FeatureFlagConfig featureFlagConfig;

    @Test
    void providerDetail_found_returnsDetailView() throws Exception {
        Provider p = new Provider();
        p.setId(1L);
        p.setName("TestProvider");
        p.setBaseRate(300.0);
        p.setRiskMultiplier(1.0);
        p.setFixedFee(30.0);
        p.setRating(4.5);

        when(providerService.getProviderById(1L)).thenReturn(Optional.of(p));
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);

        mockMvc.perform(get("/provider/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("provider-detail"))
                .andExpect(model().attributeExists("provider"))
                .andExpect(model().attribute("mapEnabled", true));
    }

    @Test
    void providerDetail_notFound_redirectsToHome() throws Exception {
        when(providerService.getProviderById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/provider/999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void providerDetail_mapDisabled_setsAttribute() throws Exception {
        Provider p = new Provider();
        p.setId(1L);
        p.setName("TestProvider");
        p.setBaseRate(300.0);
        p.setRiskMultiplier(1.0);
        p.setFixedFee(30.0);
        p.setRating(4.5);

        when(providerService.getProviderById(1L)).thenReturn(Optional.of(p));
        when(featureFlagConfig.isMapEnabled()).thenReturn(false);

        mockMvc.perform(get("/provider/1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("mapEnabled", false));
    }
}
