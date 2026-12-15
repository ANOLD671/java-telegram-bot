import java.util.List;

/**
 * An abstraction for retrieving data on football matches.
 */
public interface FootballDataProvider {

    /**
     * Retrieves a match by its unique identifier.
     *
     * @param matchId unique match identifier
     * @return matching {@link Match}, or {@code null} if no match with this ID is found
     * @throws DataProviderException if data source is unavailable
     */
    Match getMatchById(String matchId) throws DataProviderException;

    /**
     * Get list of entered quantity last football league's matches
     * @param limit number of matches to display
     * @return List of matches played
     * @throws DataProviderException if data source unavailable
     */
    List<Match> getPastMatches(Integer limit) throws DataProviderException;

    /**
     * Get list of entered quantity upcoming football league's matches
     * @param limit number of matches to display
     * @return List of upcoming matches
     * @throws DataProviderException if data source unavailable
     */
    List<Match> getUpcomingMatches(Integer limit) throws DataProviderException;



}