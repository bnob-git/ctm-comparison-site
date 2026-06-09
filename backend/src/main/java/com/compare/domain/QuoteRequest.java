package com.compare.domain;

public record QuoteRequest(
        int driverAge,
        double carValue,
        String postcode,
        int annualMileage,
        int claimsInLastFiveYears,
        String coverLevel
) {}
