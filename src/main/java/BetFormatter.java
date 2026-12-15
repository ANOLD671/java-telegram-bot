/**
 * Helper for parsing user bet outcome inputs and formatting human-readable labels.
 */
public class BetFormatter {

    /**
     * Parses user text input into a {@link BetOutcome} value.
     *
     * @param input raw outcome string from user command
     * @return parsed {@link BetOutcome}, or {@code null} if input is not recognized
     */
    public BetOutcome parseOutcome(String input) {
        if (input == null) {
            return null;
        }
        return switch (input.trim().toUpperCase()) {
            case "1", "A", "А" -> BetOutcome.HOME_WIN;
            case "X", "DRAW", "НИЧЬЯ" -> BetOutcome.DRAW;
            case "2", "B", "Б" -> BetOutcome.AWAY_WIN;
            default -> null;
        };
    }

    /**
     * Formats a human-readable outcome label using localized team names.
     *
     * @param outcome  selected bet outcome
     * @param homeTeam localized home team name
     * @param awayTeam localized away team name
     * @return formatted outcome description
     */
    public String formatOutcomeLabel(BetOutcome outcome, String homeTeam, String awayTeam) {
        if (outcome == null) {
            return "";
        }
        return switch (outcome) {
            case HOME_WIN -> "Win " + homeTeam;
            case DRAW -> "Draw";
            case AWAY_WIN -> "Win " + awayTeam;
        };
    }
}