'use client';

import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { motion } from 'framer-motion';
import {
  TrendingUp,
  TrendingDown,
  BarChart3,
  Target,
  Lightbulb,
  ArrowUpRight,
  ArrowDownRight,
  Minus,
  AlertCircle,
  RefreshCw,
  Building2,
  FileText,
  Users,
  Clock,
  Zap,
} from 'lucide-react';
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  Cell,
  RadialBarChart,
  RadialBar,
  Legend,
} from 'recharts';

import { PageLayout } from '@/components/layouts/page-layout';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Separator } from '@/components/ui/separator';
import { EmptyState } from '@/components/ui/empty-state';
import { differentiationApi, IndustryBenchmark, BenchmarkComparison } from '@/lib/api/differentiation';
import { useAuthStore } from '@/stores/authStore';
import { cn } from '@/lib/utils';

function formatNumber(num: number): string {
  if (num >= 1000000) {
    return (num / 1000000).toFixed(1) + 'M';
  }
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'K';
  }
  return num.toFixed(num % 1 === 0 ? 0 : 1);
}

function formatPercent(num: number): string {
  return num.toFixed(1) + '%';
}

function getPercentileColor(percentile: number): string {
  if (percentile >= 75) return 'bg-green-500';
  if (percentile >= 50) return 'bg-blue-500';
  if (percentile >= 25) return 'bg-yellow-500';
  return 'bg-red-500';
}

function getPercentileLabel(percentile: number): string {
  if (percentile >= 90) return 'Top 10%';
  if (percentile >= 75) return 'Top 25%';
  if (percentile >= 50) return 'Above Average';
  if (percentile >= 25) return 'Below Average';
  return 'Needs Improvement';
}

function getTrendIcon(trend: string) {
  switch (trend) {
    case 'up':
      return <ArrowUpRight className="h-4 w-4 text-green-600" />;
    case 'down':
      return <ArrowDownRight className="h-4 w-4 text-red-600" />;
    default:
      return <Minus className="h-4 w-4 text-muted-foreground" />;
  }
}

function getStatusBadge(status: string) {
  switch (status) {
    case 'excellent':
      return <Badge className="bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400">Excellent</Badge>;
    case 'good':
      return <Badge className="bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400">Good</Badge>;
    case 'average':
      return <Badge className="bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400">Average</Badge>;
    case 'needs_improvement':
      return <Badge className="bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400">Needs Work</Badge>;
    default:
      return <Badge variant="secondary">{status}</Badge>;
  }
}

const containerVariants = {
  hidden: { opacity: 0 },
  visible: {
    opacity: 1,
    transition: {
      staggerChildren: 0.1,
    },
  },
};

const itemVariants = {
  hidden: { opacity: 0, y: 20 },
  visible: { opacity: 1, y: 0 },
};

