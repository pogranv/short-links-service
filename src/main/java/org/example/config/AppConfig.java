package org.example.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Класс конфигурации приложения.
 * Реализует паттерн Singleton для единой точки доступа к настройкам.
 * Загружает параметры из файла config.properties.
 */
public class AppConfig {
    private int linkTTLHours;
    private int defaultClickLimit;
    private int shortCodeLength;
    private int cleanupIntervalMinutes;

    private static AppConfig instance;

    /**
     * Приватный конструктор для реализации паттерна Singleton.
     */
    private AppConfig() {
        loadConfig();
    }

    /**
     * Возвращает единственный экземпляр конфигурации (Singleton).
     * 
     * @return экземпляр AppConfig
     */
    public static AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    private void loadConfig() {
        Properties props = new Properties();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (inputStream == null) {
                // Используем значения по умолчанию
                setDefaults();
                return;
            }

            props.load(inputStream);
            this.linkTTLHours = Integer.parseInt(props.getProperty("linkTTLHours", "24"));
            this.defaultClickLimit = Integer.parseInt(props.getProperty("defaultClickLimit", "100"));
            this.shortCodeLength = Integer.parseInt(props.getProperty("shortCodeLength", "6"));
            this.cleanupIntervalMinutes = Integer.parseInt(props.getProperty("cleanupIntervalMinutes", "5"));
        } catch (IOException | NumberFormatException e) {
            System.err.println("Ошибка загрузки конфигурации: " + e.getMessage());
            setDefaults();
        }
    }

    private void setDefaults() {
        this.linkTTLHours = 24;
        this.defaultClickLimit = 100;
        this.shortCodeLength = 6;
        this.cleanupIntervalMinutes = 5;
    }

    /**
     * Возвращает время жизни ссылки в часах.
     * 
     * @return время жизни ссылки в часах
     */
    public int getLinkTTLHours() {
        return linkTTLHours;
    }

    /**
     * Возвращает лимит переходов по умолчанию.
     * 
     * @return лимит переходов по умолчанию
     */
    public int getDefaultClickLimit() {
        return defaultClickLimit;
    }

    /**
     * Возвращает длину короткого кода ссылки.
     * 
     * @return длина короткого кода
     */
    public int getShortCodeLength() {
        return shortCodeLength;
    }

    /**
     * Возвращает интервал очистки истекших ссылок в минутах.
     * 
     * @return интервал очистки в минутах
     */
    public int getCleanupIntervalMinutes() {
        return cleanupIntervalMinutes;
    }
}
