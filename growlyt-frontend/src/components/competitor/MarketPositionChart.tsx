'use client';

import { useState } from 'react';
import {
  BarChart3,
  TrendingUp,
  TrendingDown,
  Minus,
  RefreshCw,
  Users,
  Zap,
  Award,
  Target,
  ChevronDown,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  useMarketPosition,
  useCompetitors,
  useCompetitorComparison,
  useRefreshMarketPosition,
} from '@/hooks/useCompetitor';
import { cn, formatNumber, formatPercent } from '@/lib/utils';
import type { Competitor, CompetitorComparison, MarketPosition } from '@/types/competitor';

// ============================================
// Component
// ============================================

export function MarketPositionChart() {
  const [selectedCompetitorId, setSelectedCompetitorId] = useState<string | null>(null);

  const { data: marketPosition, isLoading: positionLoading } = useMarketPosition();
  const { data: competitors, isLoading: competitorsLoading } = useCompetitors();
  const { data: comparison, isLoading: comparisonLoading } = useCompetitorComparison(
    selectedCompetitorId || ''
  );

  const refreshPosition = useRefreshMarketPosition();

  const isLoading = positionLoading || competitorsLoading;

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-xl font-bold flex items-center gap-2">
            <BarChart3 className="h-5 w-5" />
            Market Position
          </h2>
          <p className="text-muted-foreground">
            Your standing against the competition
          </p>
        </div>
        <Button
          variant="outline"
          size="sm"
          onClick={() => refreshPosition.mutate()}
          disabled={refreshPosition.isPending}
        >
          <RefreshCw className={cn("h-4 w-4 mr-2", refreshPosition.isPending && "animate-spin")} />
          Refresh
        </Button>
      </div>

      {/* Summary Cards */}
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        <MetricCard
          title="Share of Voice"
          value={marketPosition?.shareOfVoicePercent}
          suffix="%"
          rank={marketPosition?.shareOfVoiceRank}
          totalCompetitors={marketPosition?.competitorCount}
          icon={Target}
          loading={isLoading}
        />
        <MetricCard
          title="Content Velocity"
          value={marketPosition?.ourPostsPerWeek}
          suffix="/week"
          rank={marketPosition?.contentVelocityRank}
          totalCompetitors={marketPosition?.competitorCount}
          compareValue={marketPosition?.avgCompetitorPostsPerWeek}
          compareLabel="avg"
          icon={Zap}
          loading={isLoading}
        />
        <MetricCard
          title="Domain Authority"
          value={marketPosition?.ourAuthority}
          rank={marketPosition?.authorityRank}
          totalCompetitors={marketPosition?.competitorCount}
          compareValue={marketPosition?.industryAvgAuthority}
          compareLabel="avg"
          icon={Award}
          loading={isLoading}
        />
        <MetricCard
          title="Traffic Position"
          value={formatNumber(marketPosition?.ourTraffic ?? 0)}
          rank={marketPosition?.trafficRank}
          totalCompetitors={marketPosition?.competitorCount}
          icon={Users}
          loading={isLoading}
          isFormatted
        />
      </div>

      {/* Competitor Rankings */}
      <Card>
        <CardHeader>
          <CardTitle className="text-lg">Share of Voice Rankings</CardTitle>
          <CardDescription>
            Keyword visibility compared to competitors
          </CardDescription>
        </CardHeader>
        <CardContent>
          {isLoading ? (
            <div className="space-y-4">
              {Array(5).fill(0).map((_, i) => (
                <div key={i} className="flex items-center gap-4">
                  <Skeleton className="h-4 w-8" />
                  <Skeleton className="h-8 w-8 rounded-full" />
                  <Skeleton className="h-4 flex-1" />
                  <Skeleton className="h-4 w-16" />
                </div>
              ))}
            </div>
          ) : marketPosition?.competitorRankings?.length ? (
            <div className="space-y-3">
              {/* Our position */}
              <div className="flex items-center gap-4 p-3 rounded-lg bg-primary/5 border-2 border-primary/20">
                <span className="text-sm font-bold w-8">#{marketPosition.overallRank || '-'}</span>
                <div className="h-8 w-8 rounded-full bg-primary text-primary-foreground flex items-center justify-center text-xs font-bold">
                  YOU
                </div>
                <div className="flex-1">
                  <Progress value={marketPosition.shareOfVoicePercent ?? 0} className="h-2" />
                </div>
                <span className="font-semibold text-sm w-16 text-right">
                  {formatPercent(marketPosition.shareOfVoicePercent ?? 0)}
                </span>
              </div>

              {/* Competitors */}
              {marketPosition.competitorRankings.map((ranking) => {
                const competitor = competitors?.content?.find((c) => c.id === ranking.competitorId);
                return (
                  <div
                    key={ranking.competitorId}
                    className="flex items-center gap-4 p-2 rounded-lg hover:bg-muted/50 transition-colors cursor-pointer"
                    onClick={() => setSelectedCompetitorId(ranking.competitorId)}
                  >
                    <span className="text-sm font-medium text-muted-foreground w-8">
                      #{ranking.rank}
                    </span>
                    <Avatar className="h-8 w-8">
                      <AvatarImage src={competitor?.logoUrl} />
                      <AvatarFallback className="text-xs">
                        {ranking.name?.charAt(0)?.toUpperCase()}
                      </AvatarFallback>
                    </Avatar>
                    <div className="flex-1">
                      <div className="flex items-center justify-between mb-1">
                        <span className="text-sm font-medium">{ranking.name}</span>
                      </div>
                      <Progress value={ranking.shareOfVoice} className="h-2" />
                    </div>
                    <span className="text-sm text-muted-foreground w-16 text-right">
                      {formatPercent(ranking.shareOfVoice)}
                    </span>
                  </div>
                );
              })}
            </div>
          ) : (
            <div className="text-center py-8 text-muted-foreground">
              <BarChart3 className="h-12 w-12 mx-auto mb-2 opacity-50" />
              <p>No ranking data available yet</p>
              <p className="text-sm">Add competitors and run analysis</p>
            </div>
          )}
        </CardContent>
      </Card>

      {/* Detailed Comparison */}
      <Card>
        <CardHeader>
          <div className="flex items-center justify-between">
            <div>
              <CardTitle className="text-lg">Head-to-Head Comparison</CardTitle>
              <CardDescription>
                Compare your metrics directly with a competitor
              </CardDescription>
            </div>
            <Select
              value={selectedCompetitorId || ''}
              onValueChange={(v) => setSelectedCompetitorId(v)}
            >
              <SelectTrigger className="w-[200px]">
                <SelectValue placeholder="Select competitor" />
              </SelectTrigger>
              <SelectContent>
                {competitors?.content?.map((c) => (
                  <SelectItem key={c.id} value={c.id}>
                    <div className="flex items-center gap-2">
                      <Avatar className="h-5 w-5">
                        <AvatarImage src={c.logoUrl} />
                        <AvatarFallback className="text-[8px]">
                          {c.name.charAt(0)}
                        </AvatarFallback>
                      </Avatar>
                      {c.name}
                    </div>
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
        </CardHeader>
        <CardContent>
          {selectedCompetitorId ? (
            comparisonLoading ? (
              <div className="space-y-4">
                {Array(5).fill(0).map((_, i) => (
                  <Skeleton key={i} className="h-12 w-full" />
                ))}
              </div>
            ) : comparison ? (
              <ComparisonView comparison={comparison} />
            ) : (
              <div className="text-center py-8 text-muted-foreground">
                <p>No comparison data available</p>
              </div>
            )
          ) : (
            <div className="text-center py-8 text-muted-foreground">
              <Users className="h-12 w-12 mx-auto mb-2 opacity-50" />
              <p>Select a competitor to compare</p>
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  );
}

// ============================================
// Sub-components
// ============================================

interface MetricCardProps {
  title: string;
  value?: number | string;
  suffix?: string;
  rank?: number;
  totalCompetitors?: number;
  compareValue?: number;
  compareLabel?: string;
  icon: React.ComponentType<{ className?: string }>;
  loading?: boolean;
  isFormatted?: boolean;
}

function MetricCard({
  title,
  value,
  suffix,
  rank,
  totalCompetitors,
  compareValue,
  compareLabel,
  icon: Icon,
  loading,
  isFormatted,
}: MetricCardProps) {
  return (
    <Card>
      <CardContent className="pt-6">
        <div className="flex items-start justify-between">
          <div className="space-y-2">
            <p className="text-sm font-medium text-muted-foreground">{title}</p>
            {loading ? (
              <Skeleton className="h-8 w-20" />
            ) : (
              <div className="flex items-baseline gap-1">
                <span className="text-2xl font-bold">
                  {isFormatted ? value : (value ?? '-')}
                </span>
                {suffix && <span className="text-sm text-muted-foreground">{suffix}</span>}
              </div>
            )}
            {rank && totalCompetitors && (
              <Badge variant="outline" className="text-xs">
                Rank #{rank} of {totalCompetitors + 1}
              </Badge>
            )}
            {compareValue !== undefined && compareLabel && (
              <p className="text-xs text-muted-foreground">
                Industry {compareLabel}: {compareValue?.toFixed(1)}
              </p>
            )}
          </div>
          <div className="p-2 rounded-lg bg-primary/10">
            <Icon className="h-5 w-5 text-primary" />
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

interface ComparisonViewProps {
  comparison: CompetitorComparison;
}

function ComparisonView({ comparison }: ComparisonViewProps) {
  const metrics = [
    {
      label: 'Estimated Traffic',
      ours: comparison.ourTraffic,
      theirs: comparison.theirTraffic,
      diff: comparison.trafficDiff,
      diffPercent: comparison.trafficDiffPercent,
      format: formatNumber,
    },
    {
      label: 'Total Keywords',
      ours: comparison.ourKeywords,
      theirs: comparison.theirKeywords,
      diff: comparison.keywordsDiff,
      format: formatNumber,
    },
    {
      label: 'Top 10 Keywords',
      ours: comparison.ourTop10Keywords,
      theirs: comparison.theirTop10Keywords,
      format: formatNumber,
    },
    {
      label: 'Domain Authority',
      ours: comparison.ourDomainAuthority,
      theirs: comparison.theirDomainAuthority,
      diff: comparison.authorityDiff,
    },
    {
      label: 'Content Count',
      ours: comparison.ourContentCount,
      theirs: comparison.theirContentCount,
      diff: comparison.contentDiff,
      format: formatNumber,
    },
    {
      label: 'Backlinks',
      ours: comparison.ourBacklinks,
      theirs: comparison.theirBacklinks,
      diff: comparison.backlinksDiff,
      format: formatNumber,
    },
  ];

  const getComparisonIcon = (diff?: number) => {
    if (!diff) return <Minus className="h-4 w-4 text-muted-foreground" />;
    if (diff > 0) return <TrendingUp className="h-4 w-4 text-green-500" />;
    return <TrendingDown className="h-4 w-4 text-red-500" />;
  };

  return (
    <div className="space-y-4">
      {/* Overall Position */}
      <div className={cn(
        "p-4 rounded-lg text-center",
        comparison.overallPosition === 'AHEAD' && "bg-green-50 dark:bg-green-900/20",
        comparison.overallPosition === 'BEHIND' && "bg-red-50 dark:bg-red-900/20",
        comparison.overallPosition === 'TIED' && "bg-yellow-50 dark:bg-yellow-900/20",
      )}>
        <p className="text-sm text-muted-foreground mb-1">Overall Position</p>
        <p className={cn(
          "text-lg font-bold",
          comparison.overallPosition === 'AHEAD' && "text-green-600",
          comparison.overallPosition === 'BEHIND' && "text-red-600",
          comparison.overallPosition === 'TIED' && "text-yellow-600",
        )}>
          {comparison.overallPosition === 'AHEAD' && 'You are ahead'}
          {comparison.overallPosition === 'BEHIND' && 'They are ahead'}
          {comparison.overallPosition === 'TIED' && 'Neck and neck'}
        </p>
      </div>

      {/* Metric Comparison */}
      <div className="grid gap-3">
        {metrics.map((metric) => (
          <div key={metric.label} className="grid grid-cols-4 items-center gap-4 p-3 rounded-lg border">
            <div className="text-sm font-medium">{metric.label}</div>
            <div className="text-right">
              <p className="text-sm text-muted-foreground">You</p>
              <p className="font-semibold">
                {metric.format ? metric.format(metric.ours ?? 0) : (metric.ours ?? '-')}
              </p>
            </div>
            <div className="text-right">
              <p className="text-sm text-muted-foreground">Them</p>
              <p className="font-semibold">
                {metric.format ? metric.format(metric.theirs ?? 0) : (metric.theirs ?? '-')}
              </p>
            </div>
            <div className="flex items-center justify-end gap-2">
              {getComparisonIcon(metric.diff)}
              <span className={cn(
                "text-sm font-medium",
                (metric.diff ?? 0) > 0 && "text-green-600",
                (metric.diff ?? 0) < 0 && "text-red-600",
              )}>
                {metric.diff !== undefined && (
                  <>
                    {metric.diff > 0 ? '+' : ''}
                    {metric.format ? metric.format(metric.diff) : metric.diff}
                  </>
                )}
              </span>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
