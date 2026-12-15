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

    /** The repository responsible for storing bets. */
    private final BetRepository betRepository = new BetRepository();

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
     * @return String response to be sent back.
     */
    public String handle(long userId, String userName, String command) {
        if (command == null) return "Invalid command.";

        if (command.equals("/start")) {
            return "Welcome " + userName + " to the Football Bot!\nUse /listOfTeams to see available teams, then /setteam <name> to pick your club!"
                    + "\nUse /pastMatches to get 7 last RPL matches"
                    + "\nUse /upcomingMatches to get 7 upcoming RPL matches"
                    + "\nUse /pastMatchesForFT to get 4 last matches for your FT"
                    + "\nUse /upcomingMatchesForFT to get 4 upcoming matches for your FT"
                    + "\nBetting commands:\n/balance\n/refill\n/bet <ID> <outcome> <amount>\n/myBets\n/checkBets";
        }

        if (command.equals("/listOfTeams")) {
            return "🏆 Current Season Teams:\n" + String.join("\n", teamsRepo.getTeams());
        }

        if (command.startsWith("/setteam")) {
            String teamName = command.replace("/setteam", "").trim();
            if (teamName.isEmpty()) return "Please specify a team name. Example: /setteam Зенит";

            String matchedTeam = teamsRepo.getTeams().stream()
                    .filter(t -> t.equalsIgnoreCase(teamName))
                    .findFirst()
                    .orElse(null);
            if (matchedTeam == null) return "❌ *" + teamName + "* is not in the league list! Check /listOfTeams.";

            UserProfile user = repository.findById(userId);
            if (user == null) user = new UserProfile(userId, userName);
            user.setFavoriteTeam(matchedTeam);
            repository.save(user);
            return "⭐ Your favorite team is now: " + matchedTeam;
        }

        UserProfile user = repository.findById(userId);
        if (user == null) {
            user = new UserProfile(userId, userName);
            repository.save(user);
        }

        if (command.equals("/profile")) {
            if (user.getFavoriteTeam() == null) {
                return "👤 Profile Name: " + userName + "\n❤️ Favorite Team: None selected yet. Use /setteam to pick one!";
            }
            return "👤 Profile Name: " + user.getName() + "\n❤️ Favorite Team: " + user.getFavoriteTeam();
        }

        if (command.equals("/help")) {
            return "Available commands:\n/start\n/listOfTeams\n/setteam <team>\n/profile\n/pastMatches\n/upcomingMatches\n/pastMatchesForFT\n/upcomingMatchesForFT\n/balance\n/refill\n/bet <ID> <outcome> <amount>\n/myBets\n/checkBets";
        }

        if ("/pastMatches".equals(command)) {
            try {
                List<Match> matches = translateMatches(matchProvider.getPastMatches(7));
                return formatMatches("📅 Past matches:\n", matches);
            } catch (DataProviderException e) {
                return "The service is temporarily unavailable; please try again later.";
            }
        }

        if ("/upcomingMatches".equals(command)) {
            try {
                List<Match> matches = translateMatches(matchProvider.getUpcomingMatches(7));
                return formatMatches("📅 Upcoming matches:\n", matches);
            } catch (DataProviderException e) {
                return "The service is temporarily unavailable; please try again later.";
            }
        }

        if ("/pastMatchesForFT".equals(command)) {
            try {
                if (user.getFavoriteTeam() == null) {
                    return "You have not selected a favorite team.\nType /setteam <TeamName> to select favorite team";
                }
                List<Match> allMatches = matchProvider.getPastMatches(50);
                List<Match> filtered = filterMatchesByTeam(allMatches, user.getFavoriteTeam(), 4);
                return formatMatches("past matches of your favorite team " + user.getFavoriteTeam() + ":\n", filtered);
            } catch (DataProviderException e) {
                return "The service is temporarily unavailable; please try again later.";
            }
        }

        if ("/upcomingMatchesForFT".equals(command)) {
            try {
                if (user.getFavoriteTeam() == null) {
                    return "You have not selected a favorite team.\nType /setteam <TeamName> to select favorite team";
                }
                List<Match> allMatches = matchProvider.getUpcomingMatches(50);
                List<Match> filtered = filterMatchesByTeam(allMatches, user.getFavoriteTeam(), 4);
                return formatMatches("upcoming matches of your favorite team " + user.getFavoriteTeam() + ":\n", filtered);
            } catch (DataProviderException e) {
                return "The service is temporarily unavailable; please try again later.";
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

        if (command.equals("/balance")) {
            return "💰 Balance: " + user.getBalance() + " coins";
        }

        if (command.equals("/refill")) {
            if (user.getBalance() < user.INITIAL_BALANCE) {
                user.setBalance(user.INITIAL_BALANCE);
                return "🔄 Balance refilled to minimum level: " + user.INITIAL_BALANCE + " coins.";
            }
            return "Your balance is already sufficient. No refill needed.";
        }

        if (command.startsWith("/bet")) {
            return handleBet(user, command);
        }

        if (command.equals("/myBets")) {
            return handleMyBets(userId);
        }

        if (command.equals("/checkBets")) {
            return handleCheckBets(user);
        }

        return "Unknown command. Type /help for options.";
    }

    /**
     * Handles the /bet command: validates parameters, finds upcoming match,
     * deducts coins and saves the bet.
     *
     * @param user    the user placing the bet
     * @param command raw command text
     * @return response for the user
     */
    private String handleBet(UserProfile user, String command) {
        String[] parts = command.split("\\s+");
        if (parts.length != 4) {
            return "Usage: /bet <matchId> <outcome> <amount>\nOutcome: 1/A (home), X/draw, 2/B (away)";
        }

        String matchId = parts[1];
        String outcomeStr = parts[2].toUpperCase();
        long amount;
        try {
            amount = Long.parseLong(parts[3]);
        } catch (NumberFormatException e) {
            return "Amount must be a positive integer.";
        }

        if (amount <= 0) {
            return "Bet amount must be positive.";
        }
        if (amount > user.getBalance()) {
            return "❌ Insufficient funds. Current balance: " + user.getBalance() + " coins.";
        }

        BetOutcome outcome;
        String outcomeLabel;
        if (outcomeStr.equals("1") || outcomeStr.equals("A")) {
            outcome = BetOutcome.HOME_WIN;
            outcomeLabel = "Win Home";
        } else if (outcomeStr.equals("X") || outcomeStr.equals("DRAW")) {
            outcome = BetOutcome.DRAW;
            outcomeLabel = "Draw";
        } else if (outcomeStr.equals("2") || outcomeStr.equals("B")) {
            outcome = BetOutcome.AWAY_WIN;
            outcomeLabel = "Win Away";
        } else {
            return "Invalid outcome. Use 1/A (home), X/draw, 2/B (away).";
        }

        Match targetMatch = findUpcomingMatchById(matchId);
        if (targetMatch == null) {
            return "Match with ID " + matchId + " not found or has already started.";
        }

        String homeRu = EN_TO_RU.getOrDefault(targetMatch.getHomeTeam(), targetMatch.getHomeTeam());
        String awayRu = EN_TO_RU.getOrDefault(targetMatch.getAwayTeam(), targetMatch.getAwayTeam());
        String matchLabel = homeRu + " - " + awayRu;

        if (!user.withdraw(amount)) {
            return "❌ Insufficient funds.";
        }

        long betId = betRepository.nextId();
        Bet bet = new Bet(betId, user.getTelegramId(), matchId, matchLabel, outcome, outcomeLabel, amount);
        betRepository.save(bet);
        repository.save(user);

        return "✅ Bet placed!\nMatch: " + matchLabel + "\nOutcome: " + outcomeLabel + "\nAmount: " + amount
                + " coins\nRemaining balance: " + user.getBalance() + " coins";
    }

    /**
     * Shows all bets of the user.
     *
     * @param userId user's Telegram ID
     * @return formatted list of bets
     */
    private String handleMyBets(long userId) {
        List<Bet> bets = betRepository.findByUserId(userId);
        if (bets.isEmpty()) {
            return "You have no bets yet.";
        }
        StringBuilder sb = new StringBuilder("📋 Your bets:\n");
        for (Bet bet : bets) {
            sb.append("[").append(bet.getStatus()).append("] ID ").append(bet.getBetId())
                    .append(" | ").append(bet.getMatchLabel())
                    .append(" | ").append(bet.getOutcomeLabel())
                    .append(" | ").append(bet.getAmount()).append(" coins\n");
        }
        return sb.toString().trim();
    }

    /**
     * Checks pending bets of the user and settles them against finished matches.
     *
     * @param user the user whose bets are checked
     * @return settlement summary string
     */
    private String handleCheckBets(UserProfile user) {
        List<Bet> pending = betRepository.findPendingBetByUserId(user.getTelegramId());
        if (pending.isEmpty()) {
            return "No pending bets to check.";
        }

        List<Match> pastMatches;
        try {
            pastMatches = translateMatches(matchProvider.getPastMatches(50));
        } catch (DataProviderException e) {
            return "The service is temporarily unavailable; please try again later.";
        }

        StringBuilder sb = new StringBuilder();
        boolean anySettled = false;

        for (Bet bet : pending) {
            Match match = findMatchById(pastMatches, bet.getMatchId());
            if (match == null || match.getHomeScore() == null || match.getAwayScore() == null) {
                continue;
            }

            BetOutcome actual;
            if (match.getHomeScore() > match.getAwayScore()) {
                actual = BetOutcome.HOME_WIN;
            } else if (match.getHomeScore() < match.getAwayScore()) {
                actual = BetOutcome.AWAY_WIN;
            } else {
                actual = BetOutcome.DRAW;
            }

            boolean won = bet.getOutcome() == actual;
            long payout = won ? bet.getAmount() * 2 : 0;
            bet.settle(won, payout);
            if (won) {
                user.deposit(payout);
                sb.append("🏆 Bet settled (WON): ").append(bet.getMatchLabel())
                        .append(" (").append(bet.getOutcomeLabel()).append(") Payout: +").append(payout).append(" coins\n");
            } else {
                sb.append("❌ Bet settled (LOST): ").append(bet.getMatchLabel())
                        .append(" (").append(bet.getOutcomeLabel()).append(")\n");
            }
            anySettled = true;
        }

        if (!anySettled) {
            return "No settled matches yet. Your bets are still pending.";
        }

        sb.append("Current balance: ").append(user.getBalance()).append(" coins");
        repository.save(user);
        return sb.toString();
    }

    /**
     * Finds an upcoming match by its ID.
     *
     * @param matchId match identifier
     * @return match or null if not found
     */
    private Match findUpcomingMatchById(String matchId) {
        try {
            List<Match> matches = matchProvider.getUpcomingMatches(50);
            for (Match m : matches) {
                if (m.getId().equals(matchId)) {
                    return m;
                }
            }
            return null;
        } catch (DataProviderException e) {
            return null;
        }
    }

    /**
     * Finds a match by ID in the given list.
     *
     * @param matches list to search
     * @param matchId match ID
     * @return match or null
     */
    private Match findMatchById(List<Match> matches, String matchId) {
        for (Match m : matches) {
            if (m.getId().equals(matchId)) {
                return m;
            }
        }
        return null;
    }

    /**
     * Translates team names in a list of matches from English to Russian.
     *
     * @param matches raw matches
     * @return translated matches
     */
    private List<Match> translateMatches(List<Match> matches) {
        List<Match> translated = new ArrayList<>();
        for (Match m : matches) {
            String homeRu = EN_TO_RU.getOrDefault(m.getHomeTeam(), m.getHomeTeam());
            String awayRu = EN_TO_RU.getOrDefault(m.getAwayTeam(), m.getAwayTeam());
            translated.add(new Match(m.getId(), homeRu, awayRu, m.getDate(), m.getHomeScore(), m.getAwayScore()));
        }
        return translated;
    }

    /**
     * Filters matches by team name and limits result.
     *
     * @param allMatches matches to filter
     * @param team       favorite team name
     * @param limit      max number of matches
     * @return filtered matches
     */
    private List<Match> filterMatchesByTeam(List<Match> allMatches, String team, int limit) {
        List<Match> filtered = new ArrayList<>();
        for (Match m : allMatches) {
            String homeRu = EN_TO_RU.getOrDefault(m.getHomeTeam(), m.getHomeTeam());
            String awayRu = EN_TO_RU.getOrDefault(m.getAwayTeam(), m.getAwayTeam());
            if (homeRu.equals(team) || awayRu.equals(team)) {
                filtered.add(new Match(m.getId(), homeRu, awayRu, m.getDate(), m.getHomeScore(), m.getAwayScore()));
                if (filtered.size() == limit) break;
            }
        }
        return filtered;
    }

    /**
     * Formats matches into a single text response.
     *
     * @param title   header text
     * @param matches matches to display
     * @return formatted string
     */
    private String formatMatches(String title, List<Match> matches) {
        if (matches == null || matches.isEmpty()) {
            return title + "No matches found❌";
        }
        StringBuilder sb = new StringBuilder(title).append("\n");
        for (Match m : matches) {
            sb.append(m.displayMatch()).append("\n\n");
        }
        return sb.toString().trim();
    }
}