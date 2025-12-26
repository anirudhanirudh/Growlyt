package com.growlyt.module.content.service;

import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.entity.*;
import com.growlyt.module.content.mapper.ContentCalendarMapper;
import com.growlyt.module.content.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContentCalendarService {

    private final ContentCalendarRepository calendarRepository;
    private final ArticleRepository articleRepository;
    private final ContentBriefRepository briefRepository;
    private final OrganizationRepository organizationRepository;
    private final ContentCalendarMapper calendarMapper;
    private final ArticleService articleService;

    @Transactional(readOnly = true)
    public ContentCalendarResponse getCalendar(UUID organizationId, YearMonth month) {
        YearMonth targetMonth = month != null ? month : YearMonth.now();
        LocalDate startDate = targetMonth.atDay(1);
        LocalDate endDate = targetMonth.atEndOfMonth();

        List<ContentCalendar> entries = calendarRepository.findByDateRange(
                organizationId, startDate, endDate);

        // Calculate stats
        long scheduled = entries.stream()
                .filter(e -> e.getStatus().equals("SCHEDULED"))
                .count();
        long published = entries.stream()
                .filter(e -> e.getStatus().equals("PUBLISHED"))
                .count();
        long draftsDue = entries.stream()
                .filter(e -> e.getArticle() != null &&
                        e.getArticle().getStatus() == ContentStatus.DRAFT &&
                        e.getScheduledDate().isBefore(LocalDate.now().plusDays(7)))
                .count();
        long overdue = entries.stream()
                .filter(e -> e.getStatus().equals("SCHEDULED") &&
                        e.getScheduledDate().isBefore(LocalDate.now()))
                .count();

        ContentCalendarResponse.CalendarStats stats = ContentCalendarResponse.CalendarStats.builder()
                .scheduledThisMonth((int) scheduled)
                .publishedThisMonth((int) published)
                .draftsDue((int) draftsDue)
                .overdue((int) overdue)
                .build();

        // Generate recommendations
        List<ContentCalendarResponse.Recommendation> recommendations = generateRecommendations(organizationId, entries, targetMonth);

        return ContentCalendarResponse.builder()
                .month(targetMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")))
                .entries(calendarMapper.toCalendarEntryList(entries))
                .stats(stats)
                .recommendations(recommendations)
                .build();
    }

    @Transactional
    public ContentCalendarResponse.CalendarEntry createEntry(UUID organizationId, CreateCalendarEntryRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        ContentCalendar.ContentCalendarBuilder builder = ContentCalendar.builder()
                .organization(organization)
                .scheduledDate(request.getScheduledDate())
                .scheduledTime(request.getScheduledTime())
                .timezone(request.getTimezone() != null ? request.getTimezone() : "UTC")
                .autoGenerate(request.getAutoGenerate() != null && request.getAutoGenerate())
                .autoPublish(request.getAutoPublish() != null && request.getAutoPublish())
                .notes(request.getNotes())
                .status("SCHEDULED");

        if (request.getArticleId() != null) {
            Article article = articleRepository.findById(request.getArticleId())
                    .orElseThrow(() -> new EntityNotFoundException("Article not found: " + request.getArticleId()));
            builder.article(article);
        }

        if (request.getBriefId() != null) {
            ContentBrief brief = briefRepository.findById(request.getBriefId())
                    .orElseThrow(() -> new EntityNotFoundException("Brief not found: " + request.getBriefId()));
            builder.brief(brief);
        }

        ContentCalendar entry = builder.build();
        entry = calendarRepository.save(entry);

        log.info("Calendar entry created for organization {}: {} on {}",
                organizationId, entry.getId(), request.getScheduledDate());

        return calendarMapper.toCalendarEntry(entry);
    }

    @Transactional
    public ContentCalendarResponse.CalendarEntry updateEntry(UUID entryId, CreateCalendarEntryRequest request) {
        ContentCalendar entry = calendarRepository.findById(entryId)
                .orElseThrow(() -> new EntityNotFoundException("Calendar entry not found: " + entryId));

        if (request.getScheduledDate() != null) {
            entry.setScheduledDate(request.getScheduledDate());
        }
        if (request.getScheduledTime() != null) {
            entry.setScheduledTime(request.getScheduledTime());
        }
        if (request.getTimezone() != null) {
            entry.setTimezone(request.getTimezone());
        }
        if (request.getAutoGenerate() != null) {
            entry.setAutoGenerate(request.getAutoGenerate());
        }
        if (request.getAutoPublish() != null) {
            entry.setAutoPublish(request.getAutoPublish());
        }
        if (request.getNotes() != null) {
            entry.setNotes(request.getNotes());
        }
        if (request.getArticleId() != null) {
            Article article = articleRepository.findById(request.getArticleId())
                    .orElseThrow(() -> new EntityNotFoundException("Article not found: " + request.getArticleId()));
            entry.setArticle(article);
        }
        if (request.getBriefId() != null) {
            ContentBrief brief = briefRepository.findById(request.getBriefId())
                    .orElseThrow(() -> new EntityNotFoundException("Brief not found: " + request.getBriefId()));
            entry.setBrief(brief);
        }

        entry = calendarRepository.save(entry);
        return calendarMapper.toCalendarEntry(entry);
    }

    @Transactional
    public void deleteEntry(UUID entryId) {
        if (!calendarRepository.existsById(entryId)) {
            throw new EntityNotFoundException("Calendar entry not found: " + entryId);
        }
        calendarRepository.deleteById(entryId);
    }

    @Transactional
    public ContentCalendarResponse.CalendarEntry reschedule(UUID entryId, LocalDate newDate, LocalTime newTime) {
        ContentCalendar entry = calendarRepository.findById(entryId)
                .orElseThrow(() -> new EntityNotFoundException("Calendar entry not found: " + entryId));

        entry.setScheduledDate(newDate);
        if (newTime != null) {
            entry.setScheduledTime(newTime);
        }

        entry = calendarRepository.save(entry);

        log.info("Calendar entry {} rescheduled to {}", entryId, newDate);

        return calendarMapper.toCalendarEntry(entry);
    }

    @Transactional(readOnly = true)
    public List<ContentCalendarResponse.CalendarEntry> getUpcoming(UUID organizationId, int limit) {
        List<ContentCalendar> entries = calendarRepository.findUpcoming(
                organizationId, LocalDate.now(), PageRequest.of(0, limit));
        return calendarMapper.toCalendarEntryList(entries);
    }

    @Transactional(readOnly = true)
    public List<ContentCalendarResponse.CalendarEntry> getOverdue(UUID organizationId) {
        List<ContentCalendar> entries = calendarRepository.findOverdueEntries(organizationId, LocalDate.now());
        return calendarMapper.toCalendarEntryList(entries);
    }

    @Scheduled(cron = "0 */15 * * * *") // Every 15 minutes
    @Transactional
    public void processScheduledPublications() {
        // Get all organizations and process their scheduled publications
        List<Organization> organizations = organizationRepository.findAll();

        for (Organization org : organizations) {
            try {
                List<ContentCalendar> dueEntries = calendarRepository.findEntriesNeedingPublish(
                        org.getId(), LocalDate.now());

                for (ContentCalendar entry : dueEntries) {
                    try {
                        if (entry.getAutoPublish() && entry.getArticle() != null) {
                            Article article = entry.getArticle();
                            if (article.getStatus() == ContentStatus.SCHEDULED ||
                                article.getStatus() == ContentStatus.DRAFT ||
                                article.getStatus() == ContentStatus.REVIEW) {

                                articleService.publishArticle(article.getId());
                                entry.setStatus("PUBLISHED");
                                calendarRepository.save(entry);

                                log.info("Auto-published article {} from calendar entry {}",
                                        article.getId(), entry.getId());
                            }
                        }
                    } catch (Exception e) {
                        log.error("Failed to auto-publish article for entry {}", entry.getId(), e);
                    }
                }
            } catch (Exception e) {
                log.error("Failed to process scheduled publications for org {}", org.getId(), e);
            }
        }
    }

    private List<ContentCalendarResponse.Recommendation> generateRecommendations(
            UUID organizationId, List<ContentCalendar> entries, YearMonth month) {
        List<ContentCalendarResponse.Recommendation> recommendations = new ArrayList<>();

        // Check publishing frequency
        int scheduledCount = entries.size();
        int workingDays = countWorkingDays(month);
        double postsPerWeek = (double) scheduledCount / (workingDays / 5.0);

        if (postsPerWeek < 2) {
            recommendations.add(ContentCalendarResponse.Recommendation.builder()
                    .type("FREQUENCY")
                    .message("Publishing frequency is below recommended level")
                    .current(String.format("%.1f posts/week", postsPerWeek))
                    .recommended("2-3 posts/week for optimal growth")
                    .build());
        }

        // Check for content gaps (no content for 7+ days)
        Set<LocalDate> scheduledDates = new HashSet<>();
        for (ContentCalendar entry : entries) {
            scheduledDates.add(entry.getScheduledDate());
        }

        int maxGap = findMaxContentGap(scheduledDates, month);
        if (maxGap > 7) {
            recommendations.add(ContentCalendarResponse.Recommendation.builder()
                    .type("GAP")
                    .message("Content gap detected in your calendar")
                    .current(maxGap + " days without content")
                    .recommended("Fill gaps to maintain consistent publishing")
                    .build());
        }

        // Check for content variety
        Map<ContentType, Long> typeDistribution = new HashMap<>();
        for (ContentCalendar entry : entries) {
            if (entry.getArticle() != null && entry.getArticle().getContentType() != null) {
                typeDistribution.merge(entry.getArticle().getContentType(), 1L, Long::sum);
            } else if (entry.getBrief() != null && entry.getBrief().getContentType() != null) {
                typeDistribution.merge(entry.getBrief().getContentType(), 1L, Long::sum);
            }
        }

        if (typeDistribution.size() < 3 && scheduledCount >= 5) {
            recommendations.add(ContentCalendarResponse.Recommendation.builder()
                    .type("VARIETY")
                    .message("Consider diversifying content types")
                    .current(typeDistribution.size() + " content types")
                    .recommended("Mix of blog posts, guides, listicles, etc.")
                    .build());
        }

        // Check for overdue content
        long overdueCount = entries.stream()
                .filter(e -> e.getStatus().equals("SCHEDULED") &&
                        e.getScheduledDate().isBefore(LocalDate.now()))
                .count();

        if (overdueCount > 0) {
            recommendations.add(ContentCalendarResponse.Recommendation.builder()
                    .type("OVERDUE")
                    .message("You have overdue content")
                    .current(overdueCount + " items overdue")
                    .recommended("Publish or reschedule overdue content")
                    .build());
        }

        return recommendations;
    }

    private int countWorkingDays(YearMonth month) {
        int count = 0;
        LocalDate date = month.atDay(1);
        LocalDate end = month.atEndOfMonth();

        while (!date.isAfter(end)) {
            DayOfWeek day = date.getDayOfWeek();
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                count++;
            }
            date = date.plusDays(1);
        }
        return count;
    }

    private int findMaxContentGap(Set<LocalDate> scheduledDates, YearMonth month) {
        if (scheduledDates.isEmpty()) return month.lengthOfMonth();

        List<LocalDate> sortedDates = new ArrayList<>(scheduledDates);
        Collections.sort(sortedDates);

        int maxGap = 0;

        // Gap from start of month
        LocalDate monthStart = month.atDay(1);
        if (!sortedDates.isEmpty()) {
            long gapFromStart = java.time.temporal.ChronoUnit.DAYS.between(monthStart, sortedDates.get(0));
            maxGap = Math.max(maxGap, (int) gapFromStart);
        }

        // Gaps between dates
        for (int i = 1; i < sortedDates.size(); i++) {
            long gap = java.time.temporal.ChronoUnit.DAYS.between(sortedDates.get(i-1), sortedDates.get(i));
            maxGap = Math.max(maxGap, (int) gap);
        }

        // Gap to end of month
        LocalDate monthEnd = month.atEndOfMonth();
        if (!sortedDates.isEmpty()) {
            long gapToEnd = java.time.temporal.ChronoUnit.DAYS.between(sortedDates.get(sortedDates.size()-1), monthEnd);
            maxGap = Math.max(maxGap, (int) gapToEnd);
        }

        return maxGap;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getCalendarStats(UUID organizationId) {
        Map<String, Object> stats = new HashMap<>();

        YearMonth currentMonth = YearMonth.now();
        LocalDate monthStart = currentMonth.atDay(1);
        LocalDate monthEnd = currentMonth.atEndOfMonth();

        List<ContentCalendar> thisMonth = calendarRepository.findByDateRange(
                organizationId, monthStart, monthEnd);

        stats.put("scheduledThisMonth", thisMonth.stream()
                .filter(e -> e.getStatus().equals("SCHEDULED")).count());
        stats.put("publishedThisMonth", thisMonth.stream()
                .filter(e -> e.getStatus().equals("PUBLISHED")).count());
        stats.put("overdue", calendarRepository.countOverdue(organizationId, LocalDate.now()));

        // Upcoming 7 days
        List<ContentCalendar> upcoming = calendarRepository.findUpcoming(
                organizationId, LocalDate.now(), PageRequest.of(0, 100));
        long upcomingWeek = upcoming.stream()
                .filter(e -> e.getScheduledDate().isBefore(LocalDate.now().plusDays(8)))
                .count();
        stats.put("upcomingWeek", upcomingWeek);

        return stats;
    }
}
