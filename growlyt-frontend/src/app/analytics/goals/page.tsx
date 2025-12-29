'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import {
  ArrowLeft,
  Plus,
  Target,
  TrendingUp,
  TrendingDown,
  Pause,
  Play,
  Trash2,
  Edit2,
  Calendar,
  CheckCircle2,
  AlertTriangle,
  Clock,
  BarChart3,
  ChevronRight,
  Filter,
} from 'lucide-react';
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from 'recharts';
import { format, differenceInDays } from 'date-fns';

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import { Skeleton } from '@/components/ui/skeleton';
import { Separator } from '@/components/ui/separator';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';

import {
  useGoals,
  useActiveGoals,
  useAtRiskGoals,
  useCreateGoal,
  useDeleteGoal,
  usePauseGoal,
  useResumeGoal,
} from '@/hooks/useAnalytics';
import type { Goal, GoalRequest, GoalType, GoalStatus } from '@/types/analytics';

const GOAL_TYPES: { value: GoalType; label: string; icon: React.ElementType }[] = [
  { value: 'TRAFFIC', label: 'Traffic', icon: BarChart3 },
  { value: 'KEYWORDS', label: 'Keyword Rankings', icon: TrendingUp },
  { value: 'LEADS', label: 'Lead Generation', icon: Target },
  { value: 'REVENUE', label: 'Revenue', icon: TrendingUp },
  { value: 'CONTENT', label: 'Content', icon: BarChart3 },
  { value: 'ENGAGEMENT', label: 'Engagement', icon: BarChart3 },
];

const STATUS_FILTERS: { value: GoalStatus | 'ALL'; label: string }[] = [
  { value: 'ALL', label: 'All Goals' },
  { value: 'ACTIVE', label: 'Active' },
  { value: 'ACHIEVED', label: 'Achieved' },
  { value: 'PAUSED', label: 'Paused' },
  { value: 'MISSED', label: 'Missed' },
];

function getStatusBadge(status: GoalStatus, isOnTrack: boolean) {
  if (status === 'ACHIEVED') {
    return <Badge className="bg-green-500/10 text-green-500 border-green-500/20">Achieved</Badge>;
  }
  if (status === 'PAUSED') {
    return <Badge variant="secondary">Paused</Badge>;
  }
  if (status === 'MISSED') {
    return <Badge variant="destructive">Missed</Badge>;
  }
  if (isOnTrack) {
    return <Badge className="bg-blue-500/10 text-blue-500 border-blue-500/20">On Track</Badge>;
  }
  return <Badge className="bg-yellow-500/10 text-yellow-500 border-yellow-500/20">At Risk</Badge>;
}

function getDaysRemaining(endDate: string) {
  const days = differenceInDays(new Date(endDate), new Date());
  if (days < 0) return 'Ended';
  if (days === 0) return 'Ends today';
  if (days === 1) return '1 day left';
  return `${days} days left`;
}

interface GoalFormProps {
  onSubmit: (data: GoalRequest) => void;
  isSubmitting: boolean;
  onCancel: () => void;
}

