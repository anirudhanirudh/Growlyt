'use client';

import { useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import {
  ArrowLeft,
  Play,
  Pause,
  Square,
  Trophy,
  TrendingUp,
  TrendingDown,
  Users,
  Target,
  Clock,
  Calendar,
  BarChart3,
  PieChart,
  AlertTriangle,
  CheckCircle2,
  Info,
  MoreVertical,
  Copy,
  ExternalLink,
  Edit,
  Trash2,
  Download,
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
} from 'recharts';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Alert, AlertDescription } from '@/components/ui/alert';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import {
  useExperiment,
  useExperimentResults,
  useStartExperiment,
  usePauseExperiment,
  useResumeExperiment,
  useStopExperiment,
  useDeclareWinner,
  useDeleteExperiment,
} from '@/hooks/useCro';
import { cn, formatNumber, formatPercent, formatDuration, formatDate } from '@/lib/utils';
import type { Experiment, ExperimentVariant, ExperimentResult } from '@/types/cro';

// Seed data for demo
const SEED_EXPERIMENT: Experiment = {
  id: '1',
  organizationId: 'org-1',
  websiteId: 'website-1',
  name: 'Hero CTA Button Test',
  description: 'Testing different CTA button colors to improve click-through rate',
  hypothesis: 'If we change the CTA button from blue to green, then the click-through rate will increase because green creates a stronger visual contrast and is associated with positive actions.',
  experimentType: 'AB_TEST',
  targetUrls: ['https://example.com/', 'https://example.com/pricing'],
  trafficPercentage: 100,
  status: 'RUNNING',
  primaryGoal: 'conversion',
  secondaryGoals: ['time_on_page', 'scroll_depth'],
  variants: [
    {
      id: 'v1',
      experimentId: '1',
      name: 'Control (Blue)',
      isControl: true,
      trafficWeight: 50,
      visitors: 12450,
      conversions: 423,
      conversionRate: 0.034,
      revenue: 8460,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    },
    {
      id: 'v2',
      experimentId: '1',
      name: 'Green Button',
      isControl: false,
      trafficWeight: 50,
      visitors: 12380,
      conversions: 498,
      conversionRate: 0.0402,
      revenue: 9960,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    },
  ],
  startedAt: new Date(Date.now() - 14 * 24 * 60 * 60 * 1000).toISOString(),
  createdAt: new Date(Date.now() - 15 * 24 * 60 * 60 * 1000).toISOString(),
  updatedAt: new Date().toISOString(),
};

const SEED_RESULTS: ExperimentResult[] = [
  {
    id: 'r1',
    experimentId: '1',
    variantId: 'v1',
    variantName: 'Control (Blue)',
    isControl: true,
    visitors: 12450,
    conversions: 423,
    conversionRate: 0.034,
    revenue: 8460,
    avgRevenuePerVisitor: 0.68,
    uplift: 0,
    confidence: 0,
    isSignificant: false,
    isWinner: false,
    chiSquared: 0,
    pValue: 1,
    createdAt: new Date().toISOString(),
  },
  {
    id: 'r2',
    experimentId: '1',
    variantId: 'v2',
    variantName: 'Green Button',
    isControl: false,
    visitors: 12380,
    conversions: 498,
    conversionRate: 0.0402,
    revenue: 9960,
    avgRevenuePerVisitor: 0.80,
    uplift: 18.2,
    confidence: 96.5,
    isSignificant: true,
    isWinner: true,
    chiSquared: 8.42,
    pValue: 0.0037,
    createdAt: new Date().toISOString(),
  },
];

const SEED_DAILY_DATA = Array.from({ length: 14 }, (_, i) => {
  const date = new Date();
  date.setDate(date.getDate() - (13 - i));
  return {
    date: date.toISOString().split('T')[0],
    control: Math.floor(800 + Math.random() * 200),
    variation: Math.floor(850 + Math.random() * 250),
    controlConversions: Math.floor(25 + Math.random() * 10),
    variationConversions: Math.floor(30 + Math.random() * 15),
  };
});

