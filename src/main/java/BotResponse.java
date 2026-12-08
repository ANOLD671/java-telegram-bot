import java.util.List;

/**
 * A platform-independent response object.
 * Contains the text and raw data, so any platform (Telegram, Discord) can use it.
 */
public class BotResponse {
    private final String text;
    private final List<Match> matches;

    public BotResponse(String text) {
        this.text = text;
        this.matches = null;
    }

    public BotResponse(String text, List<Match> matches) {
        this.text = text;
        this.matches = matches;
    }

    /**
     * return response's text
     * @return response's text
     */
    public String getText() {
        return text;
    }

    /**
     * return response's matches
     * @return response matches
     */
    public List<Match> getMatches() {
        return matches;
    }
}