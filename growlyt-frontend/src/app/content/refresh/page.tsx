'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { Checkbox } from '@/components/ui/checkbox';
import { Label } from '@/components/ui/label';
import { ContentStatusBadge } from '@/components/content/shared/ContentStatusBadge';
import { EmptyContentState } from '@/components/content/shared/EmptyContentState';
import {
  RefreshCw,
  Scan,
  AlertTriangle,
  TrendingDown,
  Clock,
  FileText,
  MoreHorizontal,
  Wand2,
  X,
  CheckCircle2,
  ExternalLink,
  ArrowDown,
  ArrowUp,
  Target,
  BarChart3,
  Loader2,
  Sparkles,
} from 'lucide-react';
import {
  useRefreshTasks,
  useApplyRefresh,
  useSkipRefresh,
  useScanForRefresh,
} from '@/hooks/useContent';
import { formatRelativeTime, formatNumber } from '@/lib/utils';
import type { RefreshTask, RefreshTriggerType } from '@/types/content';

const triggerTypeConfig: Record<RefreshTriggerType, { label: string; icon: typeof AlertTriangle; color: string }> = {
  RANKING_DROP: { label: 'Ranking Drop', icon: TrendingDown, color: 'text-red-600' },
  TRAFFIC_DECLINE: { label: 'Traffic Decline', icon: BarChart3, color: 'text-orange-600' },
  OUTDATED: { label: 'Outdated Content', icon: Clock, color: 'text-amber-600' },
  COMPETITOR_UPDATE: { label: 'Competitor Update', icon: Target, color: 'text-purple-600' },
  CONTENT_DECAY: { label: 'Content Decay', icon: TrendingDown, color: 'text-rose-600' },
  MANUAL: { label: 'Manual Request', icon: FileText, color: 'text-blue-600' },
};

