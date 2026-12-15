import org.telegram.telegrambots.meta.api.objects.User;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/**
 * The core logic class for the Football Bot.
 * Completely independent of any chat platform (Telegram, Discord, etc.).
 * Handles filtering, limiting, and translating the raw API data.
 */
public class Logic {

    /** The repository responsible for storing user profiles. */
    private final UserRepository repository;

    /** The repository responsible for providing the list of valid RPL teams. */
    private final TeamsRepository teamsRepo = new TeamsRepository();

    /** The repository responsible for storing users bets */
    private final BetRepository betRepository = new BetRepository();

    /** The provider that handles match-related operations. */
    private final FootballDataProvider matchProvider;

    /** Formatter for parsing bet outcomes and building display labels. */
    private final BetFormatter betFormatter = new BetFormatter();

    /** The value to which the balance can be restored */
    private final long REFILL_BALANCE = 1000l;

    /** Translation map for English API names to Russian display names */
    private final Map<String, String> EN_TO_RU = Map.ofEntries(
            Map.entry("Akhmat Grozny", "Ахмат"),
            Map.entry("Akhmat", "Ахмат"),

            Map.entry("Akron Togliatti", "Акрон"),
            Map.entry("Akron", "Акрон"),

            Map.entry("Baltika Kaliningrad", "Балтика"),
            Map.entry("Baltika", "Балтика"),

            Map.entry("CSKA Moscow", "ЦСКА"),
            Map.entry("CSKA", "ЦСКА"),

            Map.entry("Dinamo Makhachkala", "Динамо Махачкала"),

            Map.entry("Dynamo Moscow", "Динамо"),
            Map.entry("Dynamo", "Динамо"),

            Map.entry("FC Rostov", "Ростов"),
            Map.entry("Rostov", "Ростов"),

            Map.entry("FC Spartak Moscow", "Спартак"),
            Map.entry("Spartak", "Спартак"),

            Map.entry("FK Krasnodar", "Краснодар"),
            Map.entry("Krasnodar", "Краснодар"),

            Map.entry("Fakel Voronezh", "Факел"),
            Map.entry("Fakel", "Факел"),

            Map.entry("Krylya Sovetov Samara", "Крылья Советов"),
            Map.entry("Krylya Sovetov", "Крылья Советов"),

            Map.entry("Lokomotiv Moscow", "Локомотив"),
            Map.entry("Lokomotiv", "Локомотив"),

            Map.entry("Orenburg", "Оренбург"),

            Map.entry("Rodina Moscow", "Родина"),

            Map.entry("Rubin Kazan", "Рубин"),
            Map.entry("Rubin", "Рубин"),

            Map.entry("Zenit St. Petersburg", "Зенит"),
            Map.entry("Zenit", "Зенит")
    );

    public Logic(UserRepository repository,
                 FootballDataProvider matchProvider) {
        this.repository = repository;
        this.matchProvider = matchProvider;
    }

