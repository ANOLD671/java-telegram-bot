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
    private final String MatchId;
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

    public Bet(long betId,
               long userId,
               String matchId,
               String matchLabel,
               BetOutcome outcome,
               String outcomeLabel,
               long amount) {
        this.betId = betId;
        this.userId = userId;
        MatchId = matchId;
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
    /** MatchId getter */
    public String getMatchId() {
        return MatchId;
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

    public boolean settle(boolean won, long payoutAmount) {
        if (this.status == BetStatus.PENDING) {return false;}
        if (won) {
            this.status = BetStatus.WON;
            // Math.max защищает от передачи отрицательных числе в параметр payoutAmoun
            this.payout = Math.max(0L, payoutAmount);
        } else {
            this.status = BetStatus.LOST;
            this.payout = 0L;
        }
        return false;
    }
}
