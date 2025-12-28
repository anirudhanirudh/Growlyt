'use client';

import { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  FlaskConical,
  MousePointer2,
  Video,
  Wand2,
  FileText,
  Lightbulb,
  TrendingUp,
  TrendingDown,
  Users,
  Clock,
  Target,
  AlertTriangle,
  Plus,
  RefreshCw,
  ChevronRight,
  Play,
  Pause,
  Star,
  Eye,
  BarChart3,
  Layers,
  Zap,
  ArrowUpRight,
  ArrowDownRight,
  CheckCircle2,
  XCircle,
  Timer,
  Percent,
} from 'lucide-react';
import { useRouter } from 'next/navigation';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { useCroStore } from '@/stores/croStore';
import { useAuthStore } from '@/stores/authStore';
import {
  useCroDashboard,
  useExperiments,
  useRunningExperiments,
  useSessionRecordings,
  useFormAnalytics,
  useCroRecommendations,
  useGenerateRecommendations,
  usePersonalizationRules,
} from '@/hooks/useCro';
import { cn, formatNumber, formatPercent, formatDuration } from '@/lib/utils';
import type { CroTab } from '@/stores/croStore';
import type {
  Experiment,
  SessionRecordingResponse,
  CroRecommendationResponse,
  FormAnalyticsResponse,
} from '@/types/cro';

// Seed data for demo
const SEED_DASHBOARD = {
  summary: {
    runningExperiments: 3,
    experimentVisitors: 12450,
    totalSessions: 8920,
    avgSessionDuration: 145,
    sessionConversionRate: 0.034,
    frustratedSessions: 234,
    activePersonalizationRules: 5,
    pendingRecommendations: 8,
    highImpactRecommendations: 3,
    formConversionRate: 0.12,
  },
  activeExperiments: [
    {
      id: '1',
      name: 'Hero CTA Button Test',
      experimentType: 'AB_TEST',
      status: 'RUNNING',
      startedAt: new Date(Date.now() - 7 * 24 * 60 * 60 * 1000).toISOString(),
      variants: [
        { id: 'v1', name: 'Control', isControl: true, visitors: 2450, conversions: 89, conversionRate: 0.036 },
        { id: 'v2', name: 'Green Button', isControl: false, visitors: 2380, conversions: 112, conversionRate: 0.047 },
      ],
    },
    {
      id: '2',
      name: 'Pricing Page Layout',
      experimentType: 'AB_TEST',
      status: 'RUNNING',
      startedAt: new Date(Date.now() - 14 * 24 * 60 * 60 * 1000).toISOString(),
      variants: [
        { id: 'v3', name: 'Control', isControl: true, visitors: 1890, conversions: 45, conversionRate: 0.024 },
        { id: 'v4', name: 'Comparison Table', isControl: false, visitors: 1920, conversions: 68, conversionRate: 0.035 },
      ],
    },
  ],
  recentSessions: [
    { id: 's1', visitorId: 'v123', durationSeconds: 245, pageCount: 8, frustrationScore: 75, converted: false, isStarred: true, deviceType: 'DESKTOP', startedAt: new Date().toISOString() },
    { id: 's2', visitorId: 'v456', durationSeconds: 180, pageCount: 5, frustrationScore: 12, converted: true, isStarred: false, deviceType: 'MOBILE', startedAt: new Date().toISOString() },
    { id: 's3', visitorId: 'v789', durationSeconds: 320, pageCount: 12, frustrationScore: 45, converted: false, isStarred: false, deviceType: 'DESKTOP', startedAt: new Date().toISOString() },
  ],
  topRecommendations: [
    { id: 'r1', title: 'Simplify checkout form', recommendationType: 'FORM', expectedImpact: 'HIGH', priority: 95, status: 'PENDING' },
    { id: 'r2', title: 'Add trust badges above CTA', recommendationType: 'TRUST', expectedImpact: 'HIGH', priority: 88, status: 'PENDING' },
    { id: 'r3', title: 'Reduce hero image size', recommendationType: 'SPEED', expectedImpact: 'MEDIUM', priority: 72, status: 'TESTING' },
  ],
  formPerformance: [
    { formId: 'contact-form', totalViews: 3420, totalSubmissions: 245, conversionRate: 0.072, abandonmentRate: 0.34 },
    { formId: 'signup-form', totalViews: 8900, totalSubmissions: 1240, conversionRate: 0.139, abandonmentRate: 0.21 },
    { formId: 'newsletter', totalViews: 12500, totalSubmissions: 890, conversionRate: 0.071, abandonmentRate: 0.45 },
  ],
};

