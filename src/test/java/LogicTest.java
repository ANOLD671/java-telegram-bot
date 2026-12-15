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
    private BetRepository betRepository;
    private final long TEST_USER_ID = 123456789L;
    private final String TEST_USER_NAME = "Arnold";

    /**
     * Initializes test dependencies before each test case.
     */
    @BeforeEach
    public void setUp() {
        userRepository = new UserRepository();
        betRepository = new BetRepository();
        FootballDataProvider provider = new FakeApiFootballProvider();
        logic = new Logic(userRepository, provider);
    }

    /**
     * Tests /pastMatches command: returns translated matches with scores and dates.
     */
    @Test
    public void testPastMatchesCommand() {
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/pastMatches");

        Assertions.assertTrue(response.contains("📅 Past matches:"));
        Assertions.assertTrue(response.contains("📅 01.03.2026 (ID: 101)\nДинамо 0 : 0 Спартак"));
        Assertions.assertTrue(response.contains("📅 05.03.2026 (ID: 102)\nФакел 0 : 3 Динамо"));
        Assertions.assertTrue(response.contains("📅 10.03.2026 (ID: 103)\nЦСКА 1 : 1 Спартак"));
        Assertions.assertTrue(response.contains("📅 12.03.2026 (ID: 104)\nДинамо 2 : 1 Зенит"));
        Assertions.assertTrue(response.contains("📅 15.03.2026 (ID: 105)\nРостов 1 : 2 Динамо"));
        Assertions.assertTrue(response.contains("📅 20.03.2026 (ID: 106)\nДинамо 4 : 0 Рубин"));
    }

    /**
     * Tests /upcomingMatches command: returns translated matches with null scores.
     */
    @Test
    public void testUpcomingMatchesCommand() {
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/upcomingMatches");

        Assertions.assertTrue(response.contains("📅 Upcoming matches:"));
        Assertions.assertTrue(response.contains("📅 01.10.2026 17:45 (ID: 201)\nКраснодар - Факел"));
        Assertions.assertTrue(response.contains("📅 05.10.2026 20:30 (ID: 202)\nДинамо - Спартак"));
    }

    /**
     * Tests /pastMatchesForFT command: filters matches by favorite team.
     */
    @Test
    public void testPastMatchesForFTCommand() {
        logic.handle(TEST_USER_ID, TEST_USER_NAME, "/setteam Зенит");

        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/pastMatchesForFT");

        Assertions.assertTrue(response.contains("past matches of your favorite team Зенит:"));
        Assertions.assertTrue(response.contains("📅 12.03.2026 (ID: 104)\nДинамо 2 : 1 Зенит"));
    }

    /**
     * Tests /upcomingMatchesForFT command: filters upcoming matches by favorite team.
     */
    @Test
    public void testUpcomingMatchesForFTCommand() {
        logic.handle(TEST_USER_ID, TEST_USER_NAME, "/setteam Зенит");

        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/upcomingMatchesForFT");

        Assertions.assertTrue(response.contains("upcoming matches of your favorite team Зенит:"));
        Assertions.assertTrue(response.contains("📅 10.10.2026 19:00 (ID: 203)\nЗенит - Динамо"));
    }

    /**
     * Tests /upcomingMatchesForFT when no favorite team is selected.
     */
    @Test
    public void testMatchesForFTCommand_WithoutFavoriteTeam() {
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/upcomingMatchesForFT");

        String expectedResponse = "You have not selected a favorite team.\nType /setteam <TeamName> to select favorite team";
        Assertions.assertEquals(expectedResponse, response);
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

        String response = brokenLogic.handle(TEST_USER_ID, TEST_USER_NAME, "/pastMatches");

        Assertions.assertEquals("The service is temporarily unavailable; please try again later.", response);
    }

    /**
     * Tests initial balance for a new user.
     */
    @Test
    public void testInitialBalance() {
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/balance");
        Assertions.assertEquals("💰 Balance: 1000 coins", response);
    }

    /**
     * Tests placing a valid bet.
     */
    @Test
    public void testPlaceBet() {
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/bet 202 1 250");
        Assertions.assertTrue(response.contains("✅ Bet placed!"));
        Assertions.assertTrue(response.contains("Remaining balance: 750 coins"));
    }

    /**
     * Tests rejecting a bet when insufficient funds.
     */
    @Test
    public void testBetInsufficientFunds() {
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/bet 202 1 50000");
        Assertions.assertTrue(response.contains("❌ Insufficient funds"));
    }

    /**
     * Tests rejecting a bet on unknown match.
     */
    @Test
    public void testBetUnknownMatch() {
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/bet 999 1 100");
        Assertions.assertTrue(response.contains("not found"));
    }

    /**
     * Tests /myBets when no bets exist.
     */
    @Test
    public void testMyBetsEmpty() {
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/myBets");
        Assertions.assertEquals("You have no bets yet.", response);
    }

    /**
     * Tests /myBets after placing a bet.
     */
    @Test
    public void testMyBetsWithBet() {
        logic.handle(TEST_USER_ID, TEST_USER_NAME, "/bet 202 1 250");
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/myBets");
        Assertions.assertTrue(response.contains("[PENDING]"));
        Assertions.assertTrue(response.contains("250 coins"));
    }

    /**
     * Tests /refill when balance is below minimum.
     */
    @Test
    public void testRefill() {
        logic.handle(TEST_USER_ID, TEST_USER_NAME, "/bet 202 1 250");
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/refill");
        Assertions.assertTrue(response.contains("refilled to minimum level"));
        String balanceResponse = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/balance");
        Assertions.assertEquals("💰 Balance: 1000 coins", balanceResponse);
    }

    /**
     * Tests /refill when balance is already sufficient.
     */
    @Test
    public void testRefillNotNeeded() {
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/refill");
        Assertions.assertTrue(response.contains("already sufficient"));
    }

    /**
     * Tests /checkBets when no pending bets exist.
     */
    @Test
    public void testCheckBetsNoPending() {
        String response = logic.handle(TEST_USER_ID, TEST_USER_NAME, "/checkBets");
        Assertions.assertEquals("No pending bets to check.", response);
    }

    /**
     * Tests /checkBets with a winning bet.
     * Simulates a match that is upcoming for /bet and past for /checkBets.
     */
    @Test
    public void testCheckBetsWin() {
        FootballDataProvider provider = new FakeApiFootballProvider() {
            @Override
            public List<Match> getUpcomingMatches(Integer limit) {
                return List.of(new Match("202", "Dynamo Moscow", "FC Spartak Moscow",
                        LocalDateTime.of(2026, 10, 5, 20, 30), null, null));
            }
            @Override
            public List<Match> getPastMatches(Integer limit) {
                return List.of(new Match("202", "Dynamo Moscow", "FC Spartak Moscow",
                        LocalDateTime.of(2026, 10, 5, 20, 30), 2, 1));
            }
        };
        Logic logic2 = new Logic(userRepository, provider);
        logic2.handle(TEST_USER_ID, TEST_USER_NAME, "/bet 202 1 250");
        String response = logic2.handle(TEST_USER_ID, TEST_USER_NAME, "/checkBets");
        Assertions.assertTrue(response.contains("WON"));
        Assertions.assertTrue(response.contains("Payout: +500 coins"));
    }

    /**
     * Tests /checkBets with a losing bet.
     */
    @Test
    public void testCheckBetsLost() {
        FootballDataProvider provider = new FakeApiFootballProvider() {
            @Override
            public List<Match> getUpcomingMatches(Integer limit) {
                return List.of(new Match("202", "Dynamo Moscow", "FC Spartak Moscow",
                        LocalDateTime.of(2026, 10, 5, 20, 30), null, null));
            }
            @Override
            public List<Match> getPastMatches(Integer limit) {
                return List.of(new Match("202", "Dynamo Moscow", "FC Spartak Moscow",
                        LocalDateTime.of(2026, 10, 5, 20, 30), 1, 2));
            }
        };
        Logic logic2 = new Logic(userRepository, provider);
        logic2.handle(TEST_USER_ID, TEST_USER_NAME, "/bet 202 1 250");
        String response = logic2.handle(TEST_USER_ID, TEST_USER_NAME, "/checkBets");
        Assertions.assertTrue(response.contains("LOST"));
    }
}