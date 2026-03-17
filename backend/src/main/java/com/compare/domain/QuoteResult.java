package com.compare.domain;

public record QuoteResult(
        Long providerId,
        String providerName,
        double monthlyPrice,
        double annualPrice,
        double rating,
        String features,
        String exclusions,
        String coverLevel,
        double score,
        boolean isBestPrice,
        boolean isRecommended,
        Double providerLatitude,
        Double providerLongitude
) {
    public QuoteResult(Long providerId, String providerName, double monthlyPrice, double annualPrice,
                       double rating, String features, String exclusions, String coverLevel,
                       Double providerLatitude, Double providerLongitude) {
        this(providerId, providerName, monthlyPrice, annualPrice, rating, features, exclusions,
                coverLevel, 0.0, false, false, providerLatitude, providerLongitude);
    }

    public QuoteResult withScore(double score) {
        return new QuoteResult(providerId, providerName, monthlyPrice, annualPrice, rating,
                features, exclusions, coverLevel, score, isBestPrice, isRecommended,
                providerLatitude, providerLongitude);
    }

    public QuoteResult withIsBestPrice(boolean isBestPrice) {
        return new QuoteResult(providerId, providerName, monthlyPrice, annualPrice, rating,
                features, exclusions, coverLevel, score, isBestPrice, isRecommended,
                providerLatitude, providerLongitude);
    }

    public QuoteResult withIsRecommended(boolean isRecommended) {
        return new QuoteResult(providerId, providerName, monthlyPrice, annualPrice, rating,
                features, exclusions, coverLevel, score, isBestPrice, isRecommended,
                providerLatitude, providerLongitude);
    }

    public boolean getIsBestPrice() {
        return isBestPrice;
    }

    public boolean getIsRecommended() {
        return isRecommended;
    }

    public double getAnnualPrice() {
        return annualPrice;
    }

    public double getRating() {
        return rating;
    }

    public double getScore() {
        return score;
    }

    public String getFeatures() {
        return features;
    }

    public String getProviderName() {
        return providerName;
    }

    public Long getProviderId() {
        return providerId;
    }

    public double getMonthlyPrice() {
        return monthlyPrice;
    }

    public String getExclusions() {
        return exclusions;
    }

    public String getCoverLevel() {
        return coverLevel;
    }

    public Double getProviderLatitude() {
        return providerLatitude;
    }

    public Double getProviderLongitude() {
        return providerLongitude;
    }
}
