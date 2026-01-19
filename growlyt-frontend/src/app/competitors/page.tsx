'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Users,
  TrendingUp,
  Target,
  Lightbulb,
  Bell,
  Plus,
  Search,
  Filter,
  RefreshCw,
  ExternalLink,
  MoreVertical,
  Star,
  Pause,
  Play,
  Archive,
  Eye,
  BarChart3,
  Zap,
  AlertCircle,
  Rocket,
  Loader2,
  CheckCircle2,
  XCircle,
  Clock,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Progress } from '@/components/ui/progress';
import {
  useArchiveCompetitor,
  useAnalyzeAllCompetitors,
  useCompetitors,
  useCompetitorDashboard,
  useCompetitorLimits,
  useTopContentOpportunities,
  useHighImpactRecommendations,
  useUnreadAlertCount,
} from '@/hooks/useCompetitor';
import { useCompetitorStore } from '@/stores/competitorStore';
import { AddCompetitorModal } from '@/components/competitor/AddCompetitorModal';
import { ContentGapsTable } from '@/components/competitor/ContentGapsTable';
import { RecommendationsTable } from '@/components/competitor/RecommendationsTable';
import { MarketPositionChart } from '@/components/competitor/MarketPositionChart';
import { AlertsPanel } from '@/components/competitor/AlertsPanel';
import { OvertakePlanView } from '@/components/competitor/OvertakePlanView';
import { useRouter } from 'next/navigation';
import { cn, formatNumber, formatPercent } from '@/lib/utils';
import type { Competitor, CompetitorStatus } from '@/types/competitor';
import { InlineSiteSelector } from '@/components/sites';
import { useSelectedSite } from '@/lib/hooks/useSelectedSite';

