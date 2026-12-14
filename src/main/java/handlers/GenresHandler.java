package handlers;

import console.BotReader;
import console.BotWriter;
import model.BookInfo;
import services.BookService;
import services.FavoritesService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GenresHandler implements CommandHandler {

    private final BotReader reader;
    private final BotWriter writer;
    private final BookService bookService;
    private final FavoritesService favoritesService;

    private final Map<String, String> genres = new LinkedHashMap<>();

    public GenresHandler(BotReader reader, BotWriter writer, BookService bookService, 
                         FavoritesService favoritesService) {
        this.reader = reader;
        this.writer = writer;
        this.bookService = bookService;
        this.favoritesService = favoritesService;

        genres.put("Фантастика", "Science Fiction");
        genres.put("Детектив", "Detective and mystery stories");
        genres.put("Роман", "Fiction");
        genres.put("Фэнтези", "Fantasy");
        genres.put("Приключения", "Adventure");
        genres.put("История", "History");
    }

    @Override
    public String getCommandName() {
        return "Жанры";
    }

    @Override
    public void execute() {
        boolean back = false;

        while (!back) {
            writer.write("\n--- Жанры ---");
            int i = 1;
            for (String g : genres.keySet()) {
                writer.write(i + ". " + g);
                i++;
            }
            writer.write("0. Назад");
            writer.write("Твой выбор: ");
            writer.finish();

            String choice = reader.readInput().trim();

            if (choice.equals("0")) {
                back = true;
            } else {
                try {
                    int index = Integer.parseInt(choice) - 1;
                    List<String> keys = new ArrayList<>(genres.keySet());
                    if (index >= 0 && index < keys.size()) {
                        String genreName = keys.get(index);
                        String apiQuery = genres.get(genreName);
                        writer.write("\nИщем книги в жанре: " + genreName + "...");
                        writer.finish();

                        try {
                            List<BookInfo> books = bookService.getBooksByGenre(apiQuery);
                            if (books.isEmpty()) {
                                writer.write("Ничего не найдено.");
                                writer.finish();
                            } else {
                                writer.write("Найдено: " + books.size());
                                int limit = Math.min(books.size(), 5);
                                for (int j = 0; j < limit; j++) {
                                    writer.write((j + 1) + ". " + books.get(j));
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
                        } catch (Exception e) {
                            writer.write("Ошибка поиска: " + e.getMessage());
                            writer.finish();
                        }
                    } else {
                        writer.write("Такого жанра нет.");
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