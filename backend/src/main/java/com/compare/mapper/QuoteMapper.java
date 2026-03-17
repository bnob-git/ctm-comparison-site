package com.compare.mapper;

import com.compare.domain.QuoteRequest;
import com.compare.domain.QuoteResult;
import com.compare.dto.QuoteRequestDto;
import com.compare.dto.QuoteResultDto;
import org.springframework.stereotype.Component;

@Component
public class QuoteMapper {

    public QuoteRequest toQuoteRequest(QuoteRequestDto dto) {
        if (dto == null) {
            return null;
        }
        return new QuoteRequest(
                dto.getDriverAge(),
                dto.getCarValue(),
                dto.getPostcode(),
                dto.getAnnualMileage(),
                dto.getClaimsInLastFiveYears(),
                dto.getCoverLevel()
        );
    }

    public QuoteResultDto.QuoteItemDto toItemDto(QuoteResult result) {
        if (result == null) {
            return null;
        }
        return new QuoteResultDto.QuoteItemDto(
                result.getProviderId(),
                result.getProviderName(),
                result.getMonthlyPrice(),
                result.getAnnualPrice(),
                result.getRating(),
                result.getFeatures(),
                result.getExclusions(),
                result.getCoverLevel(),
                result.getScore(),
                result.getIsBestPrice(),
                result.getIsRecommended(),
                result.getProviderLatitude(),
                result.getProviderLongitude()
        );
    }
}
