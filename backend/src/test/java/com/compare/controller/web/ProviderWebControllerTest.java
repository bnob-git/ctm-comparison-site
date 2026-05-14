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
    void providerDetail_returnsDetailView_whenProviderExists() throws Exception {
        Provider provider = new Provider();
        provider.setName("TestProvider");
        when(providerService.getProviderById(1L)).thenReturn(Optional.of(provider));
        when(featureFlagConfig.isMapEnabled()).thenReturn(true);

        mockMvc.perform(get("/provider/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("provider-detail"))
                .andExpect(model().attributeExists("provider", "mapEnabled"));
    }

    @Test
    void providerDetail_redirectsHome_whenProviderNotFound() throws Exception {
        when(providerService.getProviderById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/provider/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }
}
