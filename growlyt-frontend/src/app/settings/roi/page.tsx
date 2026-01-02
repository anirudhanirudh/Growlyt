'use client';

import { useState, useMemo } from 'react';
import { useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  DollarSign,
  TrendingUp,
  TrendingDown,
  FileText,
  Users,
  Target,
  RefreshCw,
  ArrowUpRight,
  ArrowDownRight,
  BarChart3,
  Loader2,
  ExternalLink,
  Award,
  AlertTriangle,
  Activity,
} from 'lucide-react';
import { toast } from 'sonner';
import {
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  BarChart,
  Bar,
} from 'recharts';

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Separator } from '@/components/ui/separator';
import { PageLayout } from '@/components/layouts/page-layout';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';

import { differentiationApi } from '@/lib/api/differentiation';
import type { ContentRoi, ContentRoiDashboard } from '@/lib/api/differentiation';
import { useAuthStore } from '@/stores/authStore';

interface StatCardProps {
  title: string;
  value: string;
  change?: number;
  icon: React.ElementType;
  loading?: boolean;
  variant?: 'default' | 'success' | 'warning';
}

function StatCard({ title, value, change, icon: Icon, loading, variant = 'default' }: StatCardProps) {
  const isPositive = change !== undefined && change >= 0;
  const variantStyles = {
    default: 'bg-card',
    success: 'bg-green-500/5 border-green-500/20',
    warning: 'bg-yellow-500/5 border-yellow-500/20',
  };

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
    <Card className={variantStyles[variant]}>
      <CardHeader className="flex flex-row items-center justify-between pb-2">
        <CardTitle className="text-sm font-medium text-muted-foreground">
          {title}
        </CardTitle>
        <Icon className="h-4 w-4 text-muted-foreground" />
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-bold">{value}</div>
        {change !== undefined && (
          <div className="flex items-center text-xs mt-1">
            {isPositive ? (
              <ArrowUpRight className="h-3 w-3 text-green-500 mr-1" />
            ) : (
              <ArrowDownRight className="h-3 w-3 text-red-500 mr-1" />
            )}
            <span className={isPositive ? 'text-green-500' : 'text-red-500'}>
              {isPositive ? '+' : ''}{change.toFixed(1)}%
            </span>
            <span className="text-muted-foreground ml-1">vs last period</span>
          </div>
        )}
      </CardContent>
    </Card>
  );
}

interface ArticleRoiRowProps {
  roi: ContentRoi;
  onClick: () => void;
}

function ArticleRoiRow({ roi, onClick }: ArticleRoiRowProps) {
  const roiColor = roi.roiPercentage >= 100
    ? 'text-green-500'
    : roi.roiPercentage >= 0
    ? 'text-yellow-500'
    : 'text-red-500';

  return (
    <TableRow className="cursor-pointer hover:bg-muted/50" onClick={onClick}>
      <TableCell>
        <div className="flex items-center gap-3">
          <div className="flex-1 min-w-0">
            <p className="font-medium truncate">{roi.articleTitle}</p>
            <p className="text-xs text-muted-foreground truncate">
              {roi.articleSlug}
            </p>
          </div>
        </div>
      </TableCell>
      <TableCell className="text-right">
        ${roi.totalCost.toFixed(2)}
      </TableCell>
      <TableCell className="text-right">
        ${roi.revenueAttributed.toFixed(2)}
      </TableCell>
      <TableCell className="text-right">
        <span className={`font-medium ${roiColor}`}>
          {roi.roiPercentage.toFixed(0)}%
        </span>
      </TableCell>
      <TableCell className="text-right">
        {roi.roiMultiplier.toFixed(1)}x
      </TableCell>
      <TableCell className="text-right">
        <div className="flex items-center justify-end gap-4">
          <span>{roi.totalPageviews.toLocaleString()}</span>
          <span>{roi.leadsCaptured}</span>
          <span>{roi.customersConverted}</span>
        </div>
      </TableCell>
    </TableRow>
  );
}

