package org.example.repository;

import org.example.model.Link;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Репозиторий для хранения и управления ссылками.
 * Использует ConcurrentHashMap для потокобезопасного хранения данных в памяти.
 */
public class LinkRepository {
    private final Map<String, Link> linksByShortCode = new ConcurrentHashMap<>();
    private final Map<String, Link> linksById = new ConcurrentHashMap<>();
    private final Map<String, List<Link>> linksByUserId = new ConcurrentHashMap<>();

    /**
     * Сохраняет ссылку в репозитории.
     * 
     * @param link ссылка для сохранения
     */
    public void save(Link link) {
        linksByShortCode.put(link.getShortCode(), link);
        linksById.put(link.getId(), link);
        linksByUserId.computeIfAbsent(link.getUserId().toString(), k -> new ArrayList<>()).add(link);
    }

    /**
     * Находит ссылку по короткому коду.
     * 
     * @param shortCode короткий код ссылки
     * @return Optional с ссылкой, если найдена
     */
    public Optional<Link> findByShortCode(String shortCode) {
        return Optional.ofNullable(linksByShortCode.get(shortCode));
    }

    /**
     * Находит ссылку по идентификатору.
     * 
     * @param id идентификатор ссылки
     * @return Optional с ссылкой, если найдена
     */
    public Optional<Link> findById(String id) {
        return Optional.ofNullable(linksById.get(id));
    }

    /**
     * Находит все ссылки пользователя.
     * 
     * @param userId идентификатор пользователя
     * @return список ссылок пользователя
     */
    public List<Link> findByUserId(String userId) {
        return linksByUserId.getOrDefault(userId, Collections.emptyList());
    }

    /**
     * Проверяет существование ссылки с указанным коротким кодом.
     * 
     * @param shortCode короткий код для проверки
     * @return true, если ссылка с таким кодом существует
     */
    public boolean existsByShortCode(String shortCode) {
        return linksByShortCode.containsKey(shortCode);
    }

    /**
     * Удаляет ссылку из репозитория.
     * 
     * @param link ссылка для удаления
     */
    public void delete(Link link) {
        linksByShortCode.remove(link.getShortCode());
        linksById.remove(link.getId());
        List<Link> userLinks = linksByUserId.get(link.getUserId().toString());
        if (userLinks != null) {
            userLinks.remove(link);
        }
    }

    /**
     * Возвращает все ссылки в репозитории.
     * 
     * @return список всех ссылок
     */
    public List<Link> findAll() {
        return new ArrayList<>(linksById.values());
    }

    /**
     * Удаляет все истекшие ссылки из репозитория.
     */
    public void deleteExpired() {
        List<Link> expiredLinks = findAll().stream()
                .filter(Link::isExpired)
                .collect(Collectors.toList());
        
        for (Link link : expiredLinks) {
            delete(link);
        }
    }
}
