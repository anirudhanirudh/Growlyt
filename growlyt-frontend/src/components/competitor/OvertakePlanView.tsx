'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Rocket,
  Target,
  Trophy,
  Flag,
  CheckCircle2,
  Circle,
  Play,
  Pause,
  RefreshCw,
  ChevronRight,
  ChevronDown,
  Calendar,
  TrendingUp,
  Users,
  FileText,
  Link,
  Zap,
  Clock,
  BarChart3,
  Loader2,
  Plus,
  ArrowRight,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import { Separator } from '@/components/ui/separator';
import { ScrollArea } from '@/components/ui/scroll-area';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from '@/components/ui/collapsible';
import {
  useOvertakePlan,
  useGenerateOvertakePlan,
  useActivateOvertakePlan,
  useUpdateOvertakePlanProgress,
  useCompetitors,
} from '@/hooks/useCompetitor';
import { cn, formatNumber } from '@/lib/utils';
import type { OvertakePlan, OvertakePlanStatus, OvertakePhase, OvertakeMilestone } from '@/types/competitor';

// ============================================
// Constants
// ============================================

const STATUS_CONFIG: Record<OvertakePlanStatus, { label: string; color: string; bgColor: string }> = {
  DRAFT: { label: 'Draft', color: 'text-gray-600', bgColor: 'bg-gray-100 dark:bg-gray-800' },
  ACTIVE: { label: 'Active', color: 'text-green-600', bgColor: 'bg-green-100 dark:bg-green-900/30' },
  PAUSED: { label: 'Paused', color: 'text-yellow-600', bgColor: 'bg-yellow-100 dark:bg-yellow-900/30' },
  COMPLETED: { label: 'Completed', color: 'text-blue-600', bgColor: 'bg-blue-100 dark:bg-blue-900/30' },
  ABANDONED: { label: 'Abandoned', color: 'text-red-600', bgColor: 'bg-red-100 dark:bg-red-900/30' },
};

// ============================================
// Component
// ============================================

