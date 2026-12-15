/**
 * Current status of the bet.
 * Allows you to track whether the bet
 * is awaiting the match outcome or has already been settled.
 */

public enum BetStatus {
    /** Bet is placed and waiting for the match result. */
    PENDING,
    /** Bet won and payout has been calculated. */
    WON,
    /** Bet lost; staked coins remain deducted. */
    LOST
}
