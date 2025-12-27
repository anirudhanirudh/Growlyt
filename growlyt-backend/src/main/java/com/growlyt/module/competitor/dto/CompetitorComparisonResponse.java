package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.CompetitorComparisonSnapshot;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Response DTO for competitor comparison.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Competitor comparison response")
public class CompetitorComparisonResponse {

    @Schema(description = "Competitor ID")
    private UUID competitorId;

    @Schema(description = "Competitor name")
    private String competitorName;

    @Schema(description = "Snapshot date")
    private LocalDate snapshotDate;

    // Our Metrics
    @Schema(description = "Our traffic")
    private Long ourTraffic;

    @Schema(description = "Our keywords")
    private Integer ourKeywords;

    @Schema(description = "Our top 10 keywords")
    private Integer ourTop10Keywords;

    @Schema(description = "Our domain authority")
    private Integer ourDomainAuthority;

    @Schema(description = "Our content count")
    private Integer ourContentCount;

    @Schema(description = "Our backlinks")
    private Long ourBacklinks;

    // Their Metrics
    @Schema(description = "Their traffic")
    private Long theirTraffic;

    @Schema(description = "Their keywords")
    private Integer theirKeywords;

    @Schema(description = "Their top 10 keywords")
    private Integer theirTop10Keywords;

    @Schema(description = "Their domain authority")
    private Integer theirDomainAuthority;

    @Schema(description = "Their content count")
    private Integer theirContentCount;

    @Schema(description = "Their backlinks")
    private Long theirBacklinks;

    // Differences
    @Schema(description = "Traffic difference (positive = we're ahead)")
    private Long trafficDiff;

    @Schema(description = "Traffic difference percentage")
    private BigDecimal trafficDiffPercent;

    @Schema(description = "Keywords difference")
    private Integer keywordsDiff;

    @Schema(description = "Keywords difference percentage")
    private BigDecimal keywordsDiffPercent;

    @Schema(description = "Authority difference")
    private Integer authorityDiff;

    @Schema(description = "Content count difference")
    private Integer contentDiff;

    @Schema(description = "Backlinks difference")
    private Long backlinksDiff;

    // Overall
    @Schema(description = "Overall position (ahead, behind, competitive)")
    private String overallPosition;

    @Schema(description = "Are we ahead in traffic")
    private Boolean isAheadInTraffic;

    @Schema(description = "Are we ahead overall")
    private Boolean isAhead;

    /**
     * Create from entity.
     */
    public static CompetitorComparisonResponse fromEntity(CompetitorComparisonSnapshot snapshot, String competitorName) {
        return CompetitorComparisonResponse.builder()
                .competitorId(snapshot.getCompetitor().getId())
                .competitorName(competitorName)
                .snapshotDate(snapshot.getSnapshotDate())
                .ourTraffic(snapshot.getOurTraffic())
                .ourKeywords(snapshot.getOurKeywords())
                .ourTop10Keywords(snapshot.getOurTop10Keywords())
                .ourDomainAuthority(snapshot.getOurDomainAuthority())
                .ourContentCount(snapshot.getOurContentCount())
                .ourBacklinks(snapshot.getOurBacklinks())
                .theirTraffic(snapshot.getTheirTraffic())
                .theirKeywords(snapshot.getTheirKeywords())
                .theirTop10Keywords(snapshot.getTheirTop10Keywords())
                .theirDomainAuthority(snapshot.getTheirDomainAuthority())
                .theirContentCount(snapshot.getTheirContentCount())
                .theirBacklinks(snapshot.getTheirBacklinks())
                .trafficDiff(snapshot.getTrafficDiff())
                .trafficDiffPercent(snapshot.getTrafficDiffPercent())
                .keywordsDiff(snapshot.getKeywordsDiff())
                .keywordsDiffPercent(snapshot.getKeywordsDiffPercent())
                .authorityDiff(snapshot.getAuthorityDiff())
                .contentDiff(snapshot.getContentDiff())
                .backlinksDiff(snapshot.getBacklinksDiff())
                .overallPosition(snapshot.getOverallPosition())
                .isAheadInTraffic(snapshot.isAheadInTraffic())
                .isAhead(snapshot.isAhead())
                .build();
    }
}
