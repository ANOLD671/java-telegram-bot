/**
 * Fake implementation of ApiFootballProvider for unit testing without real network calls.
 */
public class FakeApiFootballProvider extends ApiFootballProvider {

    private final boolean shouldFail;

    private final String PAST_MATCHES_JSON = """
            {
              "data": [
                {
                  "id": "7",
                  "utc_date": "2026-03-25T19:00:00Z",
                  "home_team": { "name": "Zenit St. Petersburg" },
                  "away_team": { "name": "Akhmat Grozny" },
                  "score": { "home": 3, "away": 1 }
                },
                {
                  "id": "6",
                  "utc_date": "2026-03-20T19:00:00Z",
                  "home_team": { "name": "Dynamo Moscow" },
                  "away_team": { "name": "Zenit St. Petersburg" },
                  "score": { "home": 1, "away": 2 }
                },
                {
                  "id": "5",
                  "utc_date": "2026-03-15T20:30:00Z",
                  "home_team": { "name": "Zenit St. Petersburg" },
                  "away_team": { "name": "Rubin Kazan" },
                  "score": { "home": 4, "away": 0 }
                },
                {
                  "id": "4",
                  "utc_date": "2026-03-12T18:00:00Z",
                  "home_team": { "name": "FK Krasnodar" },
                  "away_team": { "name": "FC Rostov" },
                  "score": { "home": 2, "away": 0 }
                },
                {
                  "id": "3",
                  "utc_date": "2026-03-10T17:45:00Z",
                  "home_team": { "name": "Fakel Voronezh" },
                  "away_team": { "name": "Zenit St. Petersburg" },
                  "score": { "home": 0, "away": 3 }
                },
                {
                  "id": "2",
                  "utc_date": "2026-03-05T19:00:00Z",
                  "home_team": { "name": "CSKA Moscow" },
                  "away_team": { "name": "Lokomotiv Moscow" },
                  "score": { "home": 1, "away": 1 }
                },
                {
                  "id": "1",
                  "utc_date": "2026-03-01T16:00:00Z",
                  "home_team": { "name": "Zenit St. Petersburg" },
                  "away_team": { "name": "FC Spartak Moscow" },
                  "score": { "home": 2, "away": 1 }
                }
              ]
            }
            """;

    private final String UPCOMING_MATCHES_JSON = """
            {
              "data": [
                {
                  "id": "11",
                  "utc_date": "2026-10-01T19:00:00Z",
                  "home_team": { "name": "CSKA Moscow" },
                  "away_team": { "name": "FC Spartak Moscow" },
                  "score": { "home": null, "away": null }
                },
                {
                  "id": "12",
                  "utc_date": "2026-10-05T20:30:00Z",
                  "home_team": { "name": "Zenit St. Petersburg" },
                  "away_team": { "name": "FK Krasnodar" },
                  "score": { "home": null, "away": null }
                },
                {
                  "id": "13",
                  "utc_date": "2026-10-10T19:00:00Z",
                  "home_team": { "name": "Lokomotiv Moscow" },
                  "away_team": { "name": "Zenit St. Petersburg" },
                  "score": { "home": null, "away": null }
                },
                {
                  "id": "14",
                  "utc_date": "2026-10-12T17:45:00Z",
                  "home_team": { "name": "Fakel Voronezh" },
                  "away_team": { "name": "Rubin Kazan" },
                  "score": { "home": null, "away": null }
                },
                {
                  "id": "15",
                  "utc_date": "2026-10-15T18:00:00Z",
                  "home_team": { "name": "Zenit St. Petersburg" },
                  "away_team": { "name": "FC Rostov" },
                  "score": { "home": null, "away": null }
                },
                {
                  "id": "16",
                  "utc_date": "2026-10-20T19:00:00Z",
                  "home_team": { "name": "Dynamo Moscow" },
                  "away_team": { "name": "Zenit St. Petersburg" },
                  "score": { "home": null, "away": null }
                },
                {
                  "id": "17",
                  "utc_date": "2026-10-25T16:00:00Z",
                  "home_team": { "name": "Zenit St. Petersburg" },
                  "away_team": { "name": "Orenburg" },
                  "score": { "home": null, "away": null }
                }
              ]
            }
            """;

    /**
     * Creates a working fake provider.
     */
    public FakeApiFootballProvider() {
        this(false);
    }

    /**
     * Creates a fake provider that can simulate API failures.
     *
     * @param shouldFail if true, fetchJson throws DataProviderException
     */
    public FakeApiFootballProvider(boolean shouldFail) {
        super("fake-api-key");
        this.shouldFail = shouldFail;
    }

    @Override
    protected String fetchJson(String endpoint) throws DataProviderException {
        if (shouldFail) {
            throw new DataProviderException("Simulated API failure");
        }
        if (endpoint.contains("status=finished")) {
            return PAST_MATCHES_JSON;
        }
        return UPCOMING_MATCHES_JSON;
    }
}