package org.example;

import org.example.repository.LinkRepository;
import org.example.repository.UserRepository;
import org.example.service.CleanupService;
import org.example.service.LinkService;
import org.example.service.UserService;
import org.example.cli.CLI;

/**
 * Главный класс приложения.
 * Инициализирует все компоненты системы и запускает CLI интерфейс.
 */
public class Main {
    public static void main(String[] args) {
        // Инициализация репозиториев
        LinkRepository linkRepository = new LinkRepository();
        UserRepository userRepository = new UserRepository();

        // Инициализация сервисов
        LinkService linkService = new LinkService(linkRepository);
        UserService userService = new UserService(userRepository);

        // Запуск фоновой задачи для очистки истекших ссылок
        CleanupService cleanupService = new CleanupService(linkService);
        cleanupService.start();

        // Запуск CLI
        CLI cli = new CLI(linkService, userService);
        
        // Добавляем shutdown hook для корректного завершения
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            cleanupService.stop();
            System.out.println("\nПриложение завершено.");
        }));

        try {
            cli.run();
        } finally {
            cleanupService.stop();
        }
    }
}