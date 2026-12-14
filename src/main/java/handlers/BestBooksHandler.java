package handlers;

import console.BotReader;
import console.BotWriter;
import model.BookInfo;
import services.BookService;
import services.FavoritesService;

import java.util.List;

public class BestBooksHandler implements CommandHandler {

    private final BotReader reader;
    private final BotWriter writer;
    private final BookService bookService;
    private final FavoritesService favoritesService;

    public BestBooksHandler(BotReader reader, BotWriter writer, BookService bookService, 
            FavoritesService favoritesService) {
this.reader = reader;
this.writer = writer;
this.bookService = bookService;
this.favoritesService = favoritesService;
}

    @Override
    public String getCommandName() {
        return "Лучшие книги";
    }

    @Override
    public void execute() {
        boolean back = false;

        while (!back) {
            List<BookInfo> topBooks;
            try {
                writer.write("\nЗагружаем топ книг с Google Books...");
                topBooks = bookService.getTopBooks();  // Берём данные с сайта
            } catch (Exception e) {
                writer.write("Не удалось загрузить книги: " + e.getMessage());
                writer.finish(); 
                return;
            }

            if (topBooks.isEmpty()) {
                writer.write("Список пуст.");
                writer.finish();
                return;
            }

            // Собираем всё меню в буфер
            writer.write("\n--- Топ книг (по рейтингу) ---");
            int limit = Math.min(topBooks.size(), 10);
            for (int i = 0; i < limit; i++) {
                writer.write((i + 1) + ". " + topBooks.get(i));
            }
            writer.write("0. Назад");
            writer.write("Выберите книгу (или 0): ");
            writer.finish(); 

            String choice = reader.readInput().trim();

            if (choice.equals("0")) {
                back = true;
            } else {
                try {
                    int index = Integer.parseInt(choice) - 1;
                    if (index >= 0 && index < limit) {
                        BookInfo b = topBooks.get(index);
                        writer.write("\n📚 " + b.getTitle());
                        writer.write("Автор: " + b.getAuthors());
                        writer.write("Жанр: " + b.getCategories());
                        if (favoritesService.isFavorite(b.getTitle())) {
                            writer.write("⭐ Уже в избранном");
                        } else {
                            writer.write("Добавить в избранное? (да/нет): ");
                        }
                        writer.finish();

                        String addChoice = reader.readInput().trim().toLowerCase();
                        if (addChoice.equals("да") || addChoice.equals("yes")) {
                            favoritesService.addFavorite(b);
                            writer.write("✅ Добавлено в избранное!");
                            writer.finish();
                        }
                        writer.finish();  
                    } else {
                        writer.write("Такого номера нет.");
                        writer.finish();
                    }
                } catch (NumberFormatException e) {
                    writer.write("Введите число.");
                    writer.finish(); 
                }
            }
        }
    }
}