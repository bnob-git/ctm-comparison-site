package com.compare.dto;

import java.util.List;

public record ProviderDto(
        Long id,
        String name,
        double baseRate,
        double riskMultiplier,
        double fixedFee,
        double rating,
        String features,
        String exclusions,
        String assumptions,
        Double latitude,
        Double longitude,
        List<CoverageOptionDto> coverageOptions
) {}