export default function CROPage() {
  const router = useRouter();
  const { activeTab, setActiveTab, selectedWebsiteId, setSelectedWebsiteId, setExperimentBuilderOpen } = useCroStore();
  const organization = useAuthStore((s) => s.organization);
  const [isLoading, setIsLoading] = useState(true);

  // Simulate loading for demo
  useEffect(() => {
    const timer = setTimeout(() => setIsLoading(false), 800);
    return () => clearTimeout(timer);
  }, []);

  // Use seed data for now (API would replace this)
  const dashboard = SEED_DASHBOARD;
  const isFromSeedData = true;

  return (
    <div className="flex-1 space-y-6 p-6">
      {/* Seed Data Indicator */}
      {isFromSeedData && (
        <Alert variant="default" className="border-amber-500/50 bg-amber-50 dark:bg-amber-950/20">
          <AlertTriangle className="h-4 w-4 text-amber-600" />
          <AlertDescription className="text-amber-700 dark:text-amber-400">
            Showing sample data for visualization. Connect to backend for real CRO data.
          </AlertDescription>
        </Alert>
      )}

      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Conversion Optimization</h1>
          <p className="text-muted-foreground">
            A/B testing, heatmaps, session recordings, and personalization
          </p>
        </div>
        <div className="flex items-center gap-3">
          <Select value={selectedWebsiteId || 'all'} onValueChange={(v) => setSelectedWebsiteId(v === 'all' ? null : v)}>
            <SelectTrigger className="w-[200px]">
              <SelectValue placeholder="Select website" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="all">All Websites</SelectItem>
              <SelectItem value="website-1">example.com</SelectItem>
              <SelectItem value="website-2">shop.example.com</SelectItem>
            </SelectContent>
          </Select>
          <Button onClick={() => setExperimentBuilderOpen(true)}>
            <Plus className="h-4 w-4 mr-2" />
            New Experiment
          </Button>
        </div>
      </div>

      {/* Summary Stats */}
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-5">
        <StatsCard
          title="Running Experiments"
          value={dashboard.summary.runningExperiments}
          icon={FlaskConical}
          loading={isLoading}
          onClick={() => setActiveTab('experiments')}
        />
        <StatsCard
          title="Total Sessions"
          value={dashboard.summary.totalSessions}
          subtitle={`${formatDuration(dashboard.summary.avgSessionDuration)} avg`}
          icon={Video}
          loading={isLoading}
          onClick={() => setActiveTab('sessions')}
        />
        <StatsCard
          title="Session Conversion"
          value={`${(dashboard.summary.sessionConversionRate * 100).toFixed(1)}%`}
          icon={Target}
          loading={isLoading}
          trend="positive"
        />
        <StatsCard
          title="Frustrated Sessions"
          value={dashboard.summary.frustratedSessions}
          icon={AlertTriangle}
          loading={isLoading}
          highlight={dashboard.summary.frustratedSessions > 100}
          onClick={() => router.push('/cro/sessions?frustrated=true')}
        />
        <StatsCard
          title="Pending Actions"
          value={dashboard.summary.pendingRecommendations}
          subtitle={`${dashboard.summary.highImpactRecommendations} high impact`}
          icon={Lightbulb}
          loading={isLoading}
          onClick={() => setActiveTab('recommendations')}
        />
      </div>

      {/* Main Tabs */}
      <Tabs value={activeTab} onValueChange={(v) => setActiveTab(v as CroTab)}>
        <TabsList className="grid w-full max-w-4xl grid-cols-7">
          <TabsTrigger value="overview" className="flex items-center gap-2">
            <BarChart3 className="h-4 w-4" />
            <span className="hidden sm:inline">Overview</span>
          </TabsTrigger>
          <TabsTrigger value="experiments" className="flex items-center gap-2">
            <FlaskConical className="h-4 w-4" />
            <span className="hidden sm:inline">Experiments</span>
          </TabsTrigger>
          <TabsTrigger value="heatmaps" className="flex items-center gap-2">
            <MousePointer2 className="h-4 w-4" />
            <span className="hidden sm:inline">Heatmaps</span>
          </TabsTrigger>
          <TabsTrigger value="sessions" className="flex items-center gap-2">
            <Video className="h-4 w-4" />
            <span className="hidden sm:inline">Sessions</span>
          </TabsTrigger>
          <TabsTrigger value="personalization" className="flex items-center gap-2">
            <Wand2 className="h-4 w-4" />
            <span className="hidden sm:inline">Personalize</span>
          </TabsTrigger>
          <TabsTrigger value="forms" className="flex items-center gap-2">
            <FileText className="h-4 w-4" />
            <span className="hidden sm:inline">Forms</span>
          </TabsTrigger>
          <TabsTrigger value="recommendations" className="flex items-center gap-2 relative">
            <Lightbulb className="h-4 w-4" />
            <span className="hidden sm:inline">Actions</span>
            {dashboard.summary.highImpactRecommendations > 0 && (
              <span className="absolute -top-1 -right-1 h-4 w-4 rounded-full bg-primary text-[10px] text-primary-foreground flex items-center justify-center">
                {dashboard.summary.highImpactRecommendations}
              </span>
            )}
          </TabsTrigger>
        </TabsList>

        {/* Overview Tab */}
        <TabsContent value="overview" className="space-y-6">
          <div className="grid gap-6 lg:grid-cols-2">
            {/* Active Experiments */}
            <Card>
              <CardHeader className="flex flex-row items-center justify-between">
                <div>
                  <CardTitle className="text-lg">Active Experiments</CardTitle>
                  <CardDescription>Currently running A/B tests</CardDescription>
                </div>
                <Button variant="ghost" size="sm" onClick={() => setActiveTab('experiments')}>
                  View All
                  <ChevronRight className="h-4 w-4 ml-1" />
                </Button>
              </CardHeader>
              <CardContent className="space-y-4">
                {isLoading ? (
                  Array(2).fill(0).map((_, i) => (
                    <Skeleton key={i} className="h-24 w-full" />
                  ))
                ) : dashboard.activeExperiments.length === 0 ? (
                  <EmptyState
                    icon={FlaskConical}
                    title="No active experiments"
                    description="Start an A/B test to optimize your conversions"
                    action={
                      <Button size="sm" onClick={() => setExperimentBuilderOpen(true)}>
                        <Plus className="h-4 w-4 mr-2" />
                        Create Experiment
                      </Button>
                    }
                  />
                ) : (
                  <AnimatePresence>
                    {dashboard.activeExperiments.map((experiment, index) => (
                      <motion.div
                        key={experiment.id}
                        initial={{ opacity: 0, y: 10 }}
                        animate={{ opacity: 1, y: 0 }}
                        transition={{ delay: index * 0.1 }}
                      >
                        <ExperimentCard
                          experiment={experiment as any}
                          onClick={() => router.push(`/cro/experiments/${experiment.id}`)}
                        />
                      </motion.div>
                    ))}
                  </AnimatePresence>
                )}
              </CardContent>
            </Card>

            {/* Top Recommendations */}
            <Card>
              <CardHeader className="flex flex-row items-center justify-between">
                <div>
                  <CardTitle className="text-lg">Recommended Actions</CardTitle>
                  <CardDescription>AI-powered optimization suggestions</CardDescription>
                </div>
                <Button variant="ghost" size="sm" onClick={() => setActiveTab('recommendations')}>
                  View All
                  <ChevronRight className="h-4 w-4 ml-1" />
                </Button>
              </CardHeader>
              <CardContent className="space-y-3">
                {isLoading ? (
                  Array(3).fill(0).map((_, i) => (
                    <Skeleton key={i} className="h-16 w-full" />
                  ))
                ) : dashboard.topRecommendations.length === 0 ? (
                  <EmptyState
                    icon={Lightbulb}
                    title="No recommendations yet"
                    description="Gather more data to generate optimization suggestions"
                  />
                ) : (
                  dashboard.topRecommendations.map((rec: any) => (
                    <RecommendationCard
                      key={rec.id}
                      recommendation={rec}
                      onClick={() => router.push('/cro/recommendations')}
                    />
                  ))
                )}
              </CardContent>
            </Card>
          </div>

          {/* Sessions and Forms Row */}
          <div className="grid gap-6 lg:grid-cols-2">
            {/* Recent Sessions */}
            <Card>
              <CardHeader className="flex flex-row items-center justify-between">
                <div>
                  <CardTitle className="text-lg">Highlighted Sessions</CardTitle>
                  <CardDescription>Starred and frustrated user sessions</CardDescription>
                </div>
                <Button variant="ghost" size="sm" onClick={() => setActiveTab('sessions')}>
                  View All
                  <ChevronRight className="h-4 w-4 ml-1" />
                </Button>
              </CardHeader>
              <CardContent>
                {isLoading ? (
                  <div className="space-y-3">
                    {Array(3).fill(0).map((_, i) => (
                      <Skeleton key={i} className="h-14 w-full" />
                    ))}
                  </div>
                ) : dashboard.recentSessions.length === 0 ? (
                  <EmptyState
                    icon={Video}
                    title="No sessions recorded"
                    description="Install the tracking script to record user sessions"
                  />
                ) : (
                  <div className="space-y-2">
                    {dashboard.recentSessions.map((session: any) => (
                      <SessionCard
                        key={session.id}
                        session={session}
                        onClick={() => router.push(`/cro/sessions/${session.id}`)}
                      />
                    ))}
                  </div>
                )}
              </CardContent>
            </Card>

            {/* Form Performance */}
            <Card>
              <CardHeader className="flex flex-row items-center justify-between">
                <div>
                  <CardTitle className="text-lg">Form Performance</CardTitle>
                  <CardDescription>Conversion rates by form</CardDescription>
                </div>
                <Button variant="ghost" size="sm" onClick={() => setActiveTab('forms')}>
                  View All
                  <ChevronRight className="h-4 w-4 ml-1" />
                </Button>
              </CardHeader>
              <CardContent>
                {isLoading ? (
                  <div className="space-y-3">
                    {Array(3).fill(0).map((_, i) => (
                      <Skeleton key={i} className="h-14 w-full" />
                    ))}
                  </div>
                ) : dashboard.formPerformance.length === 0 ? (
                  <EmptyState
                    icon={FileText}
                    title="No form data"
                    description="Track your forms to see performance metrics"
                  />
                ) : (
                  <div className="space-y-3">
                    {dashboard.formPerformance.map((form: any) => (
                      <FormCard key={form.formId} form={form} />
                    ))}
                  </div>
                )}
              </CardContent>
            </Card>
          </div>

          {/* Quick Actions Grid */}
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
            <QuickActionCard
              icon={FlaskConical}
              title="Create A/B Test"
              description="Test variations of your pages"
              onClick={() => setExperimentBuilderOpen(true)}
            />
            <QuickActionCard
              icon={MousePointer2}
              title="View Heatmaps"
              description="See where users click and scroll"
              onClick={() => setActiveTab('heatmaps')}
            />
            <QuickActionCard
              icon={Video}
              title="Watch Sessions"
              description="Replay user interactions"
              onClick={() => setActiveTab('sessions')}
            />
            <QuickActionCard
              icon={Wand2}
              title="Personalize Content"
              description="Show targeted content to segments"
              onClick={() => setActiveTab('personalization')}
            />
          </div>
        </TabsContent>

        {/* Experiments Tab */}
        <TabsContent value="experiments">
          <ExperimentsTab />
        </TabsContent>

        {/* Heatmaps Tab */}
        <TabsContent value="heatmaps">
          <HeatmapsTab />
        </TabsContent>

        {/* Sessions Tab */}
        <TabsContent value="sessions">
          <SessionsTab />
        </TabsContent>

        {/* Personalization Tab */}
        <TabsContent value="personalization">
          <PersonalizationTab />
        </TabsContent>

        {/* Forms Tab */}
        <TabsContent value="forms">
          <FormsTab />
        </TabsContent>

        {/* Recommendations Tab */}
        <TabsContent value="recommendations">
          <RecommendationsTab />
        </TabsContent>
      </Tabs>
    </div>
  );
}

