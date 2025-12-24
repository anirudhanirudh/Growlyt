'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  CheckCircle2,
  XCircle,
  Clock,
  Loader2,
  ChevronDown,
  ChevronUp,
  FileText,
  User,
  Undo2,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from '@/components/ui/collapsible';
import type { PublishHistoryItem, PublishStatusType } from '@/types/models';
import { cn } from '@/lib/utils';

interface PublishHistoryProps {
  history: PublishHistoryItem[];
  isLoading?: boolean;
  onRollback?: (version: number) => Promise<void>;
  className?: string;
}

function getStatusIcon(status: PublishStatusType) {
  switch (status) {
    case 'COMPLETED':
      return CheckCircle2;
    case 'FAILED':
      return XCircle;
    case 'IN_PROGRESS':
      return Loader2;
    default:
      return Clock;
  }
}

function getStatusColor(status: PublishStatusType) {
  switch (status) {
    case 'COMPLETED':
      return 'text-green-600';
    case 'FAILED':
      return 'text-red-600';
    case 'IN_PROGRESS':
      return 'text-blue-600';
    default:
      return 'text-yellow-600';
  }
}

function getPublishTypeLabel(type: string) {
  switch (type) {
    case 'FULL':
      return 'Full Publish';
    case 'INCREMENTAL':
      return 'Incremental';
    case 'PAGE_ONLY':
      return 'Page Only';
    default:
      return type;
  }
}

export function PublishHistory({
  history,
  isLoading = false,
  onRollback,
  className,
}: PublishHistoryProps) {
  const [expandedId, setExpandedId] = React.useState<string | null>(null);
  const [rollingBackVersion, setRollingBackVersion] = React.useState<number | null>(null);

  const handleRollback = async (version: number) => {
    if (!onRollback) return;
    setRollingBackVersion(version);
    try {
      await onRollback(version);
    } finally {
      setRollingBackVersion(null);
    }
  };

  if (isLoading) {
    return <PublishHistorySkeleton />;
  }

  if (history.length === 0) {
    return (
      <div className={cn('p-6 text-center', className)}>
        <Clock className="h-8 w-8 text-muted-foreground mx-auto mb-2" />
        <p className="text-sm text-muted-foreground">
          No publishing history yet
        </p>
      </div>
    );
  }

  return (
    <div className={cn('space-y-2', className)}>
      <h3 className="text-sm font-medium text-muted-foreground mb-3">
        Publishing History
      </h3>

      {history.map((item, index) => {
        const StatusIcon = getStatusIcon(item.status);
        const statusColor = getStatusColor(item.status);
        const isExpanded = expandedId === item.id;
        const isLatest = index === 0;

        return (
          <Collapsible
            key={item.id}
            open={isExpanded}
            onOpenChange={() => setExpandedId(isExpanded ? null : item.id)}
          >
            <motion.div
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: index * 0.05 }}
              className={cn(
                'rounded-lg border bg-card overflow-hidden',
                isLatest && 'ring-2 ring-primary/20'
              )}
            >
              <CollapsibleTrigger asChild>
                <button className="w-full p-4 flex items-center gap-4 hover:bg-muted/50 transition-colors text-left">
                  <div
                    className={cn(
                      'h-10 w-10 rounded-full flex items-center justify-center',
                      item.status === 'COMPLETED' && 'bg-green-100 dark:bg-green-900/30',
                      item.status === 'FAILED' && 'bg-red-100 dark:bg-red-900/30',
                      item.status === 'IN_PROGRESS' && 'bg-blue-100 dark:bg-blue-900/30',
                      item.status === 'PENDING' && 'bg-yellow-100 dark:bg-yellow-900/30'
                    )}
                  >
                    <StatusIcon
                      className={cn(
                        'h-5 w-5',
                        statusColor,
                        item.status === 'IN_PROGRESS' && 'animate-spin'
                      )}
                    />
                  </div>

                  <div className="flex-1 min-w-0">
                    <div className="flex items-center gap-2">
                      <span className="font-medium">
                        Version {item.version}
                      </span>
                      <Badge variant="secondary" className="text-xs">
                        {getPublishTypeLabel(item.publishType)}
                      </Badge>
                      {isLatest && (
                        <Badge variant="default" className="text-xs">
                          Latest
                        </Badge>
                      )}
                    </div>
                    <div className="flex items-center gap-4 text-sm text-muted-foreground mt-1">
                      <span>
                        {item.completedAt
                          ? new Date(item.completedAt).toLocaleDateString('en-US', {
                              month: 'short',
                              day: 'numeric',
                              hour: 'numeric',
                              minute: '2-digit',
                            })
                          : 'In progress...'}
                      </span>
                      <span>{item.pagesPublished} pages</span>
                      {item.publishedBy && (
                        <span className="flex items-center gap-1">
                          <User className="h-3 w-3" />
                          {item.publishedBy}
                        </span>
                      )}
                    </div>
                  </div>

                  {isExpanded ? (
                    <ChevronUp className="h-5 w-5 text-muted-foreground" />
                  ) : (
                    <ChevronDown className="h-5 w-5 text-muted-foreground" />
                  )}
                </button>
              </CollapsibleTrigger>

              <CollapsibleContent>
                <div className="px-4 pb-4 pt-2 border-t">
                  {/* Changes list */}
                  {item.changes && item.changes.length > 0 && (
                    <div className="mb-4">
                      <h4 className="text-sm font-medium mb-2">Changes</h4>
                      <ul className="space-y-1">
                        {item.changes.map((change, i) => (
                          <li
                            key={i}
                            className="flex items-center gap-2 text-sm text-muted-foreground"
                          >
                            <FileText className="h-4 w-4" />
                            <span className="font-medium">{change.page}</span>
                            <Badge
                              variant="outline"
                              className={cn(
                                'text-xs',
                                change.action === 'CREATED' && 'border-green-500 text-green-600',
                                change.action === 'UPDATED' && 'border-blue-500 text-blue-600',
                                change.action === 'DELETED' && 'border-red-500 text-red-600'
                              )}
                            >
                              {change.action.toLowerCase()}
                            </Badge>
                          </li>
                        ))}
                      </ul>
                    </div>
                  )}

                  {/* Error message */}
                  {item.status === 'FAILED' && item.errorMessage && (
                    <div className="p-3 rounded bg-red-50 dark:bg-red-900/20 text-sm text-red-700 dark:text-red-300 mb-4">
                      {item.errorMessage}
                    </div>
                  )}

                  {/* Actions */}
                  {item.status === 'COMPLETED' && !isLatest && onRollback && (
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => handleRollback(item.version)}
                      disabled={rollingBackVersion === item.version}
                    >
                      {rollingBackVersion === item.version ? (
                        <>
                          <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                          Rolling back...
                        </>
                      ) : (
                        <>
                          <Undo2 className="h-4 w-4 mr-2" />
                          Rollback to this version
                        </>
                      )}
                    </Button>
                  )}
                </div>
              </CollapsibleContent>
            </motion.div>
          </Collapsible>
        );
      })}
    </div>
  );
}

function PublishHistorySkeleton() {
  return (
    <div className="space-y-2">
      <Skeleton className="h-4 w-32 mb-3" />
      {Array.from({ length: 3 }).map((_, i) => (
        <Skeleton key={i} className="h-20 w-full rounded-lg" />
      ))}
    </div>
  );
}