export function OvertakePlanView() {
  const [selectedCompetitorId, setSelectedCompetitorId] = useState<string | null>(null);
  const [generateDialogOpen, setGenerateDialogOpen] = useState(false);
  const [expandedPhase, setExpandedPhase] = useState<number | null>(0);

  const { data: competitors, isLoading: competitorsLoading } = useCompetitors();
  const { data: plan, isLoading: planLoading } = useOvertakePlan(selectedCompetitorId || '');

  const generatePlan = useGenerateOvertakePlan();
  const activatePlan = useActivateOvertakePlan();
  const updateProgress = useUpdateOvertakePlanProgress();

  const handleGeneratePlan = async () => {
    if (!selectedCompetitorId) return;
    try {
      await generatePlan.mutateAsync(selectedCompetitorId);
      setGenerateDialogOpen(false);
    } catch {
      // Error handled by mutation
    }
  };

  const handleActivatePlan = () => {
    if (!plan?.id) return;
    activatePlan.mutate(plan.id);
  };

  const handleCompleteMilestone = () => {
    if (!plan?.id) return;
    updateProgress.mutate({
      planId: plan.id,
      data: { completeMilestone: true },
    });
  };

  const isLoading = competitorsLoading || planLoading;

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-xl font-bold flex items-center gap-2">
            <Rocket className="h-5 w-5" />
            Overtake Plan
          </h2>
          <p className="text-muted-foreground">
            Strategic plan to outrank your competitors
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Select
            value={selectedCompetitorId || ''}
            onValueChange={(v) => setSelectedCompetitorId(v)}
          >
            <SelectTrigger className="w-[200px]">
              <SelectValue placeholder="Select competitor" />
            </SelectTrigger>
            <SelectContent>
              {competitors?.content?.map((c) => (
                <SelectItem key={c.id} value={c.id}>
                  <div className="flex items-center gap-2">
                    <Avatar className="h-5 w-5">
                      <AvatarImage src={c.logoUrl} />
                      <AvatarFallback className="text-[8px]">
                        {c.name.charAt(0)}
                      </AvatarFallback>
                    </Avatar>
                    {c.name}
                  </div>
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
          {selectedCompetitorId && !plan && (
            <Button onClick={() => setGenerateDialogOpen(true)}>
              <Plus className="h-4 w-4 mr-2" />
              Generate Plan
            </Button>
          )}
        </div>
      </div>

      {/* Content */}
      {!selectedCompetitorId ? (
        <EmptyState type="select" />
      ) : isLoading ? (
        <OvertakePlanSkeleton />
      ) : !plan ? (
        <EmptyState type="generate" onGenerate={() => setGenerateDialogOpen(true)} />
      ) : (
        <div className="space-y-6">
          {/* Plan Header */}
          <Card>
            <CardContent className="py-6">
              <div className="flex items-start justify-between">
                <div className="space-y-2">
                  <div className="flex items-center gap-3">
                    <h3 className="text-lg font-semibold">{plan.title}</h3>
                    <Badge className={cn(STATUS_CONFIG[plan.status].bgColor, STATUS_CONFIG[plan.status].color)}>
                      {STATUS_CONFIG[plan.status].label}
                    </Badge>
                  </div>
                  {plan.description && (
                    <p className="text-muted-foreground max-w-2xl">{plan.description}</p>
                  )}
                  <div className="flex items-center gap-4 text-sm text-muted-foreground">
                    <span className="flex items-center gap-1">
                      <Calendar className="h-4 w-4" />
                      {plan.estimatedTimelineWeeks} weeks
                    </span>
                    <span className="flex items-center gap-1">
                      <Flag className="h-4 w-4" />
                      {plan.milestones?.length ?? 0} milestones
                    </span>
                    {plan.activatedByName && (
                      <span className="flex items-center gap-1">
                        <Users className="h-4 w-4" />
                        Activated by {plan.activatedByName}
                      </span>
                    )}
                  </div>
                </div>
                <div className="flex items-center gap-2">
                  {plan.status === 'DRAFT' && (
                    <Button onClick={handleActivatePlan} disabled={activatePlan.isPending}>
                      {activatePlan.isPending ? (
                        <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                      ) : (
                        <Play className="h-4 w-4 mr-2" />
                      )}
                      Activate Plan
                    </Button>
                  )}
                  {plan.status === 'ACTIVE' && (
                    <Button
                      onClick={handleCompleteMilestone}
                      disabled={updateProgress.isPending}
                      variant="outline"
                    >
                      {updateProgress.isPending ? (
                        <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                      ) : (
                        <CheckCircle2 className="h-4 w-4 mr-2" />
                      )}
                      Complete Milestone
                    </Button>
                  )}
                </div>
              </div>
            </CardContent>
          </Card>

          {/* Progress Overview */}
          <Card>
            <CardHeader>
              <CardTitle className="text-lg">Progress Overview</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                <div className="flex items-center justify-between">
                  <span className="text-sm text-muted-foreground">Overall Progress</span>
                  <span className="font-semibold">{plan.progressPercentage}%</span>
                </div>
                <Progress value={plan.progressPercentage} className="h-3" />
                <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mt-4">
                  <div className="text-center p-4 rounded-lg bg-muted/50">
                    <p className="text-2xl font-bold">{plan.currentMilestone}</p>
                    <p className="text-sm text-muted-foreground">Current Milestone</p>
                  </div>
                  <div className="text-center p-4 rounded-lg bg-muted/50">
                    <p className="text-2xl font-bold">{plan.milestones?.filter(m => m.completed).length ?? 0}</p>
                    <p className="text-sm text-muted-foreground">Completed</p>
                  </div>
                  <div className="text-center p-4 rounded-lg bg-muted/50">
                    <p className="text-2xl font-bold">{plan.milestones?.filter(m => !m.completed).length ?? 0}</p>
                    <p className="text-sm text-muted-foreground">Remaining</p>
                  </div>
                  <div className="text-center p-4 rounded-lg bg-muted/50">
                    <p className="text-2xl font-bold">{plan.estimatedTimelineWeeks}</p>
                    <p className="text-sm text-muted-foreground">Total Weeks</p>
                  </div>
                </div>
              </div>
            </CardContent>
          </Card>

          {/* Milestones Timeline */}
          {plan.milestones && plan.milestones.length > 0 && (
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Milestones</CardTitle>
                <CardDescription>Weekly goals to achieve</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="relative">
                  {/* Timeline line */}
                  <div className="absolute left-4 top-0 bottom-0 w-0.5 bg-border" />

                  <div className="space-y-6">
                    {plan.milestones.map((milestone, index) => (
                      <MilestoneItem
                        key={index}
                        milestone={milestone}
                        isCurrent={index === plan.currentMilestone - 1}
                        isLast={index === (plan.milestones?.length ?? 0) - 1}
                      />
                    ))}
                  </div>
                </div>
              </CardContent>
            </Card>
          )}

          {/* Action Plan Phases */}
          {plan.actionPlan && plan.actionPlan.length > 0 && (
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Action Plan</CardTitle>
                <CardDescription>Detailed steps to overtake {plan.competitorName}</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  {plan.actionPlan.map((phase) => (
                    <PhaseCard
                      key={phase.phase}
                      phase={phase}
                      isExpanded={expandedPhase === phase.phase}
                      onToggle={() => setExpandedPhase(expandedPhase === phase.phase ? null : phase.phase)}
                    />
                  ))}
                </div>
              </CardContent>
            </Card>
          )}

          {/* Target Metrics */}
          {plan.targetMetrics && Object.keys(plan.targetMetrics).length > 0 && (
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Target Metrics</CardTitle>
                <CardDescription>Goals to achieve by plan completion</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                  {Object.entries(plan.targetMetrics).map(([key, value]) => (
                    <div key={key} className="p-4 rounded-lg border">
                      <p className="text-sm text-muted-foreground capitalize">
                        {key.replace(/([A-Z])/g, ' $1').trim()}
                      </p>
                      <p className="text-xl font-bold">
                        {typeof value === 'number' ? formatNumber(value) : String(value)}
                      </p>
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>
          )}
        </div>
      )}

      {/* Generate Plan Dialog */}
      <Dialog open={generateDialogOpen} onOpenChange={setGenerateDialogOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Generate Overtake Plan</DialogTitle>
            <DialogDescription>
              AI will analyze your competitor and create a strategic plan to help you outrank them.
            </DialogDescription>
          </DialogHeader>
          <div className="py-6">
            <div className="flex items-center gap-4 p-4 rounded-lg border bg-muted/50">
              <div className="p-3 rounded-full bg-primary/10">
                <Rocket className="h-6 w-6 text-primary" />
              </div>
              <div>
                <p className="font-medium">Comprehensive Analysis</p>
                <p className="text-sm text-muted-foreground">
                  We&apos;ll analyze traffic, keywords, content, and backlinks to create a tailored strategy.
                </p>
              </div>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setGenerateDialogOpen(false)}>
              Cancel
            </Button>
            <Button onClick={handleGeneratePlan} disabled={generatePlan.isPending}>
              {generatePlan.isPending ? (
                <>
                  <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                  Generating...
                </>
              ) : (
                <>
                  <Zap className="h-4 w-4 mr-2" />
                  Generate Plan
                </>
              )}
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

interface EmptyStateProps {
  type: 'select' | 'generate';
  onGenerate?: () => void;
}

function EmptyState({ type, onGenerate }: EmptyStateProps) {
  return (
    <Card>
      <CardContent className="py-12">
        <div className="text-center">
          <div className="mx-auto w-12 h-12 rounded-full bg-primary/10 flex items-center justify-center mb-4">
            {type === 'select' ? (
              <Target className="h-6 w-6 text-primary" />
            ) : (
              <Rocket className="h-6 w-6 text-primary" />
            )}
          </div>
          <h3 className="text-lg font-semibold mb-2">
            {type === 'select'
              ? 'Select a Competitor'
              : 'No Overtake Plan Yet'}
          </h3>
          <p className="text-muted-foreground mb-4 max-w-sm mx-auto">
            {type === 'select'
              ? 'Choose a competitor to view or generate an overtake plan'
              : 'Generate an AI-powered strategy to outrank this competitor'}
          </p>
          {type === 'generate' && onGenerate && (
            <Button onClick={onGenerate}>
              <Zap className="h-4 w-4 mr-2" />
              Generate Overtake Plan
            </Button>
          )}
        </div>
      </CardContent>
    </Card>
  );
}

interface MilestoneItemProps {
  milestone: OvertakeMilestone;
  isCurrent: boolean;
  isLast: boolean;
}

function MilestoneItem({ milestone, isCurrent, isLast }: MilestoneItemProps) {
  return (
    <motion.div
      initial={{ opacity: 0, x: -20 }}
      animate={{ opacity: 1, x: 0 }}
      className="relative pl-10"
    >
      {/* Timeline dot */}
      <div
        className={cn(
          "absolute left-2 w-5 h-5 rounded-full border-2 flex items-center justify-center",
          milestone.completed
            ? "bg-green-500 border-green-500"
            : isCurrent
            ? "bg-primary border-primary animate-pulse"
            : "bg-background border-border"
        )}
      >
        {milestone.completed ? (
          <CheckCircle2 className="h-3 w-3 text-white" />
        ) : isCurrent ? (
          <Circle className="h-2 w-2 text-white fill-white" />
        ) : null}
      </div>

      {/* Content */}
      <div
        className={cn(
          "p-4 rounded-lg border transition-colors",
          milestone.completed && "bg-green-50/50 dark:bg-green-900/10 border-green-200 dark:border-green-800",
          isCurrent && "bg-primary/5 border-primary/30",
          !milestone.completed && !isCurrent && "bg-muted/30"
        )}
      >
        <div className="flex items-center justify-between mb-2">
          <div className="flex items-center gap-2">
            <Badge variant="outline" className="text-xs">
              Week {milestone.week}
            </Badge>
            {milestone.completed && (
              <Badge variant="secondary" className="text-xs bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400">
                Completed
              </Badge>
            )}
            {isCurrent && !milestone.completed && (
              <Badge className="text-xs">Current</Badge>
            )}
          </div>
        </div>
        <p className="font-medium">{milestone.goal}</p>
        {milestone.metrics && Object.keys(milestone.metrics).length > 0 && (
          <div className="mt-2 flex flex-wrap gap-2">
            {Object.entries(milestone.metrics).map(([key, value]) => (
              <span
                key={key}
                className="text-xs px-2 py-1 rounded bg-muted text-muted-foreground"
              >
                {key}: {typeof value === 'number' ? formatNumber(value) : String(value)}
              </span>
            ))}
          </div>
        )}
      </div>
    </motion.div>
  );
}

interface PhaseCardProps {
  phase: OvertakePhase;
  isExpanded: boolean;
  onToggle: () => void;
}

function PhaseCard({ phase, isExpanded, onToggle }: PhaseCardProps) {
  return (
    <Collapsible open={isExpanded} onOpenChange={onToggle}>
      <div className="border rounded-lg overflow-hidden">
        <CollapsibleTrigger asChild>
          <button className="w-full p-4 flex items-center justify-between hover:bg-muted/50 transition-colors">
            <div className="flex items-center gap-3">
              <div className="w-8 h-8 rounded-full bg-primary/10 flex items-center justify-center text-primary font-bold text-sm">
                {phase.phase}
              </div>
              <div className="text-left">
                <p className="font-medium">{phase.title}</p>
                <p className="text-sm text-muted-foreground">{phase.duration}</p>
              </div>
            </div>
            <div className="flex items-center gap-2">
              <Badge variant="outline" className="text-xs">
                {phase.actions.length} actions
              </Badge>
              <ChevronDown
                className={cn("h-4 w-4 transition-transform", isExpanded && "rotate-180")}
              />
            </div>
          </button>
        </CollapsibleTrigger>
        <CollapsibleContent>
          <motion.div
            initial={{ opacity: 0, height: 0 }}
            animate={{ opacity: 1, height: 'auto' }}
            exit={{ opacity: 0, height: 0 }}
            className="border-t"
          >
            <div className="p-4 space-y-3">
              {phase.actions.map((action, index) => (
                <div key={index} className="flex items-start gap-3">
                  <ArrowRight className="h-4 w-4 mt-0.5 text-primary shrink-0" />
                  <p className="text-sm">{action}</p>
                </div>
              ))}
            </div>
          </motion.div>
        </CollapsibleContent>
      </div>
    </Collapsible>
  );
}

function OvertakePlanSkeleton() {
  return (
    <div className="space-y-6">
      <Card>
        <CardContent className="py-6">
          <Skeleton className="h-8 w-64 mb-2" />
          <Skeleton className="h-4 w-96 mb-4" />
          <div className="flex gap-4">
            <Skeleton className="h-4 w-24" />
            <Skeleton className="h-4 w-24" />
          </div>
        </CardContent>
      </Card>
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-40" />
        </CardHeader>
        <CardContent>
          <Skeleton className="h-3 w-full mb-4" />
          <div className="grid grid-cols-4 gap-4">
            {Array(4).fill(0).map((_, i) => (
              <Skeleton key={i} className="h-20" />
            ))}
          </div>
        </CardContent>
      </Card>
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-32" />
        </CardHeader>
        <CardContent>
          <div className="space-y-4">
            {Array(3).fill(0).map((_, i) => (
              <Skeleton key={i} className="h-24" />
            ))}
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
