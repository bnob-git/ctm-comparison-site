package com.compare.seed;

import com.compare.domain.Provider;
import com.compare.repository.ProviderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class DataSeederTest {

    @Autowired
    private ProviderRepository providerRepository;

    @Test
    void dataSeeder_seedsProviders_onStartup() {
        List<Provider> providers = providerRepository.findAll();
        assertFalse(providers.isEmpty());

        Provider first = providers.get(0);
        assertNotNull(first.getName());
        assertTrue(first.getBaseRate() > 0);
        assertTrue(first.getRating() > 0);
    }

    @Test
    void dataSeeder_seedsProviders_withCoverageOptions() {
        List<Provider> providers = providerRepository.findAll();
        boolean hasCoverageOptions = providers.stream()
                .anyMatch(p -> p.getCoverageOptions() != null && !p.getCoverageOptions().isEmpty());
        assertTrue(hasCoverageOptions);
    }

    @Test
    void dataSeeder_seedsProviders_withLocationData() {
        List<Provider> providers = providerRepository.findAll();
        boolean hasLocation = providers.stream()
                .anyMatch(p -> p.getLatitude() != null && p.getLongitude() != null);
        assertTrue(hasLocation);
    }
}
