package handlers;

import console.BotReader;
import console.BotWriter;
import model.BookInfo;
import services.FavoritesService;
import java.util.List;

public class FavoritesHandler implements CommandHandler {

    private final BotReader reader;
    private final BotWriter writer;
    private final FavoritesService favoritesService;

    public FavoritesHandler(BotReader reader, BotWriter writer, FavoritesService favoritesService) {
        this.reader = reader;
        this.writer = writer;
        this.favoritesService = favoritesService;
    }

    @Override
    public String getCommandName() {
        return "Избранное";
    }

    @Override
    public void execute() {
        boolean back = false;

        while (!back) {
            writer.write("\n--- Избранное ---");
            writer.write("1. Показать все избранные");
            writer.write("2. Удалить книгу из избранного");
            writer.write("3. Очистить всё избранное");
            writer.write("0. Назад");
            writer.write("Твой выбор: ");
            writer.finish();

            String choice = reader.readInput().trim();

            switch (choice) {
                case "1": showAllFavorites(); break;
                case "2": removeFavorite(); break;
                case "3": clearAllFavorites(); break;
                case "0": back = true; break;
                default:
                    writer.write("Неверная команда.");
                    writer.finish();
            }
        }
    }

    private void showAllFavorites() {
        List<BookInfo> favorites = favoritesService.getAllFavorites();
        if (favorites.isEmpty()) {
            writer.write("Ваш список избранного пуст.");
            writer.finish();
            return;
        }
        writer.write("\n--- Ваши избранные книги ---");
        for (int i = 0; i < favorites.size(); i++) {
            writer.write((i + 1) + ". " + favorites.get(i));
        }
        writer.finish();
    }

    private void removeFavorite() {
        List<BookInfo> favorites = favoritesService.getAllFavorites();
        if (favorites.isEmpty()) {
            writer.write("Список пуст, нечего удалять.");
            writer.finish();
            return;
        }
        writer.write("\n--- Выберите книгу для удаления ---");
        for (int i = 0; i < favorites.size(); i++) {
            writer.write((i + 1) + ". " + favorites.get(i));
        }
        writer.write("0. Отмена");
        writer.write("Ваш выбор: ");
        writer.finish();

        String choice = reader.readInput().trim();
        if (choice.equals("0")) return;

        try {
            int index = Integer.parseInt(choice) - 1;
            if (index >= 0 && index < favorites.size()) {
                BookInfo removed = favorites.get(index);
                favoritesService.removeFavorite(index);
                writer.write("✅ Книга удалена: " + removed.getTitle());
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

    private void clearAllFavorites() {
        if (favoritesService.getAllFavorites().isEmpty()) {
            writer.write("Список и так пуст.");
            writer.finish();
            return;
        }
        writer.write("Вы уверены? Все избранные книги будут удалены. (да/нет): ");
        writer.finish();

        String confirm = reader.readInput().trim().toLowerCase();
        if (confirm.equals("да") || confirm.equals("yes")) {
            favoritesService.clearFavorites();
            writer.write("✅ Избранное очищено.");
        } else {
            writer.write("Отмена.");
        }
        writer.finish();
    }
}