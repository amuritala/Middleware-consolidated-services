package com.banking.api.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.env.MockEnvironment;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountClassServiceConfigurationTest {
    @Test
    void resolvesDefaultAndConfiguredUrl() throws Exception {
        var environment = new MockEnvironment();
        environment.getPropertySources().addFirst(new MapPropertySource("test", Map.of()));
        for (var source : new YamlPropertySourceLoader()
                .load("application", new ClassPathResource("application.yml"))) {
            environment.getPropertySources().addLast(source);
        }
        assertEquals("http://localhost:9089/", environment.getProperty("account-class.service.url"));
        environment.getPropertySources().replace("test",
                new MapPropertySource("test", Map.of("ACCOUNT_CLASS_SERVICE_URL", "http://example.test:1234/")));
        assertEquals("http://example.test:1234/", environment.getProperty("account-class.service.url"));
    }
}
