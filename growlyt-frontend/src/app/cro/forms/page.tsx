'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import {
  FileText,
  TrendingUp,
  TrendingDown,
  Users,
  Target,
  AlertTriangle,
  Clock,
  ArrowRight,
  ChevronDown,
  Calendar,
  RefreshCw,
  Download,
  Eye,
  XCircle,
  CheckCircle2,
  BarChart3,
  PieChart,
} from 'lucide-react';
import {
  AreaChart,
  Area,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  Legend,
  Cell,
  FunnelChart,
  Funnel,
  LabelList,
} from 'recharts';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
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
import { useCroStore } from '@/stores/croStore';
import { useFormAnalytics, useFormAnalyticsDetail, useFormPerformanceSummary, useAvailableForms } from '@/hooks/useCro';
import { cn, formatNumber, formatPercent, formatDuration } from '@/lib/utils';
import type { FormAnalyticsResponse, FieldAnalytics, DropOffPoint } from '@/types/cro';

// Seed data
const SEED_FORMS: FormAnalyticsResponse[] = [
  {
    websiteId: 'website-1',
    formId: 'signup-form',
    pageUrl: '/signup',
    startDate: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
    endDate: new Date().toISOString().split('T')[0],
    totalViews: 8900,
    totalStarts: 5340,
    totalSubmissions: 1240,
    totalAbandons: 4100,
    startRate: 0.60,
    conversionRate: 0.139,
    abandonmentRate: 0.768,
    avgTimeToComplete: 85,
    fieldAnalytics: [
      { name: 'email', type: 'email', interactionRate: 0.95, errorRate: 0.12, avgTime: 12 },
      { name: 'password', type: 'password', interactionRate: 0.88, errorRate: 0.25, avgTime: 18 },
      { name: 'name', type: 'text', interactionRate: 0.82, errorRate: 0.05, avgTime: 8 },
      { name: 'company', type: 'text', interactionRate: 0.65, errorRate: 0.02, avgTime: 10 },
      { name: 'phone', type: 'tel', interactionRate: 0.45, errorRate: 0.18, avgTime: 15 },
    ],
    dropOffPoints: [
      { afterField: 'email', count: 890, percentage: 21.7 },
      { afterField: 'password', count: 1250, percentage: 30.5 },
      { afterField: 'company', count: 980, percentage: 23.9 },
      { afterField: 'phone', count: 980, percentage: 23.9 },
    ],
  },
  {
    websiteId: 'website-1',
    formId: 'contact-form',
    pageUrl: '/contact',
    startDate: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
    endDate: new Date().toISOString().split('T')[0],
    totalViews: 3420,
    totalStarts: 1890,
    totalSubmissions: 245,
    totalAbandons: 1645,
    startRate: 0.55,
    conversionRate: 0.072,
    abandonmentRate: 0.871,
    avgTimeToComplete: 120,
    fieldAnalytics: [
      { name: 'name', type: 'text', interactionRate: 0.92, errorRate: 0.03, avgTime: 8 },
      { name: 'email', type: 'email', interactionRate: 0.89, errorRate: 0.15, avgTime: 12 },
      { name: 'subject', type: 'text', interactionRate: 0.75, errorRate: 0.02, avgTime: 15 },
      { name: 'message', type: 'textarea', interactionRate: 0.58, errorRate: 0.01, avgTime: 45 },
    ],
    dropOffPoints: [
      { afterField: 'email', count: 420, percentage: 25.5 },
      { afterField: 'subject', count: 580, percentage: 35.3 },
      { afterField: 'message', count: 645, percentage: 39.2 },
    ],
  },
  {
    websiteId: 'website-1',
    formId: 'newsletter',
    pageUrl: '/',
    startDate: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
    endDate: new Date().toISOString().split('T')[0],
    totalViews: 12500,
    totalStarts: 3200,
    totalSubmissions: 890,
    totalAbandons: 2310,
    startRate: 0.256,
    conversionRate: 0.071,
    abandonmentRate: 0.722,
    avgTimeToComplete: 15,
    fieldAnalytics: [
      { name: 'email', type: 'email', interactionRate: 0.98, errorRate: 0.08, avgTime: 10 },
    ],
    dropOffPoints: [
      { afterField: 'email', count: 2310, percentage: 100 },
    ],
  },
];

const SEED_DAILY_DATA = Array.from({ length: 14 }, (_, i) => {
  const date = new Date();
  date.setDate(date.getDate() - (13 - i));
  return {
    date: date.toISOString().split('T')[0],
    views: Math.floor(250 + Math.random() * 100),
    starts: Math.floor(150 + Math.random() * 60),
    submissions: Math.floor(30 + Math.random() * 20),
    abandons: Math.floor(100 + Math.random() * 50),
  };
});

