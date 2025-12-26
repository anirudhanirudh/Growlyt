package com.growlyt.module.content.controller;

import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.service.ContentCalendarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/calendar")
@RequiredArgsConstructor
@Tag(name = "Content Calendar", description = "Content scheduling and calendar APIs")
public class ContentCalendarController {

    private final ContentCalendarService calendarService;

    @GetMapping
    @Operation(summary = "Get content calendar for a month")
    public ResponseEntity<ContentCalendarResponse> getCalendar(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return ResponseEntity.ok(calendarService.getCalendar(organizationId, month));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get calendar statistics")
    public ResponseEntity<Map<String, Object>> getCalendarStats(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(calendarService.getCalendarStats(organizationId));
    }

    @GetMapping("/upcoming")
    @Operation(summary = "Get upcoming scheduled content")
    public ResponseEntity<List<ContentCalendarResponse.CalendarEntry>> getUpcoming(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "7") int limit) {
        return ResponseEntity.ok(calendarService.getUpcoming(organizationId, limit));
    }

    @GetMapping("/overdue")
    @Operation(summary = "Get overdue content")
    public ResponseEntity<List<ContentCalendarResponse.CalendarEntry>> getOverdue(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(calendarService.getOverdue(organizationId));
    }

    @PostMapping("/entries")
    @Operation(summary = "Create a calendar entry")
    public ResponseEntity<ContentCalendarResponse.CalendarEntry> createEntry(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateCalendarEntryRequest request) {
        return ResponseEntity.ok(calendarService.createEntry(organizationId, request));
    }

    @PutMapping("/entries/{entryId}")
    @Operation(summary = "Update a calendar entry")
    public ResponseEntity<ContentCalendarResponse.CalendarEntry> updateEntry(
            @PathVariable UUID entryId,
            @Valid @RequestBody CreateCalendarEntryRequest request) {
        return ResponseEntity.ok(calendarService.updateEntry(entryId, request));
    }

    @DeleteMapping("/entries/{entryId}")
    @Operation(summary = "Delete a calendar entry")
    public ResponseEntity<Void> deleteEntry(@PathVariable UUID entryId) {
        calendarService.deleteEntry(entryId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/entries/{entryId}/reschedule")
    @Operation(summary = "Reschedule a calendar entry")
    public ResponseEntity<ContentCalendarResponse.CalendarEntry> reschedule(
            @PathVariable UUID entryId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time) {
        return ResponseEntity.ok(calendarService.reschedule(entryId, date, time));
    }
}