export default function ExperimentDetailPage() {
  const params = useParams();
  const router = useRouter();
  const experimentId = params.experimentId as string;
  const [showWinnerDialog, setShowWinnerDialog] = useState(false);
  const [selectedWinnerId, setSelectedWinnerId] = useState<string | null>(null);
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);

  // Use seed data for demo
  const experiment = SEED_EXPERIMENT;
  const results = SEED_RESULTS;
  const isLoading = false;

  // Mutations
  const startExperiment = useStartExperiment();
  const pauseExperiment = usePauseExperiment();
  const resumeExperiment = useResumeExperiment();
  const stopExperiment = useStopExperiment();
  const declareWinner = useDeclareWinner();
  const deleteExperiment = useDeleteExperiment();

  const control = experiment?.variants?.find(v => v.isControl);
  const treatment = experiment?.variants?.find(v => !v.isControl);
  const winnerResult = results?.find(r => r.isWinner);
  const significantResult = results?.find(r => r.isSignificant && !r.isControl);

  const handleDeclareWinner = async () => {
    if (!selectedWinnerId) return;
    await declareWinner.mutateAsync({ experimentId, variantId: selectedWinnerId });
    setShowWinnerDialog(false);
  };

  const handleDelete = async () => {
    await deleteExperiment.mutateAsync(experimentId);
    router.push('/cro');
  };

  if (isLoading) {
    return <ExperimentDetailSkeleton />;
  }

  if (!experiment) {
    return (
      <div className="flex items-center justify-center min-h-[60vh]">
        <div className="text-center">
          <AlertTriangle className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
          <h2 className="text-lg font-semibold">Experiment not found</h2>
          <p className="text-muted-foreground">The experiment you are looking for does not exist.</p>
          <Button className="mt-4" onClick={() => router.push('/cro')}>
            Back to CRO
          </Button>
        </div>
      </div>
    );
  }

  const runtime = experiment.startedAt
    ? Math.floor((Date.now() - new Date(experiment.startedAt).getTime()) / (1000 * 60 * 60 * 24))
    : 0;

  return (
    <div className="flex-1 space-y-6 p-6">
      {/* Header */}
      <div className="flex items-start justify-between">
        <div className="flex items-start gap-4">
          <Button variant="ghost" size="icon" onClick={() => router.push('/cro')}>
            <ArrowLeft className="h-4 w-4" />
          </Button>
          <div>
            <div className="flex items-center gap-3">
              <h1 className="text-2xl font-bold">{experiment.name}</h1>
              <ExperimentStatusBadge status={experiment.status} />
              {significantResult && (
                <Badge variant="default" className="bg-green-600">
                  <CheckCircle2 className="h-3 w-3 mr-1" />
                  Significant
                </Badge>
              )}
            </div>
            <p className="text-muted-foreground mt-1">
              {experiment.experimentType.replace('_', ' ')} - Running for {runtime} days
            </p>
          </div>
        </div>

        <div className="flex items-center gap-2">
          {experiment.status === 'DRAFT' && (
            <Button onClick={() => startExperiment.mutate(experimentId)}>
              <Play className="h-4 w-4 mr-2" />
              Start
            </Button>
          )}
          {experiment.status === 'RUNNING' && (
            <>
              <Button variant="outline" onClick={() => pauseExperiment.mutate(experimentId)}>
                <Pause className="h-4 w-4 mr-2" />
                Pause
              </Button>
              <Button variant="outline" onClick={() => stopExperiment.mutate(experimentId)}>
                <Square className="h-4 w-4 mr-2" />
                Stop
              </Button>
              {significantResult && (
                <Button onClick={() => {
                  setSelectedWinnerId(significantResult.variantId);
                  setShowWinnerDialog(true);
                }}>
                  <Trophy className="h-4 w-4 mr-2" />
                  Declare Winner
                </Button>
              )}
            </>
          )}
          {experiment.status === 'PAUSED' && (
            <Button onClick={() => resumeExperiment.mutate(experimentId)}>
              <Play className="h-4 w-4 mr-2" />
              Resume
            </Button>
          )}

          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="outline" size="icon">
                <MoreVertical className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem onClick={() => router.push(`/cro/experiments/${experimentId}/edit`)}>
                <Edit className="h-4 w-4 mr-2" />
                Edit
              </DropdownMenuItem>
              <DropdownMenuItem>
                <Copy className="h-4 w-4 mr-2" />
                Duplicate
              </DropdownMenuItem>
              <DropdownMenuItem>
                <Download className="h-4 w-4 mr-2" />
                Export Results
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              <DropdownMenuItem
                className="text-destructive"
                onClick={() => setShowDeleteDialog(true)}
              >
                <Trash2 className="h-4 w-4 mr-2" />
                Delete
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </div>

      {/* Key Metrics */}
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        <MetricCard
          title="Total Visitors"
          value={formatNumber((control?.visitors || 0) + (treatment?.visitors || 0))}
          subtitle={`${formatNumber(control?.visitors || 0)} control, ${formatNumber(treatment?.visitors || 0)} treatment`}
          icon={Users}
        />
        <MetricCard
          title="Conversion Rate"
          value={`${((treatment?.conversionRate || 0) * 100).toFixed(2)}%`}
          subtitle={`vs ${((control?.conversionRate || 0) * 100).toFixed(2)}% control`}
          icon={Target}
          trend={significantResult ? 'positive' : undefined}
        />
        <MetricCard
          title="Uplift"
          value={significantResult ? `+${significantResult.uplift?.toFixed(1)}%` : '--'}
          subtitle={significantResult ? `${significantResult.confidence?.toFixed(1)}% confidence` : 'Not yet significant'}
          icon={TrendingUp}
          trend={significantResult?.uplift && significantResult.uplift > 0 ? 'positive' : undefined}
        />
        <MetricCard
          title="Runtime"
          value={`${runtime} days`}
          subtitle={experiment.startedAt ? `Started ${formatDate(experiment.startedAt)}` : 'Not started'}
          icon={Clock}
        />
      </div>

      {/* Significance Alert */}
      {significantResult && (
        <Alert className="border-green-500/50 bg-green-50 dark:bg-green-950/20">
          <CheckCircle2 className="h-4 w-4 text-green-600" />
          <AlertDescription className="text-green-700 dark:text-green-400">
            <strong>{significantResult.variantName}</strong> is the winner with{' '}
            <strong>{significantResult.confidence?.toFixed(1)}%</strong> confidence.
            It has a <strong>{significantResult.uplift?.toFixed(1)}%</strong> uplift over control.
            Consider declaring it as the winner.
          </AlertDescription>
        </Alert>
      )}

      {/* Results Tabs */}
      <Tabs defaultValue="overview">
        <TabsList>
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="variants">Variants</TabsTrigger>
          <TabsTrigger value="timeline">Timeline</TabsTrigger>
          <TabsTrigger value="details">Details</TabsTrigger>
        </TabsList>

        {/* Overview Tab */}
        <TabsContent value="overview" className="space-y-6">
          {/* Variant Comparison Cards */}
          <div className="grid gap-4 lg:grid-cols-2">
            {results?.map((result) => (
              <VariantResultCard
                key={result.id}
                result={result}
                isWinner={result.isWinner}
                onDeclareWinner={() => {
                  setSelectedWinnerId(result.variantId);
                  setShowWinnerDialog(true);
                }}
              />
            ))}
          </div>

          {/* Conversion Chart */}
          <Card>
            <CardHeader>
              <CardTitle>Conversion Trend</CardTitle>
              <CardDescription>Daily conversions over time</CardDescription>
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
                      dataKey="controlConversions"
                      name="Control"
                      stroke="hsl(var(--muted-foreground))"
                      fill="hsl(var(--muted))"
                      fillOpacity={0.5}
                    />
                    <Area
                      type="monotone"
                      dataKey="variationConversions"
                      name="Variation"
                      stroke="hsl(var(--primary))"
                      fill="hsl(var(--primary))"
                      fillOpacity={0.3}
                    />
                  </AreaChart>
                </ResponsiveContainer>
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        {/* Variants Tab */}
        <TabsContent value="variants" className="space-y-6">
          <div className="grid gap-4">
            {experiment.variants?.map((variant) => (
              <VariantDetailCard key={variant.id} variant={variant} />
            ))}
          </div>
        </TabsContent>

        {/* Timeline Tab */}
        <TabsContent value="timeline" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Visitors Over Time</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="h-[300px]">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={SEED_DAILY_DATA}>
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
                    <Bar dataKey="control" name="Control" fill="hsl(var(--muted-foreground))" />
                    <Bar dataKey="variation" name="Variation" fill="hsl(var(--primary))" />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        {/* Details Tab */}
        <TabsContent value="details" className="space-y-6">
          <div className="grid gap-6 lg:grid-cols-2">
            <Card>
              <CardHeader>
                <CardTitle>Experiment Configuration</CardTitle>
              </CardHeader>
              <CardContent className="space-y-4">
                <DetailRow label="Type" value={experiment.experimentType.replace('_', ' ')} />
                <DetailRow label="Traffic Allocation" value={`${experiment.trafficPercentage}%`} />
                <DetailRow label="Primary Goal" value={experiment.primaryGoal || 'Not set'} />
                <DetailRow
                  label="Target URLs"
                  value={
                    <div className="flex flex-wrap gap-1">
                      {experiment.targetUrls?.map((url, i) => (
                        <Badge key={i} variant="secondary" className="text-xs">
                          {url}
                        </Badge>
                      ))}
                    </div>
                  }
                />
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CardTitle>Hypothesis</CardTitle>
              </CardHeader>
              <CardContent>
                <p className="text-muted-foreground">
                  {experiment.hypothesis || 'No hypothesis defined'}
                </p>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CardTitle>Statistical Details</CardTitle>
              </CardHeader>
              <CardContent className="space-y-4">
                {results?.filter(r => !r.isControl).map((result) => (
                  <div key={result.id} className="space-y-2">
                    <h4 className="font-medium">{result.variantName}</h4>
                    <div className="grid grid-cols-2 gap-2 text-sm">
                      <DetailRow label="Chi-Squared" value={result.chiSquared?.toFixed(4) || '--'} />
                      <DetailRow label="P-Value" value={result.pValue?.toFixed(6) || '--'} />
                      <DetailRow label="Confidence" value={`${result.confidence?.toFixed(2)}%` || '--'} />
                      <DetailRow label="Significant" value={result.isSignificant ? 'Yes' : 'No'} />
                    </div>
                  </div>
                ))}
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CardTitle>Timeline</CardTitle>
              </CardHeader>
              <CardContent className="space-y-4">
                <DetailRow label="Created" value={formatDate(experiment.createdAt)} />
                <DetailRow label="Started" value={experiment.startedAt ? formatDate(experiment.startedAt) : 'Not started'} />
                <DetailRow label="Last Updated" value={formatDate(experiment.updatedAt)} />
                {experiment.endedAt && (
                  <DetailRow label="Ended" value={formatDate(experiment.endedAt)} />
                )}
              </CardContent>
            </Card>
          </div>
        </TabsContent>
      </Tabs>

      {/* Declare Winner Dialog */}
      <Dialog open={showWinnerDialog} onOpenChange={setShowWinnerDialog}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Declare Winner</DialogTitle>
            <DialogDescription>
              Are you sure you want to declare this variant as the winner? This will end the experiment.
            </DialogDescription>
          </DialogHeader>
          {selectedWinnerId && (
            <div className="py-4">
              <p className="font-medium">
                Selected Winner: {results?.find(r => r.variantId === selectedWinnerId)?.variantName}
              </p>
              <p className="text-sm text-muted-foreground mt-1">
                This action cannot be undone. The experiment will be marked as completed.
              </p>
            </div>
          )}
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowWinnerDialog(false)}>
              Cancel
            </Button>
            <Button onClick={handleDeclareWinner} disabled={declareWinner.isPending}>
              {declareWinner.isPending ? 'Declaring...' : 'Confirm Winner'}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Delete Dialog */}
      <Dialog open={showDeleteDialog} onOpenChange={setShowDeleteDialog}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Delete Experiment</DialogTitle>
            <DialogDescription>
              Are you sure you want to delete this experiment? This action cannot be undone.
            </DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowDeleteDialog(false)}>
              Cancel
            </Button>
            <Button
              variant="destructive"
              onClick={handleDelete}
              disabled={deleteExperiment.isPending}
            >
              {deleteExperiment.isPending ? 'Deleting...' : 'Delete'}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}

