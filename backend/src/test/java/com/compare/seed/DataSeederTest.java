package com.compare.seed;

import com.compare.domain.Provider;
import com.compare.repository.ProviderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    @Mock
    private ProviderRepository providerRepository;

    private DataSeeder dataSeeder;

    @BeforeEach
    void setUp() {
        dataSeeder = new DataSeeder(providerRepository, new ObjectMapper());
    }

    @Test
    void run_skipsWhenProvidersAlreadyExist() throws Exception {
        when(providerRepository.count()).thenReturn(8L);

        dataSeeder.run();

        verify(providerRepository, never()).save(any());
    }

    @Test
    void run_seedsProvidersWhenEmpty() throws Exception {
        when(providerRepository.count()).thenReturn(0L);
        when(providerRepository.save(any(Provider.class))).thenAnswer(invocation -> invocation.getArgument(0));

        dataSeeder.run();

        ArgumentCaptor<Provider> captor = ArgumentCaptor.forClass(Provider.class);
        verify(providerRepository, atLeast(1)).save(captor.capture());

        // Verify providers were seeded
        assertFalse(captor.getAllValues().isEmpty());
        // Check that at least one provider has a name
        assertTrue(captor.getAllValues().stream().anyMatch(p -> p.getName() != null && !p.getName().isEmpty()));
    }

    @Test
    void run_seedsProvidersWithCoverageOptions() throws Exception {
        when(providerRepository.count()).thenReturn(0L);
        when(providerRepository.save(any(Provider.class))).thenAnswer(invocation -> invocation.getArgument(0));

        dataSeeder.run();

        ArgumentCaptor<Provider> captor = ArgumentCaptor.forClass(Provider.class);
        verify(providerRepository, atLeast(1)).save(captor.capture());

        // Check that providers have coverage options
        assertTrue(captor.getAllValues().stream()
                .anyMatch(p -> !p.getCoverageOptions().isEmpty()));
    }

    @Test
    void run_seedsProvidersWithCoordinates() throws Exception {
        when(providerRepository.count()).thenReturn(0L);
        when(providerRepository.save(any(Provider.class))).thenAnswer(invocation -> invocation.getArgument(0));

        dataSeeder.run();

        ArgumentCaptor<Provider> captor = ArgumentCaptor.forClass(Provider.class);
        verify(providerRepository, atLeast(1)).save(captor.capture());

        // Check that some providers have coordinates
        assertTrue(captor.getAllValues().stream()
                .anyMatch(p -> p.getLatitude() != null && p.getLongitude() != null));
    }
}
