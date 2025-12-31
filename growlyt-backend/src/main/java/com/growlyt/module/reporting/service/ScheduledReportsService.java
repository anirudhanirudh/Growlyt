package com.growlyt.module.reporting.service;

import com.growlyt.module.reporting.dto.ScheduledReportRequest;
import com.growlyt.module.reporting.dto.ScheduledReportResponse;
import com.growlyt.module.reporting.entity.*;
import com.growlyt.module.reporting.mapper.ScheduledReportMapper;
import com.growlyt.module.reporting.repository.ReportRepository;
import com.growlyt.module.reporting.repository.ScheduledReportRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing scheduled report deliveries.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduledReportsService {

    private final ScheduledReportRepository scheduledReportRepository;
    private final ReportRepository reportRepository;
    private final ScheduledReportMapper scheduledReportMapper;
    private final ReportGenerationService reportGenerationService;

    /**
     * Create a new scheduled report.
     */
    @Transactional
    public ScheduledReportResponse createSchedule(UUID organizationId, ScheduledReportRequest request) {
        // Validate report exists
        Report report = reportRepository.findById(request.getReportId())
                .orElseThrow(() -> new EntityNotFoundException("Report not found: " + request.getReportId()));

        ScheduledReport schedule = scheduledReportMapper.toEntity(request);
        schedule.setOrganizationId(organizationId);
        schedule.setIsActive(true);
        schedule.setNextSendAt(calculateNextSendTime(
                request.getScheduleType(),
                request.getScheduleDay(),
                request.getScheduleTime(),
                request.getTimezone()
        ));

        ScheduledReport saved = scheduledReportRepository.save(schedule);
        log.info("Created scheduled report {} for organization {}", saved.getId(), organizationId);

        ScheduledReportResponse response = scheduledReportMapper.toResponse(saved);
        response.setReportName(report.getName());
        return response;
    }

    /**
     * Get a scheduled report by ID.
     */
    @Transactional(readOnly = true)
    public ScheduledReportResponse getSchedule(UUID scheduleId) {
        ScheduledReport schedule = scheduledReportRepository.findById(scheduleId)
                .orElseThrow(() -> new EntityNotFoundException("Schedule not found: " + scheduleId));

        ScheduledReportResponse response = scheduledReportMapper.toResponse(schedule);
        reportRepository.findById(schedule.getReportId())
                .ifPresent(r -> response.setReportName(r.getName()));

        return response;
    }

    /**
     * Get all scheduled reports for an organization.
     */
    @Transactional(readOnly = true)
    public Page<ScheduledReportResponse> getSchedules(UUID organizationId, Pageable pageable) {
        Page<ScheduledReport> schedules = scheduledReportRepository.findByOrganizationId(
                organizationId, pageable);

        return schedules.map(s -> {
            ScheduledReportResponse response = scheduledReportMapper.toResponse(s);
            reportRepository.findById(s.getReportId())
                    .ifPresent(r -> response.setReportName(r.getName()));
            return response;
        });
    }

    /**
     * Get active scheduled reports for an organization.
     */
    @Transactional(readOnly = true)
    public List<ScheduledReportResponse> getActiveSchedules(UUID organizationId) {
        List<ScheduledReport> schedules = scheduledReportRepository.findActiveByOrganization(organizationId);

        return schedules.stream()
                .map(s -> {
                    ScheduledReportResponse response = scheduledReportMapper.toResponse(s);
                    reportRepository.findById(s.getReportId())
                            .ifPresent(r -> response.setReportName(r.getName()));
                    return response;
                })
                .toList();
    }

    /**
     * Update a scheduled report.
     */
    @Transactional
    public ScheduledReportResponse updateSchedule(UUID scheduleId, ScheduledReportRequest request) {
        ScheduledReport schedule = scheduledReportRepository.findById(scheduleId)
                .orElseThrow(() -> new EntityNotFoundException("Schedule not found: " + scheduleId));

        scheduledReportMapper.updateEntity(schedule, request);

        // Recalculate next send time
        schedule.setNextSendAt(calculateNextSendTime(
                request.getScheduleType() != null ? request.getScheduleType() : schedule.getScheduleType(),
                request.getScheduleDay() != null ? request.getScheduleDay() : schedule.getScheduleDay(),
                request.getScheduleTime() != null ? request.getScheduleTime() : schedule.getScheduleTime(),
                request.getTimezone() != null ? request.getTimezone() : schedule.getTimezone()
        ));

        ScheduledReport saved = scheduledReportRepository.save(schedule);
        log.info("Updated scheduled report {}", scheduleId);

        ScheduledReportResponse response = scheduledReportMapper.toResponse(saved);
        reportRepository.findById(saved.getReportId())
                .ifPresent(r -> response.setReportName(r.getName()));

        return response;
    }

    /**
     * Pause a scheduled report.
     */
    @Transactional
    public ScheduledReportResponse pauseSchedule(UUID scheduleId) {
        ScheduledReport schedule = scheduledReportRepository.findById(scheduleId)
                .orElseThrow(() -> new EntityNotFoundException("Schedule not found: " + scheduleId));

        schedule.setIsActive(false);
        ScheduledReport saved = scheduledReportRepository.save(schedule);

        log.info("Paused scheduled report {}", scheduleId);

        ScheduledReportResponse response = scheduledReportMapper.toResponse(saved);
        reportRepository.findById(saved.getReportId())
                .ifPresent(r -> response.setReportName(r.getName()));

        return response;
    }

    /**
     * Resume a scheduled report.
     */
    @Transactional
    public ScheduledReportResponse resumeSchedule(UUID scheduleId) {
        ScheduledReport schedule = scheduledReportRepository.findById(scheduleId)
                .orElseThrow(() -> new EntityNotFoundException("Schedule not found: " + scheduleId));

        schedule.setIsActive(true);
        schedule.setNextSendAt(calculateNextSendTime(
                schedule.getScheduleType(),
                schedule.getScheduleDay(),
                schedule.getScheduleTime(),
                schedule.getTimezone()
        ));

        ScheduledReport saved = scheduledReportRepository.save(schedule);
        log.info("Resumed scheduled report {}", scheduleId);

        ScheduledReportResponse response = scheduledReportMapper.toResponse(saved);
        reportRepository.findById(saved.getReportId())
                .ifPresent(r -> response.setReportName(r.getName()));

        return response;
    }

    /**
     * Delete a scheduled report.
     */
    @Transactional
    public void deleteSchedule(UUID scheduleId) {
        ScheduledReport schedule = scheduledReportRepository.findById(scheduleId)
                .orElseThrow(() -> new EntityNotFoundException("Schedule not found: " + scheduleId));

        scheduledReportRepository.delete(schedule);
        log.info("Deleted scheduled report {}", scheduleId);
    }

    /**
     * Process due scheduled reports (runs every 5 minutes).
     * Note: No @Transactional here - each report is processed in its own transaction
     * to prevent one failure from rolling back all reports.
     */
    @Scheduled(fixedRate = 300000) // 5 minutes
    public void processDueReports() {
        log.debug("Checking for due scheduled reports");

        Instant now = Instant.now();
        List<ScheduledReport> dueReports = scheduledReportRepository.findDueReports(now);

        if (dueReports.isEmpty()) {
            return;
        }

        log.info("Processing {} due scheduled reports", dueReports.size());

        for (ScheduledReport schedule : dueReports) {
            try {
                processScheduledReport(schedule);
            } catch (Exception e) {
                log.error("Failed to process scheduled report {}: {}", schedule.getId(), e.getMessage());
                handleFailure(schedule);
            }
        }
    }

    /**
     * Process a single scheduled report.
     */
    private void processScheduledReport(ScheduledReport schedule) {
        log.info("Processing scheduled report {} for organization {}",
                schedule.getId(), schedule.getOrganizationId());

        // Generate and send the report
        // Extract emails from recipients
        List<String> emails = schedule.getRecipients().stream()
                .map(r -> r.get("email"))
                .filter(e -> e != null && !e.isEmpty())
                .toList();

        try {
            var generateRequest = new com.growlyt.module.reporting.dto.GenerateReportRequest();
            generateRequest.setReportId(schedule.getReportId());
            generateRequest.setSendToEmails(emails);
            generateRequest.setIncludeComparison(true);

            reportGenerationService.generateReport(schedule.getOrganizationId(), generateRequest);

            // Update schedule for next run
            Instant nextSendAt = calculateNextSendTime(
                    schedule.getScheduleType(),
                    schedule.getScheduleDay(),
                    schedule.getScheduleTime(),
                    schedule.getTimezone()
            );

            scheduledReportRepository.updateAfterSuccessfulSend(
                    schedule.getId(),
                    Instant.now(),
                    nextSendAt
            );

            log.info("Successfully processed scheduled report {}, next run at {}",
                    schedule.getId(), nextSendAt);

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate report: " + e.getMessage(), e);
        }
    }

    /**
     * Handle a failed scheduled report.
     */
    private void handleFailure(ScheduledReport schedule) {
        scheduledReportRepository.incrementRetryCount(schedule.getId());

        if (schedule.getRetryCount() >= schedule.getMaxRetries() - 1) {
            log.warn("Max retries exceeded for scheduled report {}, deactivating", schedule.getId());
            scheduledReportRepository.deactivate(schedule.getId());
        }
    }

    /**
     * Calculate the next send time based on schedule configuration.
     */
    private Instant calculateNextSendTime(ScheduleType type, Integer scheduleDay,
                                          LocalTime scheduleTime, String timezone) {
        ZoneId zone = ZoneId.of(timezone != null ? timezone : "UTC");
        ZonedDateTime now = ZonedDateTime.now(zone);
        LocalTime time = scheduleTime != null ? scheduleTime : LocalTime.of(9, 0);

        ZonedDateTime nextSend;

        switch (type) {
            case DAILY:
                nextSend = now.toLocalDate().atTime(time).atZone(zone);
                if (nextSend.isBefore(now) || nextSend.isEqual(now)) {
                    nextSend = nextSend.plusDays(1);
                }
                break;

            case WEEKLY:
                int dayOfWeek = scheduleDay != null ? scheduleDay : 1; // Default Monday
                DayOfWeek targetDay = DayOfWeek.of(dayOfWeek == 0 ? 7 : dayOfWeek);
                nextSend = now.toLocalDate()
                        .with(TemporalAdjusters.nextOrSame(targetDay))
                        .atTime(time)
                        .atZone(zone);
                if (nextSend.isBefore(now) || nextSend.isEqual(now)) {
                    nextSend = nextSend.plusWeeks(1);
                }
                break;

            case MONTHLY:
                int dayOfMonth = scheduleDay != null ? Math.min(scheduleDay, 28) : 1;
                nextSend = now.toLocalDate()
                        .withDayOfMonth(1)
                        .plusMonths(now.getDayOfMonth() >= dayOfMonth ? 1 : 0)
                        .withDayOfMonth(dayOfMonth)
                        .atTime(time)
                        .atZone(zone);
                break;

            case QUARTERLY:
                // Send on first day of each quarter
                int currentQuarter = (now.getMonthValue() - 1) / 3;
                int nextQuarterMonth = ((currentQuarter + 1) % 4) * 3 + 1;
                int year = currentQuarter == 3 ? now.getYear() + 1 : now.getYear();
                nextSend = LocalDate.of(year, nextQuarterMonth, 1)
                        .atTime(time)
                        .atZone(zone);
                break;

            default:
                nextSend = now.plusDays(1).toLocalDate().atTime(time).atZone(zone);
        }

        return nextSend.toInstant();
    }
}