// ============================================
// Sub-components
// ============================================

function ExperimentStatusBadge({ status }: { status: string }) {
  const variants: Record<string, { variant: 'default' | 'secondary' | 'outline'; icon?: React.ReactNode }> = {
    DRAFT: { variant: 'secondary' },
    RUNNING: { variant: 'default', icon: <Play className="h-3 w-3 mr-1" /> },
    PAUSED: { variant: 'outline', icon: <Pause className="h-3 w-3 mr-1" /> },
    COMPLETED: { variant: 'secondary', icon: <CheckCircle2 className="h-3 w-3 mr-1" /> },
    ARCHIVED: { variant: 'outline' },
  };

  const config = variants[status] || { variant: 'secondary' };

  return (
    <Badge variant={config.variant}>
      {config.icon}
      {status}
    </Badge>
  );
}

interface MetricCardProps {
  title: string;
  value: string;
  subtitle: string;
  icon: React.ComponentType<{ className?: string }>;
  trend?: 'positive' | 'negative';
}

function MetricCard({ title, value, subtitle, icon: Icon, trend }: MetricCardProps) {
  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
        <Icon className="h-4 w-4 text-muted-foreground" />
      </CardHeader>
      <CardContent>
        <div className="flex items-center gap-2">
          <span className="text-2xl font-bold">{value}</span>
          {trend === 'positive' && <TrendingUp className="h-4 w-4 text-green-500" />}
          {trend === 'negative' && <TrendingDown className="h-4 w-4 text-red-500" />}
        </div>
        <p className="text-xs text-muted-foreground mt-1">{subtitle}</p>
      </CardContent>
    </Card>
  );
}

