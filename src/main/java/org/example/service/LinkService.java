package org.example.service;

import org.example.config.AppConfig;
import org.example.model.Link;
import org.example.repository.LinkRepository;
import org.example.util.ShortCodeGenerator;
import org.example.util.UrlValidator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;

/**
 * Сервис для управления ссылками.
 * Предоставляет бизнес-логику для создания, редактирования, удаления ссылок
 * и выполнения редиректов с учетом лимитов и времени жизни.
 */
public class LinkService {
    private final LinkRepository linkRepository;
    private final AppConfig config;

    /**
     * Создает новый сервис для управления ссылками.
     * 
     * @param linkRepository репозиторий для хранения ссылок
     */
    public LinkService(LinkRepository linkRepository) {
        this.linkRepository = linkRepository;
        this.config = AppConfig.getInstance();
    }

    /**
     * Создает короткую ссылку из оригинального URL.
     * 
     * @param originalUrl оригинальный URL
     * @param userId UUID пользователя-владельца
     * @param clickLimit опциональный лимит переходов (если не указан, используется значение по умолчанию)
     * @return созданная ссылка
     * @throws IllegalArgumentException если URL некорректен или лимит невалиден
     */
    public Link createShortLink(String originalUrl, UUID userId, OptionalInt clickLimit) throws IllegalArgumentException {
        // Валидация и нормализация URL
        if (originalUrl == null || originalUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("URL не может быть пустым");
        }

        if (!UrlValidator.isValidUrl(originalUrl)) {
            String normalizedUrl = UrlValidator.normalizeUrl(originalUrl);
            if (!UrlValidator.isValidUrl(normalizedUrl)) {
                throw new IllegalArgumentException("Некорректный URL: " + originalUrl + ". URL должен начинаться с http:// или https://");
            }
            originalUrl = normalizedUrl;
        }

        // Валидация лимита переходов
        int limit = clickLimit.orElse(config.getDefaultClickLimit());
        if (limit <= 0) {
            throw new IllegalArgumentException("Лимит переходов должен быть больше 0");
        }
        if (limit > 1000000) {
            throw new IllegalArgumentException("Лимит переходов не может превышать 1,000,000");
        }

        // Вычисление времени истечения
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(config.getLinkTTLHours());
        
        // Генерация уникального короткого кода для пользователя
        String shortCode = ShortCodeGenerator.generateUniqueShortCode(
            config.getShortCodeLength(),
            userId,
            linkRepository::existsByShortCode
        );

        Link link = new Link(originalUrl, shortCode, userId, limit, expiresAt);
        linkRepository.save(link);
        return link;
    }

    /**
     * Получает ссылку по короткому коду.
     * 
     * @param shortCode короткий код ссылки
     * @return Optional с ссылкой, если найдена
     */
    public Optional<Link> getLinkByShortCode(String shortCode) {
        return linkRepository.findByShortCode(shortCode);
    }

    /**
     * Выполняет редирект по короткому коду с проверкой прав доступа.
     * Пользователь может открывать только свои ссылки.
     * Увеличивает счетчик переходов и проверяет лимиты и время жизни.
     * 
     * @param shortCode короткий код ссылки
     * @param userId UUID пользователя для проверки прав доступа
     * @return Optional с оригинальным URL, если редирект возможен
     * @throws IllegalArgumentException если у пользователя нет прав доступа к ссылке
     */
    public Optional<String> redirectForUser(String shortCode, UUID userId) throws IllegalArgumentException {
        Optional<Link> linkOpt = linkRepository.findByShortCode(shortCode);
        
        if (linkOpt.isEmpty()) {
            return Optional.empty();
        }

        Link link = linkOpt.get();

        // Проверка прав доступа
        if (!link.getUserId().equals(userId)) {
            throw new IllegalArgumentException("У вас нет доступа к этой ссылке. Вы можете открывать только свои ссылки.");
        }

        // Проверка на истечение времени жизни
        if (link.isExpired()) {
            linkRepository.delete(link);
            return Optional.empty();
        }

        // Проверка лимита переходов
        if (link.isClickLimitExceeded() || !link.isActive()) {
            return Optional.empty();
        }

        // Увеличиваем счетчик переходов
        link.incrementClicks();
        
        // Если после увеличения лимит исчерпан, деактивируем ссылку
        if (link.isClickLimitExceeded()) {
            link.deactivate();
        }
        
        return Optional.of(link.getOriginalUrl());
    }

    /**
     * Получает все ссылки пользователя.
     * 
     * @param userId UUID пользователя
     * @return список ссылок пользователя
     */
    public List<Link> getUserLinks(UUID userId) {
        return linkRepository.findByUserId(userId.toString());
    }

    /**
     * Обновляет лимит переходов для ссылки.
     * 
     * @param linkId идентификатор ссылки
     * @param userId UUID пользователя (для проверки прав доступа)
     * @param newLimit новый лимит переходов
     * @return true, если обновление выполнено успешно
     * @throws IllegalArgumentException если новый лимит невалиден
     */
    public boolean updateClickLimit(String linkId, UUID userId, int newLimit) {
        Optional<Link> linkOpt = linkRepository.findById(linkId);
        
        if (linkOpt.isEmpty()) {
            return false;
        }

        Link link = linkOpt.get();
        
        // Проверка прав доступа
        if (!link.getUserId().equals(userId)) {
            return false;
        }

        // Проверка на истечение времени жизни
        if (link.isExpired()) {
            linkRepository.delete(link);
            return false;
        }

        // Валидация нового лимита
        if (newLimit <= 0) {
            throw new IllegalArgumentException("Лимит переходов должен быть больше 0");
        }

        if (newLimit > 1000000) {
            throw new IllegalArgumentException("Лимит переходов не может превышать 1,000,000");
        }

        // Если новый лимит меньше текущего количества переходов, деактивируем ссылку
        if (link.getClicks() >= newLimit) {
            link.deactivate();
        } else {
            // Если ссылка была деактивирована из-за старого лимита, но новый лимит больше текущих переходов, активируем обратно
            if (!link.isActive() && link.getClicks() < newLimit && !link.isExpired()) {
                link.activate();
            }
        }

        link.setClickLimit(newLimit);
        return true;
    }

    /**
     * Удаляет ссылку.
     * 
     * @param linkId идентификатор ссылки
     * @param userId UUID пользователя (для проверки прав доступа)
     * @return true, если удаление выполнено успешно
     */
    public boolean deleteLink(String linkId, UUID userId) {
        Optional<Link> linkOpt = linkRepository.findById(linkId);
        
        if (linkOpt.isEmpty()) {
            return false;
        }

        Link link = linkOpt.get();
        
        // Проверка прав доступа
        if (!link.getUserId().equals(userId)) {
            return false;
        }

        linkRepository.delete(link);
        return true;
    }

    /**
     * Удаляет все истекшие ссылки из репозитория.
     */
    public void cleanupExpiredLinks() {
        linkRepository.deleteExpired();
    }
}