function GoalForm({ onSubmit, isSubmitting, onCancel }: GoalFormProps) {
  const [formData, setFormData] = useState<Partial<GoalRequest>>({
    goalType: 'TRAFFIC',
    metric: 'total_visitors',
    startDate: format(new Date(), 'yyyy-MM-dd'),
    endDate: format(new Date(Date.now() + 90 * 24 * 60 * 60 * 1000), 'yyyy-MM-dd'),
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (formData.name && formData.goalType && formData.targetValue && formData.startDate && formData.endDate) {
      onSubmit({
        name: formData.name,
        description: formData.description,
        goalType: formData.goalType as GoalType,
        metric: formData.metric || 'total',
        targetValue: Number(formData.targetValue),
        baselineValue: Number(formData.baselineValue) || 0,
        startDate: formData.startDate,
        endDate: formData.endDate,
      });
    }
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div>
        <Label htmlFor="name">Goal Name</Label>
        <Input
          id="name"
          value={formData.name || ''}
          onChange={(e) => setFormData({ ...formData, name: e.target.value })}
          placeholder="e.g., Increase monthly traffic to 50,000"
          required
        />
      </div>

      <div>
        <Label htmlFor="description">Description (optional)</Label>
        <Textarea
          id="description"
          value={formData.description || ''}
          onChange={(e) => setFormData({ ...formData, description: e.target.value })}
          placeholder="Describe your goal..."
          rows={2}
        />
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <Label htmlFor="goalType">Goal Type</Label>
          <Select
            value={formData.goalType}
            onValueChange={(value: GoalType) => setFormData({ ...formData, goalType: value })}
          >
            <SelectTrigger>
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              {GOAL_TYPES.map((type) => (
                <SelectItem key={type.value} value={type.value}>
                  {type.label}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>

        <div>
          <Label htmlFor="metric">Metric</Label>
          <Input
            id="metric"
            value={formData.metric || ''}
            onChange={(e) => setFormData({ ...formData, metric: e.target.value })}
            placeholder="e.g., unique_visitors"
          />
        </div>
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <Label htmlFor="baselineValue">Baseline Value</Label>
          <Input
            id="baselineValue"
            type="number"
            value={formData.baselineValue || ''}
            onChange={(e) => setFormData({ ...formData, baselineValue: Number(e.target.value) })}
            placeholder="Current value"
          />
        </div>

        <div>
          <Label htmlFor="targetValue">Target Value</Label>
          <Input
            id="targetValue"
            type="number"
            value={formData.targetValue || ''}
            onChange={(e) => setFormData({ ...formData, targetValue: Number(e.target.value) })}
            placeholder="Goal value"
            required
          />
        </div>
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <Label htmlFor="startDate">Start Date</Label>
          <Input
            id="startDate"
            type="date"
            value={formData.startDate || ''}
            onChange={(e) => setFormData({ ...formData, startDate: e.target.value })}
            required
          />
        </div>

        <div>
          <Label htmlFor="endDate">End Date</Label>
          <Input
            id="endDate"
            type="date"
            value={formData.endDate || ''}
            onChange={(e) => setFormData({ ...formData, endDate: e.target.value })}
            required
          />
        </div>
      </div>

      <DialogFooter>
        <Button type="button" variant="outline" onClick={onCancel}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSubmitting}>
          {isSubmitting ? 'Creating...' : 'Create Goal'}
        </Button>
      </DialogFooter>
    </form>
  );
}

interface GoalCardProps {
  goal: Goal;
  onPause: () => void;
  onResume: () => void;
  onDelete: () => void;
  onClick: () => void;
}

function GoalCard({ goal, onPause, onResume, onDelete, onClick }: GoalCardProps) {
  const GoalIcon = GOAL_TYPES.find(t => t.value === goal.goalType)?.icon || Target;

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, x: -100 }}
      layout
    >
      <Card className="hover:shadow-md transition-shadow cursor-pointer" onClick={onClick}>
        <CardContent className="p-4">
          <div className="flex items-start justify-between mb-3">
            <div className="flex items-center gap-3">
              <div className={`p-2 rounded-lg ${goal.isOnTrack ? 'bg-blue-500/10' : 'bg-yellow-500/10'}`}>
                <GoalIcon className={`h-5 w-5 ${goal.isOnTrack ? 'text-blue-500' : 'text-yellow-500'}`} />
              </div>
              <div>
                <h3 className="font-medium">{goal.name}</h3>
                <div className="flex items-center gap-2 text-xs text-muted-foreground">
                  <Calendar className="h-3 w-3" />
                  <span>{getDaysRemaining(goal.endDate)}</span>
                </div>
              </div>
            </div>
            <div className="flex items-center gap-2" onClick={(e) => e.stopPropagation()}>
              {getStatusBadge(goal.status, goal.isOnTrack)}
              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <Button variant="ghost" size="icon" className="h-8 w-8">
                    <ChevronRight className="h-4 w-4" />
                  </Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent align="end">
                  <DropdownMenuItem onClick={onClick}>
                    <Edit2 className="h-4 w-4 mr-2" />
                    View Details
                  </DropdownMenuItem>
                  {goal.status === 'ACTIVE' && (
                    <DropdownMenuItem onClick={onPause}>
                      <Pause className="h-4 w-4 mr-2" />
                      Pause Goal
                    </DropdownMenuItem>
                  )}
                  {goal.status === 'PAUSED' && (
                    <DropdownMenuItem onClick={onResume}>
                      <Play className="h-4 w-4 mr-2" />
                      Resume Goal
                    </DropdownMenuItem>
                  )}
                  <DropdownMenuSeparator />
                  <DropdownMenuItem onClick={onDelete} className="text-destructive">
                    <Trash2 className="h-4 w-4 mr-2" />
                    Delete Goal
                  </DropdownMenuItem>
                </DropdownMenuContent>
              </DropdownMenu>
            </div>
          </div>

          <div className="space-y-2">
            <div className="flex justify-between text-sm">
              <span className="text-muted-foreground">Progress</span>
              <span className="font-medium">{goal.progressPercentage.toFixed(0)}%</span>
            </div>
            <Progress value={goal.progressPercentage} className="h-2" />
            <div className="flex justify-between text-xs text-muted-foreground">
              <span>Current: {goal.currentValue.toLocaleString()}</span>
              <span>Target: {goal.targetValue.toLocaleString()}</span>
            </div>
          </div>

          {goal.projectedCompletionDate && goal.status === 'ACTIVE' && (
            <div className="mt-3 pt-3 border-t flex items-center gap-2 text-xs">
              {goal.isOnTrack ? (
                <>
                  <CheckCircle2 className="h-3.5 w-3.5 text-green-500" />
                  <span className="text-muted-foreground">
                    Projected completion: {format(new Date(goal.projectedCompletionDate), 'MMM d, yyyy')}
                  </span>
                </>
              ) : (
                <>
                  <AlertTriangle className="h-3.5 w-3.5 text-yellow-500" />
                  <span className="text-muted-foreground">
                    Needs acceleration to meet deadline
                  </span>
                </>
              )}
            </div>
          )}
        </CardContent>
      </Card>
    </motion.div>
  );
}

