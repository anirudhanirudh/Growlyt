'use client';

import { useState, useMemo } from 'react';
import { useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import {
  ArrowLeft,
  BarChart3,
  TrendingUp,
  TrendingDown,
  Globe,
  Smartphone,
  Monitor,
  Tablet,
  Users,
  Clock,
  MousePointerClick,
  RefreshCw,
  Calendar,
  Download,
  ExternalLink,
} from 'lucide-react';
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
  Cell,
  LineChart,
  Line,
  PieChart,
  Pie,
} from 'recharts';
import { format, subDays } from 'date-fns';

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';

import { useTrafficAnalytics } from '@/hooks/useAnalytics';
import { useAnalyticsStore } from '@/stores/analyticsStore';

const CHART_COLORS = ['#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899'];

const DATE_PRESETS = [
  { label: 'Last 7 days', value: '7d', days: 7 },
  { label: 'Last 30 days', value: '30d', days: 30 },
  { label: 'Last 90 days', value: '90d', days: 90 },
];

function getDeviceIcon(device: string) {
  switch (device.toLowerCase()) {
    case 'mobile':
      return Smartphone;
    case 'tablet':
      return Tablet;
    default:
      return Monitor;
  }
}

interface MetricCardProps {
  title: string;
  value: string | number;
  change?: number;
  icon: React.ElementType;
  loading?: boolean;
}