export default function ContentRefreshPage() {
  const [showRefreshModal, setShowRefreshModal] = useState(false);
  const [selectedTask, setSelectedTask] = useState<RefreshTask | null>(null);
  const [autoRefresh, setAutoRefresh] = useState(false);
  const [refreshOptions, setRefreshOptions] = useState({
    updateTitle: true,
    expandContent: true,
    updateStats: true,
    improveReadability: true,
    addInternalLinks: true,
  });

  const { data: tasksData, isLoading } = useRefreshTasks();
  const applyRefresh = useApplyRefresh();
  const skipRefresh = useSkipRefresh();
  const scanForRefresh = useScanForRefresh();

  const tasks = tasksData?.content || [];
  const pendingTasks = tasks.filter((t) => t.status === 'PENDING');
  const inProgressTasks = tasks.filter((t) => t.status === 'IN_PROGRESS');
  const completedTasks = tasks.filter((t) => t.status === 'COMPLETED');

  const handleStartRefresh = (task: RefreshTask) => {
    setSelectedTask(task);
    setShowRefreshModal(true);
  };

  const handleApplyRefresh = async () => {
    if (!selectedTask) return;
    await applyRefresh.mutateAsync({
      taskId: selectedTask.id,
      data: {
        autoRefresh,
        refreshOptions,
      },
    });
    setShowRefreshModal(false);
    setSelectedTask(null);
  };

  const handleSkip = async (task: RefreshTask, reason?: string) => {
    await skipRefresh.mutateAsync({ taskId: task.id, reason });
  };

  const handleScan = async () => {
    await scanForRefresh.mutateAsync();
  };

  const getPriorityBadge = (priority: number) => {
    if (priority >= 80) return <Badge variant="destructive">Critical</Badge>;
    if (priority >= 60) return <Badge className="bg-orange-500">High</Badge>;
    if (priority >= 40) return <Badge className="bg-amber-500">Medium</Badge>;
    return <Badge variant="secondary">Low</Badge>;
  };

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Content Refresh Queue</h1>
          <p className="text-muted-foreground">
            Keep your content fresh and maintain rankings
          </p>
        </div>
        <div className="flex gap-2">
          <Button variant="outline" onClick={handleScan} disabled={scanForRefresh.isPending} className="gap-2">
            {scanForRefresh.isPending ? (
              <Loader2 className="h-4 w-4 animate-spin" />
            ) : (
              <Scan className="h-4 w-4" />
            )}
            Scan for Updates
          </Button>
        </div>
      </motion.div>

      {/* Stats */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="grid gap-4 md:grid-cols-4"
      >
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-amber-100">
              <Clock className="h-5 w-5 text-amber-600" />
            </div>
            <div>
              <p className="text-2xl font-bold">{pendingTasks.length}</p>
              <p className="text-xs text-muted-foreground">Pending Refresh</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100">
              <RefreshCw className="h-5 w-5 text-blue-600" />
            </div>
            <div>
              <p className="text-2xl font-bold">{inProgressTasks.length}</p>
              <p className="text-xs text-muted-foreground">In Progress</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-emerald-100">
              <CheckCircle2 className="h-5 w-5 text-emerald-600" />
            </div>
            <div>
              <p className="text-2xl font-bold">{completedTasks.length}</p>
              <p className="text-xs text-muted-foreground">Completed</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-red-100">
              <AlertTriangle className="h-5 w-5 text-red-600" />
            </div>
            <div>
              <p className="text-2xl font-bold">
                {pendingTasks.filter((t) => t.priority >= 80).length}
              </p>
              <p className="text-xs text-muted-foreground">Critical Priority</p>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Task List */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        {isLoading ? (
          <div className="space-y-4">
            {Array.from({ length: 5 }).map((_, i) => (
              <Skeleton key={i} className="h-32" />
            ))}
          </div>
        ) : tasks.length === 0 ? (
          <Card>
            <CardContent className="py-0">
              <EmptyContentState
                icon={RefreshCw}
                title="No refresh tasks"
                description="Your content is up to date. Run a scan to check for articles that may need refreshing."
                action={{
                  label: 'Scan for Updates',
                  onClick: handleScan,
                  icon: Scan,
                }}
              />
            </CardContent>
          </Card>
        ) : (
          <div className="space-y-4">
            <AnimatePresence>
              {pendingTasks.map((task, index) => {
                const trigger = triggerTypeConfig[task.triggerType];

                return (
                  <motion.div
                    key={task.id}
                    initial={{ opacity: 0, y: 10 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, x: -10 }}
                    transition={{ delay: index * 0.05 }}
                  >
                    <Card className="hover:shadow-md transition-shadow">
                      <CardContent className="p-4">
                        <div className="flex items-start gap-4">
                          {/* Trigger Icon */}
                          <div className={`flex h-12 w-12 items-center justify-center rounded-lg bg-muted flex-shrink-0 ${trigger.color}`}>
                            <trigger.icon className="h-6 w-6" />
                          </div>

                          {/* Content */}
                          <div className="flex-1 min-w-0">
                            <div className="flex items-center gap-2 mb-1">
                              {getPriorityBadge(task.priority)}
                              <Badge variant="outline">{trigger.label}</Badge>
                              <ContentStatusBadge status={task.status} size="sm" />
                            </div>

                            <h3 className="font-semibold text-lg">
                              {task.article.title}
                            </h3>

                            <div className="flex items-center gap-4 mt-2 text-sm text-muted-foreground">
                              {task.article.publishedAt && (
                                <span>Published {formatRelativeTime(task.article.publishedAt)}</span>
                              )}
                              {task.article.url && (
                                <a
                                  href={task.article.url}
                                  target="_blank"
                                  rel="noopener noreferrer"
                                  className="flex items-center gap-1 hover:text-primary"
                                  onClick={(e) => e.stopPropagation()}
                                >
                                  <ExternalLink className="h-3 w-3" />
                                  View
                                </a>
                              )}
                            </div>

                            {/* Trigger Details */}
                            {task.triggerDetails && (
                              <div className="mt-3 p-3 rounded-lg bg-muted/50 text-sm">
                                <p className="font-medium mb-1">Issue Detected:</p>
                                <p className="text-muted-foreground">{task.triggerDetails.reason}</p>
                                {task.triggerDetails.previousPosition && task.triggerDetails.currentPosition && (
                                  <div className="flex items-center gap-2 mt-2">
                                    <span>Position:</span>
                                    <span className="font-medium">#{task.triggerDetails.previousPosition}</span>
                                    <ArrowDown className="h-4 w-4 text-red-500" />
                                    <span className="font-medium text-red-600">
                                      #{task.triggerDetails.currentPosition}
                                    </span>
                                    {task.triggerDetails.dropPercent && (
                                      <span className="text-red-600">
                                        ({task.triggerDetails.dropPercent}% drop)
                                      </span>
                                    )}
                                  </div>
                                )}
                              </div>
                            )}

                            {/* Recommendations */}
                            {task.recommendations && task.recommendations.length > 0 && (
                              <div className="mt-3">
                                <p className="text-sm font-medium mb-2">Recommendations:</p>
                                <div className="flex flex-wrap gap-2">
                                  {task.recommendations.slice(0, 3).map((rec, i) => (
                                    <Badge key={i} variant="secondary" className="text-xs">
                                      {rec.type}: {rec.description}
                                    </Badge>
                                  ))}
                                  {task.recommendations.length > 3 && (
                                    <Badge variant="outline" className="text-xs">
                                      +{task.recommendations.length - 3} more
                                    </Badge>
                                  )}
                                </div>
                              </div>
                            )}
                          </div>

                          {/* Actions */}
                          <div className="flex items-center gap-2 flex-shrink-0">
                            <Button onClick={() => handleStartRefresh(task)} className="gap-2">
                              <Wand2 className="h-4 w-4" />
                              Refresh
                            </Button>
                            <DropdownMenu>
                              <DropdownMenuTrigger asChild>
                                <Button variant="ghost" size="icon">
                                  <MoreHorizontal className="h-4 w-4" />
                                </Button>
                              </DropdownMenuTrigger>
                              <DropdownMenuContent align="end">
                                <DropdownMenuItem onClick={() => window.location.href = `/content/articles/${task.articleId}/edit`}>
                                  Edit Manually
                                </DropdownMenuItem>
                                <DropdownMenuSeparator />
                                <DropdownMenuItem onClick={() => handleSkip(task, 'Not needed')}>
                                  <X className="mr-2 h-4 w-4" />
                                  Skip
                                </DropdownMenuItem>
                              </DropdownMenuContent>
                            </DropdownMenu>
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  </motion.div>
                );
              })}
            </AnimatePresence>

            {/* Completed Section */}
            {completedTasks.length > 0 && (
              <div className="mt-8">
                <h2 className="text-lg font-semibold mb-4 flex items-center gap-2">
                  <CheckCircle2 className="h-5 w-5 text-emerald-600" />
                  Recently Completed
                </h2>
                <div className="space-y-3">
                  {completedTasks.slice(0, 5).map((task) => (
                    <Card key={task.id} className="opacity-70 hover:opacity-100 transition-opacity">
                      <CardContent className="p-4 flex items-center justify-between">
                        <div>
                          <p className="font-medium">{task.article.title}</p>
                          <div className="flex items-center gap-3 mt-1 text-sm text-muted-foreground">
                            <ContentStatusBadge status={task.status} size="sm" />
                            <span>Completed {formatRelativeTime(task.completedAt || task.updatedAt)}</span>
                            {task.beforeMetrics && task.afterMetrics && (
                              <span className="flex items-center gap-1 text-emerald-600">
                                <ArrowUp className="h-3 w-3" />
                                Position improved
                              </span>
                            )}
                          </div>
                        </div>
                        <Button variant="ghost" size="sm">View Results</Button>
                      </CardContent>
                    </Card>
                  ))}
                </div>
              </div>
            )}
          </div>
        )}
      </motion.div>

      {/* Refresh Modal */}
      <Dialog open={showRefreshModal} onOpenChange={setShowRefreshModal}>
        <DialogContent className="sm:max-w-lg">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <Sparkles className="h-5 w-5 text-primary" />
              Refresh Content
            </DialogTitle>
            <DialogDescription>
              Configure how AI should refresh this article
            </DialogDescription>
          </DialogHeader>

          {selectedTask && (
            <div className="space-y-4">
              <div className="rounded-lg border p-3">
                <p className="font-medium">{selectedTask.article.title}</p>
                <p className="text-sm text-muted-foreground mt-1">
                  {triggerTypeConfig[selectedTask.triggerType].label} detected
                </p>
              </div>

              <div className="space-y-3">
                <Label className="text-base font-medium">Refresh Options</Label>
                {[
                  { key: 'updateTitle', label: 'Update title for better CTR' },
                  { key: 'expandContent', label: 'Expand content with new information' },
                  { key: 'updateStats', label: 'Update statistics and facts' },
                  { key: 'improveReadability', label: 'Improve readability score' },
                  { key: 'addInternalLinks', label: 'Add internal links' },
                ].map((option) => (
                  <div key={option.key} className="flex items-center gap-3">
                    <Checkbox
                      id={option.key}
                      checked={refreshOptions[option.key as keyof typeof refreshOptions]}
                      onCheckedChange={(checked) =>
                        setRefreshOptions((prev) => ({ ...prev, [option.key]: !!checked }))
                      }
                    />
                    <Label htmlFor={option.key} className="cursor-pointer font-normal">
                      {option.label}
                    </Label>
                  </div>
                ))}
              </div>

              <div className="flex items-center gap-3 rounded-lg border p-3">
                <Checkbox
                  id="autoRefresh"
                  checked={autoRefresh}
                  onCheckedChange={(checked) => setAutoRefresh(!!checked)}
                />
                <Label htmlFor="autoRefresh" className="cursor-pointer">
                  <span className="font-medium">Auto-apply refresh</span>
                  <p className="text-xs text-muted-foreground mt-0.5">
                    Automatically publish the refreshed content without review
                  </p>
                </Label>
              </div>

              <div className="flex justify-end gap-3">
                <Button variant="outline" onClick={() => setShowRefreshModal(false)}>
                  Cancel
                </Button>
                <Button
                  onClick={handleApplyRefresh}
                  disabled={applyRefresh.isPending}
                  className="gap-2"
                >
                  {applyRefresh.isPending ? (
                    <>
                      <Loader2 className="h-4 w-4 animate-spin" />
                      Starting...
                    </>
                  ) : (
                    <>
                      <Wand2 className="h-4 w-4" />
                      Start Refresh
                    </>
                  )}
                </Button>
              </div>
            </div>
          )}
        </DialogContent>
      </Dialog>
    </div>
  );
}
