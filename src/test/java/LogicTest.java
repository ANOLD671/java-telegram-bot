import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Unit tests for ApiFootballProvider (JSON parsing and ordering)
 * and Logic (translation, favorite team filtering, limiting, and error handling).
 */
public class LogicTest {

    private Logic logic;
    private ApiFootballProvider provider;
    private UserRepository userRepository;
    private final long TEST_USER_ID = 123456789L;
    private final String TEST_USER_NAME = "Arnold";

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
     * Initializes UserRepository, stubbed ApiFootballProvider, and Logic before each test.
     */
    @BeforeEach
    public void setUp() {
        userRepository = new UserRepository();
        provider = new ApiFootballProvider("fake-key") {
            @Override
            protected String fetchJson(String endpoint) {
                if (endpoint.contains("status=finished")) {
                    return PAST_MATCHES_JSON;
                }
                return UPCOMING_MATCHES_JSON;
            }
        };
        logic = new Logic(userRepository, provider);
    }

    /**
     * Tests that ApiFootballProvider parses past matches from JSON and reverses them (oldest first).
     */
    @Test
    public void testProviderGetPastMatches_ParsesJsonAndReversesOrder() {
        List<Match> matches = provider.getPastMatches(7);

        Assertions.assertEquals(7, matches.size());

        Match first = matches.get(0);
        Assertions.assertEquals("1", first.getId());
        Assertions.assertEquals("Zenit St. Petersburg", first.getHomeTeam());
        Assertions.assertEquals("FC Spartak Moscow", first.getAwayTeam());
        Assertions.assertEquals(LocalDateTime.of(2026, 3, 1, 16, 0), first.getDate());
        Assertions.assertEquals(2, first.getHomeTeamScore());
        Assertions.assertEquals(1, first.getAwayTeamScore());

        Match last = matches.get(6);
        Assertions.assertEquals("7", last.getId());
    }

    /**
     * Tests that ApiFootballProvider parses upcoming matches with null scores and preserves order.
     */
    @Test
    public void testProviderGetUpcomingMatches_ParsesNullScoresAndPreservesOrder() {
        List<Match> matches = provider.getUpcomingMatches(7);

        Assertions.assertEquals(7, matches.size());

        Match first = matches.get(0);
        Assertions.assertEquals("11", first.getId());
        Assertions.assertEquals("CSKA Moscow", first.getHomeTeam());
        Assertions.assertEquals("FC Spartak Moscow", first.getAwayTeam());
        Assertions.assertEquals(LocalDateTime.of(2026, 10, 1, 19, 0), first.getDate());
        Assertions.assertNull(first.getHomeTeamScore());
        Assertions.assertNull(first.getAwayTeamScore());
    }

    /**
     * Tests that /pastMatches translates raw provider matches to Russian.
     */
    @Test
    public void testPastMatches_TranslatesTeamNames() {
        BotResponse response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/pastMatches");

        Assertions.assertEquals("📅 Past matches:\n", response.getText());
        Assertions.assertNotNull(response.getMatches());
        Assertions.assertEquals(7, response.getMatches().size());

        Match first = response.getMatches().get(0);
        Assertions.assertEquals("Зенит", first.getHomeTeam());
        Assertions.assertEquals("Спартак", first.getAwayTeam());
        Assertions.assertEquals(2, first.getHomeTeamScore());
        Assertions.assertEquals(1, first.getAwayTeamScore());
    }

    /**
     * Tests that /upcomingMatches translates raw provider matches and keeps null scores.
     */
    @Test
    public void testUpcomingMatches_TranslatesTeamNames() {
        BotResponse response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/upcomingMatches");

        Assertions.assertEquals("📅 Upcoming matches:\n", response.getText());
        Assertions.assertNotNull(response.getMatches());
        Assertions.assertEquals(7, response.getMatches().size());

        Match first = response.getMatches().get(0);
        Assertions.assertEquals("ЦСКА", first.getHomeTeam());
        Assertions.assertEquals("Спартак", first.getAwayTeam());
        Assertions.assertNull(first.getHomeTeamScore());
        Assertions.assertNull(first.getAwayTeamScore());
    }

    /**
     * Tests requesting favorite team matches when no favorite team is selected.
     */
    @Test
    public void testMatchesForFT_WithoutFavoriteTeam() {
        BotResponse pastResponse = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/pastMatchesForFT");
        BotResponse upcomingResponse = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/upcomingMatchesForFT");

        String expected = "You have not selected a favorite team.\nType /setteam <TeamName> to select favorite team";
        Assertions.assertEquals(expected, pastResponse.getText());
        Assertions.assertNull(pastResponse.getMatches());
        Assertions.assertEquals(expected, upcomingResponse.getText());
        Assertions.assertNull(upcomingResponse.getMatches());
    }
}