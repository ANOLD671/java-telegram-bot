import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Strict unit tests for Logic and ApiFootballProvider using FakeApiFootballProvider.
 */
public class LogicTest {

    private Logic logic;
    private FakeApiFootballProvider fakeProvider;
    private UserRepository userRepository;
    private final long TEST_USER_ID = 123456789L;
    private final String TEST_USER_NAME = "Arnold";


    @BeforeEach
    public void setUp() {
        userRepository = new UserRepository();
        fakeProvider = new FakeApiFootballProvider();
        logic = new Logic(userRepository, fakeProvider);
    }

    /**
     * Tests /pastMatches command output: translation, chronological order, and formatting.
     */
    @Test
    public void testPastMatchesCommand() {
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/pastMatches");

        String expected =
                "📅 01.03.2026\nЗенит 2 : 1 Спартак\n\n" +
                "📅 05.03.2026\nЦСКА 1 : 1 Локомотив\n\n" +
                "📅 10.03.2026\nФакел 0 : 3 Зенит\n\n" +
                "📅 12.03.2026\nКраснодар 2 : 0 Ростов\n\n" +
                "📅 15.03.2026\nЗенит 4 : 0 Рубин\n\n" +
                "📅 20.03.2026\nДинамо 1 : 2 Зенит\n\n" +
                "📅 25.03.2026\nЗенит 3 : 1 Ахмат";

        Assertions.assertEquals(expected, response);
    }

    /**
     * Tests /upcomingMatches command output: translation, null scores, and formatting.
     */
    @Test
    public void testUpcomingMatchesCommand() {
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/upcomingMatches");

        String expected =
                "📅 01.10.2026 19:00\nЦСКА - Спартак\n\n" +
                "📅 05.10.2026 20:30\nЗенит - Краснодар\n\n" +
                "📅 10.10.2026 19:00\nЛокомотив - Зенит\n\n" +
                "📅 12.10.2026 17:45\nФакел - Рубин\n\n" +
                "📅 15.10.2026 18:00\nЗенит - Ростов\n\n" +
                "📅 20.10.2026 19:00\nДинамо - Зенит\n\n" +
                "📅 25.10.2026 16:00\nЗенит - Оренбург";

        Assertions.assertEquals(expected, response);
    }

    /**
     * Tests /pastMatchesForFT command: filters only favorite team matches and limits to 4.
     */
    @Test
    public void testPastMatchesForFTCommand() {
        logic.handle(TEST_USER_ID, TEST_USER_NAME, "/setteam Зенит");

        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/pastMatchesForFT");

        String expected =
                "📅 01.03.2026\nЗенит 2 : 1 Спартак\n\n" +
                "📅 10.03.2026\nФакел 0 : 3 Зенит\n\n" +
                "📅 15.03.2026\nЗенит 4 : 0 Рубин\n\n" +
                "📅 20.03.2026\nДинамо 1 : 2 Зенит";

        Assertions.assertEquals(expected, response);
    }

    /**
     * Tests /upcomingMatchesForFT command: filters only favorite team matches and limits to 4.
     */
    @Test
    public void testUpcomingMatchesForFTCommand() {
        logic.handle(TEST_USER_ID, TEST_USER_NAME, "/setteam Зенит");

        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/upcomingMatchesForFT");

        String expected =
                "📅 05.10.2026 20:30\nЗенит - Краснодар\n\n" +
                "📅 10.10.2026 19:00\nЛокомотив - Зенит\n\n" +
                "📅 15.10.2026 18:00\nЗенит - Ростов\n\n" +
                "📅 20.10.2026 19:00\nДинамо - Зенит";

        Assertions.assertEquals(expected, response);
    }

    /**
     * Tests team filtering directly in ApiFootballProvider for both home and away matches.
     */
    @Test
    public void testProviderTeamFilter() throws DataProviderException {
        List<Match> pastZenit = fakeProvider.getPastMatchesForFT(4, "Зенит");
        Assertions.assertEquals(4, pastZenit.size());
        Assertions.assertEquals("Зенит", pastZenit.get(0).getHomeTeam());
        Assertions.assertEquals("Зенит", pastZenit.get(1).getAwayTeam());
        Assertions.assertEquals("Зенит", pastZenit.get(2).getHomeTeam());
        Assertions.assertEquals("Зенит", pastZenit.get(3).getAwayTeam());

        List<Match> upcomingCska = fakeProvider.getUpcomingMatchesForFT(4, "ЦСКА");
        Assertions.assertEquals(1, upcomingCska.size());
        Assertions.assertEquals("ЦСКА", upcomingCska.get(0).getHomeTeam());
        Assertions.assertEquals("Спартак", upcomingCska.get(0).getAwayTeam());

        List<Match> unknownTeam = fakeProvider.getPastMatchesForFT(4, "НесуществующаяКоманда");
        Assertions.assertEquals(0, unknownTeam.size());
    }

    /**
     * Tests requesting favorite team matches when no favorite team is set.
     */
    @Test
    public void testMatchesForFTWithoutFavoriteTeam() {
        String pastResponse = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/pastMatchesForFT");
        Assertions.assertEquals(
                "You have not selected a favorite team.\nType /setFavoriteTeam <TeamName> o select favorite team",
                pastResponse
        );

        String upcomingResponse = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/upcomingMatchesForFT");
        Assertions.assertEquals(
                "You have not selected a favorite team.\nType /setFavoriteTeam <TeamName> no select favorite team",
                upcomingResponse
        );
    }

    /**
     * Tests graceful error handling when the API provider throws DataProviderException.
     */
    @Test
    public void testApiFailureHandling() {
        Logic brokenLogic = new Logic(userRepository, new FakeApiFootballProvider(true));
        brokenLogic.handle(TEST_USER_ID, TEST_USER_NAME, "/setteam Зенит");

        String expected = "The service is temporarily unavailable; please try again later.";
        Assertions.assertEquals(expected, brokenLogic.handle(TEST_USER_ID, TEST_USER_NAME, "/pastMatches"));
        Assertions.assertEquals(expected, brokenLogic.handle(TEST_USER_ID, TEST_USER_NAME, "/upcomingMatches"));
        Assertions.assertEquals(expected, brokenLogic.handle(TEST_USER_ID, TEST_USER_NAME, "/pastMatchesForFT"));
        Assertions.assertEquals(expected, brokenLogic.handle(TEST_USER_ID, TEST_USER_NAME, "/upcomingMatchesForFT"));
    }
}