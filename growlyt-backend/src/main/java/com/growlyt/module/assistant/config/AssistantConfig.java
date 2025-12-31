package com.growlyt.module.assistant.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Configuration for AI Assistant module.
 * RestTemplate is configured globally in RestTemplateConfig.
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AssistantConfig {
}
