'use client';

import { useState, useMemo } from 'react';
import { motion } from 'framer-motion';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  TrendingUp,
  TrendingDown,
  Eye,
  MousePointerClick,
  Share2,
  Heart,
  MessageSquare,
  Users,
  Linkedin,
  Twitter,
  Facebook,
  Instagram,
  Calendar,
  Download,
  RefreshCw,
  BarChart3,
  Clock,
} from 'lucide-react';
import {
  useSocialAnalyticsDashboard,
  useAnalyticsTimeline,
  useTopPosts,
  useEngagementHeatmap,
  usePostingInsights,
  useSyncAnalytics,
} from '@/hooks/useDistribution';
import { cn, formatNumber } from '@/lib/utils';
import type { SocialPlatform, TopPost, PlatformMetrics } from '@/types/distribution';
import { format, subDays, startOfDay } from 'date-fns';
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  BarChart,
  Bar,
  PieChart,
  Pie,
  Cell,
} from 'recharts';

const platformIcons: Record<SocialPlatform, React.ComponentType<{ className?: string }>> = {
  linkedin: Linkedin,
  twitter: Twitter,
  facebook: Facebook,
  instagram: Instagram,
};

const platformColors: Record<SocialPlatform, string> = {
  linkedin: '#0A66C2',
  twitter: '#1DA1F2',
  facebook: '#1877F2',
  instagram: '#E4405F',
};

const dateRangeOptions = [
  { value: '7', label: 'Last 7 days' },
  { value: '14', label: 'Last 14 days' },
  { value: '30', label: 'Last 30 days' },
  { value: '90', label: 'Last 90 days' },
];

