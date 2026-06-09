package com.compare.dto;

public record ProviderLocationDto(
        Long id,
        String name,
        double rating,
        Double latitude,
        Double longitude
) {}