// ============================================
// Sub-components
// ============================================

interface StatsCardProps {
  title: string;
  value: string | number;
  subtitle?: string;
  icon: React.ComponentType<{ className?: string }>;
  loading?: boolean;
  trend?: 'positive' | 'negative';
  onClick?: () => void;
  highlight?: boolean;
}

function StatsCard({ title, value, subtitle, icon: Icon, loading, trend, onClick, highlight }: StatsCardProps) {
  return (
    <Card
      className={cn(
        "transition-all",
        onClick && "cursor-pointer hover:border-primary/50",
        highlight && "border-amber-500/50 bg-amber-50/50 dark:bg-amber-950/10"
      )}
      onClick={onClick}
    >
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
        <Icon className={cn("h-4 w-4 text-muted-foreground", highlight && "text-amber-500")} />
      </CardHeader>
      <CardContent>
        {loading ? (
          <Skeleton className="h-8 w-24" />
        ) : (
          <>
            <div className="flex items-center gap-2">
              <span className="text-2xl font-bold">{typeof value === 'number' ? formatNumber(value) : value}</span>
              {trend && (
                trend === 'positive' ? (
                  <ArrowUpRight className="h-4 w-4 text-green-500" />
                ) : (
                  <ArrowDownRight className="h-4 w-4 text-red-500" />
                )
              )}
            </div>
            {subtitle && (
              <p className="text-xs text-muted-foreground mt-1">{subtitle}</p>
            )}
          </>
        )}
      </CardContent>
    </Card>
  );
}

