package handlers;

import console.BotReader;
import console.BotWriter;
import model.BookInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import services.BookService;
import services.FavoritesService;

import java.util.List;

public class SearchHandler implements CommandHandler {

    private static final Logger log = LoggerFactory.getLogger(SearchHandler.class);

    private final BotReader reader;
    private final BotWriter writer;
    private final BookService bookService;
    private final FavoritesService favoritesService;

    public SearchHandler(BotReader reader, BotWriter writer, BookService bookService, 
            FavoritesService favoritesService) {  // ← добавлен параметр
         this.reader = reader;
         this.writer = writer;
         this.bookService = bookService;
         this.favoritesService = favoritesService;  // ← НОВОЕ
    }

    @Override
    public String getCommandName() {
        return "Поиск по названию";
    }

    @Override
    public void execute() {
        boolean back = false;
        while (!back) {
            writer.write("\n--- Поиск по названию ---");
            writer.write("Введите название книги (или '0' чтобы вернуться): ");
            writer.finish();  // ← ДОБАВЛЕНО: отправляем меню одним сообщением

            String input = reader.readInput().trim();
            if (input.equals("0")) { back = true; continue; }
            if (input.isEmpty()) {
                writer.write("Пустой запрос. Попробуйте снова.");
                writer.finish();  // ← ДОБАВЛЕНО
                continue;
            }

            writer.write("Ищем книгу: \"" + input + "\"...");
            log.info("Поиск книги: '{}'", input);

            try {
                List<BookInfo> books = bookService.searchBooks(input);
                if (books.isEmpty()) {
                    writer.write("Ничего не найдено.");
                } else {
                    writer.write("Найдено результатов: " + books.size());
                    int limit = Math.min(books.size(), 5);
                    for (int i = 0; i < limit; i++) {
                        writer.write((i + 1) + ". " + books.get(i));
                    }
                    if (books.size() > limit) {
                        writer.write("... и ещё " + (books.size() - limit));
                    }
                    writer.finish();

                    writer.write("Добавить книгу в избранное? Введите номер (или 0): ");
                    writer.finish();

                    String addChoice = reader.readInput().trim();
                    if (!addChoice.equals("0")) {
                        try {
                            int bookIndex = Integer.parseInt(addChoice) - 1;
                            if (bookIndex >= 0 && bookIndex < limit) {
                                BookInfo chosen = books.get(bookIndex);
                                if (favoritesService.isFavorite(chosen.getTitle())) {
                                    writer.write("⭐ Уже в избранном");
                                } else {
                                    favoritesService.addFavorite(chosen);
                                    writer.write("✅ Добавлено в избранное: " + chosen.getTitle());
                                }
                                writer.finish();
                            }
                        } catch (NumberFormatException e) {
                        }
                    }
                }
            } catch (Exception e) {
                log.error("Ошибка поиска по запросу '{}'", input, e);
                writer.write("Не удалось выполнить поиск: "
                        + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
            }
            
            writer.finish();  // ← ДОБАВЛЕНО: отправляем результаты поиска одним сообщением
        }
    }
}