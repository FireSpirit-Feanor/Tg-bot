package telegram;

import console.BotWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class TelegramBotWriter implements BotWriter {

    private static final Logger log = LoggerFactory.getLogger(TelegramBotWriter.class);
    private static final String FAREWELL = "Пока! До новых встреч.";
    private static final int MAX_MESSAGE_LENGTH = 4000;  // Telegram лимит ~4096 символов

    private final AbsSender bot;
    private final long chatId;
    private final SessionControl control;
    private final StringBuilder buffer = new StringBuilder();  // ← Буфер для накопления текста

    public TelegramBotWriter(AbsSender bot, long chatId, SessionControl control) {
        this.bot = bot;
        this.chatId = chatId;
        this.control = control;
    }

    @Override
    public void write(String message) {
        // Если это прощание после таймаута — игнорируем
        if (control.consumeTimedOut() && FAREWELL.equals(message)) {
            log.debug("Прощание подавлено после таймаута (чат {})", chatId);
            return;
        }

        // Добавляем сообщение в буфер с переносом строки
        buffer.append(message).append("\n");

        // Если буфер большой — отправляем сейчас, не ждём finish()
        if (buffer.length() > MAX_MESSAGE_LENGTH) {
            flush();
        }
    }

    // Метод для отправки всего накопленного текста одним сообщением
    public void flush() {
        if (buffer.length() == 0) {
            return;  // Нечего отправлять
        }

        String text = buffer.toString().trim();  // Получаем текст и убираем лишние переносы
        buffer.setLength(0);  // Очищаем буфер

        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(String.valueOf(chatId));
        sendMessage.setText(text);
        
        try {
            bot.execute(sendMessage);  // Отправляем ОДНИМ сообщением
            log.debug("Отправлено сообщение в чат {} ({} символов)", chatId, text.length());
        } catch (TelegramApiException e) {
            log.error("Ошибка отправки в Telegram (чат {}): {}", chatId, e.getMessage(), e);
        }
    }

    // Метод finish() для интерфейса BotWriter
    public void finish() {
        flush();  // Отправляем всё, что накопилось
    }
}