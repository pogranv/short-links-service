package org.example.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Модель ссылки, представляющая короткую ссылку с оригинальным URL.
 * Содержит информацию о лимитах переходов, времени жизни и статусе ссылки.
 * 
 */
public class Link {
    private final String id;
    private final String originalUrl;
    private final String shortCode;
    private final UUID userId;
    private int clickLimit;
    private int clicks;
    private final LocalDateTime createdAt;
    private final LocalDateTime expiresAt;
    private boolean isActive;

    /**
     * Создает новую ссылку.
     * 
     * @param originalUrl оригинальный URL
     * @param shortCode короткий код ссылки
     * @param userId UUID пользователя-владельца
     * @param clickLimit лимит переходов
     * @param expiresAt время истечения ссылки
     */
    public Link(String originalUrl, String shortCode, UUID userId, int clickLimit, LocalDateTime expiresAt) {
        this.id = UUID.randomUUID().toString();
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.userId = userId;
        this.clickLimit = clickLimit;
        this.clicks = 0;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = expiresAt;
        this.isActive = true;
    }

    /**
     * Возвращает уникальный идентификатор ссылки.
     * 
     * @return идентификатор ссылки
     */
    public String getId() {
        return id;
    }

    /**
     * Возвращает оригинальный URL.
     * 
     * @return оригинальный URL
     */
    public String getOriginalUrl() {
        return originalUrl;
    }

    /**
     * Возвращает короткий код ссылки.
     * 
     * @return короткий код
     */
    public String getShortCode() {
        return shortCode;
    }

    /**
     * Возвращает UUID пользователя-владельца ссылки.
     * 
     * @return UUID пользователя
     */
    public UUID getUserId() {
        return userId;
    }

    /**
     * Возвращает лимит переходов.
     * 
     * @return лимит переходов
     */
    public int getClickLimit() {
        return clickLimit;
    }

    /**
     * Устанавливает новый лимит переходов.
     * 
     * @param clickLimit новый лимит переходов
     */
    public void setClickLimit(int clickLimit) {
        this.clickLimit = clickLimit;
    }

    /**
     * Возвращает текущее количество переходов.
     * 
     * @return количество переходов
     */
    public int getClicks() {
        return clicks;
    }

    /**
     * Увеличивает счетчик переходов на 1.
     * Автоматически деактивирует ссылку, если лимит достигнут.
     */
    public void incrementClicks() {
        this.clicks++;
        if (this.clicks >= this.clickLimit) {
            this.isActive = false;
        }
    }

    /**
     * Активирует ссылку, если она не истекла и лимит не превышен.
     */
    public void activate() {
        if (!isExpired() && clicks < clickLimit) {
            this.isActive = true;
        }
    }

    /**
     * Возвращает время создания ссылки.
     * 
     * @return время создания
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Возвращает время истечения ссылки.
     * 
     * @return время истечения
     */
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    /**
     * Проверяет, активна ли ссылка (не истекла и не деактивирована).
     * 
     * @return true, если ссылка активна
     */
    public boolean isActive() {
        return isActive && !isExpired();
    }

    /**
     * Проверяет, истекла ли ссылка.
     * 
     * @return true, если время жизни ссылки истекло
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Проверяет, превышен ли лимит переходов.
     * 
     * @return true, если лимит переходов превышен
     */
    public boolean isClickLimitExceeded() {
        return clicks >= clickLimit;
    }

    /**
     * Деактивирует ссылку.
     */
    public void deactivate() {
        this.isActive = false;
    }
}
