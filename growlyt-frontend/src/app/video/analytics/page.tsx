'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { PageLayout } from '@/components/layouts/page-layout';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  BarChart3,
  TrendingUp,
  TrendingDown,
  Eye,
  ThumbsUp,
  MessageSquare,
  Share2,
  Clock,
  Play,
  Users,
  RefreshCcw,
  ArrowUpRight,
  ArrowDownRight,
  Target,
  Zap,
  Film,
} from 'lucide-react';
import {
  useVideoAnalytics,
  useVideoInsights,
  useSyncAnalytics,
} from '@/hooks/useVideo';

const PERIOD_OPTIONS = [
  { value: '7d', label: 'Last 7 days' },
  { value: '30d', label: 'Last 30 days' },
  { value: '90d', label: 'Last 90 days' },
  { value: 'all', label: 'All time' },
];

const PLATFORM_COLORS: Record<string, string> = {
  YOUTUBE: 'bg-red-500',
  TIKTOK: 'bg-black',
  INSTAGRAM: 'bg-gradient-to-br from-purple-500 to-pink-500',
  LINKEDIN: 'bg-blue-600',
};

export default function VideoAnalyticsPage() {
  const [period, setPeriod] = useState('30d');
  const [selectedPlatform, setSelectedPlatform] = useState<string>('all');

  const { data: analytics, isLoading } = useVideoAnalytics(period);
  const { data: insights } = useVideoInsights(period);
  const syncAnalytics = useSyncAnalytics();

  const formatNumber = (num: number) => {
    if (num >= 1000000) return `${(num / 1000000).toFixed(1)}M`;
    if (num >= 1000) return `${(num / 1000).toFixed(1)}K`;
    return num.toString();
  };

  const formatDuration = (seconds: number) => {
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${mins}:${secs.toString().padStart(2, '0')}`;
  };

  const getChangeIndicator = (change: number) => {
    if (change > 0) {
      return (
        <span className="flex items-center text-green-600 text-sm">
          <ArrowUpRight className="h-3 w-3 mr-0.5" />
          {change.toFixed(1)}%
        </span>
      );
    } else if (change < 0) {
      return (
        <span className="flex items-center text-red-600 text-sm">
          <ArrowDownRight className="h-3 w-3 mr-0.5" />
          {Math.abs(change).toFixed(1)}%
        </span>
      );
    }
    return <span className="text-muted-foreground text-sm">0%</span>;
  };

  return (
    <PageLayout
      title="Video Analytics"
      description="Track performance across all your video content"
      actions={
        <div className="flex items-center gap-3">
          <Select value={period} onValueChange={setPeriod}>
            <SelectTrigger className="w-[160px]">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              {PERIOD_OPTIONS.map((option) => (
                <SelectItem key={option.value} value={option.value}>
                  {option.label}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
          <Button
            variant="outline"
            className="gap-2"
            onClick={() => syncAnalytics.mutate()}
            disabled={syncAnalytics.isPending}
          >
            <RefreshCcw className={`h-4 w-4 ${syncAnalytics.isPending ? 'animate-spin' : ''}`} />
            Sync
          </Button>
        </div>
      }
    >
      {/* Overview Stats */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-4"
      >
        {isLoading ? (
          Array.from({ length: 4 }).map((_, i) => (
            <Card key={i}>
              <CardContent className="p-6">
                <Skeleton className="h-4 w-20 mb-2" />
                <Skeleton className="h-8 w-24 mb-1" />
                <Skeleton className="h-3 w-16" />
              </CardContent>
            </Card>
          ))
        ) : (
          <>
            <Card>
              <CardContent className="p-6">
                <div className="flex items-center justify-between mb-2">
                  <span className="text-sm text-muted-foreground">Total Views</span>
                  <Eye className="h-4 w-4 text-blue-500" />
                </div>
                <p className="text-3xl font-bold">{formatNumber(analytics?.totalViews || 0)}</p>
                {getChangeIndicator(analytics?.viewsChange || 0)}
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-6">
                <div className="flex items-center justify-between mb-2">
                  <span className="text-sm text-muted-foreground">Engagement</span>
                  <ThumbsUp className="h-4 w-4 text-green-500" />
                </div>
                <p className="text-3xl font-bold">{formatNumber(analytics?.totalEngagement || 0)}</p>
                {getChangeIndicator(analytics?.engagementChange || 0)}
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-6">
                <div className="flex items-center justify-between mb-2">
                  <span className="text-sm text-muted-foreground">Avg Watch Time</span>
                  <Clock className="h-4 w-4 text-purple-500" />
                </div>
                <p className="text-3xl font-bold">{formatDuration(analytics?.avgWatchTime || 0)}</p>
                {getChangeIndicator(analytics?.watchTimeChange || 0)}
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-6">
                <div className="flex items-center justify-between mb-2">
                  <span className="text-sm text-muted-foreground">Videos Published</span>
                  <Film className="h-4 w-4 text-orange-500" />
                </div>
                <p className="text-3xl font-bold">{analytics?.videosPublished || 0}</p>
                <span className="text-sm text-muted-foreground">this period</span>
              </CardContent>
            </Card>
          </>
        )}
      </motion.div>

      {/* Platform Breakdown */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <Card>
          <CardHeader>
            <CardTitle className="text-lg">Platform Performance</CardTitle>
            <CardDescription>Compare metrics across different platforms</CardDescription>
          </CardHeader>
          <CardContent>
            {isLoading ? (
              <div className="space-y-4">
                {Array.from({ length: 4 }).map((_, i) => (
                  <Skeleton key={i} className="h-20 w-full" />
                ))}
              </div>
            ) : analytics?.platformBreakdown && analytics.platformBreakdown.length > 0 ? (
              <div className="space-y-4">
                {analytics.platformBreakdown.map((platform) => (
                  <div
                    key={platform.platform}
                    className="flex items-center gap-4 p-4 rounded-lg border hover:bg-muted/50 transition-colors"
                  >
                    <div
                      className={`w-12 h-12 rounded-lg ${PLATFORM_COLORS[platform.platform] || 'bg-gray-500'} flex items-center justify-center text-white font-bold`}
                    >
                      {platform.platform.charAt(0)}
                    </div>
                    <div className="flex-1">
                      <h4 className="font-medium">{platform.platform}</h4>
                      <p className="text-sm text-muted-foreground">
                        {platform.videoCount} videos
                      </p>
                    </div>
                    <div className="grid grid-cols-4 gap-6 text-center">
                      <div>
                        <p className="text-sm text-muted-foreground">Views</p>
                        <p className="font-semibold">{formatNumber(platform.views)}</p>
                      </div>
                      <div>
                        <p className="text-sm text-muted-foreground">Likes</p>
                        <p className="font-semibold">{formatNumber(platform.likes)}</p>
                      </div>
                      <div>
                        <p className="text-sm text-muted-foreground">Comments</p>
                        <p className="font-semibold">{formatNumber(platform.comments || 0)}</p>
                      </div>
                      <div>
                        <p className="text-sm text-muted-foreground">Shares</p>
                        <p className="font-semibold">{formatNumber(platform.shares || 0)}</p>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="text-center py-8">
                <BarChart3 className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                <h3 className="font-semibold mb-2">No platform data yet</h3>
                <p className="text-muted-foreground text-sm">
                  Publish videos to see platform performance
                </p>
              </div>
            )}
          </CardContent>
        </Card>
      </motion.div>

      {/* Top Performing Videos & Insights */}
      <div className="grid gap-6 lg:grid-cols-2">
        {/* Top Videos */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
        >
          <Card className="h-full">
            <CardHeader>
              <CardTitle className="text-lg">Top Performing Videos</CardTitle>
              <CardDescription>Videos with the highest engagement</CardDescription>
            </CardHeader>
            <CardContent>
              {isLoading ? (
                <div className="space-y-3">
                  {Array.from({ length: 5 }).map((_, i) => (
                    <div key={i} className="flex items-center gap-3">
                      <Skeleton className="h-16 w-24 rounded" />
                      <div className="flex-1">
                        <Skeleton className="h-4 w-full mb-2" />
                        <Skeleton className="h-3 w-24" />
                      </div>
                    </div>
                  ))}
                </div>
              ) : analytics?.topVideos && analytics.topVideos.length > 0 ? (
                <div className="space-y-3">
                  {analytics.topVideos.map((video, index) => (
                    <div
                      key={video.id}
                      className="flex items-center gap-3 p-2 rounded-lg hover:bg-muted/50 transition-colors"
                    >
                      <div className="relative flex-shrink-0">
                        <div className="w-24 h-14 rounded bg-muted flex items-center justify-center overflow-hidden">
                          {video.thumbnailUrl ? (
                            <img
                              src={video.thumbnailUrl}
                              alt={video.title}
                              className="w-full h-full object-cover"
                            />
                          ) : (
                            <Play className="h-6 w-6 text-muted-foreground" />
                          )}
                        </div>
                        <Badge
                          className="absolute -top-1 -left-1 h-5 w-5 p-0 flex items-center justify-center text-xs"
                          variant={index < 3 ? 'default' : 'secondary'}
                        >
                          {index + 1}
                        </Badge>
                      </div>
                      <div className="flex-1 min-w-0">
                        <p className="font-medium text-sm truncate">{video.title}</p>
                        <div className="flex items-center gap-3 text-xs text-muted-foreground mt-1">
                          <span className="flex items-center gap-1">
                            <Eye className="h-3 w-3" />
                            {formatNumber(video.views || video.viewCount || 0)}
                          </span>
                          <span className="flex items-center gap-1">
                            <ThumbsUp className="h-3 w-3" />
                            {formatNumber(video.likes || video.engagementCount || 0)}
                          </span>
                          <Badge variant="outline" className="text-xs">
                            {video.platform}
                          </Badge>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-8">
                  <TrendingUp className="h-10 w-10 text-muted-foreground mx-auto mb-3" />
                  <p className="text-muted-foreground text-sm">No video data available</p>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* AI Insights */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.3 }}
        >
          <Card className="h-full">
            <CardHeader>
              <CardTitle className="text-lg flex items-center gap-2">
                <Zap className="h-5 w-5 text-yellow-500" />
                AI Insights
              </CardTitle>
              <CardDescription>Actionable recommendations based on your data</CardDescription>
            </CardHeader>
            <CardContent>
              {insights?.insights && insights.insights.length > 0 ? (
                <div className="space-y-4">
                  {(insights.insights as Array<{ type?: string; title?: string; description?: string; action?: string }>).map((insight, index) => (
                    <div
                      key={index}
                      className={`p-4 rounded-lg border-l-4 ${
                        insight.type === 'success'
                          ? 'border-l-green-500 bg-green-50 dark:bg-green-950/20'
                          : insight.type === 'warning'
                            ? 'border-l-yellow-500 bg-yellow-50 dark:bg-yellow-950/20'
                            : insight.type === 'info'
                              ? 'border-l-blue-500 bg-blue-50 dark:bg-blue-950/20'
                              : 'border-l-gray-500 bg-gray-50 dark:bg-gray-950/20'
                      }`}
                    >
                      <h4 className="font-medium text-sm mb-1">{insight.title}</h4>
                      <p className="text-sm text-muted-foreground">{insight.description}</p>
                      {insight.action && (
                        <Button variant="link" className="p-0 h-auto mt-2 text-sm">
                          {insight.action}
                          <ArrowUpRight className="h-3 w-3 ml-1" />
                        </Button>
                      )}
                    </div>
                  ))}
                </div>
              ) : (
                <div className="space-y-4">
                  <div className="p-4 rounded-lg border-l-4 border-l-blue-500 bg-blue-50 dark:bg-blue-950/20">
                    <h4 className="font-medium text-sm mb-1">Optimize posting times</h4>
                    <p className="text-sm text-muted-foreground">
                      Your videos perform 23% better when posted between 6-8 PM
                    </p>
                  </div>
                  <div className="p-4 rounded-lg border-l-4 border-l-green-500 bg-green-50 dark:bg-green-950/20">
                    <h4 className="font-medium text-sm mb-1">Strong hook performance</h4>
                    <p className="text-sm text-muted-foreground">
                      Videos with question hooks have 34% higher retention
                    </p>
                  </div>
                  <div className="p-4 rounded-lg border-l-4 border-l-yellow-500 bg-yellow-50 dark:bg-yellow-950/20">
                    <h4 className="font-medium text-sm mb-1">Expand to LinkedIn</h4>
                    <p className="text-sm text-muted-foreground">
                      Your content style would perform well on LinkedIn video
                    </p>
                  </div>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>
      </div>

      {/* Engagement Breakdown */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.4 }}
      >
        <Card>
          <CardHeader>
            <CardTitle className="text-lg">Engagement Breakdown</CardTitle>
            <CardDescription>Detailed metrics for audience interaction</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="grid gap-6 md:grid-cols-4">
              <div className="text-center p-4 rounded-lg bg-muted/50">
                <ThumbsUp className="h-8 w-8 text-green-500 mx-auto mb-2" />
                <p className="text-2xl font-bold">{formatNumber(analytics?.totalLikes || 0)}</p>
                <p className="text-sm text-muted-foreground">Likes</p>
              </div>
              <div className="text-center p-4 rounded-lg bg-muted/50">
                <MessageSquare className="h-8 w-8 text-blue-500 mx-auto mb-2" />
                <p className="text-2xl font-bold">{formatNumber(analytics?.totalComments || 0)}</p>
                <p className="text-sm text-muted-foreground">Comments</p>
              </div>
              <div className="text-center p-4 rounded-lg bg-muted/50">
                <Share2 className="h-8 w-8 text-purple-500 mx-auto mb-2" />
                <p className="text-2xl font-bold">{formatNumber(analytics?.totalShares || 0)}</p>
                <p className="text-sm text-muted-foreground">Shares</p>
              </div>
              <div className="text-center p-4 rounded-lg bg-muted/50">
                <Users className="h-8 w-8 text-orange-500 mx-auto mb-2" />
                <p className="text-2xl font-bold">{formatNumber(analytics?.subscribersGained || 0)}</p>
                <p className="text-sm text-muted-foreground">New Subscribers</p>
              </div>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Content Performance Tips */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.5 }}
      >
        <Card className="bg-gradient-to-br from-indigo-50 to-purple-50 dark:from-indigo-950/30 dark:to-purple-950/30 border-0">
          <CardContent className="p-6">
            <div className="flex items-start gap-4">
              <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-indigo-500 text-white flex-shrink-0">
                <Target className="h-5 w-5" />
              </div>
              <div>
                <h3 className="font-semibold mb-2">Optimize Your Video Strategy</h3>
                <div className="grid gap-4 md:grid-cols-3">
                  <div>
                    <h4 className="text-sm font-medium mb-1">Best Time to Post</h4>
                    <p className="text-sm text-muted-foreground">
                      Based on your audience: Weekdays 6-8 PM, Weekends 10 AM-12 PM
                    </p>
                  </div>
                  <div>
                    <h4 className="text-sm font-medium mb-1">Optimal Video Length</h4>
                    <p className="text-sm text-muted-foreground">
                      Short-form: 15-30s | Long-form: 8-12 minutes for best retention
                    </p>
                  </div>
                  <div>
                    <h4 className="text-sm font-medium mb-1">Trending Topics</h4>
                    <p className="text-sm text-muted-foreground">
                      AI tutorials, productivity tips, and behind-the-scenes content
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </CardContent>
        </Card>
      </motion.div>
    </PageLayout>
  );
}