function MetricCard({
  label,
  value,
  change,
  icon: Icon,
  color,
  bg,
}: {
  label: string;
  value: number | string;
  change?: number;
  icon: React.ComponentType<{ className?: string }>;
  color: string;
  bg: string;
}) {
  const isPositive = change && change > 0;
  const isNegative = change && change < 0;

  return (
    <Card>
      <CardContent className="p-4">
        <div className="flex items-center gap-3">
          <div className={cn('flex h-12 w-12 items-center justify-center rounded-xl', bg)}>
            <Icon className={cn('h-6 w-6', color)} />
          </div>
          <div className="flex-1">
            <p className="text-xs text-muted-foreground">{label}</p>
            <div className="flex items-center gap-2">
              <p className="text-2xl font-bold">
                {typeof value === 'number' ? formatNumber(value) : value}
              </p>
              {change !== undefined && (
                <Badge
                  variant="outline"
                  className={cn(
                    'text-xs',
                    isPositive && 'bg-emerald-50 text-emerald-700 border-emerald-200',
                    isNegative && 'bg-red-50 text-red-700 border-red-200',
                    !isPositive && !isNegative && 'bg-gray-50 text-gray-700'
                  )}
                >
                  {isPositive && <TrendingUp className="h-3 w-3 mr-1" />}
                  {isNegative && <TrendingDown className="h-3 w-3 mr-1" />}
                  {change > 0 ? '+' : ''}{change.toFixed(1)}%
                </Badge>
              )}
            </div>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

function PlatformCard({ metrics }: { metrics: PlatformMetrics }) {
  const Icon = platformIcons[metrics.platform] || Share2;
  const color = platformColors[metrics.platform] || '#6B7280';

  return (
    <Card className="hover:shadow-md transition-shadow">
      <CardContent className="p-4">
        <div className="flex items-center gap-4 mb-4">
          <div
            className="flex h-10 w-10 items-center justify-center rounded-lg"
            style={{ backgroundColor: `${color}20` }}
          >
            <span style={{ color }}><Icon className="h-5 w-5" /></span>
          </div>
          <div>
            <h3 className="font-semibold capitalize">{metrics.platform}</h3>
            <p className="text-sm text-muted-foreground">{metrics.posts} posts</p>
          </div>
        </div>
        <div className="grid grid-cols-2 gap-4 text-sm">
          <div>
            <p className="text-muted-foreground">Impressions</p>
            <p className="font-medium">{formatNumber(metrics.impressions)}</p>
          </div>
          <div>
            <p className="text-muted-foreground">Engagements</p>
            <p className="font-medium">{formatNumber(metrics.engagements)}</p>
          </div>
          <div>
            <p className="text-muted-foreground">Clicks</p>
            <p className="font-medium">{formatNumber(metrics.clicks)}</p>
          </div>
          <div>
            <p className="text-muted-foreground">Engagement Rate</p>
            <p className="font-medium">{(metrics.avgEngagementRate * 100).toFixed(2)}%</p>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

function TopPostCard({ post }: { post: TopPost }) {
  const Icon = platformIcons[post.platform] || Share2;
  const color = platformColors[post.platform] || '#6B7280';

  return (
    <div className="flex items-start gap-3 p-3 rounded-lg border bg-card hover:shadow-sm transition-shadow">
      <div
        className="flex h-8 w-8 items-center justify-center rounded-lg flex-shrink-0"
        style={{ backgroundColor: `${color}20` }}
      >
        <span style={{ color }}><Icon className="h-4 w-4" /></span>
      </div>
      <div className="flex-1 min-w-0">
        <p className="text-sm font-medium line-clamp-2">{post.content}</p>
        <div className="flex items-center gap-3 mt-1 text-xs text-muted-foreground">
          <span className="flex items-center gap-1">
            <Eye className="h-3 w-3" />
            {formatNumber(post.impressions)}
          </span>
          <span className="flex items-center gap-1">
            <Heart className="h-3 w-3" />
            {formatNumber(post.engagements)}
          </span>
          <span>{(post.engagementRate * 100).toFixed(1)}% ER</span>
        </div>
      </div>
    </div>
  );
}

export default function DistributionAnalyticsPage() {
  const [dateRange, setDateRange] = useState('30');

  const endDate = format(new Date(), 'yyyy-MM-dd');
  const startDate = format(subDays(new Date(), parseInt(dateRange)), 'yyyy-MM-dd');

  const { data: dashboard, isLoading: isLoadingDashboard } = useSocialAnalyticsDashboard(startDate, endDate);
  const { data: timeline, isLoading: isLoadingTimeline } = useAnalyticsTimeline(startDate, endDate, 'day');
  const { data: topPosts, isLoading: isLoadingTopPosts } = useTopPosts(startDate, endDate, 5);
  const { data: heatmap, isLoading: isLoadingHeatmap } = useEngagementHeatmap();
  const { data: insights, isLoading: isLoadingInsights } = usePostingInsights();
  const syncAnalytics = useSyncAnalytics();

  const chartData = useMemo(() => {
    if (!timeline?.data) return [];
    return timeline.data.map((d) => ({
      ...d,
      date: format(new Date(d.date), 'MMM d'),
    }));
  }, [timeline]);

  const platformChartData = useMemo(() => {
    if (!dashboard?.byPlatform) return [];
    return dashboard.byPlatform.map((p) => ({
      name: p.platform,
      value: p.engagements,
      color: platformColors[p.platform] || '#6B7280',
    }));
  }, [dashboard]);

  return (
    <div className="space-y-8">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Distribution Analytics</h1>
          <p className="text-muted-foreground">
            Track performance across all your social channels
          </p>
        </div>
        <div className="flex gap-2">
          <Select value={dateRange} onValueChange={setDateRange}>
            <SelectTrigger className="w-[160px]">
              <Calendar className="mr-2 h-4 w-4" />
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              {dateRangeOptions.map((option) => (
                <SelectItem key={option.value} value={option.value}>
                  {option.label}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
          <Button
            variant="outline"
            onClick={() => syncAnalytics.mutate(undefined)}
            disabled={syncAnalytics.isPending}
          >
            <RefreshCw className={cn('mr-2 h-4 w-4', syncAnalytics.isPending && 'animate-spin')} />
            Sync
          </Button>
          <Button variant="outline">
            <Download className="mr-2 h-4 w-4" />
            Export
          </Button>
        </div>
      </motion.div>

      {/* Overview Stats */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-4"
      >
        {isLoadingDashboard ? (
          Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-28" />
          ))
        ) : (
          <>
            <MetricCard
              label="Total Impressions"
              value={dashboard?.overview?.totalImpressions || 0}
              change={dashboard?.overview?.impressionsChange}
              icon={Eye}
              color="text-blue-600"
              bg="bg-blue-100"
            />
            <MetricCard
              label="Total Engagements"
              value={dashboard?.overview?.totalEngagements || 0}
              change={dashboard?.overview?.engagementsChange}
              icon={Heart}
              color="text-pink-600"
              bg="bg-pink-100"
            />
            <MetricCard
              label="Total Clicks"
              value={dashboard?.overview?.totalClicks || 0}
              change={dashboard?.overview?.clicksChange}
              icon={MousePointerClick}
              color="text-purple-600"
              bg="bg-purple-100"
            />
            <MetricCard
              label="Avg Engagement Rate"
              value={`${((dashboard?.overview?.avgEngagementRate || 0) * 100).toFixed(2)}%`}
              icon={TrendingUp}
              color="text-emerald-600"
              bg="bg-emerald-100"
            />
          </>
        )}
      </motion.div>

      {/* Charts Row */}
      <div className="grid gap-6 lg:grid-cols-3">
        {/* Timeline Chart */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
          className="lg:col-span-2"
        >
          <Card>
            <CardHeader className="pb-2">
              <CardTitle className="text-base">Performance Over Time</CardTitle>
              <CardDescription>Impressions and engagements trend</CardDescription>
            </CardHeader>
            <CardContent>
              {isLoadingTimeline ? (
                <Skeleton className="h-[300px]" />
              ) : chartData.length > 0 ? (
                <ResponsiveContainer width="100%" height={300}>
                  <LineChart data={chartData}>
                    <CartesianGrid strokeDasharray="3 3" className="stroke-muted" />
                    <XAxis dataKey="date" className="text-xs" />
                    <YAxis className="text-xs" />
                    <Tooltip
                      contentStyle={{
                        backgroundColor: 'hsl(var(--card))',
                        border: '1px solid hsl(var(--border))',
                        borderRadius: '8px',
                      }}
                    />
                    <Line
                      type="monotone"
                      dataKey="impressions"
                      stroke="#3B82F6"
                      strokeWidth={2}
                      dot={false}
                      name="Impressions"
                    />
                    <Line
                      type="monotone"
                      dataKey="engagements"
                      stroke="#EC4899"
                      strokeWidth={2}
                      dot={false}
                      name="Engagements"
                    />
                  </LineChart>
                </ResponsiveContainer>
              ) : (
                <div className="h-[300px] flex items-center justify-center text-muted-foreground">
                  No data available for this period
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* Platform Distribution */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.15 }}
        >
          <Card className="h-full">
            <CardHeader className="pb-2">
              <CardTitle className="text-base">Engagement by Platform</CardTitle>
              <CardDescription>Distribution of engagements</CardDescription>
            </CardHeader>
            <CardContent>
              {isLoadingDashboard ? (
                <Skeleton className="h-[250px]" />
              ) : platformChartData.length > 0 ? (
                <ResponsiveContainer width="100%" height={250}>
                  <PieChart>
                    <Pie
                      data={platformChartData}
                      cx="50%"
                      cy="50%"
                      innerRadius={60}
                      outerRadius={80}
                      paddingAngle={5}
                      dataKey="value"
                    >
                      {platformChartData.map((entry, index) => (
                        <Cell key={`cell-${index}`} fill={entry.color} />
                      ))}
                    </Pie>
                    <Tooltip />
                  </PieChart>
                </ResponsiveContainer>
              ) : (
                <div className="h-[250px] flex items-center justify-center text-muted-foreground">
                  No data available
                </div>
              )}
              <div className="flex flex-wrap justify-center gap-3 mt-2">
                {platformChartData.map((entry) => (
                  <div key={entry.name} className="flex items-center gap-1 text-xs">
                    <div
                      className="w-3 h-3 rounded-full"
                      style={{ backgroundColor: entry.color }}
                    />
                    <span className="capitalize">{entry.name}</span>
                  </div>
                ))}
              </div>
            </CardContent>
          </Card>
        </motion.div>
      </div>

      {/* Platform Breakdown & Top Posts */}
      <div className="grid gap-6 lg:grid-cols-2">
        {/* Platform Breakdown */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
        >
          <h2 className="text-lg font-semibold mb-4">Platform Performance</h2>
          {isLoadingDashboard ? (
            <div className="grid gap-4 md:grid-cols-2">
              {Array.from({ length: 4 }).map((_, i) => (
                <Skeleton key={i} className="h-40" />
              ))}
            </div>
          ) : dashboard?.byPlatform && dashboard.byPlatform.length > 0 ? (
            <div className="grid gap-4 md:grid-cols-2">
              {dashboard.byPlatform.map((platform) => (
                <PlatformCard key={platform.platform} metrics={platform} />
              ))}
            </div>
          ) : (
            <Card className="border-dashed">
              <CardContent className="flex items-center justify-center py-12">
                <p className="text-muted-foreground">No platform data available</p>
              </CardContent>
            </Card>
          )}
        </motion.div>

        {/* Top Posts */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.25 }}
        >
          <Card>
            <CardHeader className="pb-2">
              <CardTitle className="text-base">Top Performing Posts</CardTitle>
              <CardDescription>Highest engagement this period</CardDescription>
            </CardHeader>
            <CardContent>
              {isLoadingTopPosts ? (
                <div className="space-y-3">
                  {Array.from({ length: 5 }).map((_, i) => (
                    <Skeleton key={i} className="h-16" />
                  ))}
                </div>
              ) : topPosts && topPosts.length > 0 ? (
                <div className="space-y-3">
                  {topPosts.map((post) => (
                    <TopPostCard key={post.id} post={post} />
                  ))}
                </div>
              ) : (
                <div className="flex items-center justify-center py-12">
                  <p className="text-muted-foreground">No posts in this period</p>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>
      </div>

      {/* Posting Insights */}
      {insights && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.3 }}
        >
          <Card className="bg-gradient-to-r from-primary/5 to-primary/10 border-primary/20">
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <BarChart3 className="h-5 w-5 text-primary" />
                Posting Insights
              </CardTitle>
              <CardDescription>
                AI-powered recommendations based on your data
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="grid gap-6 md:grid-cols-2">
                {/* Optimal Times */}
                <div>
                  <h4 className="font-medium mb-3 flex items-center gap-2">
                    <Clock className="h-4 w-4" />
                    Best Times to Post
                  </h4>
                  <div className="space-y-2">
                    {insights.optimalTimes?.slice(0, 3).map((time, i) => {
                      const Icon = platformIcons[time.platform] || Share2;
                      return (
                        <div
                          key={i}
                          className="flex items-center justify-between p-2 rounded-lg bg-background"
                        >
                          <div className="flex items-center gap-2">
                            <span style={{ color: platformColors[time.platform] }}><Icon className="h-4 w-4" /></span>
                            <span className="text-sm capitalize">{time.platform}</span>
                          </div>
                          <div className="text-right">
                            <p className="text-sm font-medium">{time.suggestedTime}</p>
                            <p className="text-xs text-muted-foreground">{time.dayOfWeek}</p>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                </div>

                {/* Frequency Recommendations */}
                <div>
                  <h4 className="font-medium mb-3 flex items-center gap-2">
                    <TrendingUp className="h-4 w-4" />
                    Posting Frequency
                  </h4>
                  <div className="space-y-2">
                    {insights.frequencyRecommendation?.slice(0, 3).map((rec, i) => {
                      const Icon = platformIcons[rec.platform] || Share2;
                      return (
                        <div
                          key={i}
                          className="flex items-center justify-between p-2 rounded-lg bg-background"
                        >
                          <div className="flex items-center gap-2">
                            <span style={{ color: platformColors[rec.platform] }}><Icon className="h-4 w-4" /></span>
                            <span className="text-sm capitalize">{rec.platform}</span>
                          </div>
                          <div className="text-right">
                            <p className="text-sm">
                              <span className="text-muted-foreground">{rec.currentFrequency}</span>
                              <span className="mx-1">&rarr;</span>
                              <span className="font-medium">{rec.recommendedFrequency}/week</span>
                            </p>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>
      )}
    </div>
  );
}
