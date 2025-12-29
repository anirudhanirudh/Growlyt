'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import {
  ArrowLeft,
  Bot,
  CheckCircle2,
  Clock,
  AlertCircle,
  XCircle,
  Info,
  Filter,
  Search,
  ChevronDown,
  ChevronRight,
  ExternalLink,
  RefreshCw,
  Sparkles,
  FileText,
  Target,
  Users,
  BarChart3,
  Bell,
  Beaker,
  Share2,
  Zap,
  Eye,
  Calendar,
} from 'lucide-react';
import { format, formatDistanceToNow } from 'date-fns';

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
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
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { Progress } from '@/components/ui/progress';

import {
  useTransparencyLogs,
  useTransparencySummary,
  useUpdateOutcome,
} from '@/hooks/useAnalytics';
import type { TransparencyLog, ActionType, OutcomeStatus } from '@/types/analytics';

const ACTION_TYPE_CONFIG: Record<ActionType, { label: string; icon: typeof Bot; color: string }> = {
  SEO_FIX: { label: 'SEO Fix', icon: Search, color: 'text-blue-500' },
  CONTENT_GENERATION: { label: 'Content Generation', icon: FileText, color: 'text-purple-500' },
  LEAD_SCORING: { label: 'Lead Scoring', icon: Users, color: 'text-green-500' },
  EXPERIMENT_STARTED: { label: 'Experiment Started', icon: Beaker, color: 'text-orange-500' },
  EXPERIMENT_ENDED: { label: 'Experiment Ended', icon: Beaker, color: 'text-orange-500' },
  DISTRIBUTION_TRIGGERED: { label: 'Distribution', icon: Share2, color: 'text-cyan-500' },
  ALERT_SENT: { label: 'Alert Sent', icon: Bell, color: 'text-red-500' },
  REPORT_GENERATED: { label: 'Report Generated', icon: BarChart3, color: 'text-indigo-500' },
};

const OUTCOME_STATUS_CONFIG: Record<OutcomeStatus, { label: string; icon: typeof CheckCircle2; color: string; bgColor: string }> = {
  PENDING: { label: 'Pending', icon: Clock, color: 'text-yellow-500', bgColor: 'bg-yellow-500/10' },
  SUCCESS: { label: 'Success', icon: CheckCircle2, color: 'text-green-500', bgColor: 'bg-green-500/10' },
  PARTIAL: { label: 'Partial', icon: AlertCircle, color: 'text-orange-500', bgColor: 'bg-orange-500/10' },
  FAILED: { label: 'Failed', icon: XCircle, color: 'text-red-500', bgColor: 'bg-red-500/10' },
};

interface TransparencyLogCardProps {
  log: TransparencyLog;
  onUpdateOutcome: (logId: string) => void;
}

