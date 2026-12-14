package bot;

import console.BotReader;
import handlers.ReviewHandler;
import services.ReviewService; 
import console.BotWriter;
import handlers.CommandHandler;
import handlers.BestBooksHandler;
import handlers.GenresHandler;
import handlers.SearchHandler;
import services.BookService;
import services.GoogleBooksService;
import handlers.FavoritesHandler;
import services.FavoritesService;

import java.util.LinkedHashMap;
import java.util.Map;

public class BookBot {

    private final BotReader reader;
    private final BotWriter writer;
    private final Map<Integer, CommandHandler> handlers;

    public BookBot(BotReader reader, BotWriter writer) {
        this.reader = reader;
        this.writer = writer;
        this.handlers = new LinkedHashMap<>();

        BookService bookService = new GoogleBooksService();
        ReviewService reviewService = new ReviewService(); 
        FavoritesService favoritesService = new FavoritesService();

        handlers.put(1, new GenresHandler(reader, writer, bookService, favoritesService));
        handlers.put(2, new BestBooksHandler(reader, writer, bookService, favoritesService));
        handlers.put(3, new SearchHandler(reader, writer, bookService, favoritesService));
        handlers.put(4, new ReviewHandler(reader, writer, reviewService));
        handlers.put(5, new FavoritesHandler(reader, writer, favoritesService));  
    }

    private void showMainMenu() {
        writer.write("\n=================================");
        writer.write("  Привет! Я бот-помощник по книгам");
        writer.write("=================================");

        for (Map.Entry<Integer, CommandHandler> entry : handlers.entrySet()) {
            writer.write(entry.getKey() + ". " + entry.getValue().getCommandName());
        }
        writer.write("0. Выйти");
        writer.write("Твой выбор: ");
        writer.finish();  // ← ГЛАВНОЕ ИСПРАВЛЕНИЕ: отправить меню одним сообщением
    }

    public void start() {
        boolean running = true;

        while (running) {
            showMainMenu();
            String choice = reader.readInput().trim();

            if (choice.equals("0")) {
                writer.write("Пока! До новых встреч.");
                writer.finish();  // ← отправить прощание
                running = false;
            } else {
                try {
                    int commandId = Integer.parseInt(choice);
                    CommandHandler handler = handlers.get(commandId);

                    if (handler != null) {
                        handler.execute();
                    } else {
                        writer.write("Неверная команда. Попробуй ещё раз.");
                        writer.finish();  // ← отправить ошибку
                    }
                } catch (NumberFormatException e) {
                    writer.write("Пожалуйста, введите число.");
                    writer.finish();  // ← отправить ошибку
                }
            }
        }
    }
}
    