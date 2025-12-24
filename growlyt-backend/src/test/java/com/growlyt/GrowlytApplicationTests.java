package com.growlyt;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Basic application tests that don't require full context loading.
 *
 * Full integration tests with Spring Boot context and PostgreSQL entities
 * should use Testcontainers with PostgreSQL, not H2, due to PostgreSQL-specific
 * types (arrays, jsonb) in entity mappings.
 */
class GrowlytApplicationTests {

    @Test
    void applicationClassExists() {
        // Verify the main application class exists
        assertNotNull(GrowlytApplication.class);
    }

    @Test
    void applicationHasMainMethod() throws NoSuchMethodException {
        // Verify main method exists
        assertNotNull(GrowlytApplication.class.getMethod("main", String[].class));
    }

    @Test
    void applicationAnnotationsPresent() {
        // Verify required annotations are present
        assertTrue(
                GrowlytApplication.class.isAnnotationPresent(
                        org.springframework.boot.autoconfigure.SpringBootApplication.class),
                "Application class should be annotated with @SpringBootApplication"
        );
    }
}
