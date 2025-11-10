package org.example.model;

import java.util.UUID;

/**
 * Модель пользователя системы.
 * Каждый пользователь имеет уникальный UUID для идентификации.
 */
public class User {
    private final UUID id;

    /**
     * Создает нового пользователя с указанным UUID.
     * 
     * @param id уникальный идентификатор пользователя
     */
    public User(UUID id) {
        this.id = id;
    }

    /**
     * Возвращает UUID пользователя.
     * 
     * @return UUID пользователя
     */
    public UUID getId() {
        return id;
    }
}
