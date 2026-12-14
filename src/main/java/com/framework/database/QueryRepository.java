package com.framework.database;

public final class QueryRepository {
    public static final String SCHEDULE_AND_RESULT = """
            SELECT * FROM india_cricket.schedule_and_result
            """;

    public static final String YEAR_2026 = """
            SELECT * FROM india_cricket.`2026`
            """;

    public static final String CAPTAIN_STATISTICS_ALL_FORMATS = """
            SELECT PlayerName, COUNT(MatchCount), COUNT(Matches), COUNT(Inning),
                   SUM(RunsScore), SUM(BallFaced), SUM(`4s`), SUM(`6s`),
                   AVG(StrikeRate), MAX(RunsScore)
            FROM india_cricket.`2026`
            WHERE PlayerName LIKE '%(c)%' AND Formate IN ('ODI', 'Test', 'T20')
            GROUP BY PlayerName
            ORDER BY SUM(RunsScore) DESC
            """;

    public static final String CAPTAIN_STATISTICS_TEST = """
            SELECT PlayerName, COUNT(MatchCount), COUNT(Matches), COUNT(Inning),
                   SUM(RunsScore), SUM(BallFaced), SUM(`4s`), SUM(`6s`),
                   AVG(StrikeRate), MAX(RunsScore)
            FROM india_cricket.`2026`
            WHERE PlayerName LIKE '%(c)%' AND Formate = 'Test'
            GROUP BY PlayerName
            ORDER BY SUM(RunsScore) DESC
            """;

    public static final String ODI_PLAYER_STATISTICS = """
            SELECT PlayerName, COUNT(Matches), COUNT(Inning), SUM(RunsScore),
                   SUM(BallFaced), SUM(`4s`), SUM(`6s`), AVG(StrikeRate), MAX(RunsScore)
            FROM india_cricket.`2026`
            WHERE Formate = 'ODI'
            GROUP BY PlayerName
            ORDER BY SUM(RunsScore) DESC
            """;

    public static final String ODI_SCORES_50_TO_99 = """
            SELECT * FROM india_cricket.`2026`
            WHERE Formate = 'ODI' AND RunsScore BETWEEN 50 AND 99
            """;

    public static final String ODI_CENTURIES = """
            SELECT * FROM india_cricket.`2026`
            WHERE Formate = 'ODI' AND RunsScore >= 100
            """;

    public static final String T20_PLAYER_STATISTICS = """
            SELECT PlayerName, COUNT(MatchCount), SUM(RunsScore), SUM(BallFaced),
                   SUM(`4s`), SUM(`6s`), AVG(StrikeRate), MAX(RunsScore)
            FROM india_cricket.`2026`
            WHERE Formate = 'T20'
            GROUP BY PlayerName
            ORDER BY SUM(RunsScore) DESC
            """;

    private QueryRepository() {
    }
}
