package com.compare.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RankingConfigTest {

    @Test
    void defaultValues() {
        RankingConfig config = new RankingConfig();
        assertEquals(0.5, config.getPriceWeight());
        assertEquals(0.3, config.getRatingWeight());
        assertEquals(0.2, config.getFeatureWeight());
    }

    @Test
    void settersAndGetters() {
        RankingConfig config = new RankingConfig();
        config.setPriceWeight(0.4);
        config.setRatingWeight(0.35);
        config.setFeatureWeight(0.25);

        assertEquals(0.4, config.getPriceWeight());
        assertEquals(0.35, config.getRatingWeight());
        assertEquals(0.25, config.getFeatureWeight());
    }
}
