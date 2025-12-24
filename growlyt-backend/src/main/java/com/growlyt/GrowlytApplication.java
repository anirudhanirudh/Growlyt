package com.growlyt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point for the Growlyt Backend application.
 *
 * Growlyt is an AI-powered digital marketing platform that transforms
 * business ideas into lead-generating machines with dual website architecture,
 * autonomous content creation, SEO execution, and comprehensive marketing automation.
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableCaching
@EnableAsync
@EnableScheduling
@ConfigurationPropertiesScan
public class GrowlytApplication {

    public static void main(String[] args) {
        SpringApplication.run(GrowlytApplication.class, args);
    }
}
