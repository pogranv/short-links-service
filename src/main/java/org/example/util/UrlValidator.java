package org.example.util;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Утилита для валидации и нормализации URL.
 * 
 */
public class UrlValidator {
    /**
     * Проверяет, является ли строка валидным URL.
     * 
     * @param url строка для проверки
     * @return true, если строка является валидным HTTP/HTTPS URL
     */
    public static boolean isValidUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }

        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            return scheme != null && (scheme.equals("http") || scheme.equals("https"));
        } catch (URISyntaxException e) {
            return false;
        }
    }

    /**
     * Нормализует URL, добавляя протокол https:// если он отсутствует.
     * 
     * @param url URL для нормализации
     * @return нормализованный URL
     */
    public static String normalizeUrl(String url) {
        if (url == null) {
            return null;
        }
        url = url.trim();
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        return url;
    }
}
