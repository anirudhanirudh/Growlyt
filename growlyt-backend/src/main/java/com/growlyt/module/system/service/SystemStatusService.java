package com.growlyt.module.system.service;

import com.growlyt.module.system.dto.SystemStatusResponse;
import com.growlyt.module.system.dto.SystemStatusResponse.ComponentStatus;
import com.growlyt.module.system.dto.SystemStatusResponse.SystemMetrics;
import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.info.BuildProperties;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.ThreadMXBean;
import java.sql.Connection;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Service for retrieving system status and health information.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemStatusService {

    private final DataSource dataSource;
    private final RedisConnectionFactory redisConnectionFactory;
    private final Environment environment;
    private final Optional<BuildProperties> buildProperties;

    @Value("${growlyt.api.version:1.0.0}")
    private String apiVersion;

    private final Instant startTime = Instant.now();

    /**
     * Get comprehensive system status.
     */
    public SystemStatusResponse getSystemStatus() {
        Map<String, ComponentStatus> components = new HashMap<>();

        // Check database
        components.put("database", checkDatabase());

        // Check Redis
        components.put("redis", checkRedis());

        // Determine overall status
        String overallStatus = components.values().stream()
                .allMatch(c -> "UP".equals(c.getStatus()))
                ? "UP"
                : components.values().stream().anyMatch(c -> "DOWN".equals(c.getStatus()))
                ? "DOWN"
                : "DEGRADED";

        return SystemStatusResponse.builder()
                .status(overallStatus)
                .version(getVersion())
                .environment(getEnvironment())
                .startedAt(startTime)
                .uptimeSeconds(getUptimeSeconds())
                .components(components)
                .metrics(collectMetrics())
                .build();
    }

    /**
     * Get simple version information.
     */
    public Map<String, String> getVersionInfo() {
        Map<String, String> info = new HashMap<>();
        info.put("version", getVersion());
        info.put("environment", getEnvironment());
        info.put("name", "Growlyt Backend");
        return info;
    }

    private ComponentStatus checkDatabase() {
        Instant now = Instant.now();
        try {
            try (Connection connection = dataSource.getConnection()) {
                boolean valid = connection.isValid(5);
                if (valid) {
                    String dbInfo = connection.getMetaData().getDatabaseProductName() + " " +
                            connection.getMetaData().getDatabaseProductVersion();
                    return ComponentStatus.builder()
                            .name("PostgreSQL")
                            .status("UP")
                            .details("Connected to database - " + dbInfo)
                            .lastChecked(now)
                            .build();
                }
            }
        } catch (Exception e) {
            log.error("Database health check failed: {}", e.getMessage());
            return ComponentStatus.builder()
                    .name("PostgreSQL")
                    .status("DOWN")
                    .details("Connection failed: " + e.getMessage())
                    .lastChecked(now)
                    .build();
        }

        return ComponentStatus.builder()
                .name("PostgreSQL")
                .status("DOWN")
                .details("Connection validation failed")
                .lastChecked(now)
                .build();
    }

    private ComponentStatus checkRedis() {
        Instant now = Instant.now();
        try {
            var connection = redisConnectionFactory.getConnection();
            String pong = connection.ping();
            connection.close();

            if ("PONG".equals(pong)) {
                return ComponentStatus.builder()
                        .name("Redis")
                        .status("UP")
                        .details("Connected and responding")
                        .lastChecked(now)
                        .build();
            }
        } catch (Exception e) {
            log.error("Redis health check failed: {}", e.getMessage());
            return ComponentStatus.builder()
                    .name("Redis")
                    .status("DOWN")
                    .details("Connection failed: " + e.getMessage())
                    .lastChecked(now)
                    .build();
        }

        return ComponentStatus.builder()
                .name("Redis")
                .status("DOWN")
                .details("Unexpected response")
                .lastChecked(now)
                .build();
    }

    private SystemMetrics collectMetrics() {
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();

        long heapUsed = memoryBean.getHeapMemoryUsage().getUsed() / (1024 * 1024);
        long heapMax = memoryBean.getHeapMemoryUsage().getMax() / (1024 * 1024);
        double memoryPercent = heapMax > 0 ? (double) heapUsed / heapMax * 100 : 0;

        int dbActive = 0;
        int dbIdle = 0;
        if (dataSource instanceof HikariDataSource hikari) {
            var pool = hikari.getHikariPoolMXBean();
            if (pool != null) {
                dbActive = pool.getActiveConnections();
                dbIdle = pool.getIdleConnections();
            }
        }

        return SystemMetrics.builder()
                .heapMemoryUsedMb(heapUsed)
                .heapMemoryMaxMb(heapMax)
                .memoryUsagePercent(Math.round(memoryPercent * 10.0) / 10.0)
                .availableProcessors(osBean.getAvailableProcessors())
                .systemLoadAverage(Math.round(osBean.getSystemLoadAverage() * 100.0) / 100.0)
                .activeThreads(threadBean.getThreadCount())
                .dbConnectionsActive(dbActive)
                .dbConnectionsIdle(dbIdle)
                .build();
    }

    private String getVersion() {
        return buildProperties.map(BuildProperties::getVersion).orElse(apiVersion);
    }

    private String getEnvironment() {
        String[] profiles = environment.getActiveProfiles();
        if (profiles.length > 0) {
            return profiles[0];
        }
        return "default";
    }

    private long getUptimeSeconds() {
        return java.time.Duration.between(startTime, Instant.now()).getSeconds();
    }
}
