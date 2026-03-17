package com.compare.service;

import com.compare.domain.Provider;
import com.compare.repository.ProviderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderServiceTest {

    @Mock
    private ProviderRepository providerRepository;

    private ProviderService providerService;

    @BeforeEach
    void setUp() {
        providerService = new ProviderService(providerRepository);
    }

    @Test
    void getAllProviders_returnsList() {
        Provider p1 = new Provider();
        p1.setId(1L);
        p1.setName("Provider1");

        Provider p2 = new Provider();
        p2.setId(2L);
        p2.setName("Provider2");

        when(providerRepository.findAll()).thenReturn(List.of(p1, p2));

        List<Provider> result = providerService.getAllProviders();

        assertEquals(2, result.size());
        verify(providerRepository).findAll();
    }

    @Test
    void getAllProviders_returnsEmptyList() {
        when(providerRepository.findAll()).thenReturn(List.of());

        List<Provider> result = providerService.getAllProviders();

        assertTrue(result.isEmpty());
    }

    @Test
    void getProviderById_found() {
        Provider p = new Provider();
        p.setId(1L);
        p.setName("TestProvider");

        when(providerRepository.findById(1L)).thenReturn(Optional.of(p));

        Optional<Provider> result = providerService.getProviderById(1L);

        assertTrue(result.isPresent());
        assertEquals("TestProvider", result.get().getName());
    }

    @Test
    void getProviderById_notFound() {
        when(providerRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Provider> result = providerService.getProviderById(999L);

        assertFalse(result.isPresent());
    }
}
