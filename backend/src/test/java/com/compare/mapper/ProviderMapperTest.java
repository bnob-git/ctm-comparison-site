package com.compare.mapper;

import com.compare.domain.CoverageOption;
import com.compare.domain.Provider;
import com.compare.dto.CoverageOptionDto;
import com.compare.dto.ProviderDto;
import com.compare.dto.ProviderLocationDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProviderMapperTest {

    private final ProviderMapper mapper = new ProviderMapper();

    private Provider createProvider(Long id, String name, Double lat, Double lng) {
        Provider p = new Provider();
        p.setId(id);
        p.setName(name);
        p.setBaseRate(300.0);
        p.setRiskMultiplier(1.0);
        p.setFixedFee(40.0);
        p.setRating(4.5);
        p.setFeatures("Feature1,Feature2");
        p.setExclusions("Excl1");
        p.setAssumptions("Assume1");
        p.setLatitude(lat);
        p.setLongitude(lng);
        return p;
    }

    @Test
    void toDto_mapsAllFields() {
        Provider p = createProvider(1L, "TestProvider", 51.5, -0.1);

        CoverageOption co = new CoverageOption();
        co.setId(10L);
        co.setCoverLevel("comprehensive");
        co.setCoverMultiplier(1.5);
        co.setDescription("Full cover");
        p.addCoverageOption(co);

        ProviderDto dto = mapper.toDto(p);

        assertEquals(1L, dto.id());
        assertEquals("TestProvider", dto.name());
        assertEquals(300.0, dto.baseRate());
        assertEquals(1.0, dto.riskMultiplier());
        assertEquals(40.0, dto.fixedFee());
        assertEquals(4.5, dto.rating());
        assertEquals("Feature1,Feature2", dto.features());
        assertEquals("Excl1", dto.exclusions());
        assertEquals("Assume1", dto.assumptions());
        assertEquals(51.5, dto.latitude());
        assertEquals(-0.1, dto.longitude());
        assertEquals(1, dto.coverageOptions().size());

        CoverageOptionDto coDto = dto.coverageOptions().get(0);
        assertEquals(10L, coDto.id());
        assertEquals("comprehensive", coDto.coverLevel());
        assertEquals(1.5, coDto.coverMultiplier());
        assertEquals("Full cover", coDto.description());
    }

    @Test
    void toDto_nullSafe() {
        Provider p = new Provider();
        p.setId(1L);
        p.setName("Minimal");

        ProviderDto dto = mapper.toDto(p);

        assertEquals(1L, dto.id());
        assertEquals("Minimal", dto.name());
        assertNull(dto.features());
        assertNull(dto.latitude());
        assertNull(dto.longitude());
        assertNotNull(dto.coverageOptions());
        assertTrue(dto.coverageOptions().isEmpty());
    }

    @Test
    void toDtoList_convertsAll() {
        List<Provider> providers = List.of(
                createProvider(1L, "A", 51.0, -0.1),
                createProvider(2L, "B", 52.0, -1.0));

        List<ProviderDto> dtos = mapper.toDtoList(providers);

        assertEquals(2, dtos.size());
        assertEquals("A", dtos.get(0).name());
        assertEquals("B", dtos.get(1).name());
    }

    @Test
    void toLocationDtoList_filtersNullLatLng() {
        List<Provider> providers = List.of(
                createProvider(1L, "WithCoords", 51.0, -0.1),
                createProvider(2L, "NoLat", null, -0.1),
                createProvider(3L, "NoLng", 51.0, null),
                createProvider(4L, "NoBoth", null, null));

        List<ProviderLocationDto> locations = mapper.toLocationDtoList(providers);

        assertEquals(1, locations.size());
        assertEquals("WithCoords", locations.get(0).name());
        assertEquals(51.0, locations.get(0).latitude());
        assertEquals(-0.1, locations.get(0).longitude());
    }

    @Test
    void toLocationDto_mapsFields() {
        Provider p = createProvider(5L, "MapProvider", 53.5, -2.2);
        p.setRating(3.8);

        ProviderLocationDto dto = mapper.toLocationDto(p);

        assertEquals(5L, dto.id());
        assertEquals("MapProvider", dto.name());
        assertEquals(3.8, dto.rating());
        assertEquals(53.5, dto.latitude());
        assertEquals(-2.2, dto.longitude());
    }
}
