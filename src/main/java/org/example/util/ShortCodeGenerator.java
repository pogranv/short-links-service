package org.example.util;

import java.security.SecureRandom;
import java.util.UUID;

/**
 * Утилита для генерации уникальных коротких кодов ссылок.
 * Использует SecureRandom для криптографически стойкой генерации.
 */
public class ShortCodeGenerator {
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom random = new SecureRandom();

    /**
     * Генерирует короткий код указанной длины.
     * 
     * @param length длина кода
     * @param userId UUID пользователя (используется для seed)
     * @return сгенерированный короткий код
     */
    public static String generateShortCode(int length, UUID userId) {
        // Используем UUID пользователя как часть seed для уникальности
        long seed = userId.getMostSignificantBits() ^ System.currentTimeMillis();
        random.setSeed(seed);

        StringBuilder code = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            code.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return code.toString();
    }

    /**
     * Генерирует уникальный короткий код, проверяя его на уникальность.
     * 
     * @param length длина кода
     * @param userId UUID пользователя
     * @param existsChecker функция для проверки существования кода
     * @return уникальный короткий код
     */
    public static String generateUniqueShortCode(int length, UUID userId, java.util.function.Predicate<String> existsChecker) {
        String code;
        int attempts = 0;
        do {
            code = generateShortCode(length, userId);
            attempts++;
            if (attempts > 100) {
                // Если не удалось сгенерировать уникальный код, добавляем timestamp
                code = code + System.currentTimeMillis() % 10000;
            }
        } while (existsChecker.test(code) && attempts < 1000);
        return code;
    }
}