interface ExperimentCardProps {
  experiment: Experiment;
  onClick: () => void;
}

function ExperimentCard({ experiment, onClick }: ExperimentCardProps) {
  const control = experiment.variants?.find(v => v.isControl);
  const treatment = experiment.variants?.find(v => !v.isControl);

  const uplift = control && treatment && control.conversionRate > 0
    ? ((treatment.conversionRate - control.conversionRate) / control.conversionRate) * 100
    : 0;

  return (
    <div
      className="p-4 rounded-lg border bg-card hover:bg-accent/50 transition-colors cursor-pointer"
      onClick={onClick}
    >
      <div className="flex items-start justify-between mb-3">
        <div>
          <h4 className="font-medium">{experiment.name}</h4>
          <div className="flex items-center gap-2 mt-1">
            <Badge variant={experiment.status === 'RUNNING' ? 'default' : 'secondary'} className="text-xs">
              {experiment.status === 'RUNNING' && <Play className="h-3 w-3 mr-1" />}
              {experiment.status}
            </Badge>
            <span className="text-xs text-muted-foreground">
              {experiment.experimentType.replace('_', ' ')}
            </span>
          </div>
        </div>
        <div className={cn(
          "flex items-center gap-1 text-sm font-semibold",
          uplift > 0 ? "text-green-600" : uplift < 0 ? "text-red-600" : "text-muted-foreground"
        )}>
          {uplift > 0 ? <ArrowUpRight className="h-4 w-4" /> : uplift < 0 ? <ArrowDownRight className="h-4 w-4" /> : null}
          {uplift !== 0 ? `${uplift > 0 ? '+' : ''}${uplift.toFixed(1)}%` : '--'}
        </div>
      </div>

      {/* Variant comparison */}
      {control && treatment && (
        <div className="grid grid-cols-2 gap-4">
          <div className="space-y-1">
            <div className="flex items-center gap-2">
              <div className="h-2 w-2 rounded-full bg-muted-foreground" />
              <span className="text-xs text-muted-foreground">{control.name}</span>
            </div>
            <div className="flex items-baseline gap-1">
              <span className="text-lg font-semibold">{(control.conversionRate * 100).toFixed(2)}%</span>
              <span className="text-xs text-muted-foreground">({formatNumber(control.visitors)} vis)</span>
            </div>
          </div>
          <div className="space-y-1">
            <div className="flex items-center gap-2">
              <div className="h-2 w-2 rounded-full bg-primary" />
              <span className="text-xs text-muted-foreground">{treatment.name}</span>
            </div>
            <div className="flex items-baseline gap-1">
              <span className="text-lg font-semibold">{(treatment.conversionRate * 100).toFixed(2)}%</span>
              <span className="text-xs text-muted-foreground">({formatNumber(treatment.visitors)} vis)</span>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

interface RecommendationCardProps {
  recommendation: CroRecommendationResponse;
  onClick: () => void;
}

function RecommendationCard({ recommendation, onClick }: RecommendationCardProps) {
  const typeColors: Record<string, string> = {
    FORM: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400',
    TRUST: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
    SPEED: 'bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-400',
    CTA: 'bg-orange-100 text-orange-700 dark:bg-orange-900/30 dark:text-orange-400',
    LAYOUT: 'bg-pink-100 text-pink-700 dark:bg-pink-900/30 dark:text-pink-400',
  };

  return (
    <div
      className="p-3 rounded-lg border bg-card hover:bg-accent/50 transition-colors cursor-pointer"
      onClick={onClick}
    >
      <div className="flex items-start gap-3">
        <div className={cn("p-2 rounded-lg", typeColors[recommendation.recommendationType] || 'bg-gray-100')}>
          <Lightbulb className="h-4 w-4" />
        </div>
        <div className="flex-1 min-w-0">
          <p className="font-medium truncate">{recommendation.title}</p>
          <div className="flex items-center gap-2 mt-1">
            <Badge variant="outline" className="text-xs">
              {recommendation.recommendationType}
            </Badge>
            <Badge
              variant={recommendation.expectedImpact === 'HIGH' ? 'default' : 'secondary'}
              className="text-xs"
            >
              {recommendation.expectedImpact} Impact
            </Badge>
            {recommendation.status === 'TESTING' && (
              <Badge variant="outline" className="text-xs bg-amber-50 border-amber-200 text-amber-700">
                Testing
              </Badge>
            )}
          </div>
        </div>
        <div className="text-right">
          <span className="text-lg font-bold text-primary">{recommendation.priority}</span>
          <p className="text-xs text-muted-foreground">score</p>
        </div>
      </div>
    </div>
  );
}

interface SessionCardProps {
  session: SessionRecordingResponse;
  onClick: () => void;
}

function SessionCard({ session, onClick }: SessionCardProps) {
  return (
    <div
      className="flex items-center gap-4 p-3 rounded-lg border bg-card hover:bg-accent/50 transition-colors cursor-pointer"
      onClick={onClick}
    >
      <div className="flex items-center gap-2">
        {session.isStarred && <Star className="h-4 w-4 text-yellow-500 fill-yellow-500" />}
        {session.converted && <CheckCircle2 className="h-4 w-4 text-green-500" />}
        {session.frustrationScore >= 50 && <AlertTriangle className="h-4 w-4 text-amber-500" />}
      </div>
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2">
          <span className="font-mono text-sm">{session.visitorId.substring(0, 8)}...</span>
          <Badge variant="outline" className="text-xs">{session.deviceType}</Badge>
        </div>
        <div className="flex items-center gap-3 text-xs text-muted-foreground mt-1">
          <span className="flex items-center gap-1">
            <Timer className="h-3 w-3" />
            {formatDuration(session.durationSeconds || 0)}
          </span>
          <span className="flex items-center gap-1">
            <Layers className="h-3 w-3" />
            {session.pageCount} pages
          </span>
        </div>
      </div>
      <div className="text-right">
        <div className={cn(
          "text-sm font-semibold",
          session.frustrationScore >= 70 ? "text-red-500" :
          session.frustrationScore >= 40 ? "text-amber-500" : "text-green-500"
        )}>
          {session.frustrationScore}
        </div>
        <p className="text-xs text-muted-foreground">frustration</p>
      </div>
    </div>
  );
}

interface FormCardProps {
  form: {
    formId: string;
    totalViews: number;
    totalSubmissions: number;
    conversionRate: number;
    abandonmentRate: number;
  };
}

function FormCard({ form }: FormCardProps) {
  return (
    <div className="p-3 rounded-lg border bg-card">
      <div className="flex items-center justify-between mb-2">
        <span className="font-medium truncate">{form.formId}</span>
        <span className="text-sm font-semibold text-primary">
          {(form.conversionRate * 100).toFixed(1)}%
        </span>
      </div>
      <div className="flex items-center gap-4 text-xs text-muted-foreground">
        <span>{formatNumber(form.totalViews)} views</span>
        <span>{formatNumber(form.totalSubmissions)} submits</span>
        <span className={cn(
          form.abandonmentRate > 0.3 ? "text-amber-500" : ""
        )}>
          {(form.abandonmentRate * 100).toFixed(0)}% abandon
        </span>
      </div>
      <Progress
        value={form.conversionRate * 100}
        className="h-1.5 mt-2"
      />
    </div>
  );
}

interface QuickActionCardProps {
  icon: React.ComponentType<{ className?: string }>;
  title: string;
  description: string;
  onClick: () => void;
}

function QuickActionCard({ icon: Icon, title, description, onClick }: QuickActionCardProps) {
  return (
    <Card
      className="cursor-pointer hover:border-primary/50 transition-all group"
      onClick={onClick}
    >
      <CardContent className="pt-6">
        <div className="flex items-start gap-4">
          <div className="p-3 rounded-lg bg-primary/10 text-primary group-hover:bg-primary group-hover:text-primary-foreground transition-colors">
            <Icon className="h-5 w-5" />
          </div>
          <div>
            <h4 className="font-medium">{title}</h4>
            <p className="text-sm text-muted-foreground mt-1">{description}</p>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

interface EmptyStateProps {
  icon: React.ComponentType<{ className?: string }>;
  title: string;
  description: string;
  action?: React.ReactNode;
}

function EmptyState({ icon: Icon, title, description, action }: EmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center py-8 text-center">
      <div className="p-3 rounded-full bg-muted mb-3">
        <Icon className="h-6 w-6 text-muted-foreground" />
      </div>
      <h4 className="font-medium">{title}</h4>
      <p className="text-sm text-muted-foreground mt-1 mb-4">{description}</p>
      {action}
    </div>
  );
}

// ============================================
// Tab Components (Placeholder implementations)
// ============================================

function ExperimentsTab() {
  const router = useRouter();
  const { setExperimentBuilderOpen } = useCroStore();

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between">
        <div>
          <CardTitle>A/B Testing Experiments</CardTitle>
          <CardDescription>Create and manage conversion experiments</CardDescription>
        </div>
        <Button onClick={() => setExperimentBuilderOpen(true)}>
          <Plus className="h-4 w-4 mr-2" />
          New Experiment
        </Button>
      </CardHeader>
      <CardContent>
        <div className="text-center py-12">
          <FlaskConical className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
          <h3 className="text-lg font-medium">Experiment Management</h3>
          <p className="text-muted-foreground mt-2">
            Create A/B tests, multivariate tests, and split URL experiments.
          </p>
          <Button className="mt-4" onClick={() => router.push('/cro/experiments/new')}>
            Create Your First Experiment
          </Button>
        </div>
      </CardContent>
    </Card>
  );
}

function HeatmapsTab() {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Heatmaps</CardTitle>
        <CardDescription>Visualize user interactions on your pages</CardDescription>
      </CardHeader>
      <CardContent>
        <div className="text-center py-12">
          <MousePointer2 className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
          <h3 className="text-lg font-medium">Heatmap Viewer</h3>
          <p className="text-muted-foreground mt-2">
            See where users click, scroll, and focus their attention.
          </p>
          <div className="flex items-center justify-center gap-4 mt-4">
            <Button variant="outline">Click Maps</Button>
            <Button variant="outline">Scroll Maps</Button>
            <Button variant="outline">Attention Maps</Button>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

function SessionsTab() {
  const router = useRouter();

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between">
        <div>
          <CardTitle>Session Recordings</CardTitle>
          <CardDescription>Watch replays of user interactions</CardDescription>
        </div>
        <div className="flex items-center gap-2">
          <Button variant="outline" size="sm">
            <Star className="h-4 w-4 mr-2" />
            Starred
          </Button>
          <Button variant="outline" size="sm">
            <AlertTriangle className="h-4 w-4 mr-2" />
            Frustrated
          </Button>
        </div>
      </CardHeader>
      <CardContent>
        <div className="text-center py-12">
          <Video className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
          <h3 className="text-lg font-medium">Session Recordings</h3>
          <p className="text-muted-foreground mt-2">
            Replay user sessions to understand behavior and identify issues.
          </p>
          <div className="flex items-center justify-center gap-4 mt-4">
            <Button variant="outline">All Sessions</Button>
            <Button variant="outline">High Frustration</Button>
            <Button variant="outline">Converted</Button>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

function PersonalizationTab() {
  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between">
        <div>
          <CardTitle>Personalization Rules</CardTitle>
          <CardDescription>Customize content for different visitor segments</CardDescription>
        </div>
        <Button>
          <Plus className="h-4 w-4 mr-2" />
          New Rule
        </Button>
      </CardHeader>
      <CardContent>
        <div className="text-center py-12">
          <Wand2 className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
          <h3 className="text-lg font-medium">Personalization Engine</h3>
          <p className="text-muted-foreground mt-2">
            Show targeted content based on visitor behavior, location, device, and more.
          </p>
          <Button className="mt-4">Create Your First Rule</Button>
        </div>
      </CardContent>
    </Card>
  );
}

function FormsTab() {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Form Analytics</CardTitle>
        <CardDescription>Track form performance and identify drop-off points</CardDescription>
      </CardHeader>
      <CardContent>
        <div className="text-center py-12">
          <FileText className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
          <h3 className="text-lg font-medium">Form Analytics</h3>
          <p className="text-muted-foreground mt-2">
            Analyze form completion rates, field-level metrics, and abandonment patterns.
          </p>
          <div className="flex items-center justify-center gap-4 mt-4">
            <Button variant="outline">All Forms</Button>
            <Button variant="outline">Drop-off Analysis</Button>
            <Button variant="outline">Field Metrics</Button>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

function RecommendationsTab() {
  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between">
        <div>
          <CardTitle>CRO Recommendations</CardTitle>
          <CardDescription>AI-powered suggestions to improve conversions</CardDescription>
        </div>
        <Button variant="outline">
          <RefreshCw className="h-4 w-4 mr-2" />
          Generate New
        </Button>
      </CardHeader>
      <CardContent>
        <div className="text-center py-12">
          <Lightbulb className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
          <h3 className="text-lg font-medium">Smart Recommendations</h3>
          <p className="text-muted-foreground mt-2">
            Get actionable suggestions based on session recordings, form analytics, and heatmap data.
          </p>
          <Button className="mt-4">Generate Recommendations</Button>
        </div>
      </CardContent>
    </Card>
  );
}
