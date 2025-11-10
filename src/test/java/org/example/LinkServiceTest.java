package org.example;

import org.example.model.Link;
import org.example.repository.LinkRepository;
import org.example.repository.UserRepository;
import org.example.service.LinkService;
import org.example.service.UserService;
import org.example.util.UrlValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class LinkServiceTest {
    private LinkRepository linkRepository;
    private UserRepository userRepository;
    private LinkService linkService;
    private UserService userService;
    private UUID testUserId;

    @BeforeEach
    void setUp() {
        linkRepository = new LinkRepository();
        userRepository = new UserRepository();
        linkService = new LinkService(linkRepository);
        userService = new UserService(userRepository);
        testUserId = UUID.randomUUID();
        userService.getOrCreateUser(testUserId);
    }

    @Test
    void testCreateShortLink() {
        String originalUrl = "https://example.com";
        Link link = linkService.createShortLink(originalUrl, testUserId, OptionalInt.empty());
        
        assertNotNull(link);
        assertEquals(originalUrl, link.getOriginalUrl());
        assertEquals(testUserId, link.getUserId());
        assertNotNull(link.getShortCode());
        assertTrue(link.getShortCode().length() >= 6);
        assertTrue(link.isActive());
        assertEquals(0, link.getClicks());
    }

    @Test
    void testUniqueShortCodesForDifferentUsers() {
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();
        
        Link link1 = linkService.createShortLink("https://example.com", userId1, OptionalInt.empty());
        Link link2 = linkService.createShortLink("https://example.com", userId2, OptionalInt.empty());
        
        assertNotEquals(link1.getShortCode(), link2.getShortCode());
    }

    @Test
    void testRedirect() {
        Link link = linkService.createShortLink("https://example.com", testUserId, OptionalInt.of(5));
        String shortCode = link.getShortCode();
        
        Optional<String> url = linkService.redirectForUser(shortCode, testUserId);
        assertTrue(url.isPresent());
        assertEquals("https://example.com", url.get());
        
        Link updatedLink = linkService.getLinkByShortCode(shortCode).orElse(null);
        assertNotNull(updatedLink);
        assertEquals(1, updatedLink.getClicks());
    }

    @Test
    void testClickLimit() {
        Link link = linkService.createShortLink("https://example.com", testUserId, OptionalInt.of(2));
        String shortCode = link.getShortCode();
        
        // Первый переход
        assertTrue(linkService.redirectForUser(shortCode, testUserId).isPresent());
        Link link1 = linkService.getLinkByShortCode(shortCode).orElse(null);
        assertNotNull(link1);
        assertEquals(1, link1.getClicks());
        assertTrue(link1.isActive());
        
        // Второй переход - лимит исчерпан
        assertTrue(linkService.redirectForUser(shortCode, testUserId).isPresent());
        Link link2 = linkService.getLinkByShortCode(shortCode).orElse(null);
        assertNotNull(link2);
        assertEquals(2, link2.getClicks());
        assertFalse(link2.isActive());
        
        // Третий переход - должна быть заблокирована
        assertFalse(linkService.redirectForUser(shortCode, testUserId).isPresent());
    }

    @Test
    void testGetUserLinks() {
        linkService.createShortLink("https://example.com", testUserId, OptionalInt.empty());
        linkService.createShortLink("https://google.com", testUserId, OptionalInt.empty());
        
        UUID otherUserId = UUID.randomUUID();
        linkService.createShortLink("https://github.com", otherUserId, OptionalInt.empty());
        
        List<Link> userLinks = linkService.getUserLinks(testUserId);
        assertEquals(2, userLinks.size());
    }

    @Test
    void testUpdateClickLimit() {
        Link link = linkService.createShortLink("https://example.com", testUserId, OptionalInt.of(5));
        String linkId = link.getId();
        
        // Увеличиваем лимит
        boolean success = linkService.updateClickLimit(linkId, testUserId, 10);
        assertTrue(success);
        
        Link updatedLink = linkService.getLinkByShortCode(link.getShortCode()).orElse(null);
        assertNotNull(updatedLink);
        assertEquals(10, updatedLink.getClickLimit());
    }

    @Test
    void testUpdateClickLimitWrongUser() {
        Link link = linkService.createShortLink("https://example.com", testUserId, OptionalInt.of(5));
        UUID otherUserId = UUID.randomUUID();
        
        boolean success = linkService.updateClickLimit(link.getId(), otherUserId, 10);
        assertFalse(success);
    }

    @Test
    void testDeleteLink() {
        Link link = linkService.createShortLink("https://example.com", testUserId, OptionalInt.empty());
        String linkId = link.getId();
        String shortCode = link.getShortCode();
        
        boolean success = linkService.deleteLink(linkId, testUserId);
        assertTrue(success);
        
        Optional<Link> deletedLink = linkService.getLinkByShortCode(shortCode);
        assertFalse(deletedLink.isPresent());
    }

    @Test
    void testDeleteLinkWrongUser() {
        Link link = linkService.createShortLink("https://example.com", testUserId, OptionalInt.empty());
        UUID otherUserId = UUID.randomUUID();
        
        boolean success = linkService.deleteLink(link.getId(), otherUserId);
        assertFalse(success);
    }

    @Test
    void testRedirectForUserWrongUser() {
        Link link = linkService.createShortLink("https://example.com", testUserId, OptionalInt.empty());
        String shortCode = link.getShortCode();
        UUID otherUserId = UUID.randomUUID();
        
        // Попытка открыть чужую ссылку должна выбрасывать исключение
        assertThrows(IllegalArgumentException.class, () -> {
            linkService.redirectForUser(shortCode, otherUserId);
        });
    }

    @Test
    void testInvalidUrl() {
        // Пустой URL должен выбрасывать исключение
        assertThrows(IllegalArgumentException.class, () -> {
            linkService.createShortLink("", testUserId, OptionalInt.empty());
        });
        
        // null URL должен выбрасывать исключение
        assertThrows(IllegalArgumentException.class, () -> {
            linkService.createShortLink(null, testUserId, OptionalInt.empty());
        });
    }

    @Test
    void testUrlNormalization() {
        Link link = linkService.createShortLink("example.com", testUserId, OptionalInt.empty());
        assertTrue(link.getOriginalUrl().startsWith("http"));
    }

    @Test
    void testUrlValidator() {
        assertTrue(UrlValidator.isValidUrl("https://example.com"));
        assertTrue(UrlValidator.isValidUrl("http://example.com"));
        assertFalse(UrlValidator.isValidUrl("not-a-url"));
        assertFalse(UrlValidator.isValidUrl(null));
        assertFalse(UrlValidator.isValidUrl(""));
    }
}