export default function GoalsPage() {
  const router = useRouter();
  const [statusFilter, setStatusFilter] = useState<GoalStatus | 'ALL'>('ALL');
  const [isCreateDialogOpen, setIsCreateDialogOpen] = useState(false);
  const [goalToDelete, setGoalToDelete] = useState<string | null>(null);

  const { data: goalsData, isLoading } = useGoals();
  const { data: activeGoals } = useActiveGoals();
  const { data: atRiskGoals } = useAtRiskGoals();
  const { mutate: createGoal, isPending: isCreating } = useCreateGoal();
  const { mutate: deleteGoal, isPending: isDeleting } = useDeleteGoal();
  const { mutate: pauseGoal } = usePauseGoal();
  const { mutate: resumeGoal } = useResumeGoal();

  // Filter goals based on status
  const filteredGoals = (goalsData?.content || []).filter(goal => {
    if (statusFilter === 'ALL') return true;
    return goal.status === statusFilter;
  });

  // Summary stats
  const totalGoals = goalsData?.totalElements || 0;
  const activeCount = (activeGoals || []).length;
  const atRiskCount = (atRiskGoals || []).length;
  const achievedCount = (goalsData?.content || []).filter(g => g.status === 'ACHIEVED').length;

  const handleCreateGoal = (data: GoalRequest) => {
    createGoal(data, {
      onSuccess: () => {
        setIsCreateDialogOpen(false);
      },
    });
  };

  const handleDeleteGoal = () => {
    if (goalToDelete) {
      deleteGoal(goalToDelete, {
        onSuccess: () => {
          setGoalToDelete(null);
        },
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
            <h1 className="text-2xl font-bold tracking-tight">Goals</h1>
            <p className="text-muted-foreground text-sm">
              Track and manage your business goals
            </p>
          </div>
        </div>
        <Dialog open={isCreateDialogOpen} onOpenChange={setIsCreateDialogOpen}>
          <DialogTrigger asChild>
            <Button>
              <Plus className="h-4 w-4 mr-2" />
              Create Goal
            </Button>
          </DialogTrigger>
          <DialogContent className="max-w-lg">
            <DialogHeader>
              <DialogTitle>Create New Goal</DialogTitle>
              <DialogDescription>
                Set a measurable goal to track your progress
              </DialogDescription>
            </DialogHeader>
            <GoalForm
              onSubmit={handleCreateGoal}
              isSubmitting={isCreating}
              onCancel={() => setIsCreateDialogOpen(false)}
            />
          </DialogContent>
        </Dialog>
      </motion.div>

      {/* Summary Cards */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.1 }}
        className="grid gap-4 md:grid-cols-4"
      >
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="p-2.5 rounded-lg bg-blue-500/10">
              <Target className="h-5 w-5 text-blue-500" />
            </div>
            <div>
              <p className="text-xs text-muted-foreground font-medium">Total Goals</p>
              <p className="text-2xl font-bold">{totalGoals}</p>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="p-2.5 rounded-lg bg-green-500/10">
              <CheckCircle2 className="h-5 w-5 text-green-500" />
            </div>
            <div>
              <p className="text-xs text-muted-foreground font-medium">Active & On Track</p>
              <p className="text-2xl font-bold">{activeCount - atRiskCount}</p>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="p-2.5 rounded-lg bg-yellow-500/10">
              <AlertTriangle className="h-5 w-5 text-yellow-500" />
            </div>
            <div>
              <p className="text-xs text-muted-foreground font-medium">At Risk</p>
              <p className="text-2xl font-bold">{atRiskCount}</p>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="p-2.5 rounded-lg bg-purple-500/10">
              <TrendingUp className="h-5 w-5 text-purple-500" />
            </div>
            <div>
              <p className="text-xs text-muted-foreground font-medium">Achieved</p>
              <p className="text-2xl font-bold">{achievedCount}</p>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Filter */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.2 }}
        className="flex items-center gap-2"
      >
        <Filter className="h-4 w-4 text-muted-foreground" />
        <Select value={statusFilter} onValueChange={(v: GoalStatus | 'ALL') => setStatusFilter(v)}>
          <SelectTrigger className="w-40">
            <SelectValue />
          </SelectTrigger>
          <SelectContent>
            {STATUS_FILTERS.map((filter) => (
              <SelectItem key={filter.value} value={filter.value}>
                {filter.label}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      </motion.div>

      {/* Goals List */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.3 }}
      >
        {isLoading ? (
          <div className="grid gap-4 md:grid-cols-2">
            {[1, 2, 3, 4].map((i) => (
              <Card key={i}>
                <CardContent className="p-4">
                  <Skeleton className="h-20 w-full" />
                </CardContent>
              </Card>
            ))}
          </div>
        ) : filteredGoals.length > 0 ? (
          <div className="grid gap-4 md:grid-cols-2">
            <AnimatePresence>
              {filteredGoals.map((goal) => (
                <GoalCard
                  key={goal.id}
                  goal={goal}
                  onPause={() => pauseGoal(goal.id)}
                  onResume={() => resumeGoal(goal.id)}
                  onDelete={() => setGoalToDelete(goal.id)}
                  onClick={() => router.push(`/analytics/goals/${goal.id}`)}
                />
              ))}
            </AnimatePresence>
          </div>
        ) : (
          <Card>
            <CardContent className="flex flex-col items-center justify-center py-12">
              <Target className="h-12 w-12 text-muted-foreground/50 mb-4" />
              <h3 className="text-lg font-medium mb-1">No goals found</h3>
              <p className="text-sm text-muted-foreground mb-4">
                {statusFilter === 'ALL'
                  ? "Create your first goal to start tracking progress"
                  : `No ${statusFilter.toLowerCase()} goals`}
              </p>
              <Button onClick={() => setIsCreateDialogOpen(true)}>
                <Plus className="h-4 w-4 mr-2" />
                Create Goal
              </Button>
            </CardContent>
          </Card>
        )}
      </motion.div>

      {/* Delete Confirmation Dialog */}
      <Dialog open={!!goalToDelete} onOpenChange={() => setGoalToDelete(null)}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Delete Goal</DialogTitle>
            <DialogDescription>
              Are you sure you want to delete this goal? This action cannot be undone.
            </DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button variant="outline" onClick={() => setGoalToDelete(null)}>
              Cancel
            </Button>
            <Button variant="destructive" onClick={handleDeleteGoal} disabled={isDeleting}>
              {isDeleting ? 'Deleting...' : 'Delete'}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
