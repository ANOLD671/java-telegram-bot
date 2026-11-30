import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * The Telegram interface for the bot. Handles network communication.
 */
public class TelegramBot extends TelegramLongPollingBot {

    private final String botUsername;
    private final Logic logic;

    public TelegramBot(String botToken, String botUsername, Logic logic) {
        super(botToken);
        this.botUsername = botUsername;
        this.logic = logic;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            long userId = update.getMessage().getFrom().getId();
            String userName = update.getMessage().getFrom().getFirstName();
            String text = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            // 1. Get the universal response from Logic
            BotResponse response = logic.handle(userId, userName, text);

            // 2. Format it for Telegram
            StringBuilder finalMessage = new StringBuilder(response.getText());

            if (response.getMatches() != null) {
                if (response.getMatches().isEmpty()) {
                    finalMessage.append("No matches found❌");
                } else {
                    finalMessage.append("\n");
                    for (Match m : response.getMatches()) {
                        finalMessage.append(m.displayMatch()).append("\n\n");
                    }
                }
            }

            // 3. Send to Telegram
            sendText(chatId, finalMessage.toString().trim());
        }
    }

    /**
     * This method sends text to the user by chatID
     *
     * @param chatId The ID of the chat
     * @param text The message to send
     */
    private void sendText(long chatId, String text) {
        SendMessage sm = SendMessage.builder()
                .chatId(Long.toString(chatId))
                .text(text).build();
        try {
            execute(sm);
        } catch (TelegramApiException e) {
            System.err.println("Failed to send message: " + e.getMessage());
        }
    }
}