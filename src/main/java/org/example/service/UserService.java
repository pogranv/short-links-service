package org.example.service;

import org.example.model.User;
import org.example.repository.UserRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Сервис для управления пользователями и сессиями.
 * Предоставляет методы для создания и получения пользователей,
 * а также управления текущей сессией пользователя.
 */
public class UserService {
    private final UserRepository userRepository;
    private User currentUser;

    /**
     * Создает новый сервис для управления пользователями.
     * 
     * @param userRepository репозиторий для хранения пользователей
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Получает существующего пользователя или создает нового по UUID.
     * 
     * @param userId UUID пользователя
     * @return объект пользователя
     */
    public User getOrCreateUser(UUID userId) {
        return userRepository.createOrGet(userId);
    }

    /**
     * Создает нового пользователя с случайным UUID.
     * 
     * @return новый пользователь
     */
    public User createNewUser() {
        UUID userId = UUID.randomUUID();
        return userRepository.createOrGet(userId);
    }

    /**
     * Инициализирует текущую сессию, создавая нового пользователя.
     * 
     * @return созданный пользователь
     */
    public User initializeSession() {
        currentUser = createNewUser();
        return currentUser;
    }

    /**
     * Переключает текущую сессию на пользователя с указанным UUID.
     * Если пользователь не существует, он будет создан.
     * 
     * @param userId UUID пользователя
     * @return пользователь, на которого переключена сессия
     * @throws IllegalArgumentException если UUID имеет некорректный формат
     */
    public User switchToUser(UUID userId) throws IllegalArgumentException {
        currentUser = getOrCreateUser(userId);
        return currentUser;
    }

    /**
     * Переключает текущую сессию на пользователя с указанным UUID (строковое представление).
     * 
     * @param userIdString строковое представление UUID
     * @return пользователь, на которого переключена сессия
     * @throws IllegalArgumentException если UUID имеет некорректный формат
     */
    public User switchToUser(String userIdString) throws IllegalArgumentException {
        try {
            UUID userId = UUID.fromString(userIdString);
            return switchToUser(userId);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Некорректный формат UUID: " + userIdString, e);
        }
    }

    /**
     * Создает нового пользователя и переключает на него текущую сессию.
     * 
     * @return созданный пользователь
     */
    public User createAndSwitchToNewUser() {
        currentUser = createNewUser();
        return currentUser;
    }

    /**
     * Возвращает текущего пользователя сессии.
     * 
     * @return Optional с текущим пользователем, если сессия инициализирована
     */
    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    /**
     * Возвращает текущего пользователя сессии или выбрасывает исключение.
     * 
     * @return текущий пользователь
     * @throws IllegalStateException если сессия не инициализирована
     */
    public User getCurrentUserOrThrow() throws IllegalStateException {
        if (currentUser == null) {
            throw new IllegalStateException("Сессия не инициализирована. Используйте initializeSession() или switchToUser()");
        }
        return currentUser;
    }
}
