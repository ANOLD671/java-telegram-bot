/**
 * Possible outcomes a user can bet on in a football match.
 */

public enum BetOutcome {
    HOME_WIN,
    DRAW,
    AWAY_WIN;

    private BetOutcome parseOutcome(String input) {
        if (input == null) {return null;}
        return switch (input.trim().toUpperCase()) {
            case "1", "A", "А" -> BetOutcome.HOME_WIN;
            case "X", "DRAW", "НИЧЬЯ" -> BetOutcome.DRAW;
            case "2", "B", "Б" -> BetOutcome.AWAY_WIN;
            default -> null;
        };
    }
}