interface VariantResultCardProps {
  result: ExperimentResult;
  isWinner: boolean;
  onDeclareWinner: () => void;
}

function VariantResultCard({ result, isWinner, onDeclareWinner }: VariantResultCardProps) {
  return (
    <Card className={cn(
      "relative overflow-hidden",
      isWinner && "border-green-500 bg-green-50/50 dark:bg-green-950/20"
    )}>
      {isWinner && (
        <div className="absolute top-0 right-0 p-2">
          <Trophy className="h-5 w-5 text-green-500" />
        </div>
      )}
      <CardHeader>
        <div className="flex items-center gap-2">
          <div className={cn(
            "h-3 w-3 rounded-full",
            result.isControl ? "bg-muted-foreground" : "bg-primary"
          )} />
          <CardTitle className="text-lg">{result.variantName}</CardTitle>
          {result.isControl && <Badge variant="outline">Control</Badge>}
          {result.isSignificant && !result.isControl && (
            <Badge className="bg-green-600">Significant</Badge>
          )}
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="grid grid-cols-3 gap-4">
          <div>
            <p className="text-sm text-muted-foreground">Visitors</p>
            <p className="text-xl font-bold">{formatNumber(result.visitors)}</p>
          </div>
          <div>
            <p className="text-sm text-muted-foreground">Conversions</p>
            <p className="text-xl font-bold">{formatNumber(result.conversions)}</p>
          </div>
          <div>
            <p className="text-sm text-muted-foreground">Rate</p>
            <p className="text-xl font-bold">{(result.conversionRate * 100).toFixed(2)}%</p>
          </div>
        </div>

        {!result.isControl && (
          <div className="pt-4 border-t">
            <div className="flex items-center justify-between">
              <div>
                <span className="text-sm text-muted-foreground">Uplift vs Control:</span>
                <span className={cn(
                  "ml-2 font-semibold",
                  (result.uplift || 0) > 0 ? "text-green-600" : "text-red-600"
                )}>
                  {(result.uplift || 0) > 0 ? '+' : ''}{result.uplift?.toFixed(1)}%
                </span>
              </div>
              <div className="text-right">
                <span className="text-sm text-muted-foreground">Confidence:</span>
                <span className="ml-2 font-semibold">{result.confidence?.toFixed(1)}%</span>
              </div>
            </div>
            <Progress value={result.confidence || 0} className="h-2 mt-2" />
            <p className="text-xs text-muted-foreground mt-1">
              {(result.confidence || 0) >= 95 ? 'Statistically significant at 95% confidence' : 'Not yet statistically significant'}
            </p>
          </div>
        )}

        {!result.isControl && result.isSignificant && (
          <Button className="w-full" onClick={onDeclareWinner}>
            <Trophy className="h-4 w-4 mr-2" />
            Declare as Winner
          </Button>
        )}
      </CardContent>
    </Card>
  );
}