function TransparencyLogCard({ log, onUpdateOutcome }: TransparencyLogCardProps) {
  const [isExpanded, setIsExpanded] = useState(false);
  const actionConfig = ACTION_TYPE_CONFIG[log.actionType] || {
    label: log.actionType,
    icon: Zap,
    color: 'text-gray-500',
  };
  const ActionIcon = actionConfig.icon;
  const outcomeConfig = OUTCOME_STATUS_CONFIG[log.outcomeStatus];
  const OutcomeIcon = outcomeConfig.icon;

  return (
    <motion.div
      layout
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      className="border rounded-lg overflow-hidden bg-card"
    >
      <Collapsible open={isExpanded} onOpenChange={setIsExpanded}>
        <CollapsibleTrigger asChild>
          <div className="p-4 cursor-pointer hover:bg-muted/50 transition-colors">
            <div className="flex items-start gap-4">
              <div className={`p-2.5 rounded-xl ${outcomeConfig.bgColor}`}>
                <ActionIcon className={`h-5 w-5 ${actionConfig.color}`} />
              </div>
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-1">
                  <h3 className="font-semibold text-sm truncate">{log.actionTitle}</h3>
                  <Badge variant="outline" className="shrink-0">
                    {actionConfig.label}
                  </Badge>
                </div>
                <p className="text-sm text-muted-foreground line-clamp-2">
                  {log.reasoning}
                </p>
                <div className="flex items-center gap-4 mt-2 text-xs text-muted-foreground">
                  <span className="flex items-center gap-1">
                    <Clock className="h-3 w-3" />
                    {formatDistanceToNow(new Date(log.performedAt), { addSuffix: true })}
                  </span>
                  <span className="flex items-center gap-1">
                    <OutcomeIcon className={`h-3 w-3 ${outcomeConfig.color}`} />
                    {outcomeConfig.label}
                  </span>
                  {log.relatedEntityType && (
                    <span className="flex items-center gap-1">
                      <Target className="h-3 w-3" />
                      {log.relatedEntityType}
                    </span>
                  )}
                </div>
              </div>
              <ChevronDown className={`h-5 w-5 text-muted-foreground transition-transform ${isExpanded ? 'rotate-180' : ''}`} />
            </div>
          </div>
        </CollapsibleTrigger>
        <CollapsibleContent>
          <div className="px-4 pb-4 space-y-4 border-t pt-4 bg-muted/20">
            {/* Why Section */}
            <div>
              <h4 className="text-xs font-medium text-muted-foreground mb-2 flex items-center gap-1">
                <Info className="h-3 w-3" />
                WHY WE DID THIS
              </h4>
              <p className="text-sm">{log.reasoning}</p>
            </div>

            {/* Description */}
            {log.actionDescription && (
              <div>
                <h4 className="text-xs font-medium text-muted-foreground mb-2">DESCRIPTION</h4>
                <p className="text-sm">{log.actionDescription}</p>
              </div>
            )}

            {/* Expected Outcome */}
            {log.expectedOutcome && (
              <div>
                <h4 className="text-xs font-medium text-muted-foreground mb-2 flex items-center gap-1">
                  <Target className="h-3 w-3" />
                  EXPECTED OUTCOME
                </h4>
                <p className="text-sm">{log.expectedOutcome}</p>
              </div>
            )}

            {/* Actual Outcome */}
            {log.actualOutcome && (
              <div>
                <h4 className="text-xs font-medium text-muted-foreground mb-2 flex items-center gap-1">
                  <OutcomeIcon className={`h-3 w-3 ${outcomeConfig.color}`} />
                  ACTUAL OUTCOME
                </h4>
                <div className="flex items-start gap-2">
                  <Badge variant="outline" className={outcomeConfig.color}>
                    {outcomeConfig.label}
                  </Badge>
                  <p className="text-sm">{log.actualOutcome}</p>
                </div>
              </div>
            )}

            {/* Data Points */}
            {log.dataPoints && Object.keys(log.dataPoints).length > 0 && (
              <div>
                <h4 className="text-xs font-medium text-muted-foreground mb-2 flex items-center gap-1">
                  <BarChart3 className="h-3 w-3" />
                  DATA POINTS
                </h4>
                <div className="grid gap-2 grid-cols-2 md:grid-cols-4">
                  {Object.entries(log.dataPoints).map(([key, value]) => (
                    <div key={key} className="p-2 rounded bg-background border">
                      <p className="text-xs text-muted-foreground">{key.replace(/_/g, ' ')}</p>
                      <p className="font-medium text-sm">{String(value)}</p>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {/* Metadata */}
            <div className="grid gap-4 grid-cols-2 md:grid-cols-4 pt-2 border-t">
              <div>
                <p className="text-xs text-muted-foreground">Performed At</p>
                <p className="text-sm font-medium">{format(new Date(log.performedAt), 'MMM d, yyyy HH:mm')}</p>
              </div>
              <div>
                <p className="text-xs text-muted-foreground">Created By</p>
                <p className="text-sm font-medium">{log.createdBy || 'System'}</p>
              </div>
              {log.relatedEntityType && (
                <div>
                  <p className="text-xs text-muted-foreground">Related Entity</p>
                  <p className="text-sm font-medium">{log.relatedEntityType}</p>
                </div>
              )}
              {log.outcomeMeasuredAt && (
                <div>
                  <p className="text-xs text-muted-foreground">Outcome Measured</p>
                  <p className="text-sm font-medium">{format(new Date(log.outcomeMeasuredAt), 'MMM d, yyyy')}</p>
                </div>
              )}
            </div>

            {/* Actions */}
            <div className="flex items-center gap-2 pt-2">
              {log.outcomeStatus === 'PENDING' && (
                <Button size="sm" variant="outline" onClick={() => onUpdateOutcome(log.id)}>
                  <CheckCircle2 className="h-4 w-4 mr-1" />
                  Update Outcome
                </Button>
              )}
              {log.relatedEntityId && (
                <Button size="sm" variant="ghost">
                  <ExternalLink className="h-4 w-4 mr-1" />
                  View Related
                </Button>
              )}
            </div>
          </div>
        </CollapsibleContent>
      </Collapsible>
    </motion.div>
  );
}

export default function TransparencyLogPage() {
  const router = useRouter();
  const [searchQuery, setSearchQuery] = useState('');
  const [actionTypeFilter, setActionTypeFilter] = useState<string>('all');
  const [outcomeFilter, setOutcomeFilter] = useState<string>('all');
  const [updateOutcomeDialogOpen, setUpdateOutcomeDialogOpen] = useState(false);
  const [selectedLogId, setSelectedLogId] = useState<string | null>(null);
  const [outcomeForm, setOutcomeForm] = useState<{
    outcomeStatus: OutcomeStatus;
    actualOutcome: string;
  }>({
    outcomeStatus: 'SUCCESS',
    actualOutcome: '',
  });

  const { data: logsData, isLoading: logsLoading, refetch: refetchLogs } = useTransparencyLogs();
  const { data: summary, isLoading: summaryLoading } = useTransparencySummary(30);
  const { mutate: updateOutcome, isPending: isUpdatingOutcome } = useUpdateOutcome();

  const logs = logsData?.content || [];

  const filteredLogs = logs.filter((log) => {
    const matchesSearch = !searchQuery ||
      log.actionTitle.toLowerCase().includes(searchQuery.toLowerCase()) ||
      log.reasoning.toLowerCase().includes(searchQuery.toLowerCase()) ||
      (log.actionDescription?.toLowerCase().includes(searchQuery.toLowerCase()));

    const matchesActionType = actionTypeFilter === 'all' || log.actionType === actionTypeFilter;
    const matchesOutcome = outcomeFilter === 'all' || log.outcomeStatus === outcomeFilter;

    return matchesSearch && matchesActionType && matchesOutcome;
  });

  const handleOpenUpdateOutcome = (logId: string) => {
    setSelectedLogId(logId);
    setOutcomeForm({ outcomeStatus: 'SUCCESS', actualOutcome: '' });
    setUpdateOutcomeDialogOpen(true);
  };

  const handleUpdateOutcome = () => {
    if (selectedLogId) {
      updateOutcome({
        logId: selectedLogId,
        data: outcomeForm,
      }, {
        onSuccess: () => {
          setUpdateOutcomeDialogOpen(false);
          setSelectedLogId(null);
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
          <div className="p-3 rounded-xl bg-primary/10">
            <Bot className="h-6 w-6 text-primary" />
          </div>
          <div>
            <h1 className="text-2xl font-bold tracking-tight">Transparency Log</h1>
            <p className="text-muted-foreground text-sm">
              Why We Did This - AI decisions explained
            </p>
          </div>
        </div>
        <Button variant="outline" onClick={() => refetchLogs()}>
          <RefreshCw className="h-4 w-4 mr-2" />
          Refresh
        </Button>
      </motion.div>

      {/* Summary Cards */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.1 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-5"
      >
        {summaryLoading ? (
          <>
            {[1, 2, 3, 4, 5].map((i) => (
              <Card key={i}>
                <CardContent className="p-4">
                  <Skeleton className="h-16 w-full" />
                </CardContent>
              </Card>
            ))}
          </>
        ) : (
          <>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="p-2.5 rounded-xl bg-primary/10">
                    <Zap className="h-5 w-5 text-primary" />
                  </div>
                  <div>
                    <p className="text-sm text-muted-foreground">Total Actions</p>
                    <p className="text-2xl font-bold">{summary?.totalActions || 0}</p>
                  </div>
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="p-2.5 rounded-xl bg-green-500/10">
                    <CheckCircle2 className="h-5 w-5 text-green-500" />
                  </div>
                  <div>
                    <p className="text-sm text-muted-foreground">Successful</p>
                    <p className="text-2xl font-bold text-green-500">{summary?.successfulOutcomes || 0}</p>
                  </div>
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="p-2.5 rounded-xl bg-orange-500/10">
                    <AlertCircle className="h-5 w-5 text-orange-500" />
                  </div>
                  <div>
                    <p className="text-sm text-muted-foreground">Partial</p>
                    <p className="text-2xl font-bold text-orange-500">{summary?.partialOutcomes || 0}</p>
                  </div>
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="p-2.5 rounded-xl bg-red-500/10">
                    <XCircle className="h-5 w-5 text-red-500" />
                  </div>
                  <div>
                    <p className="text-sm text-muted-foreground">Failed</p>
                    <p className="text-2xl font-bold text-red-500">{summary?.failedOutcomes || 0}</p>
                  </div>
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="p-2.5 rounded-xl bg-yellow-500/10">
                    <Clock className="h-5 w-5 text-yellow-500" />
                  </div>
                  <div>
                    <p className="text-sm text-muted-foreground">Pending</p>
                    <p className="text-2xl font-bold text-yellow-500">{summary?.pendingOutcomes || 0}</p>
                  </div>
                </div>
              </CardContent>
            </Card>
          </>
        )}
      </motion.div>

      {/* Success Rate */}
      {summary && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.3, delay: 0.15 }}
        >
          <Card>
            <CardContent className="p-4">
              <div className="flex items-center justify-between mb-2">
                <span className="text-sm font-medium">AI Success Rate (Last 30 days)</span>
                <span className="text-lg font-bold text-green-500">
                  {Math.round(summary.successRate || 0)}%
                </span>
              </div>
              <Progress value={summary.successRate || 0} className="h-2" />
              <p className="text-xs text-muted-foreground mt-2">
                Based on {summary.totalActions - summary.pendingOutcomes} completed actions
              </p>
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Filters */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.2 }}
      >
        <Card>
          <CardContent className="p-4">
            <div className="flex flex-col gap-4 md:flex-row md:items-center">
              <div className="relative flex-1">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                <Input
                  placeholder="Search by title, reasoning, or description..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  className="pl-9"
                />
              </div>
              <div className="flex items-center gap-3">
                <Select value={actionTypeFilter} onValueChange={setActionTypeFilter}>
                  <SelectTrigger className="w-[180px]">
                    <SelectValue placeholder="Action Type" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="all">All Actions</SelectItem>
                    {Object.entries(ACTION_TYPE_CONFIG).map(([type, config]) => (
                      <SelectItem key={type} value={type}>
                        {config.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>

                <Select value={outcomeFilter} onValueChange={setOutcomeFilter}>
                  <SelectTrigger className="w-[150px]">
                    <SelectValue placeholder="Outcome" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="all">All Outcomes</SelectItem>
                    {Object.entries(OUTCOME_STATUS_CONFIG).map(([status, config]) => (
                      <SelectItem key={status} value={status}>
                        {config.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Logs List */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.25 }}
        className="space-y-4"
      >
        {logsLoading ? (
          <>
            {[1, 2, 3].map((i) => (
              <Card key={i}>
                <CardContent className="p-4">
                  <Skeleton className="h-24 w-full" />
                </CardContent>
              </Card>
            ))}
          </>
        ) : filteredLogs.length > 0 ? (
          <AnimatePresence mode="popLayout">
            {filteredLogs.map((log) => (
              <TransparencyLogCard
                key={log.id}
                log={log}
                onUpdateOutcome={handleOpenUpdateOutcome}
              />
            ))}
          </AnimatePresence>
        ) : (
          <Card>
            <CardContent className="flex flex-col items-center justify-center py-12">
              <Bot className="h-12 w-12 text-muted-foreground/50 mb-4" />
              <h3 className="text-lg font-medium mb-1">No Actions Found</h3>
              <p className="text-sm text-muted-foreground text-center max-w-md">
                {searchQuery || actionTypeFilter !== 'all' || outcomeFilter !== 'all'
                  ? 'No actions match your current filters. Try adjusting your search criteria.'
                  : 'The transparency log is empty. Automated actions will appear here as they are performed.'}
              </p>
            </CardContent>
          </Card>
        )}
      </motion.div>

      {/* Actions by Type Summary */}
      {summary && Object.keys(summary.actionsByType || {}).length > 0 && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.3, delay: 0.3 }}
        >
          <Card>
            <CardHeader>
              <CardTitle className="text-lg">Actions by Type</CardTitle>
              <CardDescription>Distribution of automated actions in the last 30 days</CardDescription>
            </CardHeader>
            <CardContent>
              <div className="grid gap-3 md:grid-cols-2 lg:grid-cols-4">
                {Object.entries(summary.actionsByType || {}).map(([type, count]) => {
                  const config = ACTION_TYPE_CONFIG[type as ActionType] || {
                    label: type,
                    icon: Zap,
                    color: 'text-gray-500',
                  };
                  const Icon = config.icon;
                  return (
                    <div
                      key={type}
                      className="flex items-center gap-3 p-3 rounded-lg border hover:bg-muted/50 transition-colors cursor-pointer"
                      onClick={() => setActionTypeFilter(type)}
                    >
                      <Icon className={`h-5 w-5 ${config.color}`} />
                      <div className="flex-1">
                        <p className="font-medium text-sm">{config.label}</p>
                        <p className="text-xs text-muted-foreground">{count} actions</p>
                      </div>
                      <ChevronRight className="h-4 w-4 text-muted-foreground" />
                    </div>
                  );
                })}
              </div>
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Update Outcome Dialog */}
      <Dialog open={updateOutcomeDialogOpen} onOpenChange={setUpdateOutcomeDialogOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Update Outcome</DialogTitle>
            <DialogDescription>
              Record the actual outcome of this automated action
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div>
              <Label>Outcome Status</Label>
              <Select
                value={outcomeForm.outcomeStatus}
                onValueChange={(v: OutcomeStatus) => setOutcomeForm({ ...outcomeForm, outcomeStatus: v })}
              >
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {Object.entries(OUTCOME_STATUS_CONFIG).map(([status, config]) => (
                    <SelectItem key={status} value={status}>
                      <div className="flex items-center gap-2">
                        <config.icon className={`h-4 w-4 ${config.color}`} />
                        {config.label}
                      </div>
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>

            <div>
              <Label>Actual Outcome</Label>
              <Textarea
                value={outcomeForm.actualOutcome}
                onChange={(e) => setOutcomeForm({ ...outcomeForm, actualOutcome: e.target.value })}
                placeholder="Describe the actual outcome of this action..."
                rows={4}
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setUpdateOutcomeDialogOpen(false)}>
              Cancel
            </Button>
            <Button onClick={handleUpdateOutcome} disabled={isUpdatingOutcome}>
              {isUpdatingOutcome ? 'Updating...' : 'Update Outcome'}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
