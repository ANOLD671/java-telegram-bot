/**
 * A model representing a single user bet on a specific match.
 * It stores both technical identifiers (used for lookups and settlement)
 * and pre-formatted labels (for an attractive display
 * of betting history in /myBets).
 */

public class Bet {
    /** unique bet identifier */
    private final long betId;
    /** uniaque user identifier */
    private final long userId;
    /** unique match identifier */
    private final String matchId;
    /** output string */
    private final String matchLabel;
    /** the selected match outcome as an enum */
    private final BetOutcome outcome;
    /** human-readable message for output */
    private final String outcomeLabel;
    /** bet size */
    private final long amount;
    /** the current bet status as an enum */
    private BetStatus status;
    /** final amount upon completion of the bet */
    private long payout;

    /**
     * Creates a new pending bet with zero initial payout.
     *
     * @param betId        unique identifier of the bet
     * @param userId       unique identifier of the user
     * @param matchId      unique identifier of the match
     * @param matchLabel   formatted match title for display
     * @param outcome      chosen bet outcome
     * @param outcomeLabel human-readable label of the chosen outcome
     * @param amount       bet amount in coins
     */
    public Bet(long betId,
               long userId,
               String matchId,
               String matchLabel,
               BetOutcome outcome,
               String outcomeLabel,
               long amount) {
        this.betId = betId;
        this.userId = userId;
        this.matchId = matchId;
        this.matchLabel = matchLabel;
        this.outcome = outcome;
        this.outcomeLabel = outcomeLabel;
        this.amount = amount;
        this.status = BetStatus.PENDING;
        this.payout = 0L;
    }

    /** BetId getter */
    public long getBetId() {
        return betId;
    }
    /** UserId getter */
    public long getUserId() {
        return userId;
    }
    /** matchId getter */
    public String getmatchId() {
        return matchId;
    }
    /** MatchLabel getter */
    public String getMatchLabel() {
        return matchLabel;
    }
    /** Outcome getter */
    public BetOutcome getOutcome() {
        return outcome;
    }
    /** Outcome label getter */
    public String getOutcomeLabel() {
        return outcomeLabel;
    }
    /** Amount getter */
    public long getAmount() {
        return amount;
    }
    /** Bet status getter */
    public BetStatus getStatus() {
        return status;
    }
    /** Payout getter */
    public long getPayout() {
        return payout;
    }

    /**
     * Finalizes the entry based on the match result.
     * Protects against re-calculation: if the status
     * is no longer PENDING, nothing changes and the method returns false.
     * @param won true if predict came true, false - if it's not
     * @param payoutAmount how many coins to award the user upon a win
     * @return true if the bet was settled by this call; false if
     * it had already been closed previously
     */
    public boolean settle(boolean won, long payoutAmount) {
        if (this.status != BetStatus.PENDING) {return false;}
        if (won) {
            this.status = BetStatus.WON;
            // Math.max защищает от передачи отрицательных числе в параметр payoutAmoun
            this.payout = Math.max(0L, payoutAmount);
        } else {
            this.status = BetStatus.LOST;
            this.payout = 0L;
        }
        return true;
    }
}