export default function CompetitorsPage() {
  const router = useRouter();
  const { selectedSiteId, selectedSite, setSelectedSite, isAllSites } = useSelectedSite({
    showAllSitesOption: true,
  });

  const [searchQuery, setSearchQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState<CompetitorStatus | 'all'>('all');

  const {
    isAddCompetitorModalOpen,
    setAddCompetitorModalOpen,
    activeTab,
    setActiveTab,
  } = useCompetitorStore();

  // Queries
  const { data: competitors, isLoading: competitorsLoading } = useCompetitors({
    status: statusFilter === 'all' ? undefined : statusFilter,
    search: searchQuery || undefined,
  });
  const { data: dashboard, isLoading: dashboardLoading } = useCompetitorDashboard();
  const { data: limits } = useCompetitorLimits();
  const { data: topOpportunities } = useTopContentOpportunities(5);
  const { data: recommendations } = useHighImpactRecommendations(5);
  const { data: unreadCountData } = useUnreadAlertCount();
  const unreadCount = unreadCountData?.count;

  // Mutations
  const archiveCompetitor = useArchiveCompetitor();
  const analyzeAll = useAnalyzeAllCompetitors();

  const handleViewCompetitor = (competitor: Competitor) => {
    router.push(`/competitors/${competitor.id}`);
  };

  const handleArchiveCompetitor = (competitor: Competitor) => {
    if (confirm(`Are you sure you want to archive ${competitor.name}?`)) {
      archiveCompetitor.mutate(competitor.id);
    }
  };

  const canAddMore = limits?.canAdd ?? true;

  return (
    <div className="flex-1 space-y-6 p-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Competitor Intelligence</h1>
          <p className="text-muted-foreground">
            Track competitors, discover opportunities, and stay ahead
          </p>
        </div>
        <div className="flex items-center gap-3">
          <InlineSiteSelector
            selectedSiteId={selectedSiteId}
            onSiteChange={setSelectedSite}
            showAllSitesOption={true}
          />
          <Button
            variant="outline"
            onClick={() => analyzeAll.mutate()}
            disabled={analyzeAll.isPending}
          >
            <RefreshCw className={cn("h-4 w-4 mr-2", analyzeAll.isPending && "animate-spin")} />
            Analyze All
          </Button>
          <Button
            onClick={() => setAddCompetitorModalOpen(true)}
            disabled={!canAddMore}
          >
            <Plus className="h-4 w-4 mr-2" />
            Add Competitor
          </Button>
        </div>
      </div>

      {/* Stats Overview */}
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        <StatsCard
          title="Competitors Tracked"
          value={dashboard?.totalCompetitors ?? 0}
          subtitle={limits ? `${limits.currentCount} of ${limits.isUnlimited ? 'unlimited' : limits.limit}` : undefined}
          icon={Users}
          loading={dashboardLoading}
        />
        <StatsCard
          title="Content Opportunities"
          value={dashboard?.openContentGaps ?? 0}
          subtitle={`${dashboard?.targetedContentGaps ?? 0} targeted`}
          icon={Target}
          loading={dashboardLoading}
          trend={dashboard?.openContentGaps ? 'positive' : undefined}
        />
        <StatsCard
          title="Pending Recommendations"
          value={dashboard?.pendingRecommendations ?? 0}
          subtitle={`${dashboard?.inProgressRecommendations ?? 0} in progress`}
          icon={Lightbulb}
          loading={dashboardLoading}
        />
        <StatsCard
          title="Unread Alerts"
          value={unreadCount ?? 0}
          subtitle="Click to view"
          icon={Bell}
          loading={dashboardLoading}
          onClick={() => setActiveTab('alerts')}
          highlight={unreadCount ? unreadCount > 0 : false}
        />
      </div>

      {/* Tabs */}
      <Tabs value={activeTab} onValueChange={(v) => setActiveTab(v as typeof activeTab)}>
        <TabsList className="grid w-full max-w-3xl grid-cols-6">
          <TabsTrigger value="overview" className="flex items-center gap-2">
            <Users className="h-4 w-4" />
            <span className="hidden sm:inline">Overview</span>
          </TabsTrigger>
          <TabsTrigger value="content-gaps" className="flex items-center gap-2">
            <Target className="h-4 w-4" />
            <span className="hidden sm:inline">Content Gaps</span>
          </TabsTrigger>
          <TabsTrigger value="recommendations" className="flex items-center gap-2">
            <Lightbulb className="h-4 w-4" />
            <span className="hidden sm:inline">Recommendations</span>
          </TabsTrigger>
          <TabsTrigger value="market-position" className="flex items-center gap-2">
            <BarChart3 className="h-4 w-4" />
            <span className="hidden sm:inline">Market</span>
          </TabsTrigger>
          <TabsTrigger value="overtake" className="flex items-center gap-2">
            <Rocket className="h-4 w-4" />
            <span className="hidden sm:inline">Overtake</span>
          </TabsTrigger>
          <TabsTrigger value="alerts" className="flex items-center gap-2 relative">
            <Bell className="h-4 w-4" />
            <span className="hidden sm:inline">Alerts</span>
            {(unreadCount ?? 0) > 0 && (
              <span className="absolute -top-1 -right-1 h-4 w-4 rounded-full bg-red-500 text-[10px] text-white flex items-center justify-center">
                {unreadCount}
              </span>
            )}
          </TabsTrigger>
        </TabsList>

        {/* Overview Tab */}
        <TabsContent value="overview" className="space-y-6">
          {/* Search and Filter */}
          <div className="flex items-center gap-4">
            <div className="relative flex-1 max-w-md">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
              <Input
                placeholder="Search competitors..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="pl-9"
              />
            </div>
            <Select value={statusFilter} onValueChange={(v) => setStatusFilter(v as CompetitorStatus | 'all')}>
              <SelectTrigger className="w-[140px]">
                <Filter className="h-4 w-4 mr-2" />
                <SelectValue placeholder="Status" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Status</SelectItem>
                <SelectItem value="ACTIVE">Active</SelectItem>
                <SelectItem value="PAUSED">Paused</SelectItem>
                <SelectItem value="ARCHIVED">Archived</SelectItem>
              </SelectContent>
            </Select>
          </div>

          {/* Competitors Grid */}
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {competitorsLoading ? (
              Array(6).fill(0).map((_, i) => (
                <CompetitorCardSkeleton key={i} />
              ))
            ) : competitors?.content?.length === 0 ? (
              <Card className="col-span-full py-12">
                <CardContent className="flex flex-col items-center justify-center text-center">
                  <Users className="h-12 w-12 text-muted-foreground mb-4" />
                  <h3 className="text-lg font-semibold">No competitors yet</h3>
                  <p className="text-muted-foreground mb-4">
                    Start tracking your competitors to discover opportunities
                  </p>
                  <Button onClick={() => setAddCompetitorModalOpen(true)}>
                    <Plus className="h-4 w-4 mr-2" />
                    Add Your First Competitor
                  </Button>
                </CardContent>
              </Card>
            ) : (
              <AnimatePresence mode="popLayout">
                {competitors?.content?.map((competitor, index) => (
                  <motion.div
                    key={competitor.id}
                    initial={{ opacity: 0, y: 20 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, scale: 0.95 }}
                    transition={{ delay: index * 0.05 }}
                  >
                    <CompetitorCard
                      competitor={competitor}
                      onView={handleViewCompetitor}
                      onArchive={handleArchiveCompetitor}
                    />
                  </motion.div>
                ))}
              </AnimatePresence>
            )}
          </div>

          {/* Quick Insights Grid */}
          <div className="grid gap-6 lg:grid-cols-2">
            {/* Top Opportunities */}
            <Card>
              <CardHeader className="flex flex-row items-center justify-between">
                <div>
                  <CardTitle className="text-lg">Top Opportunities</CardTitle>
                  <CardDescription>Highest potential content gaps</CardDescription>
                </div>
                <Button variant="ghost" size="sm" onClick={() => setActiveTab('content-gaps')}>
                  View All
                </Button>
              </CardHeader>
              <CardContent>
                {topOpportunities && topOpportunities.length > 0 ? (
                  <div className="space-y-3">
                    {topOpportunities.map((gap) => (
                      <div key={gap.id} className="flex items-center justify-between p-3 rounded-lg border bg-card hover:bg-accent/50 transition-colors">
                        <div className="flex-1 min-w-0">
                          <p className="font-medium truncate">{gap.keyword}</p>
                          <div className="flex items-center gap-2 text-sm text-muted-foreground">
                            <span>{formatNumber(gap.searchVolume ?? 0)} vol</span>
                            <span className="w-1 h-1 rounded-full bg-muted-foreground" />
                            <span>KD {gap.keywordDifficulty ?? '-'}</span>
                          </div>
                        </div>
                        <div className="flex items-center gap-2">
                          <div className="text-right">
                            <p className="text-sm font-semibold text-primary">{gap.opportunityScore}</p>
                            <p className="text-xs text-muted-foreground">score</p>
                          </div>
                          <Zap className="h-4 w-4 text-yellow-500" />
                        </div>
                      </div>
                    ))}
                  </div>
                ) : (
                  <div className="text-center py-8 text-muted-foreground">
                    <Target className="h-8 w-8 mx-auto mb-2 opacity-50" />
                    <p>No opportunities found yet</p>
                  </div>
                )}
              </CardContent>
            </Card>

            {/* High Impact Recommendations */}
            <Card>
              <CardHeader className="flex flex-row items-center justify-between">
                <div>
                  <CardTitle className="text-lg">High Impact Actions</CardTitle>
                  <CardDescription>Recommended strategies</CardDescription>
                </div>
                <Button variant="ghost" size="sm" onClick={() => setActiveTab('recommendations')}>
                  View All
                </Button>
              </CardHeader>
              <CardContent>
                {recommendations && recommendations.length > 0 ? (
                  <div className="space-y-3">
                    {recommendations.map((rec) => (
                      <div key={rec.id} className="p-3 rounded-lg border bg-card hover:bg-accent/50 transition-colors">
                        <div className="flex items-start gap-3">
                          <div className={cn(
                            "p-2 rounded-lg",
                            rec.recommendationType === 'CONTENT' && "bg-blue-100 text-blue-600 dark:bg-blue-900/30",
                            rec.recommendationType === 'SEO' && "bg-green-100 text-green-600 dark:bg-green-900/30",
                            rec.recommendationType === 'BACKLINK' && "bg-purple-100 text-purple-600 dark:bg-purple-900/30",
                          )}>
                            <Lightbulb className="h-4 w-4" />
                          </div>
                          <div className="flex-1 min-w-0">
                            <p className="font-medium truncate">{rec.title}</p>
                            <div className="flex items-center gap-2 mt-1">
                              <Badge variant="outline" className="text-xs">
                                {rec.recommendationType}
                              </Badge>
                              <Badge
                                variant={rec.expectedImpact === 'HIGH' ? 'default' : 'secondary'}
                                className="text-xs"
                              >
                                {rec.expectedImpact} Impact
                              </Badge>
                            </div>
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                ) : (
                  <div className="text-center py-8 text-muted-foreground">
                    <Lightbulb className="h-8 w-8 mx-auto mb-2 opacity-50" />
                    <p>No recommendations yet</p>
                  </div>
                )}
              </CardContent>
            </Card>
          </div>
        </TabsContent>

        {/* Content Gaps Tab */}
        <TabsContent value="content-gaps">
          <ContentGapsTable />
        </TabsContent>

        {/* Recommendations Tab */}
        <TabsContent value="recommendations">
          <RecommendationsTable />
        </TabsContent>

        {/* Market Position Tab */}
        <TabsContent value="market-position">
          <MarketPositionChart />
        </TabsContent>

        {/* Overtake Plan Tab */}
        <TabsContent value="overtake">
          <OvertakePlanView />
        </TabsContent>

        {/* Alerts Tab */}
        <TabsContent value="alerts">
          <AlertsPanel />
        </TabsContent>
      </Tabs>

      {/* Add Competitor Modal */}
      <AddCompetitorModal
        open={isAddCompetitorModalOpen}
        onOpenChange={setAddCompetitorModalOpen}
        canAdd={canAddMore}
        limits={limits}
      />
    </div>
  );
}

// ============================================
// Sub-components
// ============================================

interface StatsCardProps {
  title: string;
  value: number;
  subtitle?: string;
  icon: React.ComponentType<{ className?: string }>;
  loading?: boolean;
  trend?: 'positive' | 'negative';
  onClick?: () => void;
  highlight?: boolean;
}

function StatsCard({ title, value, subtitle, icon: Icon, loading, trend, onClick, highlight }: StatsCardProps) {
  return (
    <Card
      className={cn(
        "transition-all",
        onClick && "cursor-pointer hover:border-primary/50",
        highlight && "border-red-500/50 bg-red-50/50 dark:bg-red-950/10"
      )}
      onClick={onClick}
    >
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
        <Icon className={cn("h-4 w-4 text-muted-foreground", highlight && "text-red-500")} />
      </CardHeader>
      <CardContent>
        {loading ? (
          <Skeleton className="h-8 w-24" />
        ) : (
          <>
            <div className="text-2xl font-bold">{formatNumber(value)}</div>
            {subtitle && (
              <p className="text-xs text-muted-foreground mt-1">{subtitle}</p>
            )}
          </>
        )}
      </CardContent>
    </Card>
  );
}

interface CompetitorCardProps {
  competitor: Competitor;
  onView: (competitor: Competitor) => void;
  onArchive: (competitor: Competitor) => void;
}

function CompetitorCard({ competitor, onView, onArchive }: CompetitorCardProps) {
  // Backend returns 'metrics', but we also support 'metricsSummary' for backward compat
  const metrics = competitor.metrics || competitor.metricsSummary;
  const crawlStatus = competitor.crawlStatus;

  const getCrawlStatusDisplay = () => {
    if (!crawlStatus) return null;

    const { status, statusMessage, progressPercent, urlsCrawled, urlsDiscovered } = crawlStatus;

    if (status === 'COMPLETED') {
      return (
        <div className="flex items-center gap-2 p-2 rounded-lg bg-green-50 dark:bg-green-950/30 border border-green-200 dark:border-green-800">
          <CheckCircle2 className="h-4 w-4 text-green-600" />
          <span className="text-xs text-green-700 dark:text-green-400">Data collection complete</span>
        </div>
      );
    }

    if (status === 'FAILED') {
      return (
        <div className="flex items-center gap-2 p-2 rounded-lg bg-red-50 dark:bg-red-950/30 border border-red-200 dark:border-red-800">
          <XCircle className="h-4 w-4 text-red-600" />
          <span className="text-xs text-red-700 dark:text-red-400">{statusMessage || 'Data collection failed'}</span>
        </div>
      );
    }

    if (status === 'PENDING' || status === 'DISCOVERING' || status === 'CRAWLING' || status === 'ANALYZING') {
      return (
        <div className="space-y-2 p-2 rounded-lg bg-blue-50 dark:bg-blue-950/30 border border-blue-200 dark:border-blue-800">
          <div className="flex items-center gap-2">
            <Loader2 className="h-4 w-4 text-blue-600 animate-spin" />
            <span className="text-xs text-blue-700 dark:text-blue-400">{statusMessage || 'Collecting data...'}</span>
          </div>
          {(progressPercent !== undefined && progressPercent > 0) && (
            <div className="space-y-1">
              <Progress value={progressPercent} className="h-1.5" />
              <div className="flex justify-between text-[10px] text-muted-foreground">
                <span>{urlsCrawled ?? 0} of {urlsDiscovered ?? '?'} pages</span>
                <span>{progressPercent}%</span>
              </div>
            </div>
          )}
        </div>
      );
    }

    if (status === 'NEVER_CRAWLED') {
      return (
        <div className="flex items-center gap-2 p-2 rounded-lg bg-gray-50 dark:bg-gray-950/30 border border-gray-200 dark:border-gray-800">
          <Clock className="h-4 w-4 text-gray-500" />
          <span className="text-xs text-gray-600 dark:text-gray-400">Waiting to start data collection</span>
        </div>
      );
    }

    return null;
  };

  return (
    <Card className="group relative overflow-hidden hover:border-primary/50 transition-all">
      {competitor.isPrimary && (
        <div className="absolute top-2 right-2">
          <Star className="h-4 w-4 text-yellow-500 fill-yellow-500" />
        </div>
      )}
      <CardHeader className="pb-3">
        <div className="flex items-start gap-3">
          <Avatar className="h-10 w-10">
            <AvatarImage src={competitor.logoUrl} alt={competitor.name} />
            <AvatarFallback>{competitor.name.charAt(0).toUpperCase()}</AvatarFallback>
          </Avatar>
          <div className="flex-1 min-w-0">
            <CardTitle className="text-base truncate">{competitor.name}</CardTitle>
            <CardDescription className="truncate">{competitor.domain}</CardDescription>
          </div>
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon" className="h-8 w-8 opacity-0 group-hover:opacity-100 transition-opacity">
                <MoreVertical className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem onClick={() => onView(competitor)}>
                <Eye className="h-4 w-4 mr-2" />
                View Profile
              </DropdownMenuItem>
              <DropdownMenuItem onClick={() => window.open(`https://${competitor.domain}`, '_blank')}>
                <ExternalLink className="h-4 w-4 mr-2" />
                Visit Website
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              <DropdownMenuItem onClick={() => onArchive(competitor)} className="text-destructive">
                <Archive className="h-4 w-4 mr-2" />
                Archive
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </CardHeader>
      <CardContent className="space-y-3">
        {/* Status Badge */}
        <div className="flex items-center gap-2">
          <Badge
            variant={competitor.status === 'ACTIVE' ? 'default' : 'secondary'}
            className="text-xs"
          >
            {competitor.status === 'ACTIVE' && <Play className="h-3 w-3 mr-1" />}
            {competitor.status === 'PAUSED' && <Pause className="h-3 w-3 mr-1" />}
            {competitor.status}
          </Badge>
          {competitor.industry && (
            <Badge variant="outline" className="text-xs">
              {competitor.industry}
            </Badge>
          )}
        </div>

        {/* Crawl Status */}
        {getCrawlStatusDisplay()}

        {/* Metrics */}
        {metrics ? (
          <div className="grid grid-cols-2 gap-3 pt-2">
            <div>
              <p className="text-xs text-muted-foreground">Est. Traffic</p>
              <div className="flex items-center gap-1">
                <span className="font-semibold">{formatNumber(metrics.estimatedMonthlyTraffic ?? 0)}</span>
                {metrics.trafficChangePercent && (
                  <span className={cn(
                    "text-xs",
                    metrics.trafficChangePercent > 0 ? "text-green-600" : "text-red-600"
                  )}>
                    {metrics.trafficChangePercent > 0 ? '+' : ''}{formatPercent(metrics.trafficChangePercent)}
                  </span>
                )}
              </div>
            </div>
            <div>
              <p className="text-xs text-muted-foreground">Domain Authority</p>
              <div className="flex items-center gap-2">
                <span className="font-semibold">{metrics.domainAuthority ?? '-'}</span>
                <Progress value={metrics.domainAuthority ?? 0} className="flex-1 h-1.5" />
              </div>
            </div>
            <div>
              <p className="text-xs text-muted-foreground">Keywords</p>
              <span className="font-semibold">{formatNumber(metrics.totalKeywords ?? 0)}</span>
            </div>
            <div>
              <p className="text-xs text-muted-foreground">Backlinks</p>
              <span className="font-semibold">{formatNumber(metrics.totalBacklinks ?? 0)}</span>
            </div>
          </div>
        ) : crawlStatus?.isInProgress ? (
          <div className="text-center py-2 text-muted-foreground text-sm">
            <span className="text-xs">Metrics will appear after data collection completes</span>
          </div>
        ) : (
          <div className="text-center py-4 text-muted-foreground text-sm">
            <AlertCircle className="h-4 w-4 mx-auto mb-1" />
            No metrics yet
          </div>
        )}

        {/* View Button */}
        <Button
          variant="outline"
          className="w-full mt-2"
          onClick={() => onView(competitor)}
        >
          View Details
          <TrendingUp className="h-4 w-4 ml-2" />
        </Button>
      </CardContent>
    </Card>
  );
}

function CompetitorCardSkeleton() {
  return (
    <Card>
      <CardHeader className="pb-3">
        <div className="flex items-start gap-3">
          <Skeleton className="h-10 w-10 rounded-full" />
          <div className="flex-1 space-y-2">
            <Skeleton className="h-4 w-32" />
            <Skeleton className="h-3 w-24" />
          </div>
        </div>
      </CardHeader>
      <CardContent className="space-y-3">
        <div className="flex gap-2">
          <Skeleton className="h-5 w-16" />
          <Skeleton className="h-5 w-20" />
        </div>
        <div className="grid grid-cols-2 gap-3">
          {Array(4).fill(0).map((_, i) => (
            <div key={i} className="space-y-1">
              <Skeleton className="h-3 w-16" />
              <Skeleton className="h-4 w-12" />
            </div>
          ))}
        </div>
        <Skeleton className="h-9 w-full" />
      </CardContent>
    </Card>
  );
}
