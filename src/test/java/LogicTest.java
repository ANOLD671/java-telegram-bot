import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Unit tests for Logic using FakeApiFootballProvider.
 */
public class LogicTest {

    private Logic logic;
    private UserRepository userRepository;
    private final long TEST_USER_ID = 123456789L;
    private final String TEST_USER_NAME = "Arnold";

    /**
     * Initializes test dependencies before each test case.
     */
    @BeforeEach
    public void setUp() {
        userRepository = new UserRepository();
        FootballDataProvider provider = new FakeApiFootballProvider();
        logic = new Logic(userRepository, provider);
    }

    /**
     * Tests /pastMatches command: returns translated matches with scores and dates.
     */
    @Test
    public void testPastMatchesCommand() {
        BotResponse response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/pastMatches");

        Assertions.assertEquals("📅 Past matches:\n", response.getText());
        Assertions.assertEquals(6, response.getMatches().size());

        Match first = response.getMatches().get(0);
        Assertions.assertEquals("Динамо", first.getHomeTeam());
        Assertions.assertEquals("Спартак", first.getAwayTeam());
        Assertions.assertEquals(LocalDateTime.of(2026, 3, 1, 16, 0), first.getDate());
        Assertions.assertEquals(0, first.getHomeScore());
        Assertions.assertEquals(0, first.getAwayScore());

        Match second = response.getMatches().get(1);
        Assertions.assertEquals("Факел", second.getHomeTeam());
        Assertions.assertEquals("Динамо", second.getAwayTeam());
    }

    /**
     * Tests /upcomingMatches command: returns translated matches with null scores.
     */
    @Test
    public void testUpcomingMatchesCommand() {
        BotResponse response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/upcomingMatches");

        Assertions.assertEquals("📅 Upcoming matches:\n", response.getText());
        Assertions.assertEquals(7, response.getMatches().size());

        Match first = response.getMatches().get(0);
        Assertions.assertEquals("Краснодар", first.getHomeTeam());
        Assertions.assertEquals("Факел", first.getAwayTeam());
        Assertions.assertNull(first.getHomeScore());
        Assertions.assertNull(first.getAwayScore());

        Match second = response.getMatches().get(1);
        Assertions.assertEquals("Динамо", second.getHomeTeam());
        Assertions.assertEquals("Спартак", second.getAwayTeam());
    }

    /**
     * Tests /pastMatchesForFT command: filters matches by favorite team.
     */
    @Test
    public void testPastMatchesForFTCommand() {
        logic.handle(TEST_USER_ID, TEST_USER_NAME, "/setteam Зенит");

        BotResponse response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/pastMatchesForFT");

        Assertions.assertEquals("past matches of your favorite team Зенит:\n", response.getText());
        Assertions.assertEquals(1, response.getMatches().size());
        Assertions.assertEquals("📅 12.03.2026\nДинамо 2 : 1 Зенит", response.getMatches().get(0).displayMatch());
    }

    /**
     * Tests /upcomingMatchesForFT command: filters upcoming matches by favorite team.
     */
    @Test
    public void testUpcomingMatchesForFTCommand() {
        logic.handle(TEST_USER_ID, TEST_USER_NAME, "/setteam Зенит");

        BotResponse response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/upcomingMatchesForFT");

        Assertions.assertEquals("upcoming matches of your favorite team Зенит:\n", response.getText());
        Assertions.assertEquals(1, response.getMatches().size());
        Assertions.assertEquals("📅 10.10.2026 19:00\nЗенит - Динамо", response.getMatches().get(0).displayMatch());
    }

    /**
     * Tests /upcomingMatchesForFT when no favorite team is selected.
     */
    @Test
    public void testMatchesForFTCommand_WithoutFavoriteTeam() {
        BotResponse response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/upcomingMatchesForFT");

        String expectedResponse = "You have not selected a favorite team.\nType /setteam <TeamName> to select favorite team";
        Assertions.assertEquals(expectedResponse, response.getText());
        Assertions.assertNull(response.getMatches());
    }

    /**
     * Tests graceful handling when the provider throws DataProviderException.
     */
    @Test
    public void testApiFailureExceptionHandling() {
        FootballDataProvider brokenProvider = new FakeApiFootballProvider() {
            @Override
            public List<Match> getPastMatches(Integer limit) throws DataProviderException {
                throw new DataProviderException("Simulated network error");
            }
        };
        Logic brokenLogic = new Logic(userRepository, brokenProvider);

        BotResponse response = brokenLogic.handle(TEST_USER_ID, TEST_USER_NAME, "/pastMatches");

        Assertions.assertEquals("The service is temporarily unavailable; please try again later.", response.getText());
    }
}