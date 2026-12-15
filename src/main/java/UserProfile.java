/**
 * Represents a user's profile in the system, storing their Telegram ID, name, and favorite team.
 */
public class UserProfile {

    /** Initial and minimum refill balance in in-game coins. */
    public final long INITIAL_BALANCE = 1000L;

    /** The unique identifier for the user in Telegram. */
    private final long telegramId;

    /** The user's first name. */
    private final String name;

    /** The user's chosen favorite football team. */
    private String favoriteTeam;

    /** The user's current balance in in-game coins. */
    private long balance;

    /**
     * Constructs a new UserProfile.
     *
     * @param telegramId The unique Telegram ID of the user.
     * @param name       The first name of the user.
     */
    public UserProfile(long telegramId, String name) {
        this.telegramId = telegramId;
        this.name = name;
        this.balance = INITIAL_BALANCE;
    }

    /**
     * Gets the user's Telegram ID.
     *
     * @return The Telegram ID.
     */
    public long getTelegramId() {
        return telegramId;
    }

    /**
     * Gets the user's name.
     *
     * @return The name.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the user's favorite team.
     *
     * @return The favorite team, or {@code null} if none is selected.
     */
    public String getFavoriteTeam() {
        return favoriteTeam;
    }

    /**
     * Gets user's current balance
     *
     * @return User's balance
     */
    public long getBalance() {return balance;}

    /**
     * sets the balance to a specified value
     */
    public void setBalance(long balance) {
        this.balance = balance;
    }

    /**
     * increases the balance to a specified value
     */
    public void deposit(long amount) {
        this.balance += amount;
    }

    /**
     * deducts a specified amount from the balance and returns 1;
     * if the balance is insufficient, it returns 0
     * @param amount - the amount that needs to be written off
     * @return 1 if balance >= amount; else reutrn 0;
     */
    public boolean withdraw(long amount) {
        if (amount <= 0 || balance < amount) {
            return false;
        }
        this.balance -= amount;
        return true;
    }

    /**
     * Sets the user's favorite team.
     *
     * @param favoriteTeam The name of the team to set.
     */
    public void setFavoriteTeam(String favoriteTeam) {
        this.favoriteTeam = favoriteTeam;
    }
}