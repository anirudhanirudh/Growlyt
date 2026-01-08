'use client';

import { useState, useMemo } from 'react';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import {
  BarChart3,
  TrendingUp,
  TrendingDown,
  Target,
  FileText,
  Users,
  DollarSign,
  RefreshCw,
  Calendar,
  Lightbulb,
  AlertTriangle,
  CheckCircle2,
  ChevronRight,
  ExternalLink,
  Activity,
  Sparkles,
} from 'lucide-react';
import {
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  BarChart,
  Bar,
} from 'recharts';
import { format, subDays } from 'date-fns';

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import { Separator } from '@/components/ui/separator';
import { PageLayout } from '@/components/layouts/page-layout';
import { ModuleNav, analyticsNavItems } from '@/components/ui/module-nav';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from '@/components/ui/popover';
import { Calendar as CalendarComponent } from '@/components/ui/calendar';

import { useDashboard, useRefreshDashboard, useInsights, useDismissInsight, useActiveGoals, useAtRiskGoals } from '@/hooks/useAnalytics';
import { useAnalyticsStore } from '@/stores/analyticsStore';
import type { AiInsight, Goal } from '@/types/analytics';
import { InlineSiteSelector } from '@/components/sites';
import { useSelectedSite } from '@/lib/hooks/useSelectedSite';

// Chart colors
const CHART_COLORS = ['#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899'];

// Health score color based on value
function getHealthScoreColor(score: number): string {
  if (score >= 80) return 'text-green-500';
  if (score >= 60) return 'text-yellow-500';
  return 'text-red-500';
}

function getHealthScoreBgColor(score: number): string {
  if (score >= 80) return 'bg-green-500/10';
  if (score >= 60) return 'bg-yellow-500/10';
  return 'bg-red-500/10';
}

// Insight type icon and color
function getInsightIcon(type: string) {
  switch (type) {
    case 'OPPORTUNITY':
      return { icon: Lightbulb, color: 'text-blue-500', bg: 'bg-blue-500/10' };
    case 'RISK':
      return { icon: AlertTriangle, color: 'text-red-500', bg: 'bg-red-500/10' };
    case 'RECOMMENDATION':
      return { icon: CheckCircle2, color: 'text-green-500', bg: 'bg-green-500/10' };
    default:
      return { icon: Activity, color: 'text-gray-500', bg: 'bg-gray-500/10' };
  }
}

// Date range presets
const DATE_PRESETS = [
  { label: 'Last 7 days', value: '7d', days: 7 },
  { label: 'Last 30 days', value: '30d', days: 30 },
  { label: 'Last 90 days', value: '90d', days: 90 },
  { label: 'Last quarter', value: 'quarter', days: 90 },
];

interface StatCardProps {
  title: string;
  value: string | number;
  change?: number;
  changeLabel?: string;
  icon: React.ElementType;
  loading?: boolean;
  onClick?: () => void;
}

function StatCard({ title, value, change, changeLabel, icon: Icon, loading, onClick }: StatCardProps) {
  const isPositive = change !== undefined && change >= 0;

  if (loading) {
    return (
      <Card>
        <CardHeader className="flex flex-row items-center justify-between pb-2">
          <Skeleton className="h-4 w-24" />
          <Skeleton className="h-4 w-4" />
        </CardHeader>
        <CardContent>
          <Skeleton className="h-8 w-16 mb-2" />
          <Skeleton className="h-3 w-32" />
        </CardContent>
      </Card>
    );
  }

  return (
    <Card
      className={onClick ? 'cursor-pointer transition-colors hover:bg-muted/50' : ''}
      onClick={onClick}
    >
      <CardHeader className="flex flex-row items-center justify-between pb-2">
        <CardTitle className="text-sm font-medium text-muted-foreground">
          {title}
        </CardTitle>
        <Icon className="h-4 w-4 text-muted-foreground" />
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-bold">{value}</div>
        {change !== undefined && (
          <div className="flex items-center text-xs">
            {isPositive ? (
              <TrendingUp className="mr-1 h-3 w-3 text-green-500" />
            ) : (
              <TrendingDown className="mr-1 h-3 w-3 text-red-500" />
            )}
            <span className={isPositive ? 'text-green-500' : 'text-red-500'}>
              {isPositive ? '+' : ''}{change?.toFixed(1)}%
            </span>
            {changeLabel && (
              <span className="ml-1 text-muted-foreground">{changeLabel}</span>
            )}
          </div>
        )}
      </CardContent>
    </Card>
  );
}

interface InsightCardProps {
  insight: AiInsight;
  onDismiss: () => void;
  onAction: () => void;
}

