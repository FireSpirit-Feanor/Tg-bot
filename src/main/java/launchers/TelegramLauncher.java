package launchers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import telegram.BookTelegramBot;

public class TelegramLauncher {

    private static final Logger log = LoggerFactory.getLogger(TelegramLauncher.class);

    public static void main(String[] args) {
        try {
            // Создаём объект бота с опциями
            DefaultBotOptions options = new DefaultBotOptions();

            // Читаем настройки прокси из переменных окружения
            String proxyHost = System.getenv("PROXY_HOST");
            String proxyPort = System.getenv("PROXY_PORT");

            // Если прокси задан — используем его
            if (proxyHost != null && !proxyHost.isEmpty()) {
                options.setProxyHost(proxyHost);
                options.setProxyPort(Integer.parseInt(proxyPort));
                options.setProxyType(DefaultBotOptions.ProxyType.HTTP);
                log.info("Используется прокси: {}:{}", proxyHost, proxyPort);
            } else {
                // Если прокси не задан — работаем напрямую (например, вне России)
                log.info("Прокси не настроен, подключаемся напрямую");
            }

            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(new BookTelegramBot(options));
            log.info("Telegram бот успешно запущен!");
        } catch (TelegramApiException e) {
            log.error("Не удалось запустить Telegram бота", e);
        }
    }
}