interface VariantDetailCardProps {
  variant: ExperimentVariant;
}

function VariantDetailCard({ variant }: VariantDetailCardProps) {
  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <div className={cn(
              "h-3 w-3 rounded-full",
              variant.isControl ? "bg-muted-foreground" : "bg-primary"
            )} />
            <CardTitle className="text-lg">{variant.name}</CardTitle>
            {variant.isControl && <Badge variant="outline">Control</Badge>}
          </div>
          <Badge variant="secondary">{variant.trafficWeight}% traffic</Badge>
        </div>
      </CardHeader>
      <CardContent>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          <div>
            <p className="text-sm text-muted-foreground">Visitors</p>
            <p className="text-lg font-semibold">{formatNumber(variant.visitors)}</p>
          </div>
          <div>
            <p className="text-sm text-muted-foreground">Conversions</p>
            <p className="text-lg font-semibold">{formatNumber(variant.conversions)}</p>
          </div>
          <div>
            <p className="text-sm text-muted-foreground">Conversion Rate</p>
            <p className="text-lg font-semibold">{(variant.conversionRate * 100).toFixed(2)}%</p>
          </div>
          {variant.revenue !== undefined && (
            <div>
              <p className="text-sm text-muted-foreground">Revenue</p>
              <p className="text-lg font-semibold">${formatNumber(variant.revenue)}</p>
            </div>
          )}
        </div>

        {variant.changes && variant.changes.length > 0 && (
          <div className="mt-4 pt-4 border-t">
            <h4 className="text-sm font-medium mb-2">Changes</h4>
            <div className="space-y-2">
              {variant.changes.map((change, i) => (
                <div key={i} className="p-2 rounded bg-muted text-sm font-mono">
                  <span className="text-muted-foreground">{change.changeType}:</span>{' '}
                  {change.selector} = {change.value}
                </div>
              ))}
            </div>
          </div>
        )}
      </CardContent>
    </Card>
  );
}

function DetailRow({ label, value }: { label: string; value: React.ReactNode }) {
  return (
    <div className="flex items-start justify-between">
      <span className="text-sm text-muted-foreground">{label}</span>
      <span className="text-sm font-medium text-right">{value}</span>
    </div>
  );
}

function ExperimentDetailSkeleton() {
  return (
    <div className="flex-1 space-y-6 p-6">
      <div className="flex items-start gap-4">
        <Skeleton className="h-10 w-10 rounded" />
        <div className="space-y-2">
          <Skeleton className="h-8 w-64" />
          <Skeleton className="h-4 w-48" />
        </div>
      </div>
      <div className="grid gap-4 md:grid-cols-4">
        {Array(4).fill(0).map((_, i) => (
          <Skeleton key={i} className="h-32" />
        ))}
      </div>
      <div className="grid gap-4 lg:grid-cols-2">
        <Skeleton className="h-64" />
        <Skeleton className="h-64" />
      </div>
    </div>
  );
}