export default function IndustryBenchmarksPage() {
  const organization = useAuthStore((state) => state.organization);
  const organizationId = organization?.id || '';

  const {
    data: benchmarks,
    isLoading: benchmarksLoading,
    error: benchmarksError,
  } = useQuery({
    queryKey: ['benchmarks', organizationId],
    queryFn: () => differentiationApi.getBenchmarks(organizationId),
    enabled: !!organizationId,
  });

  const {
    data: comparison,
    isLoading: comparisonLoading,
    error: comparisonError,
    refetch: refetchComparison,
  } = useQuery({
    queryKey: ['benchmark-comparison', organizationId],
    queryFn: () => differentiationApi.getBenchmarkComparison(organizationId),
    enabled: !!organizationId,
  });

  const isLoading = benchmarksLoading || comparisonLoading;
  const error = benchmarksError || comparisonError;

  if (isLoading) {
    return (
      <PageLayout
        title="Industry Benchmarks"
        description="Compare your performance against industry standards"
      >
        <div className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            {[1, 2, 3].map((i) => (
              <Card key={i}>
                <CardContent className="p-6">
                  <Skeleton className="h-4 w-24 mb-2" />
                  <Skeleton className="h-8 w-32 mb-2" />
                  <Skeleton className="h-4 w-full" />
                </CardContent>
              </Card>
            ))}
          </div>
          <Card>
            <CardHeader>
              <Skeleton className="h-6 w-48" />
            </CardHeader>
            <CardContent>
              <Skeleton className="h-64 w-full" />
            </CardContent>
          </Card>
        </div>
      </PageLayout>
    );
  }

  if (error || !benchmarks || !comparison) {
    return (
      <PageLayout
        title="Industry Benchmarks"
        description="Compare your performance against industry standards"
      >
        <EmptyState
          icon={BarChart3}
          title="Unable to Load Benchmarks"
          description="We could not load benchmark data. This might be because your industry is not yet configured or there is not enough data."
          action={{
            label: 'Retry',
            onClick: () => refetchComparison(),
          }}
        />
      </PageLayout>
    );
  }

  // Prepare chart data for content type performance
  const contentTypeData = comparison.contentTypePerformance.map((item) => ({
    name: item.contentType.replace(/_/g, ' '),
    you: item.yourPerformance,
    industry: item.industryAverage,
    articles: item.articleCount,
  }));

  // Prepare radial chart data for percentiles
  const percentileData = comparison.metrics.slice(0, 5).map((metric, index) => ({
    name: metric.metricLabel,
    value: metric.percentile,
    fill: ['#3b82f6', '#22c55e', '#eab308', '#f97316', '#ef4444'][index % 5],
  }));

  return (
    <PageLayout
      title="Industry Benchmarks"
      description={`Compare your performance against ${comparison.industryName} industry standards`}
      actions={
        <Button variant="outline" onClick={() => refetchComparison()}>
          <RefreshCw className="h-4 w-4 mr-2" />
          Refresh
        </Button>
      }
    >
      <motion.div
        variants={containerVariants}
        initial="hidden"
        animate="visible"
        className="space-y-6"
      >
        {/* Industry Info Header */}
        <motion.div variants={itemVariants}>
          <Card className="bg-gradient-to-r from-primary/5 to-primary/10 border-primary/20">
            <CardContent className="p-6">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-4">
                  <div className="h-12 w-12 rounded-xl bg-primary/10 flex items-center justify-center">
                    <Building2 className="h-6 w-6 text-primary" />
                  </div>
                  <div>
                    <h3 className="font-semibold text-lg">{comparison.industryName}</h3>
                    <p className="text-sm text-muted-foreground">
                      {benchmarks.periodType} benchmarks ({benchmarks.organizationsSampled} organizations, {benchmarks.articlesSampled} articles)
                    </p>
                  </div>
                </div>
                <div className="text-right">
                  <p className="text-sm text-muted-foreground">Period</p>
                  <p className="font-medium">
                    {new Date(benchmarks.periodStart).toLocaleDateString()} - {new Date(benchmarks.periodEnd).toLocaleDateString()}
                  </p>
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Metrics Comparison Table */}
        <motion.div variants={itemVariants}>
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Target className="h-5 w-5" />
                How You Compare
              </CardTitle>
              <CardDescription>
                Your performance metrics vs industry averages
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead>
                    <tr className="border-b">
                      <th className="text-left py-3 px-4 font-medium text-muted-foreground">Metric</th>
                      <th className="text-right py-3 px-4 font-medium text-muted-foreground">Your Value</th>
                      <th className="text-right py-3 px-4 font-medium text-muted-foreground">Industry Avg</th>
                      <th className="text-center py-3 px-4 font-medium text-muted-foreground">Percentile</th>
                      <th className="text-center py-3 px-4 font-medium text-muted-foreground">Trend</th>
                      <th className="text-center py-3 px-4 font-medium text-muted-foreground">Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {comparison.metrics.map((metric, index) => (
                      <motion.tr
                        key={metric.metricName}
                        initial={{ opacity: 0, x: -20 }}
                        animate={{ opacity: 1, x: 0 }}
                        transition={{ delay: index * 0.05 }}
                        className="border-b last:border-0 hover:bg-muted/50 transition-colors"
                      >
                        <td className="py-4 px-4 font-medium">{metric.metricLabel}</td>
                        <td className="py-4 px-4 text-right font-mono">
                          {formatNumber(metric.yourValue)}
                        </td>
                        <td className="py-4 px-4 text-right font-mono text-muted-foreground">
                          {formatNumber(metric.industryAverage)}
                        </td>
                        <td className="py-4 px-4">
                          <div className="flex items-center justify-center gap-2">
                            <Progress
                              value={metric.percentile}
                              className="w-20 h-2"
                              indicatorClassName={getPercentileColor(metric.percentile)}
                            />
                            <span className="text-sm font-medium w-12 text-right">
                              {metric.percentile}%
                            </span>
                          </div>
                        </td>
                        <td className="py-4 px-4 text-center">
                          {getTrendIcon(metric.trend)}
                        </td>
                        <td className="py-4 px-4 text-center">
                          {getStatusBadge(metric.status)}
                        </td>
                      </motion.tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Charts Row */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          {/* Content Type Performance */}
          <motion.div variants={itemVariants}>
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <BarChart3 className="h-5 w-5" />
                  Content Type Performance
                </CardTitle>
                <CardDescription>
                  How different content types perform vs industry
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div className="h-[300px]">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={contentTypeData} layout="vertical">
                      <CartesianGrid strokeDasharray="3 3" className="stroke-muted" />
                      <XAxis type="number" className="text-xs fill-muted-foreground" />
                      <YAxis
                        dataKey="name"
                        type="category"
                        width={100}
                        className="text-xs fill-muted-foreground"
                        tick={{ fontSize: 12 }}
                      />
                      <Tooltip
                        contentStyle={{
                          backgroundColor: 'hsl(var(--card))',
                          borderColor: 'hsl(var(--border))',
                          borderRadius: '8px',
                        }}
                        formatter={(value: number, name: string) => [
                          formatNumber(value),
                          name === 'you' ? 'Your Performance' : 'Industry Avg',
                        ]}
                      />
                      <Bar dataKey="you" fill="hsl(var(--primary))" radius={[0, 4, 4, 0]} name="you" />
                      <Bar dataKey="industry" fill="hsl(var(--muted-foreground))" radius={[0, 4, 4, 0]} name="industry" />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
                <div className="flex items-center justify-center gap-6 mt-4">
                  <div className="flex items-center gap-2">
                    <div className="h-3 w-3 rounded bg-primary" />
                    <span className="text-sm text-muted-foreground">Your Performance</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <div className="h-3 w-3 rounded bg-muted-foreground" />
                    <span className="text-sm text-muted-foreground">Industry Average</span>
                  </div>
                </div>
              </CardContent>
            </Card>
          </motion.div>

          {/* Percentile Ranking */}
          <motion.div variants={itemVariants}>
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <TrendingUp className="h-5 w-5" />
                  Your Percentile Rankings
                </CardTitle>
                <CardDescription>
                  Where you stand in key metrics
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div className="h-[300px]">
                  <ResponsiveContainer width="100%" height="100%">
                    <RadialBarChart
                      cx="50%"
                      cy="50%"
                      innerRadius="20%"
                      outerRadius="90%"
                      data={percentileData}
                      startAngle={180}
                      endAngle={0}
                    >
                      <RadialBar
                        background
                        dataKey="value"
                        cornerRadius={10}
                        label={{
                          position: 'insideStart',
                          fill: '#fff',
                          fontSize: 10,
                        }}
                      />
                      <Tooltip
                        contentStyle={{
                          backgroundColor: 'hsl(var(--card))',
                          borderColor: 'hsl(var(--border))',
                          borderRadius: '8px',
                        }}
                        formatter={(value: number) => [`${value}th percentile`, 'Ranking']}
                      />
                      <Legend
                        iconSize={10}
                        layout="vertical"
                        verticalAlign="middle"
                        align="right"
                        wrapperStyle={{ fontSize: 12 }}
                      />
                    </RadialBarChart>
                  </ResponsiveContainer>
                </div>
              </CardContent>
            </Card>
          </motion.div>
        </div>

        {/* Industry Benchmarks Summary */}
        <motion.div variants={itemVariants}>
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <FileText className="h-5 w-5" />
                Industry Benchmark Summary
              </CardTitle>
              <CardDescription>
                Key statistics from {benchmarks.industryName}
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
                <div className="text-center p-4 rounded-lg bg-muted/50">
                  <FileText className="h-8 w-8 mx-auto mb-2 text-primary opacity-70" />
                  <p className="text-2xl font-bold">{formatNumber(benchmarks.avgArticleWordCount)}</p>
                  <p className="text-sm text-muted-foreground">Avg Word Count</p>
                </div>
                <div className="text-center p-4 rounded-lg bg-muted/50">
                  <Clock className="h-8 w-8 mx-auto mb-2 text-primary opacity-70" />
                  <p className="text-2xl font-bold">{benchmarks.avgArticlesPerMonth}</p>
                  <p className="text-sm text-muted-foreground">Articles/Month</p>
                </div>
                <div className="text-center p-4 rounded-lg bg-muted/50">
                  <Target className="h-8 w-8 mx-auto mb-2 text-primary opacity-70" />
                  <p className="text-2xl font-bold">{benchmarks.avgSeoScore}</p>
                  <p className="text-sm text-muted-foreground">Avg SEO Score</p>
                </div>
                <div className="text-center p-4 rounded-lg bg-muted/50">
                  <Users className="h-8 w-8 mx-auto mb-2 text-primary opacity-70" />
                  <p className="text-2xl font-bold">{formatNumber(benchmarks.avgTrafficPerArticle)}</p>
                  <p className="text-sm text-muted-foreground">Traffic/Article</p>
                </div>
              </div>

              <Separator className="my-6" />

              <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
                <div className="text-center p-4 rounded-lg bg-muted/50">
                  <Zap className="h-8 w-8 mx-auto mb-2 text-amber-500 opacity-70" />
                  <p className="text-2xl font-bold">{benchmarks.avgLeadsPerArticle}</p>
                  <p className="text-sm text-muted-foreground">Leads/Article</p>
                </div>
                <div className="text-center p-4 rounded-lg bg-muted/50">
                  <TrendingUp className="h-8 w-8 mx-auto mb-2 text-green-500 opacity-70" />
                  <p className="text-2xl font-bold">{formatPercent(benchmarks.avgConversionRate * 100)}</p>
                  <p className="text-sm text-muted-foreground">Conversion Rate</p>
                </div>
                <div className="text-center p-4 rounded-lg bg-muted/50">
                  <BarChart3 className="h-8 w-8 mx-auto mb-2 text-blue-500 opacity-70" />
                  <p className="text-2xl font-bold">{benchmarks.avgRoiMultiplier}x</p>
                  <p className="text-sm text-muted-foreground">Avg ROI</p>
                </div>
                <div className="text-center p-4 rounded-lg bg-muted/50">
                  <Clock className="h-8 w-8 mx-auto mb-2 text-purple-500 opacity-70" />
                  <p className="text-2xl font-bold">{benchmarks.avgTimeToRankDays}</p>
                  <p className="text-sm text-muted-foreground">Days to Rank</p>
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Recommendations */}
        <motion.div variants={itemVariants}>
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Lightbulb className="h-5 w-5 text-amber-500" />
                Recommendations
              </CardTitle>
              <CardDescription>
                Actionable insights to improve your performance
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                {comparison.recommendations.map((rec, index) => (
                  <motion.div
                    key={index}
                    initial={{ opacity: 0, x: -20 }}
                    animate={{ opacity: 1, x: 0 }}
                    transition={{ delay: index * 0.1 }}
                    className={cn(
                      'p-4 rounded-lg border-l-4 transition-colors hover:bg-muted/50',
                      rec.priority === 1 && 'border-l-red-500 bg-red-50/50 dark:bg-red-950/20',
                      rec.priority === 2 && 'border-l-amber-500 bg-amber-50/50 dark:bg-amber-950/20',
                      rec.priority >= 3 && 'border-l-blue-500 bg-blue-50/50 dark:bg-blue-950/20'
                    )}
                  >
                    <div className="flex items-start justify-between gap-4">
                      <div className="flex-1">
                        <div className="flex items-center gap-2 mb-1">
                          <Badge
                            variant="outline"
                            className={cn(
                              rec.priority === 1 && 'border-red-500 text-red-700',
                              rec.priority === 2 && 'border-amber-500 text-amber-700',
                              rec.priority >= 3 && 'border-blue-500 text-blue-700'
                            )}
                          >
                            {rec.type}
                          </Badge>
                          <span className="text-xs text-muted-foreground">
                            Priority {rec.priority}
                          </span>
                        </div>
                        <h4 className="font-medium">{rec.title}</h4>
                        <p className="text-sm text-muted-foreground mt-1">
                          {rec.description}
                        </p>
                      </div>
                      <Badge variant="secondary" className="shrink-0">
                        {rec.expectedImpact}
                      </Badge>
                    </div>
                  </motion.div>
                ))}

                {comparison.recommendations.length === 0 && (
                  <div className="text-center py-8 text-muted-foreground">
                    <Lightbulb className="h-12 w-12 mx-auto mb-4 opacity-50" />
                    <p>Great job! No recommendations at this time.</p>
                    <p className="text-sm">Keep up the excellent work!</p>
                  </div>
                )}
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Top Keywords & Content Types */}
        {benchmarks.topKeywords && benchmarks.topKeywords.length > 0 && (
          <motion.div variants={itemVariants}>
            <Card>
              <CardHeader>
                <CardTitle>Top Performing Keywords in {benchmarks.industryName}</CardTitle>
                <CardDescription>
                  Keywords that drive the most traffic and conversions
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div className="flex flex-wrap gap-2">
                  {benchmarks.topKeywords.map((keyword, index) => (
                    <Badge
                      key={index}
                      variant="secondary"
                      className="px-3 py-1 text-sm"
                    >
                      {keyword}
                    </Badge>
                  ))}
                </div>
              </CardContent>
            </Card>
          </motion.div>
        )}
      </motion.div>
    </PageLayout>
  );
}