export default function FormAnalyticsPage() {
  const { selectedWebsiteId } = useCroStore();
  const [selectedFormId, setSelectedFormId] = useState<string | null>(null);
  const [dateRange, setDateRange] = useState('30d');

  // Use seed data
  const forms = SEED_FORMS;
  const selectedForm = selectedFormId ? forms.find(f => f.formId === selectedFormId) : null;
  const isLoading = false;

  // Calculate summary metrics
  const summary = {
    totalViews: forms.reduce((sum, f) => sum + f.totalViews, 0),
    totalSubmissions: forms.reduce((sum, f) => sum + f.totalSubmissions, 0),
    overallConversionRate: forms.reduce((sum, f) => sum + f.totalSubmissions, 0) / forms.reduce((sum, f) => sum + f.totalViews, 0),
    avgAbandonmentRate: forms.reduce((sum, f) => sum + f.abandonmentRate, 0) / forms.length,
  };

  return (
    <div className="flex-1 space-y-6 p-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Form Analytics</h1>
          <p className="text-muted-foreground">
            Track form performance, identify drop-off points, and optimize conversions
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Select value={dateRange} onValueChange={setDateRange}>
            <SelectTrigger className="w-[140px]">
              <Calendar className="h-4 w-4 mr-2" />
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="7d">Last 7 days</SelectItem>
              <SelectItem value="30d">Last 30 days</SelectItem>
              <SelectItem value="90d">Last 90 days</SelectItem>
            </SelectContent>
          </Select>
          <Button variant="outline">
            <Download className="h-4 w-4 mr-2" />
            Export
          </Button>
        </div>
      </div>

      {/* Summary Stats */}
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        <StatsCard
          title="Total Form Views"
          value={formatNumber(summary.totalViews)}
          icon={Eye}
          loading={isLoading}
        />
        <StatsCard
          title="Total Submissions"
          value={formatNumber(summary.totalSubmissions)}
          icon={CheckCircle2}
          loading={isLoading}
        />
        <StatsCard
          title="Overall Conversion Rate"
          value={`${(summary.overallConversionRate * 100).toFixed(1)}%`}
          icon={Target}
          loading={isLoading}
        />
        <StatsCard
          title="Avg Abandonment Rate"
          value={`${(summary.avgAbandonmentRate * 100).toFixed(1)}%`}
          icon={XCircle}
          loading={isLoading}
          highlight={summary.avgAbandonmentRate > 0.5}
        />
      </div>

      {/* Main Content */}
      <div className="grid gap-6 lg:grid-cols-3">
        {/* Forms List */}
        <Card className="lg:col-span-1">
          <CardHeader>
            <CardTitle>Forms</CardTitle>
            <CardDescription>{forms.length} forms tracked</CardDescription>
          </CardHeader>
          <CardContent className="space-y-2">
            {forms.map((form) => (
              <motion.div
                key={form.formId}
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
              >
                <button
                  className={cn(
                    "w-full p-3 rounded-lg border text-left transition-all hover:border-primary/50",
                    selectedFormId === form.formId && "border-primary bg-primary/5"
                  )}
                  onClick={() => setSelectedFormId(form.formId)}
                >
                  <div className="flex items-center justify-between mb-2">
                    <span className="font-medium">{form.formId}</span>
                    <Badge variant={form.conversionRate > 0.1 ? 'default' : 'secondary'}>
                      {(form.conversionRate * 100).toFixed(1)}%
                    </Badge>
                  </div>
                  <div className="flex items-center gap-4 text-xs text-muted-foreground">
                    <span>{formatNumber(form.totalViews)} views</span>
                    <span>{formatNumber(form.totalSubmissions)} submits</span>
                  </div>
                  <Progress value={form.conversionRate * 100} className="h-1 mt-2" />
                </button>
              </motion.div>
            ))}
          </CardContent>
        </Card>

        {/* Form Details */}
        <div className="lg:col-span-2 space-y-6">
          {selectedForm ? (
            <>
              {/* Form Overview */}
              <Card>
                <CardHeader>
                  <div className="flex items-center justify-between">
                    <div>
                      <CardTitle>{selectedForm.formId}</CardTitle>
                      <CardDescription>{selectedForm.pageUrl}</CardDescription>
                    </div>
                    <Badge variant="outline" className="text-sm">
                      {formatDuration(selectedForm.avgTimeToComplete || 0)} avg completion
                    </Badge>
                  </div>
                </CardHeader>
                <CardContent>
                  <div className="grid grid-cols-4 gap-4">
                    <div className="text-center p-4 rounded-lg bg-muted/50">
                      <p className="text-2xl font-bold">{formatNumber(selectedForm.totalViews)}</p>
                      <p className="text-sm text-muted-foreground">Views</p>
                    </div>
                    <div className="text-center p-4 rounded-lg bg-muted/50">
                      <p className="text-2xl font-bold">{formatNumber(selectedForm.totalStarts)}</p>
                      <p className="text-sm text-muted-foreground">Started</p>
                    </div>
                    <div className="text-center p-4 rounded-lg bg-muted/50">
                      <p className="text-2xl font-bold">{formatNumber(selectedForm.totalSubmissions)}</p>
                      <p className="text-sm text-muted-foreground">Submitted</p>
                    </div>
                    <div className="text-center p-4 rounded-lg bg-muted/50">
                      <p className="text-2xl font-bold text-amber-600">{formatNumber(selectedForm.totalAbandons)}</p>
                      <p className="text-sm text-muted-foreground">Abandoned</p>
                    </div>
                  </div>

                  {/* Funnel visualization */}
                  <div className="mt-6">
                    <h4 className="text-sm font-medium mb-4">Conversion Funnel</h4>
                    <div className="space-y-2">
                      <FunnelStep
                        label="Viewed Form"
                        value={selectedForm.totalViews}
                        percentage={100}
                        color="bg-blue-500"
                      />
                      <FunnelStep
                        label="Started Filling"
                        value={selectedForm.totalStarts}
                        percentage={(selectedForm.totalStarts / selectedForm.totalViews) * 100}
                        color="bg-blue-400"
                      />
                      <FunnelStep
                        label="Submitted"
                        value={selectedForm.totalSubmissions}
                        percentage={(selectedForm.totalSubmissions / selectedForm.totalViews) * 100}
                        color="bg-green-500"
                      />
                    </div>
                  </div>
                </CardContent>
              </Card>

              {/* Field Analytics */}
              <Card>
                <CardHeader>
                  <CardTitle>Field Performance</CardTitle>
                  <CardDescription>Interaction and error rates by field</CardDescription>
                </CardHeader>
                <CardContent>
                  <Table>
                    <TableHeader>
                      <TableRow>
                        <TableHead>Field</TableHead>
                        <TableHead>Type</TableHead>
                        <TableHead>Interaction Rate</TableHead>
                        <TableHead>Error Rate</TableHead>
                        <TableHead>Avg Time</TableHead>
                      </TableRow>
                    </TableHeader>
                    <TableBody>
                      {selectedForm.fieldAnalytics?.map((field) => (
                        <TableRow key={field.name}>
                          <TableCell className="font-medium">{field.name}</TableCell>
                          <TableCell>
                            <Badge variant="outline" className="text-xs">{field.type}</Badge>
                          </TableCell>
                          <TableCell>
                            <div className="flex items-center gap-2">
                              <Progress value={field.interactionRate * 100} className="h-2 w-16" />
                              <span className="text-sm">{(field.interactionRate * 100).toFixed(0)}%</span>
                            </div>
                          </TableCell>
                          <TableCell>
                            <span className={cn(
                              "text-sm",
                              field.errorRate > 0.1 ? "text-red-600" : "text-muted-foreground"
                            )}>
                              {(field.errorRate * 100).toFixed(1)}%
                            </span>
                          </TableCell>
                          <TableCell className="text-muted-foreground">
                            {field.avgTime}s
                          </TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                </CardContent>
              </Card>

              {/* Drop-off Points */}
              <Card>
                <CardHeader>
                  <CardTitle>Drop-off Analysis</CardTitle>
                  <CardDescription>Where users abandon the form</CardDescription>
                </CardHeader>
                <CardContent>
                  <div className="h-[200px]">
                    <ResponsiveContainer width="100%" height="100%">
                      <BarChart
                        data={selectedForm.dropOffPoints}
                        layout="vertical"
                      >
                        <CartesianGrid strokeDasharray="3 3" className="stroke-muted" />
                        <XAxis type="number" className="text-xs" />
                        <YAxis dataKey="afterField" type="category" className="text-xs" width={80} />
                        <Tooltip
                          contentStyle={{
                            backgroundColor: 'hsl(var(--card))',
                            border: '1px solid hsl(var(--border))',
                            borderRadius: '8px',
                          }}
                        />
                        <Bar dataKey="count" fill="hsl(var(--destructive))" radius={[0, 4, 4, 0]}>
                          {selectedForm.dropOffPoints?.map((_, index) => (
                            <Cell
                              key={`cell-${index}`}
                              fill={`hsl(0, 70%, ${50 + index * 5}%)`}
                            />
                          ))}
                        </Bar>
                      </BarChart>
                    </ResponsiveContainer>
                  </div>

                  {/* Recommendations */}
                  {selectedForm.dropOffPoints && selectedForm.dropOffPoints.length > 0 && (
                    <div className="mt-4 p-4 rounded-lg bg-amber-50 dark:bg-amber-950/20 border border-amber-200 dark:border-amber-900">
                      <div className="flex items-start gap-3">
                        <AlertTriangle className="h-5 w-5 text-amber-600 mt-0.5" />
                        <div>
                          <p className="font-medium text-amber-800 dark:text-amber-200">
                            High Drop-off Detected
                          </p>
                          <p className="text-sm text-amber-700 dark:text-amber-300 mt-1">
                            The "{selectedForm.dropOffPoints[0].afterField}" field has the highest drop-off rate
                            ({selectedForm.dropOffPoints[0].percentage.toFixed(1)}%).
                            Consider simplifying this field or making it optional.
                          </p>
                        </div>
                      </div>
                    </div>
                  )}
                </CardContent>
              </Card>
            </>
          ) : (
            <Card className="h-[600px] flex items-center justify-center">
              <div className="text-center">
                <FileText className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
                <h3 className="text-lg font-medium">Select a Form</h3>
                <p className="text-muted-foreground mt-2">
                  Choose a form from the list to view detailed analytics
                </p>
              </div>
            </Card>
          )}
        </div>
      </div>

      {/* Trend Chart */}
      <Card>
        <CardHeader>
          <CardTitle>Form Activity Over Time</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="h-[300px]">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={SEED_DAILY_DATA}>
                <CartesianGrid strokeDasharray="3 3" className="stroke-muted" />
                <XAxis
                  dataKey="date"
                  tickFormatter={(value) => new Date(value).toLocaleDateString('en-US', { month: 'short', day: 'numeric' })}
                  className="text-xs"
                />
                <YAxis className="text-xs" />
                <Tooltip
                  contentStyle={{
                    backgroundColor: 'hsl(var(--card))',
                    border: '1px solid hsl(var(--border))',
                    borderRadius: '8px',
                  }}
                />
                <Legend />
                <Area
                  type="monotone"
                  dataKey="views"
                  name="Views"
                  stroke="hsl(var(--muted-foreground))"
                  fill="hsl(var(--muted))"
                  fillOpacity={0.3}
                />
                <Area
                  type="monotone"
                  dataKey="submissions"
                  name="Submissions"
                  stroke="hsl(var(--primary))"
                  fill="hsl(var(--primary))"
                  fillOpacity={0.3}
                />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}

// ============================================
// Sub-components
// ============================================

interface StatsCardProps {
  title: string;
  value: string;
  icon: React.ComponentType<{ className?: string }>;
  loading?: boolean;
  highlight?: boolean;
}

function StatsCard({ title, value, icon: Icon, loading, highlight }: StatsCardProps) {
  return (
    <Card className={cn(highlight && "border-amber-500/50 bg-amber-50/50 dark:bg-amber-950/10")}>
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
        <Icon className={cn("h-4 w-4 text-muted-foreground", highlight && "text-amber-500")} />
      </CardHeader>
      <CardContent>
        {loading ? (
          <Skeleton className="h-8 w-24" />
        ) : (
          <div className="text-2xl font-bold">{value}</div>
        )}
      </CardContent>
    </Card>
  );
}

interface FunnelStepProps {
  label: string;
  value: number;
  percentage: number;
  color: string;
}

function FunnelStep({ label, value, percentage, color }: FunnelStepProps) {
  return (
    <div className="flex items-center gap-4">
      <div className="w-24 text-sm text-right text-muted-foreground">{label}</div>
      <div className="flex-1 relative">
        <div className="h-8 bg-muted rounded-r-lg overflow-hidden">
          <motion.div
            className={cn("h-full rounded-r-lg", color)}
            initial={{ width: 0 }}
            animate={{ width: `${percentage}%` }}
            transition={{ duration: 0.5, delay: 0.1 }}
          />
        </div>
        <div className="absolute inset-y-0 left-2 flex items-center">
          <span className="text-sm font-medium text-white drop-shadow">
            {formatNumber(value)}
          </span>
        </div>
      </div>
      <div className="w-16 text-sm text-right font-medium">
        {percentage.toFixed(1)}%
      </div>
    </div>
  );
}