function MetricCard({ title, value, change, icon: Icon, loading }: MetricCardProps) {
  if (loading) {
    return (
      <Card>
        <CardContent className="p-4">
          <div className="flex items-center gap-3">
            <Skeleton className="h-10 w-10 rounded-lg" />
            <div className="flex-1">
              <Skeleton className="h-3 w-16 mb-2" />
              <Skeleton className="h-6 w-20" />
            </div>
          </div>
        </CardContent>
      </Card>
    );
  }

  return (
    <Card>
      <CardContent className="p-4">
        <div className="flex items-center gap-3">
          <div className="p-2.5 rounded-lg bg-primary/10">
            <Icon className="h-5 w-5 text-primary" />
          </div>
          <div className="flex-1">
            <p className="text-xs text-muted-foreground font-medium">{title}</p>
            <div className="flex items-baseline gap-2">
              <span className="text-xl font-bold">{value}</span>
              {change !== undefined && (
                <span className={`text-xs flex items-center ${change >= 0 ? 'text-green-500' : 'text-red-500'}`}>
                  {change >= 0 ? <TrendingUp className="h-3 w-3 mr-0.5" /> : <TrendingDown className="h-3 w-3 mr-0.5" />}
                  {change >= 0 ? '+' : ''}{change.toFixed(1)}%
                </span>
              )}
            </div>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

export default function TrafficAnalyticsPage() {
  const router = useRouter();
  const dateRange = useAnalyticsStore((s) => s.dateRange);
  const setDateRange = useAnalyticsStore((s) => s.setDateRange);

  const [datePreset, setDatePreset] = useState('30d');

  const { startDate, endDate } = useMemo(() => {
    const preset = DATE_PRESETS.find(p => p.value === datePreset);
    const end = subDays(new Date(), 1);
    const start = subDays(end, (preset?.days || 30) - 1);
    return {
      startDate: format(start, 'yyyy-MM-dd'),
      endDate: format(end, 'yyyy-MM-dd'),
    };
  }, [datePreset]);

  const { data: traffic, isLoading, refetch } = useTrafficAnalytics(startDate, endDate);

  // Format daily trend for chart
  const dailyTrendData = useMemo(() => {
    if (!traffic?.dailyTrend) return [];
    return traffic.dailyTrend.map(point => ({
      date: format(new Date(point.date), 'MMM d'),
      visitors: point.visitors,
      uniqueVisitors: point.uniqueVisitors,
      pageViews: point.pageViews,
      bounceRate: (point.bounceRate * 100).toFixed(1),
    }));
  }, [traffic?.dailyTrend]);

  // Format source data
  const sourceData = useMemo(() => {
    if (!traffic?.bySource) return [];
    return traffic.bySource.map((source, index) => ({
      ...source,
      color: CHART_COLORS[index % CHART_COLORS.length],
    }));
  }, [traffic?.bySource]);

  // Format device data
  const deviceData = useMemo(() => {
    if (!traffic?.byDevice) return [];
    return traffic.byDevice.map((device, index) => ({
      ...device,
      color: CHART_COLORS[index % CHART_COLORS.length],
    }));
  }, [traffic?.byDevice]);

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
    <div className="space-y-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div className="flex items-center gap-4">
          <Button variant="ghost" size="icon" onClick={() => router.push('/analytics')}>
            <ArrowLeft className="h-4 w-4" />
          </Button>
          <div>
            <h1 className="text-2xl font-bold tracking-tight">Traffic Analytics</h1>
            <p className="text-muted-foreground text-sm">
              Detailed breakdown of your website traffic
            </p>
          </div>
        </div>
        <div className="flex items-center gap-2">
          <Select value={datePreset} onValueChange={handleDatePresetChange}>
            <SelectTrigger className="w-36">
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
          <Button variant="outline" size="icon" onClick={() => refetch()}>
            <RefreshCw className="h-4 w-4" />
          </Button>
          <Button variant="outline">
            <Download className="h-4 w-4 mr-2" />
            Export
          </Button>
        </div>
      </motion.div>

      {/* Metrics Grid */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.1 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-5"
      >
        <MetricCard
          title="Total Visitors"
          value={traffic?.summary?.totalVisitors?.toLocaleString() || '0'}
          change={traffic?.summary?.visitorChange}
          icon={Users}
          loading={isLoading}
        />
        <MetricCard
          title="Unique Visitors"
          value={traffic?.summary?.uniqueVisitors?.toLocaleString() || '0'}
          icon={Users}
          loading={isLoading}
        />
        <MetricCard
          title="Page Views"
          value={traffic?.summary?.pageViews?.toLocaleString() || '0'}
          icon={BarChart3}
          loading={isLoading}
        />
        <MetricCard
          title="Avg. Session Duration"
          value={`${Math.floor((traffic?.summary?.avgSessionDuration || 0) / 60)}m ${(traffic?.summary?.avgSessionDuration || 0) % 60}s`}
          icon={Clock}
          loading={isLoading}
        />
        <MetricCard
          title="Bounce Rate"
          value={`${((traffic?.summary?.bounceRate || 0) * 100).toFixed(1)}%`}
          icon={MousePointerClick}
          loading={isLoading}
        />
      </motion.div>

      {/* Traffic Trend Chart */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.2 }}
      >
        <Card>
          <CardHeader>
            <CardTitle>Traffic Trend</CardTitle>
            <CardDescription>
              Daily visitors and page views over the selected period
            </CardDescription>
          </CardHeader>
          <CardContent>
            {isLoading ? (
              <Skeleton className="h-80 w-full" />
            ) : (
              <Tabs defaultValue="visitors" className="w-full">
                <TabsList className="mb-4">
                  <TabsTrigger value="visitors">Visitors</TabsTrigger>
                  <TabsTrigger value="pageviews">Page Views</TabsTrigger>
                  <TabsTrigger value="bounce">Bounce Rate</TabsTrigger>
                </TabsList>
                <TabsContent value="visitors">
                  <ResponsiveContainer width="100%" height={320}>
                    <AreaChart data={dailyTrendData}>
                      <defs>
                        <linearGradient id="colorVisitors" x1="0" y1="0" x2="0" y2="1">
                          <stop offset="5%" stopColor="#3b82f6" stopOpacity={0.3} />
                          <stop offset="95%" stopColor="#3b82f6" stopOpacity={0} />
                        </linearGradient>
                        <linearGradient id="colorUnique" x1="0" y1="0" x2="0" y2="1">
                          <stop offset="5%" stopColor="#10b981" stopOpacity={0.3} />
                          <stop offset="95%" stopColor="#10b981" stopOpacity={0} />
                        </linearGradient>
                      </defs>
                      <CartesianGrid strokeDasharray="3 3" className="stroke-muted" />
                      <XAxis dataKey="date" tick={{ fontSize: 12 }} tickLine={false} axisLine={false} />
                      <YAxis tick={{ fontSize: 12 }} tickLine={false} axisLine={false} tickFormatter={(value) => value.toLocaleString()} />
                      <Tooltip
                        contentStyle={{
                          backgroundColor: 'hsl(var(--card))',
                          border: '1px solid hsl(var(--border))',
                          borderRadius: '8px'
                        }}
                      />
                      <Area type="monotone" dataKey="visitors" stroke="#3b82f6" strokeWidth={2} fillOpacity={1} fill="url(#colorVisitors)" name="Total Visitors" />
                      <Area type="monotone" dataKey="uniqueVisitors" stroke="#10b981" strokeWidth={2} fillOpacity={1} fill="url(#colorUnique)" name="Unique Visitors" />
                    </AreaChart>
                  </ResponsiveContainer>
                </TabsContent>
                <TabsContent value="pageviews">
                  <ResponsiveContainer width="100%" height={320}>
                    <AreaChart data={dailyTrendData}>
                      <defs>
                        <linearGradient id="colorPageViews" x1="0" y1="0" x2="0" y2="1">
                          <stop offset="5%" stopColor="#f59e0b" stopOpacity={0.3} />
                          <stop offset="95%" stopColor="#f59e0b" stopOpacity={0} />
                        </linearGradient>
                      </defs>
                      <CartesianGrid strokeDasharray="3 3" className="stroke-muted" />
                      <XAxis dataKey="date" tick={{ fontSize: 12 }} tickLine={false} axisLine={false} />
                      <YAxis tick={{ fontSize: 12 }} tickLine={false} axisLine={false} tickFormatter={(value) => value.toLocaleString()} />
                      <Tooltip
                        contentStyle={{
                          backgroundColor: 'hsl(var(--card))',
                          border: '1px solid hsl(var(--border))',
                          borderRadius: '8px'
                        }}
                      />
                      <Area type="monotone" dataKey="pageViews" stroke="#f59e0b" strokeWidth={2} fillOpacity={1} fill="url(#colorPageViews)" name="Page Views" />
                    </AreaChart>
                  </ResponsiveContainer>
                </TabsContent>
                <TabsContent value="bounce">
                  <ResponsiveContainer width="100%" height={320}>
                    <LineChart data={dailyTrendData}>
                      <CartesianGrid strokeDasharray="3 3" className="stroke-muted" />
                      <XAxis dataKey="date" tick={{ fontSize: 12 }} tickLine={false} axisLine={false} />
                      <YAxis tick={{ fontSize: 12 }} tickLine={false} axisLine={false} tickFormatter={(value) => `${value}%`} />
                      <Tooltip
                        contentStyle={{
                          backgroundColor: 'hsl(var(--card))',
                          border: '1px solid hsl(var(--border))',
                          borderRadius: '8px'
                        }}
                        formatter={(value: string) => [`${value}%`, 'Bounce Rate']}
                      />
                      <Line type="monotone" dataKey="bounceRate" stroke="#ef4444" strokeWidth={2} dot={false} name="Bounce Rate" />
                    </LineChart>
                  </ResponsiveContainer>
                </TabsContent>
              </Tabs>
            )}
          </CardContent>
        </Card>
      </motion.div>

      {/* Breakdown Row */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.3 }}
        className="grid gap-4 md:grid-cols-2"
      >
        {/* Traffic Sources */}
        <Card>
          <CardHeader>
            <CardTitle className="text-lg">Traffic Sources</CardTitle>
            <CardDescription>Where your visitors come from</CardDescription>
          </CardHeader>
          <CardContent>
            {isLoading ? (
              <Skeleton className="h-64 w-full" />
            ) : (
              <>
                <ResponsiveContainer width="100%" height={200}>
                  <BarChart data={sourceData} layout="vertical">
                    <CartesianGrid strokeDasharray="3 3" className="stroke-muted" horizontal={false} />
                    <XAxis type="number" tick={{ fontSize: 12 }} tickLine={false} axisLine={false} />
                    <YAxis type="category" dataKey="source" tick={{ fontSize: 12 }} tickLine={false} axisLine={false} width={80} />
                    <Tooltip
                      contentStyle={{
                        backgroundColor: 'hsl(var(--card))',
                        border: '1px solid hsl(var(--border))',
                        borderRadius: '8px'
                      }}
                    />
                    <Bar dataKey="visitors" radius={[0, 4, 4, 0]}>
                      {sourceData.map((entry, index) => (
                        <Cell key={`cell-${index}`} fill={entry.color} />
                      ))}
                    </Bar>
                  </BarChart>
                </ResponsiveContainer>
                <div className="mt-4 space-y-2">
                  {sourceData.slice(0, 5).map((source, index) => (
                    <div key={index} className="flex items-center justify-between text-sm">
                      <div className="flex items-center gap-2">
                        <div className="w-3 h-3 rounded-full" style={{ backgroundColor: source.color }} />
                        <span>{source.source}</span>
                      </div>
                      <div className="flex items-center gap-3">
                        <span className="font-medium">{source.visitors.toLocaleString()}</span>
                        <span className="text-muted-foreground text-xs">
                          {source.percentage.toFixed(1)}%
                        </span>
                      </div>
                    </div>
                  ))}
                </div>
              </>
            )}
          </CardContent>
        </Card>

        {/* Device Breakdown */}
        <Card>
          <CardHeader>
            <CardTitle className="text-lg">Device Breakdown</CardTitle>
            <CardDescription>How visitors access your site</CardDescription>
          </CardHeader>
          <CardContent>
            {isLoading ? (
              <Skeleton className="h-64 w-full" />
            ) : (
              <>
                <ResponsiveContainer width="100%" height={200}>
                  <PieChart>
                    <Pie
                      data={deviceData}
                      cx="50%"
                      cy="50%"
                      innerRadius={50}
                      outerRadius={80}
                      paddingAngle={2}
                      dataKey="visitors"
                    >
                      {deviceData.map((entry, index) => (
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
                <div className="mt-4 flex justify-center gap-6">
                  {deviceData.map((device, index) => {
                    const Icon = getDeviceIcon(device.device);
                    return (
                      <div key={index} className="flex flex-col items-center gap-1">
                        <div className="p-2 rounded-lg" style={{ backgroundColor: `${device.color}20` }}>
                          <Icon className="h-5 w-5" style={{ color: device.color }} />
                        </div>
                        <span className="text-sm font-medium capitalize">{device.device}</span>
                        <span className="text-xs text-muted-foreground">{device.percentage.toFixed(1)}%</span>
                      </div>
                    );
                  })}
                </div>
              </>
            )}
          </CardContent>
        </Card>
      </motion.div>

      {/* Top Pages Table */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.4 }}
      >
        <Card>
          <CardHeader>
            <CardTitle className="text-lg">Top Pages</CardTitle>
            <CardDescription>Most visited pages on your website</CardDescription>
          </CardHeader>
          <CardContent>
            {isLoading ? (
              <div className="space-y-3">
                {[1, 2, 3, 4, 5].map(i => (
                  <Skeleton key={i} className="h-12 w-full" />
                ))}
              </div>
            ) : (
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Page</TableHead>
                    <TableHead className="text-right">Views</TableHead>
                    <TableHead className="text-right">Unique Views</TableHead>
                    <TableHead className="text-right">Avg. Time</TableHead>
                    <TableHead className="text-right">Bounce Rate</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {(traffic?.topPages || []).slice(0, 10).map((page, index) => (
                    <TableRow key={index} className="cursor-pointer hover:bg-muted/50">
                      <TableCell className="max-w-xs">
                        <div className="flex items-center gap-2">
                          <span className="font-medium truncate">{page.title || page.url}</span>
                          <ExternalLink className="h-3 w-3 text-muted-foreground shrink-0" />
                        </div>
                        <span className="text-xs text-muted-foreground truncate block">{page.url}</span>
                      </TableCell>
                      <TableCell className="text-right font-medium">{page.views.toLocaleString()}</TableCell>
                      <TableCell className="text-right">{page.uniqueViews.toLocaleString()}</TableCell>
                      <TableCell className="text-right">
                        {Math.floor(page.avgTimeOnPage / 60)}:{String(Math.floor(page.avgTimeOnPage % 60)).padStart(2, '0')}
                      </TableCell>
                      <TableCell className="text-right">
                        <Badge variant={page.bounceRate > 0.6 ? 'destructive' : 'secondary'}>
                          {(page.bounceRate * 100).toFixed(1)}%
                        </Badge>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            )}
          </CardContent>
        </Card>
      </motion.div>

      {/* Geographic Distribution */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.5 }}
      >
        <Card>
          <CardHeader>
            <CardTitle className="text-lg">Geographic Distribution</CardTitle>
            <CardDescription>Where your visitors are located</CardDescription>
          </CardHeader>
          <CardContent>
            {isLoading ? (
              <Skeleton className="h-48 w-full" />
            ) : (
              <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                {(traffic?.byCountry || []).slice(0, 9).map((country, index) => (
                  <div
                    key={index}
                    className="flex items-center justify-between p-3 rounded-lg border hover:bg-muted/50 transition-colors"
                  >
                    <div className="flex items-center gap-3">
                      <Globe className="h-5 w-5 text-muted-foreground" />
                      <div>
                        <span className="font-medium text-sm">{country.country}</span>
                        <span className="text-xs text-muted-foreground block">
                          {country.percentage.toFixed(1)}% of traffic
                        </span>
                      </div>
                    </div>
                    <span className="font-bold">{country.visitors.toLocaleString()}</span>
                  </div>
                ))}
              </div>
            )}
          </CardContent>
        </Card>
      </motion.div>
    </div>
  );
}
