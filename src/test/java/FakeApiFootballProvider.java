import java.util.List;

public class FakeApiFootballProvider implements FootballDataProvider {

    @Override
    public List<Match> getPastMatches(Integer limit) throws DataProviderException {
        return List.of();
    }

    @Override
    public List<Match> getUpcomingMatches(Integer limit) throws DataProviderException {
        return List.of();
    }

    @Override
    public List<Match> getPastMatchesForFT(Integer limit, String teamName) throws DataProviderException {
        return List.of();
    }

    @Override
    public List<Match> getUpcomingMatchesForFT(Integer limit, String teamName) throws DataProviderException {
        return List.of();
    }
}