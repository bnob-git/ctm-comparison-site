package com.compare.domain;

public record QuoteRequest(
        int driverAge,
        double carValue,
        String postcode,
        int annualMileage,
        int claimsInLastFiveYears,
        String coverLevel
) {
    public int getDriverAge() { return driverAge; }
    public double getCarValue() { return carValue; }
    public String getPostcode() { return postcode; }
    public int getAnnualMileage() { return annualMileage; }
    public int getClaimsInLastFiveYears() { return claimsInLastFiveYears; }
    public String getCoverLevel() { return coverLevel; }
}
