package org.example.repository;

import org.example.model.User;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Репозиторий для хранения и управления пользователями.
 * Использует ConcurrentHashMap для потокобезопасного хранения данных в памяти.
 */
public class UserRepository {
    private final Map<UUID, User> users = new ConcurrentHashMap<>();

    /**
     * Создает нового пользователя или возвращает существующего по UUID.
     * 
     * @param userId UUID пользователя
     * @return объект пользователя
     */
    public User createOrGet(UUID userId) {
        return users.computeIfAbsent(userId, User::new);
    }

    /**
     * Находит пользователя по UUID.
     * 
     * @param userId UUID пользователя
     * @return Optional с пользователем, если найден
     */
    public Optional<User> findById(UUID userId) {
        return Optional.ofNullable(users.get(userId));
    }
}
