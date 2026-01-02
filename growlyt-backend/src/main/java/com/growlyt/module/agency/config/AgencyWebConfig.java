package com.growlyt.module.agency.config;

import com.growlyt.module.agency.security.DataIsolationInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web configuration for agency module.
 * Registers interceptors and other web-related configurations.
 */
@Configuration
@RequiredArgsConstructor
public class AgencyWebConfig implements WebMvcConfigurer {

    private final DataIsolationInterceptor dataIsolationInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Apply data isolation interceptor to all API endpoints
        registry.addInterceptor(dataIsolationInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/v1/auth/**",
                        "/api/v1/public/**",
                        "/api/health",
                        "/api/info"
                );
    }
}
