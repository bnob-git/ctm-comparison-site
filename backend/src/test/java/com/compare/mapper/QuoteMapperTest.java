package com.compare.mapper;

import com.compare.domain.QuoteRequest;
import com.compare.domain.QuoteResult;
import com.compare.dto.QuoteRequestDto;
import com.compare.dto.QuoteResultDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuoteMapperTest {

    private final QuoteMapper mapper = new QuoteMapper();

    @Test
    void toQuoteRequest_mapsAllFields() {
        QuoteRequestDto dto = new QuoteRequestDto();
        dto.setDriverAge(30);
        dto.setCarValue(15000);
        dto.setPostcode("SW1A 1AA");
        dto.setAnnualMileage(10000);
        dto.setClaimsInLastFiveYears(1);
        dto.setCoverLevel("comprehensive");

        QuoteRequest request = mapper.toQuoteRequest(dto);

        assertEquals(30, request.driverAge());
        assertEquals(15000, request.carValue());
        assertEquals("SW1A 1AA", request.postcode());
        assertEquals(10000, request.annualMileage());
        assertEquals(1, request.claimsInLastFiveYears());
        assertEquals("comprehensive", request.coverLevel());
    }

    @Test
    void toItemDto_mapsAllFields() {
        QuoteResult r = new QuoteResult();
        r.setProviderId(1L);
        r.setProviderName("TestProvider");
        r.setMonthlyPrice(43.75);
        r.setAnnualPrice(500.0);
        r.setRating(4.5);
        r.setFeatures("Feature1");
        r.setExclusions("Excl1");
        r.setCoverLevel("comprehensive");
        r.setScore(0.85);
        r.setIsBestPrice(true);
        r.setIsRecommended(false);
        r.setProviderLatitude(51.5);
        r.setProviderLongitude(-0.1);

        QuoteResultDto.QuoteItemDto item = mapper.toItemDto(r);

        assertEquals(1L, item.providerId());
        assertEquals("TestProvider", item.providerName());
        assertEquals(43.75, item.monthlyPrice());
        assertEquals(500.0, item.annualPrice());
        assertEquals(4.5, item.rating());
        assertEquals("Feature1", item.features());
        assertEquals("Excl1", item.exclusions());
        assertEquals("comprehensive", item.coverLevel());
        assertEquals(0.85, item.score());
        assertTrue(item.bestPrice());
        assertFalse(item.recommended());
        assertEquals(51.5, item.latitude());
        assertEquals(-0.1, item.longitude());
    }

    @Test
    void toItemDto_handlesNullLatLng() {
        QuoteResult r = new QuoteResult();
        r.setProviderId(2L);
        r.setProviderName("NoCoords");
        r.setProviderLatitude(null);
        r.setProviderLongitude(null);

        QuoteResultDto.QuoteItemDto item = mapper.toItemDto(r);

        assertNull(item.latitude());
        assertNull(item.longitude());
    }
}
