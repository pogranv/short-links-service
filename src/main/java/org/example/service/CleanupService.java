package org.example.service;

import org.example.config.AppConfig;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Сервис для автоматической очистки истекших ссылок.
 * Запускает фоновую задачу, которая периодически удаляет ссылки с истекшим временем жизни.
 */
public class CleanupService {
    private final LinkService linkService;
    private final ScheduledExecutorService scheduler;
    private final AppConfig config;

    /**
     * Создает новый сервис очистки.
     * 
     * @param linkService сервис для работы со ссылками
     */
    public CleanupService(LinkService linkService) {
        this.linkService = linkService;
        this.config = AppConfig.getInstance();
        this.scheduler = Executors.newScheduledThreadPool(1);
    }

    /**
     * Запускает фоновую задачу для периодической очистки истекших ссылок.
     * Интервал очистки настраивается в конфигурации.
     */
    public void start() {
        scheduler.scheduleAtFixedRate(
            () -> {
                try {
                    linkService.cleanupExpiredLinks();
                } catch (Exception e) {
                    System.err.println("Ошибка при очистке истекших ссылок: " + e.getMessage());
                }
            },
            config.getCleanupIntervalMinutes(),
            config.getCleanupIntervalMinutes(),
            TimeUnit.MINUTES
        );
    }

    /**
     * Останавливает фоновую задачу очистки.
     */
    public void stop() {
        scheduler.shutdown();
    }
}
