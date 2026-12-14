package com.framework.tests.db;

import com.framework.database.DBManager;
import com.framework.database.QueryRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

public class IndiaCricketDatabaseTest {
    private static final Logger LOGGER = LogManager.getLogger(IndiaCricketDatabaseTest.class);

    @Test(description = "DB-001: Read all rows from india_cricket.schedule_and_result.")
    public void scheduleAndResultTableIsReadable() throws SQLException {
        assertRows("DB-001", QueryRepository.SCHEDULE_AND_RESULT, resultSet -> {
        });
    }

    @Test(description = "DB-002: Read all rows from the year-named india_cricket.2026 batting table.")
    public void year2026TableIsReadable() throws SQLException {
        assertRows("DB-002", QueryRepository.YEAR_2026, resultSet -> {
        });
    }

    @Test(description = "DB-003: Aggregate captain statistics across ODI, Test, and T20 formats.")
    public void captainStatisticsAcrossFormatsAreAggregated() throws SQLException {
        assertRows("DB-003", QueryRepository.CAPTAIN_STATISTICS_ALL_FORMATS, resultSet -> {
            String playerName = resultSet.getString("PlayerName");
            Assert.assertNotNull(playerName, "Captain aggregate should include a player name.");
            Assert.assertTrue(playerName.contains("(c)"),
                    "Captain aggregate should only include names marked with (c).");
        });
    }

    @Test(description = "DB-004: Aggregate captain statistics for Test format.")
    public void testCaptainStatisticsAreAggregated() throws SQLException {
        assertRows("DB-004", QueryRepository.CAPTAIN_STATISTICS_TEST, resultSet -> {
            String playerName = resultSet.getString("PlayerName");
            Assert.assertNotNull(playerName, "Test captain aggregate should include a player name.");
            Assert.assertTrue(playerName.contains("(c)"),
                    "Test captain aggregate should only include names marked with (c).");
        });
    }

    @Test(description = "DB-005: Aggregate ODI runs, balls, boundaries, strike rate, and highest score by player.")
    public void odiPlayerStatisticsAreAggregated() throws SQLException {
        assertRows("DB-005", QueryRepository.ODI_PLAYER_STATISTICS, resultSet -> {
            Assert.assertNotNull(resultSet.getString("PlayerName"),
                    "ODI aggregate should include a player name.");
        });
    }

    @Test(description = "DB-006: Return ODI innings with scores from 50 through 99 inclusive.")
    public void odiHalfCenturyScoresAreWithinRange() throws SQLException {
        assertRows("DB-006", QueryRepository.ODI_SCORES_50_TO_99, resultSet -> {
            Assert.assertEquals(resultSet.getString("Formate"), "ODI",
                    "Half-century result should belong to ODI format.");
            int runs = resultSet.getInt("RunsScore");
            Assert.assertTrue(runs >= 50 && runs <= 99,
                    "ODI score should be within the inclusive 50-99 range.");
        });
    }

    @Test(description = "DB-007: Return ODI innings with a score of at least 100.")
    public void odiCenturyScoresAreAtLeastOneHundred() throws SQLException {
        assertRows("DB-007", QueryRepository.ODI_CENTURIES, resultSet -> {
            Assert.assertEquals(resultSet.getString("Formate"), "ODI",
                    "Century result should belong to ODI format.");
            Assert.assertTrue(resultSet.getInt("RunsScore") >= 100,
                    "ODI score should be at least 100.");
        });
    }

    @Test(description = "DB-008: Aggregate T20 runs, balls, boundaries, strike rate, and highest score by player.")
    public void t20PlayerStatisticsAreAggregated() throws SQLException {
        assertRows("DB-008", QueryRepository.T20_PLAYER_STATISTICS, resultSet -> {
            Assert.assertNotNull(resultSet.getString("PlayerName"),
                    "T20 aggregate should include a player name.");
        });
    }

    private void assertRows(String caseId, String query, RowAssertion rowAssertion) throws SQLException {
        LOGGER.info("{} executing SQL: {}", caseId, query);
        int rowCount = DBManager.executeQuery(query, resultSet -> {
            int count = 0;
            ResultSetMetaData metadata = resultSet.getMetaData();
            while (resultSet.next()) {
                LOGGER.info("{} result row {}: {}", caseId, count + 1, formatRow(resultSet, metadata));
                rowAssertion.verify(resultSet);
                count++;
            }
            return count;
        });

        Assert.assertTrue(rowCount > 0, caseId + " should return at least one row.");
        LOGGER.info("{} completed successfully with {} result row(s).", caseId, rowCount);
    }

    private String formatRow(ResultSet resultSet, ResultSetMetaData metadata) throws SQLException {
        StringBuilder row = new StringBuilder("{");
        for (int column = 1; column <= metadata.getColumnCount(); column++) {
            if (column > 1) {
                row.append(", ");
            }
            Object value = resultSet.getObject(column);
            row.append(metadata.getColumnLabel(column))
                    .append('=')
                    .append(value == null ? "NULL" : value);
        }
        return row.append('}').toString();
    }

    @FunctionalInterface
    private interface RowAssertion {
        void verify(ResultSet resultSet) throws SQLException;
    }
}
