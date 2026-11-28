package org.napier.com.repository;

import org.napier.com.model.LanguagePopulation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Calculates estimates from the language percentages in the world dataset. */
public class LanguagePopulationRepository {

    private static final String FIND_LANGUAGE_POPULATIONS = """
            WITH RequestedLanguages AS (
                SELECT 'Chinese' AS Language
                UNION ALL SELECT 'English'
                UNION ALL SELECT 'Hindi'
                UNION ALL SELECT 'Spanish'
                UNION ALL SELECT 'Arabic'
            ), SpeakerEstimates AS (
                SELECT requested.Language,
                       COALESCE(SUM(c.Population * cl.Percentage * 0.01), 0)
                           AS EstimatedSpeakers
                FROM RequestedLanguages requested
                LEFT JOIN countrylanguage cl ON cl.Language = requested.Language
                LEFT JOIN country c ON c.Code = cl.CountryCode
                GROUP BY requested.Language
            ), WorldPopulation AS (
                SELECT SUM(Population) AS Population FROM country
            )
            SELECT estimates.Language,
                   ROUND(estimates.EstimatedSpeakers) AS TotalSpeakers,
                   COALESCE(ROUND(estimates.EstimatedSpeakers * 100
                       / NULLIF(world.Population, 0), 2), 0) AS WorldPercentage
            FROM SpeakerEstimates estimates
            CROSS JOIN WorldPopulation world
            ORDER BY estimates.EstimatedSpeakers DESC, estimates.Language
            """;

    /**
     * Keeps all requested languages even when no source rows exist.
     * Sorting and percentages use unrounded estimates; only the display rounds
     * them. The denominator counts each country once, regardless of languages.
     */
    public List<LanguagePopulation> findLanguagePopulations(Connection connection)
            throws SQLException {
        List<LanguagePopulation> populations = new ArrayList<>();
        try (PreparedStatement statement =
                     connection.prepareStatement(FIND_LANGUAGE_POPULATIONS);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                populations.add(new LanguagePopulation(
                        results.getString("Language"),
                        results.getLong("TotalSpeakers"),
                        results.getBigDecimal("WorldPercentage")
                ));
            }
        }
        return populations;
    }
}