export default function ContentRoiDashboardPage() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const organization = useAuthStore((state) => state.organization);

  const organizationId = organization?.id || '';

  // Fetch ROI dashboard
  const { data: dashboard, isLoading } = useQuery({
    queryKey: ['roi-dashboard', organizationId],
    queryFn: () => differentiationApi.getRoiDashboard(organizationId),
    enabled: !!organizationId,
  });

  // Recalculate mutation
  const recalculateMutation = useMutation({
    mutationFn: () => differentiationApi.forceRecalculateRoi(organizationId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['roi-dashboard', organizationId] });
      toast.success('ROI recalculation complete');
    },
    onError: () => {
      toast.error('Failed to recalculate ROI');
    },
  });

  // Format currency
  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(value);
  };

  // Chart data
  const chartData = useMemo(() => {
    if (!dashboard?.roiTrend) return [];
    return dashboard.roiTrend.map((point) => ({
      period: point.period,
      investment: point.investment,
      revenue: point.revenue,
      roi: point.roi,
    }));
  }, [dashboard?.roiTrend]);

  if (!organizationId) {
    return (
      <PageLayout title="Content ROI" description="Track return on investment for your content">
        <Card>
          <CardContent className="flex items-center justify-center py-12">
            <p className="text-muted-foreground">Please select an organization first.</p>
          </CardContent>
        </Card>
      </PageLayout>
    );
  }

  return (
    <PageLayout
      title="Content ROI Dashboard"
      description="Track and analyze the return on investment of your content"
      actions={
        <Button
          variant="outline"
          onClick={() => recalculateMutation.mutate()}
          disabled={recalculateMutation.isPending}
        >
          {recalculateMutation.isPending ? (
            <Loader2 className="h-4 w-4 mr-2 animate-spin" />
          ) : (
            <RefreshCw className="h-4 w-4 mr-2" />
          )}
          Recalculate
        </Button>
      }
    >
      {/* Summary Stats */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid gap-4 md:grid-cols-4"
      >
        <StatCard
          title="Total Investment"
          value={formatCurrency(dashboard?.summary.totalInvestment || 0)}
          icon={DollarSign}
          loading={isLoading}
        />
        <StatCard
          title="Total Revenue"
          value={formatCurrency(dashboard?.summary.totalRevenue || 0)}
          icon={TrendingUp}
          loading={isLoading}
          variant="success"
        />
        <StatCard
          title="Overall ROI"
          value={`${(dashboard?.summary.overallRoi || 0).toFixed(0)}%`}
          icon={Target}
          loading={isLoading}
          variant={dashboard?.summary.overallRoi && dashboard.summary.overallRoi >= 100 ? 'success' : 'warning'}
        />
        <StatCard
          title="Avg ROI Multiplier"
          value={`${(dashboard?.summary.avgRoiMultiplier || 0).toFixed(1)}x`}
          icon={BarChart3}
          loading={isLoading}
        />
      </motion.div>

      {/* Secondary Stats */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-4 md:grid-cols-3"
      >
        <Card>
          <CardContent className="flex items-center gap-4 p-6">
            <div className="p-3 rounded-lg bg-blue-500/10">
              <FileText className="h-6 w-6 text-blue-500" />
            </div>
            <div>
              <p className="text-2xl font-bold">{dashboard?.summary.articlesTracked || 0}</p>
              <p className="text-sm text-muted-foreground">Articles Tracked</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="flex items-center gap-4 p-6">
            <div className="p-3 rounded-lg bg-purple-500/10">
              <Users className="h-6 w-6 text-purple-500" />
            </div>
            <div>
              <p className="text-2xl font-bold">{dashboard?.summary.leadsGenerated || 0}</p>
              <p className="text-sm text-muted-foreground">Leads Generated</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="flex items-center gap-4 p-6">
            <div className="p-3 rounded-lg bg-green-500/10">
              <Target className="h-6 w-6 text-green-500" />
            </div>
            <div>
              <p className="text-2xl font-bold">{dashboard?.summary.conversions || 0}</p>
              <p className="text-sm text-muted-foreground">Conversions</p>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* ROI Trend Chart */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
      >
        <Card>
          <CardHeader>
            <CardTitle>ROI Trend</CardTitle>
            <CardDescription>Investment vs Revenue over time</CardDescription>
          </CardHeader>
          <CardContent>
            {isLoading ? (
              <Skeleton className="h-64 w-full" />
            ) : chartData.length > 0 ? (
              <ResponsiveContainer width="100%" height={300}>
                <AreaChart data={chartData}>
                  <defs>
                    <linearGradient id="colorInvestment" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#ef4444" stopOpacity={0.3} />
                      <stop offset="95%" stopColor="#ef4444" stopOpacity={0} />
                    </linearGradient>
                    <linearGradient id="colorRevenue" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#10b981" stopOpacity={0.3} />
                      <stop offset="95%" stopColor="#10b981" stopOpacity={0} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" className="stroke-muted" />
                  <XAxis dataKey="period" tick={{ fontSize: 12 }} tickLine={false} axisLine={false} />
                  <YAxis tick={{ fontSize: 12 }} tickLine={false} axisLine={false} tickFormatter={(v) => `$${v}`} />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: 'hsl(var(--card))',
                      border: '1px solid hsl(var(--border))',
                      borderRadius: '8px',
                    }}
                    formatter={(value: number) => [`$${value.toFixed(2)}`, '']}
                  />
                  <Area
                    type="monotone"
                    dataKey="investment"
                    stroke="#ef4444"
                    strokeWidth={2}
                    fillOpacity={1}
                    fill="url(#colorInvestment)"
                    name="Investment"
                  />
                  <Area
                    type="monotone"
                    dataKey="revenue"
                    stroke="#10b981"
                    strokeWidth={2}
                    fillOpacity={1}
                    fill="url(#colorRevenue)"
                    name="Revenue"
                  />
                </AreaChart>
              </ResponsiveContainer>
            ) : (
              <div className="h-64 flex items-center justify-center text-muted-foreground">
                <div className="text-center">
                  <BarChart3 className="h-12 w-12 mx-auto mb-2 opacity-50" />
                  <p>No data available yet</p>
                </div>
              </div>
            )}
          </CardContent>
        </Card>
      </motion.div>

      {/* Top & Bottom Performers */}
      <div className="grid gap-6 md:grid-cols-2">
        {/* Top Performers */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.3 }}
        >
          <Card>
            <CardHeader>
              <div className="flex items-center gap-2">
                <Award className="h-5 w-5 text-green-500" />
                <CardTitle>Top Performers</CardTitle>
              </div>
              <CardDescription>Content with highest ROI</CardDescription>
            </CardHeader>
            <CardContent>
              {isLoading ? (
                <div className="space-y-3">
                  {[...Array(5)].map((_, i) => (
                    <Skeleton key={i} className="h-16" />
                  ))}
                </div>
              ) : dashboard?.topPerformers && dashboard.topPerformers.length > 0 ? (
                <div className="space-y-3">
                  {dashboard.topPerformers.map((roi, index) => (
                    <div
                      key={roi.id}
                      className="flex items-center gap-3 p-3 rounded-lg border hover:bg-muted/50 cursor-pointer transition-colors"
                      onClick={() => router.push(`/content/articles/${roi.articleId}`)}
                    >
                      <div className="flex-shrink-0 w-8 h-8 rounded-full bg-green-500/10 flex items-center justify-center text-green-500 font-bold">
                        {index + 1}
                      </div>
                      <div className="flex-1 min-w-0">
                        <p className="font-medium truncate">{roi.articleTitle}</p>
                        <div className="flex items-center gap-3 text-xs text-muted-foreground">
                          <span>{roi.totalPageviews.toLocaleString()} views</span>
                          <span>{roi.leadsCaptured} leads</span>
                        </div>
                      </div>
                      <div className="text-right">
                        <p className="font-bold text-green-500">{roi.roiMultiplier.toFixed(1)}x</p>
                        <p className="text-xs text-muted-foreground">ROI</p>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-8 text-muted-foreground">
                  <FileText className="h-10 w-10 mx-auto mb-2 opacity-50" />
                  <p>No top performers yet</p>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* Bottom Performers */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.4 }}
        >
          <Card>
            <CardHeader>
              <div className="flex items-center gap-2">
                <AlertTriangle className="h-5 w-5 text-yellow-500" />
                <CardTitle>Needs Attention</CardTitle>
              </div>
              <CardDescription>Content with lowest ROI</CardDescription>
            </CardHeader>
            <CardContent>
              {isLoading ? (
                <div className="space-y-3">
                  {[...Array(5)].map((_, i) => (
                    <Skeleton key={i} className="h-16" />
                  ))}
                </div>
              ) : dashboard?.bottomPerformers && dashboard.bottomPerformers.length > 0 ? (
                <div className="space-y-3">
                  {dashboard.bottomPerformers.map((roi) => (
                    <div
                      key={roi.id}
                      className="flex items-center gap-3 p-3 rounded-lg border hover:bg-muted/50 cursor-pointer transition-colors"
                      onClick={() => router.push(`/content/articles/${roi.articleId}`)}
                    >
                      <div className="flex-shrink-0 w-8 h-8 rounded-full bg-yellow-500/10 flex items-center justify-center">
                        <AlertTriangle className="h-4 w-4 text-yellow-500" />
                      </div>
                      <div className="flex-1 min-w-0">
                        <p className="font-medium truncate">{roi.articleTitle}</p>
                        <div className="flex items-center gap-3 text-xs text-muted-foreground">
                          <span>{roi.totalPageviews.toLocaleString()} views</span>
                          <span>{roi.leadsCaptured} leads</span>
                        </div>
                      </div>
                      <div className="text-right">
                        <p className={`font-bold ${roi.roiMultiplier >= 1 ? 'text-yellow-500' : 'text-red-500'}`}>
                          {roi.roiMultiplier.toFixed(1)}x
                        </p>
                        <p className="text-xs text-muted-foreground">ROI</p>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-8 text-muted-foreground">
                  <FileText className="h-10 w-10 mx-auto mb-2 opacity-50" />
                  <p>No data available</p>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>
      </div>

      {/* Recent Attribution Events */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.5 }}
      >
        <Card>
          <CardHeader>
            <CardTitle>Recent Attribution Events</CardTitle>
            <CardDescription>Latest conversions and lead captures</CardDescription>
          </CardHeader>
          <CardContent>
            {isLoading ? (
              <div className="space-y-3">
                {[...Array(5)].map((_, i) => (
                  <Skeleton key={i} className="h-12" />
                ))}
              </div>
            ) : dashboard?.recentEvents && dashboard.recentEvents.length > 0 ? (
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Time</TableHead>
                    <TableHead>Event</TableHead>
                    <TableHead>Article</TableHead>
                    <TableHead className="text-right">Value</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {dashboard.recentEvents.map((event) => (
                    <TableRow key={event.id}>
                      <TableCell className="text-sm text-muted-foreground">
                        {new Date(event.createdAt).toLocaleString()}
                      </TableCell>
                      <TableCell>
                        <Badge variant={
                          event.eventType === 'REVENUE' ? 'default' :
                          event.eventType === 'CONVERSION' ? 'default' :
                          event.eventType === 'LEAD_CAPTURE' ? 'secondary' :
                          'outline'
                        }>
                          {event.eventType.replace('_', ' ')}
                        </Badge>
                      </TableCell>
                      <TableCell className="font-medium">
                        {event.articleTitle}
                      </TableCell>
                      <TableCell className="text-right font-medium text-green-500">
                        {event.attributedValue > 0 && `+$${event.attributedValue.toFixed(2)}`}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            ) : (
              <div className="text-center py-8 text-muted-foreground">
                <Activity className="h-10 w-10 mx-auto mb-2 opacity-50" />
                <p>No recent events</p>
              </div>
            )}
          </CardContent>
        </Card>
      </motion.div>
    </PageLayout>
  );
}
