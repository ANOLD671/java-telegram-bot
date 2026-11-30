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

    public String getText() {
        return text;
    }

    public List<Match> getMatches() {
        return matches;
    }
}