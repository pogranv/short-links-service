package org.example.cli;

import org.example.model.Link;
import org.example.model.User;
import org.example.service.LinkService;
import org.example.service.UserService;

import java.awt.Desktop;
import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Scanner;

/**
 * Консольный интерфейс пользователя (CLI).
 * Обрабатывает команды пользователя и взаимодействует с сервисами.
 */
public class CLI {
    private final LinkService linkService;
    private final UserService userService;
    private final Scanner scanner;

    /**
     * Создает новый CLI интерфейс.
     * 
     * @param linkService сервис для работы со ссылками
     * @param userService сервис для работы с пользователями
     */
    public CLI(LinkService linkService, UserService userService) {
        this.linkService = linkService;
        this.userService = userService;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Запускает основной цикл обработки команд пользователя.
     */
    public void run() {
        printWelcome();
        initializeUser();
        printHelp();

        while (true) {
            try {
                System.out.print("\n> ");
                String command = scanner.nextLine().trim();

                if (command.isEmpty()) {
                    continue;
                }

                String[] parts = command.split("\\s+", 2);
                String cmd = parts[0].toLowerCase();
                String args = parts.length > 1 ? parts[1] : "";

                try {
                    switch (cmd) {
                        case "create":
                            handleCreate(args);
                            break;
                        case "open":
                            handleOpen(args);
                            break;
                        case "list":
                            handleList();
                            break;
                        case "edit":
                            handleEdit(args);
                            break;
                        case "delete":
                            handleDelete(args);
                            break;
                        case "switch":
                            handleSwitch(args);
                            break;
                        case "whoami":
                            handleWhoami();
                            break;
                        case "newuser":
                            handleNewUser();
                            break;
                        case "help":
                            printHelp();
                            break;
                        case "exit":
                            System.out.println("До свидания!");
                            return;
                        default:
                            System.out.println("Неизвестная команда. Введите 'help' для справки.");
                    }
                } catch (Exception e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }
            } catch (java.util.NoSuchElementException e) {
                System.out.println("\nВвод прерван. Завершение работы.");
                break;
            }
        }
    }

    private void initializeUser() {
        System.out.println("Инициализация пользователя...");
        User user = userService.initializeSession();
        System.out.println("Ваш UUID: " + user.getId());
        System.out.println("Сохраните этот UUID для доступа к вашим ссылкам в будущем.");
        System.out.println("Вы можете переключаться между пользователями командой 'switch <uuid>' или создать нового командой 'newuser'.\n");
    }

    private void printWelcome() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║         Сервис сокращения ссылок                         ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private void printHelp() {
        System.out.println("\nДоступные команды:");
        System.out.println("  create <url> [limit]  - Создать короткую ссылку (опционально указать лимит переходов)");
        System.out.println("  open <shortCode>      - Открыть ссылку в браузере");
        System.out.println("  list                  - Показать все ваши ссылки");
        System.out.println("  edit <id> <limit>    - Изменить лимит переходов для ссылки");
        System.out.println("  delete <id>          - Удалить ссылку");
        System.out.println("  switch <uuid>        - Переключиться на другого пользователя по UUID");
        System.out.println("  whoami               - Показать UUID текущего пользователя");
        System.out.println("  newuser              - Создать нового пользователя и переключиться на него");
        System.out.println("  help                  - Показать эту справку");
        System.out.println("  exit                  - Выход из программы");
        System.out.println("\nПримеры:");
        System.out.println("  create https://example.com 100");
        System.out.println("  open 3DZHeG");
        System.out.println("  edit abc123 50");
        System.out.println("  switch 550e8400-e29b-41d4-a716-446655440000");
        System.out.println("  newuser");
    }

    private void handleCreate(String args) {
        if (args.isEmpty()) {
            System.out.println("Использование: create <url> [limit]");
            return;
        }

        String[] parts = args.split("\\s+");
        String url = parts[0];
        OptionalInt limit = OptionalInt.empty();

        if (parts.length > 1) {
            try {
                limit = OptionalInt.of(Integer.parseInt(parts[1]));
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: некорректный лимит переходов");
                return;
            }
        }

        try {
            User currentUser = userService.getCurrentUserOrThrow();
            Link link = linkService.createShortLink(url, currentUser.getId(), limit);
            System.out.println("\n✓ Ссылка успешно создана!");
            System.out.println("  Короткая ссылка: " + link.getShortCode());
            System.out.println("  Оригинальный URL: " + link.getOriginalUrl());
            System.out.println("  Лимит переходов: " + link.getClickLimit());
            System.out.println("  Истекает: " + link.getExpiresAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        } catch (IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleOpen(String args) {
        if (args.isEmpty()) {
            System.out.println("Использование: open <shortCode>");
            return;
        }

        String shortCode = args.trim();
        
        try {
            User currentUser = userService.getCurrentUserOrThrow();
            Optional<Link> linkOpt = linkService.getLinkByShortCode(shortCode);

            if (linkOpt.isEmpty()) {
                System.out.println("Ссылка не найдена.");
                return;
            }

            Link link = linkOpt.get();

            // Проверка на истечение времени жизни
            if (link.isExpired()) {
                System.out.println("Время жизни ссылки истекло. Ссылка была автоматически удалена.");
                linkService.cleanupExpiredLinks();
                return;
            }

            // Проверка лимита переходов
            if (link.isClickLimitExceeded()) {
                System.out.println("Лимит переходов исчерпан! Ссылка больше недоступна.");
                System.out.println("   Использовано переходов: " + link.getClicks() + " / " + link.getClickLimit());
                return;
            }

            // Выполняем редирект с проверкой прав доступа
            Optional<String> urlOpt = linkService.redirectForUser(shortCode, currentUser.getId());

            if (urlOpt.isEmpty()) {
                System.out.println("Не удалось выполнить редирект.");
                return;
            }

            String url = urlOpt.get();
            
            // Получаем обновленную информацию о ссылке для отображения
            Link updatedLink = linkService.getLinkByShortCode(shortCode).orElse(link);

            System.out.println("Переход выполнен успешно!");
            System.out.println("   Переходов: " + updatedLink.getClicks() + " / " + updatedLink.getClickLimit());
            
            if (updatedLink.getClicks() >= updatedLink.getClickLimit()) {
                System.out.println("Внимание: Лимит переходов достигнут! Ссылка больше недоступна.");
            }

            try {
                Desktop.getDesktop().browse(new URI(url));
                System.out.println("   Открываю: " + url);
            } catch (Exception e) {
                System.out.println("Ошибка при открытии браузера: " + e.getMessage());
                System.out.println("   URL для ручного ввода: " + url);
            }
        } catch (IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleList() {
        // Очистка истекших ссылок перед отображением
        linkService.cleanupExpiredLinks();
        User currentUser = userService.getCurrentUserOrThrow();
        List<Link> links = linkService.getUserLinks(currentUser.getId());

        if (links.isEmpty()) {
            System.out.println("У вас пока нет созданных ссылок или все они истекли и были удалены.");
            System.out.println("Используйте команду 'create <url> [limit]' для создания новой ссылки.");
            return;
        }

        System.out.println("\nВаши ссылки:\n");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (int i = 0; i < links.size(); i++) {
            Link link = links.get(i);
            String shortCode = link.getShortCode();
            String clicks = link.getClicks() + "/" + link.getClickLimit();
            String expires = link.getExpiresAt().format(formatter);
            String id = link.getId();
            String status = "Активна";

            if (link.isExpired()) {
                status = "Истекла";
            } else if (link.isClickLimitExceeded()) {
                status = "Лимит";
            } else if (!link.isActive()) {
                status = "Неактивна";
            }

            System.out.println("┌─────────────────────────────────────────────────────────────────────────");
            System.out.println("│ Ссылка #" + (i + 1));
            System.out.println("├─────────────────────────────────────────────────────────────────────────");
            System.out.printf("│ %-15s %s%n", "ID:", id);
            System.out.printf("│ %-15s %s%n", "Короткий код:", shortCode);
            System.out.printf("│ %-15s %s%n", "URL:", link.getOriginalUrl());
            System.out.printf("│ %-15s %s%n", "Переходы:", clicks);
            System.out.printf("│ %-15s %d%n", "Лимит:", link.getClickLimit());
            System.out.printf("│ %-15s %s%n", "Истекает:", expires);
            System.out.printf("│ %-15s %s%n", "Статус:", status);
            System.out.println("└─────────────────────────────────────────────────────────────────────────");
            
            if (i < links.size() - 1) {
                System.out.println();
            }
        }
    }

    private void handleEdit(String args) {
        if (args.isEmpty()) {
            System.out.println("Использование: edit <linkId> <newLimit>");
            return;
        }

        String[] parts = args.split("\\s+");
        if (parts.length < 2) {
            System.out.println("Использование: edit <linkId> <newLimit>");
            return;
        }

        String linkId = parts[0];
        try {
            int newLimit = Integer.parseInt(parts[1]);
            User currentUser = userService.getCurrentUserOrThrow();
            boolean success = linkService.updateClickLimit(linkId, currentUser.getId(), newLimit);

            if (success) {
                System.out.println("Лимит переходов успешно обновлен!");
            } else {
                System.out.println("Ошибка: ссылка не найдена или у вас нет прав на её редактирование.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: некорректный лимит переходов");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleDelete(String args) {
        if (args.isEmpty()) {
            System.out.println("Использование: delete <linkId>");
            return;
        }

        String linkId = args.trim();
        User currentUser = userService.getCurrentUserOrThrow();
        boolean success = linkService.deleteLink(linkId, currentUser.getId());

        if (success) {
            System.out.println("Ссылка успешно удалена!");
        } else {
            System.out.println("Ошибка: ссылка не найдена или у вас нет прав на её удаление.");
        }
    }

    /**
     * Обрабатывает команду переключения пользователя.
     * 
     * @param args UUID пользователя для переключения
     */
    private void handleSwitch(String args) {
        if (args.isEmpty()) {
            System.out.println("Использование: switch <uuid>");
            System.out.println("Пример: switch 550e8400-e29b-41d4-a716-446655440000");
            return;
        }

        String uuidString = args.trim();
        try {
            User user = userService.switchToUser(uuidString);
            System.out.println("Переключено на пользователя: " + user.getId());
            System.out.println("Теперь вы работаете с ссылками этого пользователя.");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: некорректный формат UUID. UUID должен быть в формате: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx");
            System.out.println("Пример: 550e8400-e29b-41d4-a716-446655440000");
        }
    }

    /**
     * Обрабатывает команду отображения текущего пользователя.
     */
    private void handleWhoami() {
        Optional<User> currentUserOpt = userService.getCurrentUser();
        if (currentUserOpt.isPresent()) {
            User currentUser = currentUserOpt.get();
            System.out.println("Текущий пользователь: " + currentUser.getId());
            int linkCount = linkService.getUserLinks(currentUser.getId()).size();
            System.out.println("Количество ваших ссылок: " + linkCount);
        } else {
            System.out.println("Пользователь не инициализирован.");
        }
    }

    /**
     * Обрабатывает команду создания нового пользователя.
     */
    private void handleNewUser() {
        User newUser = userService.createAndSwitchToNewUser();
        System.out.println("Создан новый пользователь!");
        System.out.println("UUID: " + newUser.getId());
        System.out.println("Сохраните этот UUID для доступа к вашим ссылкам в будущем.");
        System.out.println("Вы переключены на нового пользователя.");
    }
}
