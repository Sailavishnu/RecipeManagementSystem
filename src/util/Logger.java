package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Lightweight application logger with consistent timestamps and severity tags.
 */
public final class Logger {
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Logger() {
    }

    public static void info(String message) {
        System.out.println(format("INFO", message));
    }

    public static void warn(String message) {
        System.out.println(format("WARN", message));
    }

    public static void error(String message) {
        System.err.println(format("ERROR", message));
    }

    public static void error(String message, Throwable throwable) {
        System.err.println(format("ERROR", message + (throwable != null ? ": " + throwable.getMessage() : "")));
    }

    private static String format(String level, String message) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        return String.format("[%s] [%s] %s", timestamp, level, message);
    }
}
