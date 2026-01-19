'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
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
  DollarSign,
  Eye,
  MousePointerClick,
  ShoppingCart,
  Target,
  ArrowUpRight,
  ArrowDownRight,
  Download,
  Calendar,
  PieChart,
  Activity,
  Lightbulb,
  AlertTriangle,
  CheckCircle,
  Info,
} from 'lucide-react';
import { useRouter } from 'next/navigation';
import { useAdAnalytics, useAdsDashboard } from '@/hooks/useAds';

export default function AdAnalyticsPage() {
  const router = useRouter();
  const [dateRange, setDateRange] = useState<string>('30d');
  const [selectedTab, setSelectedTab] = useState<string>('overview');

  const getDateRange = () => {
    const end = new Date();
    const start = new Date();

    switch (dateRange) {
      case '7d':
        start.setDate(end.getDate() - 7);
        break;
      case '30d':
        start.setDate(end.getDate() - 30);
        break;
      case '90d':
        start.setDate(end.getDate() - 90);
        break;
      default:
        start.setDate(end.getDate() - 30);
    }

    return {
      start: start.toISOString().split('T')[0],
      end: end.toISOString().split('T')[0],
    };
  };

  const dates = getDateRange();
  const { data: analytics, isLoading } = useAdAnalytics(dates.start, dates.end);
  const { data: dashboard } = useAdsDashboard(dates.start, dates.end);

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(value);
  };

  const formatNumber = (value: number) => {
    if (value >= 1000000) return `${(value / 1000000).toFixed(1)}M`;
    if (value >= 1000) return `${(value / 1000).toFixed(1)}K`;
    return value.toLocaleString();
  };

  const formatPercent = (value: number) => {
    return `${value >= 0 ? '+' : ''}${value.toFixed(1)}%`;
  };

  const insightIcons: Record<string, React.ElementType> = {
    success: CheckCircle,
    warning: AlertTriangle,
    info: Info,
    error: AlertTriangle,
  };

  const insightColors: Record<string, string> = {
    success: 'text-green-500 bg-green-50 dark:bg-green-900/30',
    warning: 'text-yellow-500 bg-yellow-50 dark:bg-yellow-900/30',
    info: 'text-blue-500 bg-blue-50 dark:bg-blue-900/30',
    error: 'text-red-500 bg-red-50 dark:bg-red-900/30',
  };

  return (
    <PageLayout
      title="Ad Analytics"
      description="Deep dive into your advertising performance metrics"
      actions={
        <div className="flex gap-2">
          <Select value={dateRange} onValueChange={setDateRange}>
            <SelectTrigger className="w-36">
              <Calendar className="h-4 w-4 mr-2" />
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="7d">Last 7 days</SelectItem>
              <SelectItem value="30d">Last 30 days</SelectItem>
              <SelectItem value="90d">Last 90 days</SelectItem>
            </SelectContent>
          </Select>
          <Button variant="outline" className="gap-2">
            <Download className="h-4 w-4" />
            Export
          </Button>
        </div>
      }
    >
      {/* Key Metrics */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-4"
      >
        {isLoading ? (
          Array.from({ length: 8 }).map((_, i) => (
            <Card key={i}>
              <CardContent className="p-4">
                <Skeleton className="h-4 w-24 mb-2" />
                <Skeleton className="h-8 w-20 mb-1" />
                <Skeleton className="h-3 w-16" />
              </CardContent>
            </Card>
          ))
        ) : (
          <>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between mb-2">
                  <p className="text-sm text-muted-foreground">Total Spend</p>
                  <DollarSign className="h-4 w-4 text-muted-foreground" />
                </div>
                <p className="text-2xl font-bold">{formatCurrency(analytics?.totalSpend || 0)}</p>
                {analytics?.spendChange !== undefined && (
                  <div className={`flex items-center gap-1 text-xs mt-1 ${
                    analytics.spendChange >= 0 ? 'text-red-500' : 'text-green-500'
                  }`}>
                    {analytics.spendChange >= 0 ? <ArrowUpRight className="h-3 w-3" /> : <ArrowDownRight className="h-3 w-3" />}
                    {formatPercent(analytics.spendChange)} vs previous
                  </div>
                )}
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between mb-2">
                  <p className="text-sm text-muted-foreground">Revenue</p>
                  <TrendingUp className="h-4 w-4 text-muted-foreground" />
                </div>
                <p className="text-2xl font-bold">{formatCurrency(analytics?.totalRevenue || 0)}</p>
                {analytics?.revenueChange !== undefined && (
                  <div className={`flex items-center gap-1 text-xs mt-1 ${
                    analytics.revenueChange >= 0 ? 'text-green-500' : 'text-red-500'
                  }`}>
                    {analytics.revenueChange >= 0 ? <ArrowUpRight className="h-3 w-3" /> : <ArrowDownRight className="h-3 w-3" />}
                    {formatPercent(analytics.revenueChange)} vs previous
                  </div>
                )}
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between mb-2">
                  <p className="text-sm text-muted-foreground">Impressions</p>
                  <Eye className="h-4 w-4 text-muted-foreground" />
                </div>
                <p className="text-2xl font-bold">{formatNumber(analytics?.totalImpressions || 0)}</p>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between mb-2">
                  <p className="text-sm text-muted-foreground">Clicks</p>
                  <MousePointerClick className="h-4 w-4 text-muted-foreground" />
                </div>
                <p className="text-2xl font-bold">{formatNumber(analytics?.totalClicks || 0)}</p>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between mb-2">
                  <p className="text-sm text-muted-foreground">Conversions</p>
                  <ShoppingCart className="h-4 w-4 text-muted-foreground" />
                </div>
                <p className="text-2xl font-bold">{formatNumber(analytics?.totalConversions || 0)}</p>
                {analytics?.conversionChange !== undefined && (
                  <div className={`flex items-center gap-1 text-xs mt-1 ${
                    analytics.conversionChange >= 0 ? 'text-green-500' : 'text-red-500'
                  }`}>
                    {analytics.conversionChange >= 0 ? <ArrowUpRight className="h-3 w-3" /> : <ArrowDownRight className="h-3 w-3" />}
                    {formatPercent(analytics.conversionChange)} vs previous
                  </div>
                )}
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between mb-2">
                  <p className="text-sm text-muted-foreground">Avg CTR</p>
                  <Target className="h-4 w-4 text-muted-foreground" />
                </div>
                <p className="text-2xl font-bold">{((analytics?.avgCtr || 0) * 100).toFixed(2)}%</p>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between mb-2">
                  <p className="text-sm text-muted-foreground">Avg CPA</p>
                  <DollarSign className="h-4 w-4 text-muted-foreground" />
                </div>
                <p className="text-2xl font-bold">{formatCurrency(analytics?.avgCpa || 0)}</p>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between mb-2">
                  <p className="text-sm text-muted-foreground">Avg ROAS</p>
                  <TrendingUp className="h-4 w-4 text-muted-foreground" />
                </div>
                <p className="text-2xl font-bold">{(analytics?.avgRoas || 0).toFixed(2)}x</p>
              </CardContent>
            </Card>
          </>
        )}
      </motion.div>

      {/* Tabs for different views */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <Tabs value={selectedTab} onValueChange={setSelectedTab}>
          <TabsList>
            <TabsTrigger value="overview" className="gap-2">
              <BarChart3 className="h-4 w-4" />
              Overview
            </TabsTrigger>
            <TabsTrigger value="platforms" className="gap-2">
              <PieChart className="h-4 w-4" />
              By Platform
            </TabsTrigger>
            <TabsTrigger value="campaigns" className="gap-2">
              <Activity className="h-4 w-4" />
              By Campaign
            </TabsTrigger>
            <TabsTrigger value="insights" className="gap-2">
              <Lightbulb className="h-4 w-4" />
              Insights
            </TabsTrigger>
          </TabsList>

          <TabsContent value="overview" className="mt-6">
            <div className="grid gap-6 lg:grid-cols-2">
              {/* Daily Trend Chart Placeholder */}
              <Card>
                <CardHeader>
                  <CardTitle>Performance Trend</CardTitle>
                  <CardDescription>Daily spend, revenue, and conversions</CardDescription>
                </CardHeader>
                <CardContent>
                  {isLoading ? (
                    <Skeleton className="h-64 w-full" />
                  ) : analytics?.timeline && analytics.timeline.length > 0 ? (
                    <div className="h-64 flex items-end gap-1">
                      {analytics.timeline.slice(-30).map((day, i) => (
                        <div
                          key={day.date}
                          className="flex-1 flex flex-col gap-1"
                        >
                          <div
                            className="bg-blue-500 rounded-t"
                            style={{ height: `${Math.max((day.spend / (analytics.totalSpend / 30)) * 100, 4)}%` }}
                            title={`${day.date}: ${formatCurrency(day.spend)}`}
                          />
                          <div
                            className="bg-green-500"
                            style={{ height: `${Math.max((day.revenue / (analytics.totalRevenue / 30)) * 100, 4)}%` }}
                          />
                        </div>
                      ))}
                    </div>
                  ) : (
                    <div className="h-64 flex items-center justify-center text-muted-foreground">
                      No data available for this period
                    </div>
                  )}
                  <div className="flex items-center justify-center gap-6 mt-4 text-sm">
                    <div className="flex items-center gap-2">
                      <div className="h-3 w-3 rounded bg-blue-500" />
                      <span>Spend</span>
                    </div>
                    <div className="flex items-center gap-2">
                      <div className="h-3 w-3 rounded bg-green-500" />
                      <span>Revenue</span>
                    </div>
                  </div>
                </CardContent>
              </Card>

              {/* Top Campaigns */}
              <Card>
                <CardHeader>
                  <CardTitle>Top Campaigns</CardTitle>
                  <CardDescription>By revenue generated</CardDescription>
                </CardHeader>
                <CardContent>
                  {isLoading ? (
                    <div className="space-y-4">
                      {Array.from({ length: 5 }).map((_, i) => (
                        <div key={i} className="flex items-center gap-4">
                          <Skeleton className="h-8 w-8 rounded" />
                          <Skeleton className="h-4 flex-1" />
                          <Skeleton className="h-4 w-20" />
                        </div>
                      ))}
                    </div>
                  ) : analytics?.byCampaign && analytics.byCampaign.length > 0 ? (
                    <div className="space-y-4">
                      {analytics.byCampaign.slice(0, 5).map((campaign, i) => (
                        <div
                          key={campaign.campaignId}
                          className="flex items-center gap-4 p-3 rounded-lg hover:bg-muted/50 transition-colors cursor-pointer"
                          onClick={() => router.push(`/ads/campaigns/${campaign.campaignId}`)}
                        >
                          <div className="flex h-8 w-8 items-center justify-center rounded bg-muted font-semibold text-sm">
                            {i + 1}
                          </div>
                          <div className="flex-1 min-w-0">
                            <p className="font-medium truncate">{campaign.campaignName}</p>
                            <p className="text-xs text-muted-foreground">
                              {formatNumber(campaign.conversions)} conversions | {(campaign.ctr * 100).toFixed(1)}% CTR
                            </p>
                          </div>
                          <div className="text-right">
                            <p className="font-semibold text-green-600">
                              {formatCurrency(campaign.revenue)}
                            </p>
                            <p className="text-xs text-muted-foreground">
                              {campaign.roas.toFixed(2)}x ROAS
                            </p>
                          </div>
                        </div>
                      ))}
                    </div>
                  ) : (
                    <div className="py-8 text-center text-muted-foreground">
                      No campaign data available
                    </div>
                  )}
                </CardContent>
              </Card>
            </div>
          </TabsContent>

          <TabsContent value="platforms" className="mt-6">
            <div className="grid gap-6 lg:grid-cols-2">
              {/* Platform Breakdown */}
              <Card>
                <CardHeader>
                  <CardTitle>Spend by Platform</CardTitle>
                  <CardDescription>Distribution across ad platforms</CardDescription>
                </CardHeader>
                <CardContent>
                  {isLoading ? (
                    <div className="space-y-4">
                      {Array.from({ length: 4 }).map((_, i) => (
                        <div key={i}>
                          <Skeleton className="h-4 w-32 mb-2" />
                          <Skeleton className="h-3 w-full" />
                        </div>
                      ))}
                    </div>
                  ) : analytics?.byPlatform && analytics.byPlatform.length > 0 ? (
                    <div className="space-y-6">
                      {analytics.byPlatform.map((platform) => (
                        <div key={platform.platform} className="space-y-2">
                          <div className="flex items-center justify-between">
                            <span className="font-medium">{platform.platform.replace('_', ' ')}</span>
                            <span className="text-sm font-semibold">
                              {formatCurrency(platform.spend)}
                            </span>
                          </div>
                          <div className="h-2 rounded-full bg-muted overflow-hidden">
                            <div
                              className="h-full bg-gradient-to-r from-blue-500 to-indigo-500 rounded-full"
                              style={{ width: `${platform.percentage}%` }}
                            />
                          </div>
                          <div className="flex items-center justify-between text-xs text-muted-foreground">
                            <span>{platform.campaignCount} campaigns</span>
                            <span>{platform.roas.toFixed(2)}x ROAS</span>
                          </div>
                        </div>
                      ))}
                    </div>
                  ) : (
                    <div className="py-8 text-center text-muted-foreground">
                      No platform data available
                    </div>
                  )}
                </CardContent>
              </Card>

              {/* Platform Performance Table */}
              <Card>
                <CardHeader>
                  <CardTitle>Platform Performance</CardTitle>
                  <CardDescription>Detailed metrics by platform</CardDescription>
                </CardHeader>
                <CardContent>
                  {isLoading ? (
                    <Skeleton className="h-64 w-full" />
                  ) : analytics?.byPlatform && analytics.byPlatform.length > 0 ? (
                    <div className="overflow-x-auto">
                      <table className="w-full text-sm">
                        <thead>
                          <tr className="border-b">
                            <th className="text-left py-2 font-medium">Platform</th>
                            <th className="text-right py-2 font-medium">CTR</th>
                            <th className="text-right py-2 font-medium">CPC</th>
                            <th className="text-right py-2 font-medium">CPA</th>
                            <th className="text-right py-2 font-medium">ROAS</th>
                          </tr>
                        </thead>
                        <tbody>
                          {analytics.byPlatform.map((platform) => (
                            <tr key={platform.platform} className="border-b">
                              <td className="py-3">{platform.platform.replace('_', ' ')}</td>
                              <td className="text-right">{(platform.ctr * 100).toFixed(2)}%</td>
                              <td className="text-right">{formatCurrency(platform.cpc)}</td>
                              <td className="text-right">{formatCurrency(platform.cpa)}</td>
                              <td className="text-right font-semibold text-green-600">
                                {platform.roas.toFixed(2)}x
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  ) : (
                    <div className="py-8 text-center text-muted-foreground">
                      No platform data available
                    </div>
                  )}
                </CardContent>
              </Card>
            </div>
          </TabsContent>

          <TabsContent value="campaigns" className="mt-6">
            <Card>
              <CardHeader>
                <CardTitle>Campaign Performance</CardTitle>
                <CardDescription>All campaigns ranked by performance</CardDescription>
              </CardHeader>
              <CardContent>
                {isLoading ? (
                  <div className="space-y-4">
                    {Array.from({ length: 5 }).map((_, i) => (
                      <Skeleton key={i} className="h-16 w-full" />
                    ))}
                  </div>
                ) : analytics?.byCampaign && analytics.byCampaign.length > 0 ? (
                  <div className="overflow-x-auto">
                    <table className="w-full text-sm">
                      <thead>
                        <tr className="border-b">
                          <th className="text-left py-2 font-medium">Campaign</th>
                          <th className="text-left py-2 font-medium">Platform</th>
                          <th className="text-right py-2 font-medium">Spend</th>
                          <th className="text-right py-2 font-medium">Revenue</th>
                          <th className="text-right py-2 font-medium">Conv.</th>
                          <th className="text-right py-2 font-medium">CTR</th>
                          <th className="text-right py-2 font-medium">ROAS</th>
                          <th className="text-left py-2 font-medium">Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {analytics.byCampaign.map((campaign) => (
                          <tr
                            key={campaign.campaignId}
                            className="border-b hover:bg-muted/50 cursor-pointer"
                            onClick={() => router.push(`/ads/campaigns/${campaign.campaignId}`)}
                          >
                            <td className="py-3 font-medium">{campaign.campaignName}</td>
                            <td>
                              <Badge variant="outline">{campaign.platform}</Badge>
                            </td>
                            <td className="text-right">{formatCurrency(campaign.spend)}</td>
                            <td className="text-right text-green-600">
                              {formatCurrency(campaign.revenue)}
                            </td>
                            <td className="text-right">{campaign.conversions}</td>
                            <td className="text-right">{(campaign.ctr * 100).toFixed(2)}%</td>
                            <td className="text-right font-semibold">
                              {campaign.roas.toFixed(2)}x
                            </td>
                            <td>
                              <Badge
                                className={
                                  campaign.status === 'ACTIVE'
                                    ? 'bg-green-100 text-green-700'
                                    : 'bg-gray-100 text-gray-700'
                                }
                              >
                                {campaign.status}
                              </Badge>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                ) : (
                  <div className="py-8 text-center text-muted-foreground">
                    No campaign data available
                  </div>
                )}
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="insights" className="mt-6">
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Lightbulb className="h-5 w-5 text-yellow-500" />
                  AI-Powered Insights
                </CardTitle>
                <CardDescription>
                  Recommendations based on your ad performance
                </CardDescription>
              </CardHeader>
              <CardContent>
                {isLoading ? (
                  <div className="space-y-4">
                    {Array.from({ length: 4 }).map((_, i) => (
                      <Skeleton key={i} className="h-20 w-full" />
                    ))}
                  </div>
                ) : analytics?.insights && analytics.insights.length > 0 ? (
                  <div className="space-y-4">
                    {analytics.insights.map((insight, i) => {
                      const Icon = insightIcons[insight.type] || Info;
                      return (
                        <motion.div
                          key={i}
                          initial={{ opacity: 0, x: -10 }}
                          animate={{ opacity: 1, x: 0 }}
                          transition={{ delay: i * 0.1 }}
                          className={`p-4 rounded-lg ${insightColors[insight.type]}`}
                        >
                          <div className="flex items-start gap-3">
                            <Icon className="h-5 w-5 mt-0.5" />
                            <div className="flex-1">
                              <h4 className="font-semibold mb-1">{insight.title}</h4>
                              <p className="text-sm opacity-90">{insight.description}</p>
                              {insight.metric && insight.value !== undefined && (
                                <div className="mt-2 text-sm font-medium">
                                  {insight.metric}: {insight.value}
                                  {insight.change !== undefined && (
                                    <span className="ml-2">
                                      ({formatPercent(insight.change)})
                                    </span>
                                  )}
                                </div>
                              )}
                              {insight.action && (
                                <Button variant="link" className="p-0 h-auto mt-2 text-sm">
                                  {insight.action}
                                </Button>
                              )}
                            </div>
                          </div>
                        </motion.div>
                      );
                    })}
                  </div>
                ) : (
                  <div className="py-8 text-center">
                    <Lightbulb className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                    <h4 className="font-semibold mb-2">No insights yet</h4>
                    <p className="text-muted-foreground">
                      Run more campaigns to generate AI-powered insights
                    </p>
                  </div>
                )}
              </CardContent>
            </Card>
          </TabsContent>
        </Tabs>
      </motion.div>
    </PageLayout>
  );
}
