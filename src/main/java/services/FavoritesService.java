package services;

import model.BookInfo;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FavoritesService {
    private static final String FILE_PATH = "favorites.json";
    private List<BookInfo> favorites;

    public FavoritesService() {
        this.favorites = loadFavorites();
    }

    public void addFavorite(BookInfo book) {
        if (!isFavorite(book.getTitle())) {
            favorites.add(book);
            saveFavorites();
        }
    }

    public boolean isFavorite(String title) {
        for (BookInfo book : favorites) {
            if (book.getTitle().equalsIgnoreCase(title)) {
                return true;
            }
        }
        return false;
    }

    public List<BookInfo> getAllFavorites() {
        return new ArrayList<>(favorites);
    }

    public boolean removeFavorite(int index) {
        if (index >= 0 && index < favorites.size()) {
            favorites.remove(index);
            saveFavorites();
            return true;
        }
        return false;
    }

    public void clearFavorites() {
        favorites.clear();
        saveFavorites();
    }

    private void saveFavorites() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (BookInfo book : favorites) {
                writer.println(book.getTitle() + "|" + book.getAuthors() + "|" + book.getCategories());
            }
        } catch (IOException e) {
            System.err.println("Ошибка сохранения избранного: " + e.getMessage());
        }
    }

    private List<BookInfo> loadFavorites() {
        List<BookInfo> loaded = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return loaded;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 3);
                if (parts.length == 3) {
                    loaded.add(new BookInfo(parts[0], parts[1], parts[2]));
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка загрузки избранного: " + e.getMessage());
        }
        return loaded;
    }
}