import java.util.ArrayList;
import java.util.List;

public class BetRepository {
    /** all saved bets in the order they were added */
    private final List<Bet> bets = new ArrayList<>();

    /** counter for issuing BetId */
    private long nextBetId = 1L;

    /** generates next unique ID for new bet */
    public long nextId() {return nextBetId++;}

    /** saves bet to list. ignore if parameter is null */
    public void save(Bet bet) {
        if (bet != null) {bets.add(bet);}
    }

    /**
     * Returns a separate list of bets for a specific user.
     * We create a new ArrayList so that external code cannot
     * accidentally corrupt the repository's internal list.
     * @param userId a user whose bets need to be refunded
     * @return {@link ArrayList} of bets for a given user
     */
    public List<Bet> findByUserId(long userId) {
        List<Bet> result = new ArrayList<>();
        for (Bet bet : bets) {
            if (bet.getUserId() == userId) {result.add(bet);}
        }
        return result;
    }

    /**
     * returns a list of incomplete matches for a given user,
     * based on BetRepository data
     * @param userId user whose pending bets needs to be refunded
     * @return {@link ArrayList} of pending bets for a given user
     */
    public List<Bet> findPendingBetByUserId(long userId) {
        List<Bet> result = new ArrayList<>();
        for (Bet bet : bets) {
            if (bet.getStatus() == BetStatus.PENDING && bet.getUserId() == userId) {
                result.add(bet);
            }
        }
        return result;
    };
}
