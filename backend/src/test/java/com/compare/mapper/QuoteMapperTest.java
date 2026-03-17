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
        QuoteRequestDto dto = new QuoteRequestDto(30, 15000, "SW1A 1AA", 10000, 1, "comprehensive");

        QuoteRequest request = mapper.toQuoteRequest(dto);

        assertEquals(30, request.getDriverAge());
        assertEquals(15000, request.getCarValue());
        assertEquals("SW1A 1AA", request.getPostcode());
        assertEquals(10000, request.getAnnualMileage());
        assertEquals(1, request.getClaimsInLastFiveYears());
        assertEquals("comprehensive", request.getCoverLevel());
    }

    @Test
    void toItemDto_mapsAllFields() {
        QuoteResult r = new QuoteResult(1L, "TestProvider", 43.75, 500.0, 4.5,
                "Feature1", "Excl1", "comprehensive", 0.85, true, false, 51.5, -0.1);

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
        QuoteResult r = new QuoteResult(2L, "NoCoords", 0, 0, 0,
                null, null, null, null, null);

        QuoteResultDto.QuoteItemDto item = mapper.toItemDto(r);

        assertNull(item.latitude());
        assertNull(item.longitude());
    }
}