function InsightCard({ insight, onDismiss, onAction }: InsightCardProps) {
  const { icon: Icon, color, bg } = getInsightIcon(insight.insightType);

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, x: -100 }}
      className="flex gap-3 p-3 rounded-lg border bg-card"
    >
      <div className={`p-2 rounded-md ${bg}`}>
        <Icon className={`h-4 w-4 ${color}`} />
      </div>
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2 mb-1">
          <span className="font-medium text-sm truncate">{insight.title}</span>
          <Badge variant="outline" className="text-xs">
            {insight.category}
          </Badge>
        </div>
        <p className="text-xs text-muted-foreground line-clamp-2">
          {insight.description}
        </p>
        <div className="flex items-center gap-2 mt-2">
          <Button variant="outline" size="sm" className="h-7 text-xs" onClick={onAction}>
            Take Action
          </Button>
          <Button variant="ghost" size="sm" className="h-7 text-xs text-muted-foreground" onClick={onDismiss}>
            Dismiss
          </Button>
        </div>
      </div>
    </motion.div>
  );
}

interface GoalCardProps {
  goal: Goal;
  onClick: () => void;
}

function GoalCard({ goal, onClick }: GoalCardProps) {
  return (
    <motion.div
      whileHover={{ scale: 1.01 }}
      className="flex items-center gap-3 p-3 rounded-lg border bg-card cursor-pointer hover:bg-muted/50 transition-colors"
      onClick={onClick}
    >
      <div className={`p-2 rounded-md ${goal.isOnTrack ? 'bg-green-500/10' : 'bg-yellow-500/10'}`}>
        <Target className={`h-4 w-4 ${goal.isOnTrack ? 'text-green-500' : 'text-yellow-500'}`} />
      </div>
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2 mb-1">
          <span className="font-medium text-sm truncate">{goal.name}</span>
          <Badge variant={goal.isOnTrack ? 'default' : 'secondary'} className="text-xs">
            {goal.isOnTrack ? 'On Track' : 'At Risk'}
          </Badge>
        </div>
        <Progress value={goal.progressPercentage} className="h-1.5" />
        <div className="flex justify-between text-xs text-muted-foreground mt-1">
          <span>{goal.currentValue.toLocaleString()} / {goal.targetValue.toLocaleString()}</span>
          <span>{goal.progressPercentage.toFixed(0)}%</span>
        </div>
      </div>
      <ChevronRight className="h-4 w-4 text-muted-foreground" />
    </motion.div>
  );
}

