package org.example;

import org.example.config.AppConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AppConfigTest {
    @Test
    void testConfigLoading() {
        AppConfig config = AppConfig.getInstance();
        
        assertNotNull(config);
        assertTrue(config.getLinkTTLHours() > 0);
        assertTrue(config.getDefaultClickLimit() > 0);
        assertTrue(config.getShortCodeLength() > 0);
        assertTrue(config.getCleanupIntervalMinutes() > 0);
        
        // Проверяем значения по умолчанию или из config.properties
        assertEquals(24, config.getLinkTTLHours());
        assertEquals(100, config.getDefaultClickLimit());
        assertEquals(6, config.getShortCodeLength());
        assertEquals(5, config.getCleanupIntervalMinutes());
    }
    
    @Test
    void testSingleton() {
        AppConfig config1 = AppConfig.getInstance();
        AppConfig config2 = AppConfig.getInstance();
        
        assertSame(config1, config2);
    }
}

