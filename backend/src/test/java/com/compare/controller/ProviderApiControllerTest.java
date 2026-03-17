package com.compare.controller;

import com.compare.controller.api.ProviderApiController;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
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
    void listProviders_returnsOkWithProviders() throws Exception {
        Provider p = new Provider();
        p.setId(1L);
        p.setName("TestProvider");

        ProviderDto dto = new ProviderDto();
        dto.setId(1L);
        dto.setName("TestProvider");

        when(providerService.getAllProviders()).thenReturn(List.of(p));
        when(providerMapper.toDtoList(any())).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/providers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("TestProvider"));
    }

    @Test
    void listProviders_returnsEmptyList() throws Exception {
        when(providerService.getAllProviders()).thenReturn(List.of());
        when(providerMapper.toDtoList(any())).thenReturn(List.of());

        mockMvc.perform(get("/api/providers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getProvider_found_returnsOk() throws Exception {
        Provider p = new Provider();
        p.setId(1L);
        p.setName("TestProvider");

        ProviderDto dto = new ProviderDto();
        dto.setId(1L);
        dto.setName("TestProvider");

        when(providerService.getProviderById(1L)).thenReturn(Optional.of(p));
        when(providerMapper.toDto(any())).thenReturn(dto);

        mockMvc.perform(get("/api/providers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("TestProvider"));
    }

    @Test
    void getProvider_notFound_returns404() throws Exception {
        when(providerService.getProviderById(anyLong())).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/providers/999"))
                .andExpect(status().isNotFound());
    }
}