export default function AnalyticsDashboardPage() {
  const router = useRouter();
  const dateRange = useAnalyticsStore((s) => s.dateRange);
  const setDateRange = useAnalyticsStore((s) => s.setDateRange);

  const { selectedSiteId, selectedSite, setSelectedSite, isAllSites } = useSelectedSite({
    showAllSitesOption: true,
  });

  const [datePreset, setDatePreset] = useState('30d');
  const [isCalendarOpen, setIsCalendarOpen] = useState(false);

  // Calculate date range from preset
  const { startDate, endDate } = useMemo(() => {
    const preset = DATE_PRESETS.find(p => p.value === datePreset);
    const end = subDays(new Date(), 1);
    const start = subDays(end, (preset?.days || 30) - 1);
    return {
      startDate: format(start, 'yyyy-MM-dd'),
      endDate: format(end, 'yyyy-MM-dd'),
    };
  }, [datePreset]);

  // Queries
  const { data: dashboard, isLoading: dashboardLoading, refetch } = useDashboard(startDate, endDate);
  const { mutate: refreshDashboard, isPending: isRefreshing } = useRefreshDashboard();
  const { data: insights } = useInsights();
  const { mutate: dismissInsight } = useDismissInsight();
  const { data: activeGoals } = useActiveGoals();
  const { data: atRiskGoals } = useAtRiskGoals();

  // Filtered insights (not dismissed)
  const visibleInsights = useMemo(() => {
    return (insights || []).filter(i => !i.isDismissed).slice(0, 3);
  }, [insights]);

  // Format traffic timeline for chart
  const trafficChartData = useMemo(() => {
    if (!dashboard?.timeSeriesData) return [];
    return dashboard.timeSeriesData.map(point => ({
      date: format(new Date(point.date), 'MMM d'),
      visitors: point.visitors,
      pageViews: point.pageViews,
      conversions: point.conversions,
    }));
  }, [dashboard?.timeSeriesData]);

  // Format traffic by source for pie chart
  const sourceChartData = useMemo(() => {
    if (!dashboard?.trafficBySource) return [];
    return dashboard.trafficBySource.map((source, index) => ({
      name: source.source,
      value: source.visitors,
      color: CHART_COLORS[index % CHART_COLORS.length],
    }));
  }, [dashboard?.trafficBySource]);

  const handleRefresh = () => {
    refreshDashboard({ startDate, endDate });
  };

  const handleDatePresetChange = (value: string) => {
    setDatePreset(value);
    const preset = DATE_PRESETS.find(p => p.value === value);
    if (preset) {
      const end = subDays(new Date(), 1);
      const start = subDays(end, preset.days - 1);
      setDateRange({
        startDate: format(start, 'yyyy-MM-dd'),
        endDate: format(end, 'yyyy-MM-dd'),
      });
    }
  };

  return (
    <PageLayout
      title="Analytics Command Center"
      description="Unified view of your marketing performance and health metrics"
      tabs={<ModuleNav items={analyticsNavItems} />}
      actions={
        <div className="flex items-center gap-2">
          <InlineSiteSelector
            selectedSiteId={selectedSiteId}
            onSiteChange={setSelectedSite}
            showAllSitesOption={true}
          />
          <Select value={datePreset} onValueChange={handleDatePresetChange}>
            <SelectTrigger className="w-40">
              <Calendar className="h-4 w-4 mr-2" />
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              {DATE_PRESETS.map(preset => (
                <SelectItem key={preset.value} value={preset.value}>
                  {preset.label}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
          <Button
            variant="outline"
            size="icon"
            onClick={handleRefresh}
            disabled={isRefreshing}
          >
            <RefreshCw className={`h-4 w-4 ${isRefreshing ? 'animate-spin' : ''}`} />
          </Button>
          <Button onClick={() => router.push('/analytics/reports')}>
            <FileText className="h-4 w-4 mr-2" />
            Reports
          </Button>
        </div>
      }
    >

      {/* Health Score Hero */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.1 }}
      >
        <Card className="overflow-hidden">
          <div className="flex flex-col md:flex-row">
            <div className="flex-1 p-6">
              <div className="flex items-center gap-4 mb-4">
                <div className={`p-4 rounded-xl ${getHealthScoreBgColor(dashboard?.healthScore || 0)}`}>
                  <Activity className={`h-8 w-8 ${getHealthScoreColor(dashboard?.healthScore || 0)}`} />
                </div>
                <div>
                  <p className="text-sm text-muted-foreground font-medium">Overall Health Score</p>
                  {dashboardLoading ? (
                    <Skeleton className="h-12 w-24 mt-1" />
                  ) : (
                    <div className="flex items-baseline gap-2">
                      <span className={`text-5xl font-bold ${getHealthScoreColor(dashboard?.healthScore || 0)}`}>
                        {dashboard?.healthScore || 0}
                      </span>
                      <span className="text-lg text-muted-foreground">/100</span>
                      {dashboard?.healthScoreChange !== undefined && (
                        <Badge variant={dashboard.healthScoreChange >= 0 ? 'default' : 'destructive'} className="ml-2">
                          {dashboard.healthScoreChange >= 0 ? '+' : ''}{dashboard.healthScoreChange}
                        </Badge>
                      )}
                    </div>
                  )}
                </div>
              </div>
              <p className="text-sm text-muted-foreground">
                Your marketing health score combines traffic, SEO, content, and lead metrics.
                {dashboard?.healthScore && dashboard.healthScore >= 80 && (
                  <span className="text-green-500 font-medium"> Excellent performance!</span>
                )}
                {dashboard?.healthScore && dashboard.healthScore >= 60 && dashboard.healthScore < 80 && (
                  <span className="text-yellow-500 font-medium"> Room for improvement.</span>
                )}
                {dashboard?.healthScore && dashboard.healthScore < 60 && (
                  <span className="text-red-500 font-medium"> Needs attention.</span>
                )}
              </p>
            </div>
            <Separator orientation="vertical" className="hidden md:block" />
            <div className="flex-1 p-6 bg-muted/30">
              <h3 className="text-sm font-medium mb-3 flex items-center gap-2">
                <Sparkles className="h-4 w-4 text-amber-500" />
                AI Insights
              </h3>
              <div className="space-y-2">
                <AnimatePresence>
                  {visibleInsights.length > 0 ? (
                    visibleInsights.map(insight => (
                      <InsightCard
                        key={insight.id}
                        insight={insight}
                        onDismiss={() => dismissInsight(insight.id)}
                        onAction={() => router.push(`/analytics/insights`)}
                      />
                    ))
                  ) : (
                    <p className="text-sm text-muted-foreground text-center py-4">
                      No new insights at this time.
                    </p>
                  )}
                </AnimatePresence>
              </div>
              {visibleInsights.length > 0 && (
                <Button
                  variant="ghost"
                  size="sm"
                  className="w-full mt-2"
                  onClick={() => router.push('/analytics/insights')}
                >
                  View All Insights
                  <ChevronRight className="h-4 w-4 ml-1" />
                </Button>
              )}
            </div>
          </div>
        </Card>
      </motion.div>

      {/* Stats Grid */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.2 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-4"
      >
        <StatCard
          title="Total Visitors"
          value={dashboard?.trafficSummary?.totalVisitors?.toLocaleString() || '0'}
          change={dashboard?.trafficSummary?.visitorChange}
          changeLabel="vs previous"
          icon={Users}
          loading={dashboardLoading}
          onClick={() => router.push('/analytics/traffic')}
        />
        <StatCard
          title="Avg Position"
          value={dashboard?.seoSummary?.avgPosition?.toFixed(1) || '0'}
          change={dashboard?.seoSummary?.positionChange}
          changeLabel="vs previous"
          icon={TrendingUp}
          loading={dashboardLoading}
          onClick={() => router.push('/seo')}
        />
        <StatCard
          title="New Leads"
          value={dashboard?.leadSummary?.newLeadsThisPeriod?.toLocaleString() || '0'}
          change={dashboard?.leadSummary?.conversionRateChange}
          changeLabel="conversion rate"
          icon={Users}
          loading={dashboardLoading}
          onClick={() => router.push('/leads')}
        />
        <StatCard
          title="Content Published"
          value={dashboard?.contentSummary?.publishedThisPeriod?.toString() || '0'}
          icon={FileText}
          loading={dashboardLoading}
          onClick={() => router.push('/content')}
        />
      </motion.div>

      {/* Charts Row */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.3 }}
        className="grid gap-4 md:grid-cols-3"
      >
        {/* Traffic Trend */}
        <Card className="md:col-span-2">
          <CardHeader>
            <CardTitle className="text-lg">Traffic Trend</CardTitle>
            <CardDescription>
              Visitors and page views over the selected period
            </CardDescription>
          </CardHeader>
          <CardContent>
            {dashboardLoading ? (
              <Skeleton className="h-64 w-full" />
            ) : (
              <ResponsiveContainer width="100%" height={260}>
                <AreaChart data={trafficChartData}>
                  <defs>
                    <linearGradient id="colorVisitors" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#3b82f6" stopOpacity={0.3} />
                      <stop offset="95%" stopColor="#3b82f6" stopOpacity={0} />
                    </linearGradient>
                    <linearGradient id="colorPageViews" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#10b981" stopOpacity={0.3} />
                      <stop offset="95%" stopColor="#10b981" stopOpacity={0} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" className="stroke-muted" />
                  <XAxis
                    dataKey="date"
                    tick={{ fontSize: 12 }}
                    tickLine={false}
                    axisLine={false}
                  />
                  <YAxis
                    tick={{ fontSize: 12 }}
                    tickLine={false}
                    axisLine={false}
                    tickFormatter={(value) => value.toLocaleString()}
                  />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: 'hsl(var(--card))',
                      border: '1px solid hsl(var(--border))',
                      borderRadius: '8px'
                    }}
                  />
                  <Area
                    type="monotone"
                    dataKey="visitors"
                    stroke="#3b82f6"
                    strokeWidth={2}
                    fillOpacity={1}
                    fill="url(#colorVisitors)"
                    name="Visitors"
                  />
                  <Area
                    type="monotone"
                    dataKey="pageViews"
                    stroke="#10b981"
                    strokeWidth={2}
                    fillOpacity={1}
                    fill="url(#colorPageViews)"
                    name="Page Views"
                  />
                </AreaChart>
              </ResponsiveContainer>
            )}
          </CardContent>
        </Card>

        {/* Traffic Sources */}
        <Card>
          <CardHeader>
            <CardTitle className="text-lg">Traffic Sources</CardTitle>
            <CardDescription>
              Where your visitors come from
            </CardDescription>
          </CardHeader>
          <CardContent>
            {dashboardLoading ? (
              <Skeleton className="h-64 w-full" />
            ) : (
              <ResponsiveContainer width="100%" height={260}>
                <PieChart>
                  <Pie
                    data={sourceChartData}
                    cx="50%"
                    cy="50%"
                    innerRadius={60}
                    outerRadius={80}
                    paddingAngle={2}
                    dataKey="value"
                  >
                    {sourceChartData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip
                    contentStyle={{
                      backgroundColor: 'hsl(var(--card))',
                      border: '1px solid hsl(var(--border))',
                      borderRadius: '8px'
                    }}
                  />
                </PieChart>
              </ResponsiveContainer>
            )}
            <div className="flex flex-wrap justify-center gap-3 mt-2">
              {sourceChartData.map((source, index) => (
                <div key={index} className="flex items-center gap-1.5 text-xs">
                  <div
                    className="w-2.5 h-2.5 rounded-full"
                    style={{ backgroundColor: source.color }}
                  />
                  <span className="text-muted-foreground">{source.name}</span>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Goals and Quick Actions Row */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.4 }}
        className="grid gap-4 md:grid-cols-2"
      >
        {/* Goals Progress */}
        <Card>
          <CardHeader className="flex flex-row items-center justify-between">
            <div>
              <CardTitle className="text-lg">Goal Progress</CardTitle>
              <CardDescription>
                Active goals and their status
              </CardDescription>
            </div>
            <Button variant="outline" size="sm" onClick={() => router.push('/analytics/goals')}>
              Manage Goals
            </Button>
          </CardHeader>
          <CardContent>
            <div className="space-y-3">
              {(activeGoals || []).slice(0, 4).map(goal => (
                <GoalCard
                  key={goal.id}
                  goal={goal}
                  onClick={() => router.push(`/analytics/goals/${goal.id}`)}
                />
              ))}
              {(!activeGoals || activeGoals.length === 0) && (
                <div className="text-center py-8">
                  <Target className="h-10 w-10 mx-auto text-muted-foreground/50 mb-2" />
                  <p className="text-sm text-muted-foreground">No active goals</p>
                  <Button
                    variant="outline"
                    size="sm"
                    className="mt-2"
                    onClick={() => router.push('/analytics/goals/new')}
                  >
                    Create Goal
                  </Button>
                </div>
              )}
            </div>
          </CardContent>
        </Card>

        {/* Top Content */}
        <Card>
          <CardHeader className="flex flex-row items-center justify-between">
            <div>
              <CardTitle className="text-lg">Top Content</CardTitle>
              <CardDescription>
                Best performing content this period
              </CardDescription>
            </div>
            <Button variant="outline" size="sm" onClick={() => router.push('/content')}>
              View All
            </Button>
          </CardHeader>
          <CardContent>
            <div className="space-y-3">
              {(dashboard?.topContent || []).slice(0, 5).map((content, index) => (
                <div
                  key={content.articleId}
                  className="flex items-center gap-3 p-2 rounded-lg hover:bg-muted/50 cursor-pointer transition-colors"
                  onClick={() => router.push(`/content/articles/${content.articleId}`)}
                >
                  <div className="w-6 h-6 rounded-full bg-muted flex items-center justify-center text-xs font-medium">
                    {index + 1}
                  </div>
                  <div className="flex-1 min-w-0">
                    <p className="text-sm font-medium truncate">{content.title}</p>
                    <div className="flex items-center gap-3 text-xs text-muted-foreground">
                      <span>{content.views.toLocaleString()} views</span>
                      <span>{(content.conversionRate * 100).toFixed(1)}% conv.</span>
                    </div>
                  </div>
                  <ExternalLink className="h-4 w-4 text-muted-foreground" />
                </div>
              ))}
              {(!dashboard?.topContent || dashboard.topContent.length === 0) && (
                <div className="text-center py-8">
                  <FileText className="h-10 w-10 mx-auto text-muted-foreground/50 mb-2" />
                  <p className="text-sm text-muted-foreground">No content data available</p>
                </div>
              )}
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Quick Actions */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.5 }}
      >
        <Card>
          <CardHeader>
            <CardTitle className="text-lg">Quick Actions</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="flex flex-wrap gap-2">
              <Button variant="outline" size="sm" onClick={() => router.push('/analytics/traffic')}>
                <BarChart3 className="h-4 w-4 mr-2" />
                Traffic Analytics
              </Button>
              <Button variant="outline" size="sm" onClick={() => router.push('/analytics/goals')}>
                <Target className="h-4 w-4 mr-2" />
                Manage Goals
              </Button>
              <Button variant="outline" size="sm" onClick={() => router.push('/analytics/reports')}>
                <FileText className="h-4 w-4 mr-2" />
                Create Report
              </Button>
              <Button variant="outline" size="sm" onClick={() => router.push('/analytics/transparency')}>
                <Activity className="h-4 w-4 mr-2" />
                Transparency Log
              </Button>
              <Button variant="outline" size="sm" onClick={() => router.push('/analytics/revenue')}>
                <DollarSign className="h-4 w-4 mr-2" />
                Revenue Attribution
              </Button>
            </div>
          </CardContent>
        </Card>
      </motion.div>
    </PageLayout>
  );
}
