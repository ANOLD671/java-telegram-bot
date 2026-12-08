import java.time.LocalDateTime;
import java.util.List;

/**
 * Fake implementation of {@link FootballDataProvider} with predefined match data
 * for testing {@link Logic} without network calls.
 */
public class FakeApiFootballProvider implements FootballDataProvider {

    /**
     * constant list of past matches
     */
    private final List<Match> pastMatches = List.of(
            new Match("101", "Dynamo Moscow", "FC Spartak Moscow", LocalDateTime.of(2026, 3, 1, 16, 0), 0, 0),
            new Match("102", "Fakel Voronezh", "Dynamo Moscow", LocalDateTime.of(2026, 3, 5, 17, 45), 0, 3),
            new Match("103", "CSKA Moscow", "FC Spartak Moscow", LocalDateTime.of(2026, 3, 10, 19, 0), 1, 1),
            new Match("104", "Dynamo Moscow", "Zenit St. Petersburg", LocalDateTime.of(2026, 3, 12, 20, 30), 2, 1),
            new Match("105", "FC Rostov", "Dynamo Moscow", LocalDateTime.of(2026, 3, 15, 18, 0), 1, 2),
            new Match("106", "Dynamo Moscow", "Rubin Kazan", LocalDateTime.of(2026, 3, 20, 19, 0), 4, 0)
    );
    /**
     * constant list of upcoming matches
     */
    private final List<Match> upcomingMatches = List.of(
            new Match("201", "FK Krasnodar", "Fakel Voronezh", LocalDateTime.of(2026, 10, 1, 17, 45), null, null),
            new Match("202", "Dynamo Moscow", "FC Spartak Moscow", LocalDateTime.of(2026, 10, 5, 20, 30), null, null),
            new Match("203", "Zenit St. Petersburg", "Dynamo Moscow", LocalDateTime.of(2026, 10, 10, 19, 0), null, null),
            new Match("204", "CSKA Moscow", "Lokomotiv Moscow", LocalDateTime.of(2026, 10, 12, 18, 0), null, null),
            new Match("205", "Dynamo Moscow", "Fakel Voronezh", LocalDateTime.of(2026, 10, 15, 17, 45), null, null),
            new Match("206", "Rubin Kazan", "Dynamo Moscow", LocalDateTime.of(2026, 10, 20, 19, 0), null, null),
            new Match("207", "Dynamo Moscow", "FC Rostov", LocalDateTime.of(2026, 10, 25, 16, 0), null, null)
    );

    @Override
    public List<Match> getPastMatches(Integer limit) throws DataProviderException {
        return pastMatches.stream().limit(limit).toList();
    }

    @Override
    public List<Match> getUpcomingMatches(Integer limit) throws DataProviderException {
        return upcomingMatches.stream().limit(limit).toList();
    }

    @Override
    public List<Match> getPastMatchesForFT(Integer limit, String teamName) throws DataProviderException {
        return pastMatches;
    }

    @Override
    public List<Match> getUpcomingMatchesForFT(Integer limit, String teamName) throws DataProviderException {
        return upcomingMatches;
    }
}