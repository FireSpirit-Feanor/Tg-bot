package console;

public interface BotWriter {
    void write(String message);
    
    // Метод для завершения вывода (отправить накопленное)
    default void finish() {
        // По умолчанию ничего не делает (для консоли не нужно)
    }
}