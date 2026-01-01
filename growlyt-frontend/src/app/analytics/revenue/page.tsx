'use client';

import { useState, useMemo } from 'react';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import {
  ArrowLeft,
  DollarSign,
  TrendingUp,
  TrendingDown,
  FileText,
  Users,
  Target,
  BarChart3,
  PieChart,
  RefreshCw,
  Filter,
  Calendar,
  ChevronRight,
  ExternalLink,
  ArrowUpRight,
  ArrowDownRight,
  Info,
  CircleDot,
} from 'lucide-react';
import { format, subDays, startOfMonth, endOfMonth } from 'date-fns';
import {
  LineChart,
  Line,
  BarChart,
  Bar,
  PieChart as RechartsPieChart,
  Pie,
  Cell,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  Legend,
  Area,
  AreaChart,
} from 'recharts';

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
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
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import { Progress } from '@/components/ui/progress';
import { Label } from '@/components/ui/label';
import {
  Tooltip as UITooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip';

import {
  useRevenueAttributions,
  useRevenueOverview,
  useRecalculateAttribution,
} from '@/hooks/useAnalytics';
import type { RevenueAttribution, AttributionModel, ContentAttributionItem } from '@/types/analytics';

const ATTRIBUTION_MODELS: { value: AttributionModel; label: string; description: string }[] = [
  {
    value: 'FIRST_TOUCH',
    label: 'First Touch',
    description: 'All credit to the first content touchpoint',
  },
  {
    value: 'LAST_TOUCH',
    label: 'Last Touch',
    description: 'All credit to the last content touchpoint',
  },
  {
    value: 'LINEAR',
    label: 'Linear',
    description: 'Equal credit across all touchpoints',
  },
  {
    value: 'TIME_DECAY',
    label: 'Time Decay',
    description: 'More credit to recent touchpoints',
  },
];

const CHART_COLORS = [
  '#6366f1',
  '#8b5cf6',
  '#d946ef',
  '#ec4899',
  '#f43f5e',
  '#f97316',
  '#eab308',
  '#22c55e',
  '#14b8a6',
  '#06b6d4',
];

interface MetricCardProps {
  title: string;
  value: string;
  change?: number;
  changeLabel?: string;
  icon: typeof DollarSign;
  iconColor: string;
  iconBgColor: string;
}

function MetricCard({ title, value, change, changeLabel, icon: Icon, iconColor, iconBgColor }: MetricCardProps) {
  return (
    <Card>
      <CardContent className="p-4">
        <div className="flex items-center justify-between mb-3">
          <div className={`p-2.5 rounded-xl ${iconBgColor}`}>
            <Icon className={`h-5 w-5 ${iconColor}`} />
          </div>
          {change !== undefined && (
            <Badge
              variant="outline"
              className={change >= 0 ? 'text-green-500 border-green-500/50' : 'text-red-500 border-red-500/50'}
            >
              {change >= 0 ? (
                <ArrowUpRight className="h-3 w-3 mr-1" />
              ) : (
                <ArrowDownRight className="h-3 w-3 mr-1" />
              )}
              {Math.abs(change)}%
            </Badge>
          )}
        </div>
        <p className="text-2xl font-bold">{value}</p>
        <p className="text-sm text-muted-foreground">{changeLabel || title}</p>
      </CardContent>
    </Card>
  );
}

interface AttributionCardProps {
  attribution: RevenueAttribution;
  onRecalculate: (id: string) => void;
}

function AttributionCard({ attribution, onRecalculate }: AttributionCardProps) {
  const modelConfig = ATTRIBUTION_MODELS.find(m => m.value === attribution.attributionModel);
  const topContent = attribution.attributedContent?.slice(0, 3) || [];

  return (
    <Card className="hover:shadow-md transition-shadow">
      <CardContent className="p-4">
        <div className="flex items-start justify-between mb-3">
          <div>
            <p className="font-semibold">${attribution.dealValue.toLocaleString()}</p>
            <p className="text-sm text-muted-foreground">
              Deal closed {format(new Date(attribution.dealClosedAt), 'MMM d, yyyy')}
            </p>
          </div>
          <Badge variant="outline">{modelConfig?.label || attribution.attributionModel}</Badge>
        </div>

        <div className="space-y-2 mb-3">
          <p className="text-xs text-muted-foreground font-medium">TOP ATTRIBUTED CONTENT</p>
          {topContent.length > 0 ? (
            topContent.map((content, index) => (
              <div key={content.articleId} className="flex items-center gap-2">
                <div className="flex items-center justify-center w-5 h-5 rounded-full text-xs bg-muted">
                  {index + 1}
                </div>
                <p className="text-sm truncate flex-1">{content.articleTitle || 'Untitled'}</p>
                <Badge variant="secondary" className="text-xs">
                  ${content.attributedRevenue.toLocaleString()}
                </Badge>
              </div>
            ))
          ) : (
            <p className="text-sm text-muted-foreground">No content attribution data</p>
          )}
        </div>

        <div className="flex items-center justify-between pt-3 border-t">
          <div className="flex items-center gap-2 text-xs text-muted-foreground">
            <CircleDot className="h-3 w-3" />
            {attribution.touchpoints?.length || 0} touchpoints
          </div>
          <Button variant="ghost" size="sm" onClick={() => onRecalculate(attribution.id)}>
            <RefreshCw className="h-3.5 w-3.5 mr-1" />
            Recalculate
          </Button>
        </div>
      </CardContent>
    </Card>
  );
}

export default function RevenueAttributionPage() {
  const router = useRouter();
  const [activeTab, setActiveTab] = useState('overview');
  const [selectedModel, setSelectedModel] = useState<AttributionModel>('LINEAR');
  const [recalculateDialogOpen, setRecalculateDialogOpen] = useState(false);
  const [selectedAttributionId, setSelectedAttributionId] = useState<string | null>(null);
  const [recalculateModel, setRecalculateModel] = useState<AttributionModel>('LINEAR');

  // Date range - default to last 30 days
  const endDate = format(new Date(), 'yyyy-MM-dd');
  const startDate = format(subDays(new Date(), 30), 'yyyy-MM-dd');

  const { data: attributionsData, isLoading: attributionsLoading } = useRevenueAttributions();
  const { data: overview, isLoading: overviewLoading } = useRevenueOverview(startDate, endDate);
  const { mutate: recalculate, isPending: isRecalculating } = useRecalculateAttribution();

  const attributions = attributionsData?.content || [];

  // Aggregate content revenue
  const contentRevenueData = useMemo(() => {
    if (!overview?.topContentByRevenue) return [];
    return overview.topContentByRevenue.slice(0, 10);
  }, [overview]);

  // Prepare pie chart data for attribution models
  const modelDistribution = useMemo(() => {
    const counts: Record<string, { count: number; revenue: number }> = {};
    attributions.forEach(a => {
      if (!counts[a.attributionModel]) {
        counts[a.attributionModel] = { count: 0, revenue: 0 };
      }
      counts[a.attributionModel].count++;
      counts[a.attributionModel].revenue += a.dealValue;
    });
    return Object.entries(counts).map(([model, data]) => ({
      name: ATTRIBUTION_MODELS.find(m => m.value === model)?.label || model,
      value: data.count,
      revenue: data.revenue,
    }));
  }, [attributions]);

  const handleOpenRecalculate = (attributionId: string) => {
    setSelectedAttributionId(attributionId);
    setRecalculateDialogOpen(true);
  };

  const handleRecalculate = () => {
    if (selectedAttributionId) {
      recalculate({
        attributionId: selectedAttributionId,
        model: recalculateModel,
      }, {
        onSuccess: () => {
          setRecalculateDialogOpen(false);
          setSelectedAttributionId(null);
        },
      });
    }
  };

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(value);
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
          <div className="p-3 rounded-xl bg-green-500/10">
            <DollarSign className="h-6 w-6 text-green-500" />
          </div>
          <div>
            <h1 className="text-2xl font-bold tracking-tight">Revenue Attribution</h1>
            <p className="text-muted-foreground text-sm">
              Track content ROI and marketing-influenced revenue
            </p>
          </div>
        </div>
        <div className="flex items-center gap-3">
          <Select value={selectedModel} onValueChange={(v: AttributionModel) => setSelectedModel(v)}>
            <SelectTrigger className="w-[180px]">
              <SelectValue placeholder="Attribution Model" />
            </SelectTrigger>
            <SelectContent>
              {ATTRIBUTION_MODELS.map((model) => (
                <SelectItem key={model.value} value={model.value}>
                  {model.label}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>
      </motion.div>

      {/* Overview Metrics */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.1 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-4"
      >
        {overviewLoading ? (
          <>
            {[1, 2, 3, 4].map((i) => (
              <Card key={i}>
                <CardContent className="p-4">
                  <Skeleton className="h-20 w-full" />
                </CardContent>
              </Card>
            ))}
          </>
        ) : (
          <>
            <MetricCard
              title="Total Revenue"
              value={formatCurrency(overview?.totalRevenue || 0)}
              change={overview?.changePercentage}
              changeLabel="vs last period"
              icon={DollarSign}
              iconColor="text-green-500"
              iconBgColor="bg-green-500/10"
            />
            <MetricCard
              title="Deals Closed"
              value={(overview?.dealsCount || 0).toString()}
              icon={Target}
              iconColor="text-blue-500"
              iconBgColor="bg-blue-500/10"
            />
            <MetricCard
              title="Avg Deal Value"
              value={formatCurrency(overview?.avgDealValue || 0)}
              icon={BarChart3}
              iconColor="text-purple-500"
              iconBgColor="bg-purple-500/10"
            />
            <MetricCard
              title="Content Pieces"
              value={(contentRevenueData?.length || 0).toString()}
              icon={FileText}
              iconColor="text-orange-500"
              iconBgColor="bg-orange-500/10"
            />
          </>
        )}
      </motion.div>

      {/* Main Content */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.15 }}
      >
        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList>
            <TabsTrigger value="overview">Overview</TabsTrigger>
            <TabsTrigger value="content">Content ROI</TabsTrigger>
            <TabsTrigger value="deals">Deals</TabsTrigger>
            <TabsTrigger value="models">Models</TabsTrigger>
          </TabsList>

          <TabsContent value="overview" className="mt-4 space-y-6">
            {/* Revenue Timeline */}
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Revenue Timeline</CardTitle>
                <CardDescription>Marketing-attributed revenue over time</CardDescription>
              </CardHeader>
              <CardContent>
                {overviewLoading ? (
                  <Skeleton className="h-[300px] w-full" />
                ) : overview?.revenueTimeline && overview.revenueTimeline.length > 0 ? (
                  <ResponsiveContainer width="100%" height={300}>
                    <AreaChart data={overview.revenueTimeline}>
                      <defs>
                        <linearGradient id="revenueGradient" x1="0" y1="0" x2="0" y2="1">
                          <stop offset="5%" stopColor="#22c55e" stopOpacity={0.3} />
                          <stop offset="95%" stopColor="#22c55e" stopOpacity={0} />
                        </linearGradient>
                      </defs>
                      <CartesianGrid strokeDasharray="3 3" className="stroke-muted" />
                      <XAxis
                        dataKey="date"
                        tickFormatter={(value) => format(new Date(value), 'MMM d')}
                        className="text-xs"
                      />
                      <YAxis
                        tickFormatter={(value) => `$${(value / 1000).toFixed(0)}k`}
                        className="text-xs"
                      />
                      <Tooltip
                        formatter={(value: number) => [formatCurrency(value), 'Revenue']}
                        labelFormatter={(label) => format(new Date(label), 'MMM d, yyyy')}
                      />
                      <Area
                        type="monotone"
                        dataKey="revenue"
                        stroke="#22c55e"
                        fill="url(#revenueGradient)"
                        strokeWidth={2}
                      />
                    </AreaChart>
                  </ResponsiveContainer>
                ) : (
                  <div className="h-[300px] flex items-center justify-center">
                    <div className="text-center">
                      <BarChart3 className="h-12 w-12 mx-auto text-muted-foreground/50 mb-2" />
                      <p className="text-sm text-muted-foreground">No revenue data available</p>
                    </div>
                  </div>
                )}
              </CardContent>
            </Card>

            {/* Top Content & Model Distribution */}
            <div className="grid gap-6 lg:grid-cols-2">
              {/* Top Performing Content */}
              <Card>
                <CardHeader>
                  <CardTitle className="text-lg">Top Performing Content</CardTitle>
                  <CardDescription>Content driving the most revenue</CardDescription>
                </CardHeader>
                <CardContent>
                  {overviewLoading ? (
                    <div className="space-y-3">
                      {[1, 2, 3, 4, 5].map((i) => (
                        <Skeleton key={i} className="h-12 w-full" />
                      ))}
                    </div>
                  ) : contentRevenueData.length > 0 ? (
                    <div className="space-y-3">
                      {contentRevenueData.slice(0, 5).map((content, index) => {
                        const maxRevenue = contentRevenueData[0]?.revenue || 1;
                        const percentage = (content.revenue / maxRevenue) * 100;
                        return (
                          <div key={content.articleId} className="space-y-1">
                            <div className="flex items-center justify-between">
                              <div className="flex items-center gap-2">
                                <span className="text-xs text-muted-foreground w-4">{index + 1}</span>
                                <p className="text-sm font-medium truncate max-w-[200px]">
                                  {content.articleTitle || 'Untitled'}
                                </p>
                              </div>
                              <p className="text-sm font-semibold">{formatCurrency(content.revenue)}</p>
                            </div>
                            <Progress value={percentage} className="h-1.5" />
                          </div>
                        );
                      })}
                    </div>
                  ) : (
                    <div className="text-center py-8">
                      <FileText className="h-10 w-10 mx-auto text-muted-foreground/50 mb-2" />
                      <p className="text-sm text-muted-foreground">No content data</p>
                    </div>
                  )}
                </CardContent>
              </Card>

              {/* Model Distribution */}
              <Card>
                <CardHeader>
                  <CardTitle className="text-lg">Attribution by Model</CardTitle>
                  <CardDescription>Distribution of deals by attribution model</CardDescription>
                </CardHeader>
                <CardContent>
                  {attributionsLoading ? (
                    <Skeleton className="h-[200px] w-full" />
                  ) : modelDistribution.length > 0 ? (
                    <div className="flex items-center gap-8">
                      <ResponsiveContainer width={160} height={160}>
                        <RechartsPieChart>
                          <Pie
                            data={modelDistribution}
                            cx="50%"
                            cy="50%"
                            innerRadius={40}
                            outerRadius={70}
                            paddingAngle={2}
                            dataKey="value"
                          >
                            {modelDistribution.map((entry, index) => (
                              <Cell key={`cell-${index}`} fill={CHART_COLORS[index % CHART_COLORS.length]} />
                            ))}
                          </Pie>
                          <Tooltip formatter={(value: number) => [value, 'Deals']} />
                        </RechartsPieChart>
                      </ResponsiveContainer>
                      <div className="flex-1 space-y-2">
                        {modelDistribution.map((item, index) => (
                          <div key={item.name} className="flex items-center justify-between">
                            <div className="flex items-center gap-2">
                              <div
                                className="w-3 h-3 rounded-full"
                                style={{ backgroundColor: CHART_COLORS[index % CHART_COLORS.length] }}
                              />
                              <span className="text-sm">{item.name}</span>
                            </div>
                            <span className="text-sm font-medium">{formatCurrency(item.revenue)}</span>
                          </div>
                        ))}
                      </div>
                    </div>
                  ) : (
                    <div className="text-center py-8">
                      <PieChart className="h-10 w-10 mx-auto text-muted-foreground/50 mb-2" />
                      <p className="text-sm text-muted-foreground">No attribution data</p>
                    </div>
                  )}
                </CardContent>
              </Card>
            </div>
          </TabsContent>

          <TabsContent value="content" className="mt-4">
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Content ROI Analysis</CardTitle>
                <CardDescription>Detailed breakdown of content-attributed revenue</CardDescription>
              </CardHeader>
              <CardContent>
                {overviewLoading ? (
                  <div className="space-y-3">
                    {[1, 2, 3].map((i) => (
                      <Skeleton key={i} className="h-16 w-full" />
                    ))}
                  </div>
                ) : contentRevenueData.length > 0 ? (
                  <Table>
                    <TableHeader>
                      <TableRow>
                        <TableHead>Content</TableHead>
                        <TableHead className="text-right">Revenue</TableHead>
                        <TableHead className="text-right">Deals</TableHead>
                        <TableHead className="text-right">Share</TableHead>
                      </TableRow>
                    </TableHeader>
                    <TableBody>
                      {contentRevenueData.map((content) => {
                        const totalRevenue = contentRevenueData.reduce((sum, c) => sum + c.revenue, 0);
                        const share = totalRevenue > 0 ? (content.revenue / totalRevenue) * 100 : 0;
                        return (
                          <TableRow key={content.articleId}>
                            <TableCell>
                              <div className="flex items-center gap-2">
                                <FileText className="h-4 w-4 text-muted-foreground" />
                                <span className="font-medium">{content.articleTitle || 'Untitled'}</span>
                              </div>
                            </TableCell>
                            <TableCell className="text-right font-semibold">
                              {formatCurrency(content.revenue)}
                            </TableCell>
                            <TableCell className="text-right">{content.deals || '-'}</TableCell>
                            <TableCell className="text-right">
                              <Badge variant="secondary">{share.toFixed(1)}%</Badge>
                            </TableCell>
                          </TableRow>
                        );
                      })}
                    </TableBody>
                  </Table>
                ) : (
                  <div className="text-center py-12">
                    <FileText className="h-12 w-12 mx-auto text-muted-foreground/50 mb-4" />
                    <h3 className="text-lg font-medium mb-1">No Content Data</h3>
                    <p className="text-sm text-muted-foreground">
                      Content attribution data will appear here once deals are closed
                    </p>
                  </div>
                )}
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="deals" className="mt-4">
            {attributionsLoading ? (
              <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                {[1, 2, 3, 4, 5, 6].map((i) => (
                  <Card key={i}>
                    <CardContent className="p-4">
                      <Skeleton className="h-32 w-full" />
                    </CardContent>
                  </Card>
                ))}
              </div>
            ) : attributions.length > 0 ? (
              <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                <AnimatePresence mode="popLayout">
                  {attributions.map((attribution) => (
                    <AttributionCard
                      key={attribution.id}
                      attribution={attribution}
                      onRecalculate={handleOpenRecalculate}
                    />
                  ))}
                </AnimatePresence>
              </div>
            ) : (
              <Card>
                <CardContent className="flex flex-col items-center justify-center py-12">
                  <DollarSign className="h-12 w-12 text-muted-foreground/50 mb-4" />
                  <h3 className="text-lg font-medium mb-1">No Attributions Yet</h3>
                  <p className="text-sm text-muted-foreground text-center max-w-md">
                    Revenue attributions will appear here as deals close and are linked to content touchpoints
                  </p>
                </CardContent>
              </Card>
            )}
          </TabsContent>

          <TabsContent value="models" className="mt-4 space-y-6">
            {/* Model Explanations */}
            <div className="grid gap-4 md:grid-cols-2">
              {ATTRIBUTION_MODELS.map((model) => (
                <Card key={model.value}>
                  <CardContent className="p-4">
                    <div className="flex items-start gap-3">
                      <div className="p-2.5 rounded-xl bg-primary/10">
                        <Target className="h-5 w-5 text-primary" />
                      </div>
                      <div>
                        <h3 className="font-semibold mb-1">{model.label}</h3>
                        <p className="text-sm text-muted-foreground">{model.description}</p>
                        <Button
                          variant="link"
                          size="sm"
                          className="px-0 mt-2"
                          onClick={() => setSelectedModel(model.value)}
                        >
                          Apply this model
                          <ChevronRight className="h-4 w-4 ml-1" />
                        </Button>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              ))}
            </div>

            {/* Model Comparison */}
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Model Comparison</CardTitle>
                <CardDescription>
                  How different attribution models affect revenue distribution
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div className="flex items-center justify-center py-8">
                  <div className="text-center">
                    <Info className="h-10 w-10 mx-auto text-muted-foreground/50 mb-2" />
                    <p className="text-sm text-muted-foreground">
                      Select a deal and recalculate with different models to compare results
                    </p>
                  </div>
                </div>
              </CardContent>
            </Card>
          </TabsContent>
        </Tabs>
      </motion.div>

      {/* Recalculate Dialog */}
      <Dialog open={recalculateDialogOpen} onOpenChange={setRecalculateDialogOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Recalculate Attribution</DialogTitle>
            <DialogDescription>
              Choose a different attribution model to recalculate revenue distribution
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div>
              <Label>Attribution Model</Label>
              <Select
                value={recalculateModel}
                onValueChange={(v: AttributionModel) => setRecalculateModel(v)}
              >
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {ATTRIBUTION_MODELS.map((model) => (
                    <SelectItem key={model.value} value={model.value}>
                      <div>
                        <p className="font-medium">{model.label}</p>
                        <p className="text-xs text-muted-foreground">{model.description}</p>
                      </div>
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setRecalculateDialogOpen(false)}>
              Cancel
            </Button>
            <Button onClick={handleRecalculate} disabled={isRecalculating}>
              {isRecalculating ? 'Recalculating...' : 'Recalculate'}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
