package org.napier.com.model;

import java.math.BigDecimal;

/** One language's estimated speaker count and share of the world population. */
public record LanguagePopulation(
        String language,
        long totalSpeakers,
        BigDecimal worldPercentage
) {
}
