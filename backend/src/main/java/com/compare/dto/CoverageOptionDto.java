package com.compare.dto;

public record CoverageOptionDto(
        Long id,
        String coverLevel,
        double coverMultiplier,
        String description
) {}
