package org.napier.com;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * End-to-end command tests that exercise Main against the Compose MySQL DB.
 * Run with {@code mvn clean verify -Pintegration-tests} and DB_* variables.
 */
class MainCommandIT {

    @BeforeEach
    void requireLiveMySqlDatabase() throws SQLException {
        String host = System.getenv("DB_HOST");
        assumeTrue(host != null && !host.isBlank(),
                "Set DB_HOST to run application command integration tests");

        String port = valueOrDefault("DB_PORT", "3306");
        String database = valueOrDefault("DB_NAME", "world");
        String user = valueOrDefault("DB_USER", "devops");
        String password = valueOrDefault("DB_PASSWORD", "devopspassword");
        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";

        try (Connection ignored = DriverManager.getConnection(url, user, password)) {
            // Validate the database before calling Main, whose CLI error path exits the JVM.
        }
    }

    @Test
    void capitalAndCityCommandsReachTheirReportHandlers() throws Exception {
        assertReport(new String[]{"capital-world"},
                "All capital cities in the world");
        assertReport(new String[]{"capital-top-world", "3"},
                "Top 3 populated capital cities in the world");
        assertReport(new String[]{"city-total-population", "London"},
                "London");
    }

    @Test
    void populationBreakdownAndTotalCommandsReachTheirReportHandlers()
            throws Exception {
        assertReport(new String[]{"country-population"},
                "Population breakdown by country");
        assertReport(new String[]{"world-population"},
                "World total population");
        assertReport(new String[]{"continent-population"},
                "Population breakdown by continent");
        assertReport(new String[]{"region-population"},
                "Population breakdown by region");
        assertReport(new String[]{"continent-total-population", "Asia"},
                "Total population of continent: Asia");
        assertReport(new String[]{"region-total-population", "Southeast Asia"},
                "Southeast Asia");
        assertReport(new String[]{"country-total-population", "United Kingdom"},
                "United Kingdom");
        assertReport(new String[]{"district-total-population", "California"},
                "California");
    }

    @Test
    void languageReportUsesWorldDenominatorAndOrdersSpeakerEstimates()
            throws Exception {
        List<String> rows = runReport(new String[]{"language-population"})
                .lines()
                .filter(line -> line.startsWith("|"))
                .map(line -> line.trim().replaceAll("\\s*\\|\\s*", "|"))
                .toList();

        // Expected values calculated independently from the checked-in fixture.
        assertEquals(List.of(
                "|Language|Total Speakers|Percentage of World Population|",
                "|Chinese|1,191,843,539|19.61%|",
                "|Hindi|405,633,070|6.67%|",
                "|Spanish|355,029,462|5.84%|",
                "|English|347,077,867|5.71%|",
                "|Arabic|233,839,239|3.85%|"
        ), rows);
    }

    private void assertReport(String[] arguments, String expectedText)
            throws Exception {
        assertTrue(
                runReport(arguments).contains(expectedText),
                "Expected command output to contain: " + expectedText
        );
    }

    private String runReport(String[] arguments)
            throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try (PrintStream captured = new PrintStream(
                bytes,
                true,
                StandardCharsets.UTF_8)) {
            System.setOut(captured);
            Main.main(arguments);
        } finally {
            System.setOut(original);
        }

        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static String valueOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
