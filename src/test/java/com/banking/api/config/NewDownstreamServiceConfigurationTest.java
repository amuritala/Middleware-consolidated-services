package com.banking.api.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.env.MockEnvironment;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NewDownstreamServiceConfigurationTest {
    @Test
    void resolvesDefaultAndConfiguredUrlsForNewServices() throws Exception {
        var environment = new MockEnvironment();
        environment.getPropertySources().addFirst(new MapPropertySource("test", Map.of()));
        for (var source : new YamlPropertySourceLoader()
                .load("application", new ClassPathResource("application.yml"))) {
            environment.getPropertySources().addLast(source);
        }

        assertEquals("http://localhost:9093/", environment.getProperty("exchange-rate.service.url"));
        assertEquals("http://localhost:9092/", environment.getProperty("corporate-deposit.service.url"));
        assertEquals("http://localhost:9094/", environment.getProperty("flex-loan.service.url"));

        environment.getPropertySources().replace("test", new MapPropertySource("test", Map.of(
                "EXCHANGE_RATE_SERVICE_URL", "http://example.test:19093/",
                "CORPORATE_DEPOSIT_SERVICE_URL", "http://example.test:19092/",
                "FLEX_LOAN_SERVICE_URL", "http://example.test:19094/"
        )));

        assertEquals("http://example.test:19093/", environment.getProperty("exchange-rate.service.url"));
        assertEquals("http://example.test:19092/", environment.getProperty("corporate-deposit.service.url"));
        assertEquals("http://example.test:19094/", environment.getProperty("flex-loan.service.url"));
    }
}