    /**
     * The main entry point for processing user commands.
     *
     * @param userId   The unique ID of the user sending the message.
     * @param userName The first name of the user.
     * @param command  The raw text message sent by the user.
     * @return {@link BotResponse} containing the text and data to send back.
     */
    public BotResponse handle(long userId, String userName, String command) {
        if (command == null) return new BotResponse("Invalid command.");

        if (command.equals("/start")) {
            return new BotResponse("Welcome " + userName + " to the Football Bot!\nUse /listOfTeams to see available teams, then /setteam <name> to pick your club!"
                    + "\nUse /pastMatches to get 7 last RPL matches"
                    + "\nUse /upcomingMatches to get 7 upcoming RPL matches\n"
                    + "\nWhen favorite team already selected:"
                    + "\nUse /pastMatchesForFT to get 4 last matches for your FT!"
                    + "\nUse /upcomingMatchesForFT to get 4 upcoming matches for your FT!");
        }

        if (command.equals("/listOfTeams")) {
            return new BotResponse("🏆 Current Season Teams:\n" + String.join("\n", teamsRepo.getTeams()));
        }

        if (command.startsWith("/setteam")) {
            String teamName = command.replace("/setteam", "").trim();
            if (teamName.isEmpty()) return new BotResponse("Please specify a team name. Example: /setteam Зенит");

            String matchedTeam = teamsRepo.getTeams().stream().filter(t -> t.equalsIgnoreCase(teamName)).findFirst().orElse(null);
            if (matchedTeam == null) return new BotResponse("❌ *" + teamName + "* is not in the league list! Check /listOfTeams.");

            UserProfile user = repository.findById(userId);
            if (user == null) user = new UserProfile(userId, userName);
            user.setFavoriteTeam(matchedTeam);
            repository.save(user);
            return new BotResponse("⭐ Your favorite team is now: " + matchedTeam);
        }

        if (command.equals("/profile")) {
            UserProfile user = repository.findById(userId);
            if (user == null || user.getFavoriteTeam() == null) return new BotResponse("👤 Profile Name: " + userName + "\n❤️ Favorite Team: None selected yet. Use /setteam to pick one!");
            return new BotResponse("👤 Profile Name: " + user.getName() + "\n❤️ Favorite Team: " + user.getFavoriteTeam());
        }

        if (command.equals("/help")) {
            return new BotResponse("Available commands:\n/start\n/listOfTeams\n/setteam <team>\n/profile\n/pastMatches\n/upcomingMatches\n/pastMatchesForFT\n/upcomingMatchesForFT");
        }

        if ("/pastMatches".equals(command)) {
            try {
                List<Match> matches = matchProvider.getPastMatches(7);
                List<Match> translated = new ArrayList<>();
                for (Match m : matches) {
                    String homeRu = EN_TO_RU.getOrDefault(m.getHomeTeam(), m.getHomeTeam());
                    String awayRu = EN_TO_RU.getOrDefault(m.getAwayTeam(), m.getAwayTeam());
                    translated.add(new Match(m.getId(), homeRu, awayRu, m.getDate(), m.getHomeScore(), m.getAwayScore()));
                }
                return new BotResponse("📅 Past matches:\n", translated);
            } catch (DataProviderException e) {
                return new BotResponse("The service is temporarily unavailable; please try again later.");
            }
        }

        if ("/upcomingMatches".equals(command)) {
            try {
                List<Match> matches = matchProvider.getUpcomingMatches(7);
                List<Match> translated = new ArrayList<>();
                for (Match m : matches) {
                    String homeRu = EN_TO_RU.getOrDefault(m.getHomeTeam(), m.getHomeTeam());
                    String awayRu = EN_TO_RU.getOrDefault(m.getAwayTeam(), m.getAwayTeam());
                    translated.add(new Match(m.getId(), homeRu, awayRu, m.getDate(), m.getHomeScore(), m.getAwayScore()));
                }
                return new BotResponse("📅 Upcoming matches:\n", translated);
            } catch (DataProviderException e) {
                return new BotResponse("The service is temporarily unavailable; please try again later.");
            }
        }

        if ("/pastMatchesForFT".equals(command)) {
            try {
                UserProfile user = repository.findById(userId);
                if (user == null || user.getFavoriteTeam() == null) {
                    return new BotResponse("You have not selected a favorite team.\nType /setteam <TeamName> to select favorite team");
                }

                List<Match> allMatches = matchProvider.getPastMatchesForFT(50, user.getFavoriteTeam());
                List<Match> filtered = new ArrayList<>();

                for (Match m : allMatches) {
                    String homeRu = EN_TO_RU.getOrDefault(m.getHomeTeam(), m.getHomeTeam());
                    String awayRu = EN_TO_RU.getOrDefault(m.getAwayTeam(), m.getAwayTeam());

                    if (homeRu.equals(user.getFavoriteTeam()) || awayRu.equals(user.getFavoriteTeam())) {
                        filtered.add(new Match(m.getId(), homeRu, awayRu, m.getDate(), m.getHomeScore(), m.getAwayScore()));
                        if (filtered.size() == 4) break;
                    }
                }
                return new BotResponse("past matches of your favorite team " + user.getFavoriteTeam() + ":\n", filtered);
            } catch (DataProviderException e) {
                return new BotResponse("The service is temporarily unavailable; please try again later.");
            }
        }

        if ("/upcomingMatchesForFT".equals(command)) {
            try {
                UserProfile user = repository.findById(userId);
                if (user == null || user.getFavoriteTeam() == null) {
                    return new BotResponse("You have not selected a favorite team.\nType /setteam <TeamName> to select favorite team");
                }

                List<Match> allMatches = matchProvider.getUpcomingMatchesForFT(50, user.getFavoriteTeam());
                List<Match> filtered = new ArrayList<>();

                for (Match m : allMatches) {
                    String homeRu = EN_TO_RU.getOrDefault(m.getHomeTeam(), m.getHomeTeam());
                    String awayRu = EN_TO_RU.getOrDefault(m.getAwayTeam(), m.getAwayTeam());

                    if (homeRu.equals(user.getFavoriteTeam()) || awayRu.equals(user.getFavoriteTeam())) {
                        filtered.add(new Match(m.getId(), homeRu, awayRu, m.getDate(), m.getHomeScore(), m.getAwayScore()));
                        if (filtered.size() == 4) break;
                    }
                }
                return new BotResponse("upcoming matches of your favorite team " + user.getFavoriteTeam() + ":\n", filtered);
            } catch (DataProviderException e) {
                return new BotResponse("The service is temporarily unavailable; please try again later.");
            }
        }
        if ("/balance".equals(command)) {
            UserProfile user = repository.findById(userId);
            if (user == null) {
                user = new UserProfile(userId, userName);
                repository.save(user);
            }
            return new BotResponse("💰 Your balance " + user.getBalance() + " coins");
        }
        if ("/refill".equals(command)) {
            UserProfile user = repository.findById(userId);
            if (user == null) {user = new UserProfile(userId, userName);}
            if (user.getBalance() < REFILL_BALANCE) {
                user.setBalance(REFILL_BALANCE);
                repository.save(user);
                return new BotResponse("🔄 Your balance has been refilled to " + user.getBalance() + " coins.");
            } else { return new BotResponse("Your balance already over " + REFILL_BALANCE);}
        }
        if (command.equals("/bet") || command.startsWith("/bet ")) {
            String[] parts = command.trim().split("\\s+");
            if (parts.length != 4) {
                return new BotResponse("❌ Usage: /bet <matchId> <outcome> <amount>\n"
                        + "Outcomes: 1 / A (home win), X / draw (draw), 2 / B (away win)\n"
                        + "Example: /bet 101 1 200");
            }

            String matchId = parts[1];
            BetOutcome outcome = betFormatter.parseOutcome(parts[2]);
            if (outcome == null) {
                return new BotResponse("❌ Invalid outcome: " + parts[2] + "\n"
                        + "Use 1 / A (home win), X / draw (draw), or 2 / B (away win).");
            }

            final long amount;
            try {
                amount = Long.parseLong(parts[3]);
            } catch (NumberFormatException e) {
                return new BotResponse("❌ Invalid bet amount. Please enter a whole number.");
            }

            if (amount <= 0L) {
                return new BotResponse("❌ Bet amount must be greater than 0.");
            }

            try {
                Match match = matchProvider.getMatchById(matchId);
                if (match == null) {
                    return new BotResponse("❌ Match with ID " + matchId + " was not found.");
                }
                if (match.getHomeScore() != null || match.getAwayScore() != null) {
                    return new BotResponse("❌ Betting is closed for match " + matchId + " because it has already finished or started.");
                }

                UserProfile user = repository.findById(userId);
                if (user == null) {
                    user = new UserProfile(userId, userName);
                }

                if (!user.withdraw(amount)) {
                    repository.save(user);
                    return new BotResponse("❌ Insufficient balance. Your balance: " + user.getBalance() + " coins.");
                }
                repository.save(user);

                String homeRu = EN_TO_RU.getOrDefault(match.getHomeTeam(), match.getHomeTeam());
                String awayRu = EN_TO_RU.getOrDefault(match.getAwayTeam(), match.getAwayTeam());
                String matchLabel = homeRu + " - " + awayRu;
                String outcomeLabel = betFormatter.formatOutcomeLabel(outcome, homeRu, awayRu);

                Bet bet = new Bet(
                        betRepository.nextId(),
                        userId,
                        match.getId(),
                        matchLabel,
                        outcome,
                        outcomeLabel,
                        amount
                );
                betRepository.save(bet);

                return new BotResponse(
                        "✅ Bet #" + bet.getBetId() + " placed!\n"
                                + "⚽ Match: " + matchLabel + " (ID: " + match.getId() + ")\n"
                                + "🎯 Outcome: " + outcomeLabel + "\n"
                                + "💵 Amount: " + amount + " coins\n"
                                + "💰 Remaining balance: " + user.getBalance() + " coins."
                );
            } catch (DataProviderException e) {
                return new BotResponse("The service is temporarily unavailable; please try again later.");
            }
        }

        return new BotResponse("Unknown command. Type /help for options.");
    }
}