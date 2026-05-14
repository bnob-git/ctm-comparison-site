package com.compare.controller.api;

import com.compare.domain.Provider;
import com.compare.dto.ProviderDto;
import com.compare.mapper.ProviderMapper;
import com.compare.service.ProviderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProviderApiController.class)
class ProviderApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProviderService providerService;

    @MockBean
    private ProviderMapper providerMapper;

    @Test
    void listProviders_returnsOk() throws Exception {
        ProviderDto dto = new ProviderDto();
        dto.setName("TestProvider");
        when(providerService.getAllProviders()).thenReturn(List.of(new Provider()));
        when(providerMapper.toDtoList(List.of(new Provider()))).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/providers"))
                .andExpect(status().isOk());
    }

    @Test
    void getProvider_returnsOk_whenFound() throws Exception {
        Provider provider = new Provider();
        provider.setName("TestProv");
        ProviderDto dto = new ProviderDto();
        dto.setName("TestProv");

        when(providerService.getProviderById(1L)).thenReturn(Optional.of(provider));
        when(providerMapper.toDto(provider)).thenReturn(dto);

        mockMvc.perform(get("/api/providers/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getProvider_returnsNotFound_whenMissing() throws Exception {
        when(providerService.getProviderById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/providers/99"))
                .andExpect(status().isNotFound());
    }
}
