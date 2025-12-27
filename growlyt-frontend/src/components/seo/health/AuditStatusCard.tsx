'use client';

import { cn } from '@/lib/utils';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Badge } from '@/components/ui/badge';
import { motion } from 'framer-motion';
import { Play, RefreshCw, Clock, CheckCircle, XCircle, Loader2 } from 'lucide-react';
import type { SeoAudit, CrawlStatus } from '@/types/seo';
import { formatDistanceToNow } from 'date-fns';

interface AuditStatusCardProps {
  audit: SeoAudit | null;
  isLoading?: boolean;
  isAuditInProgress?: boolean;
  onStartAudit?: (type: 'FULL' | 'QUICK') => void;
  className?: string;
}

const statusConfig: Record<CrawlStatus, { label: string; color: string; Icon: typeof Clock }> = {
  PENDING: { label: 'Pending', color: 'text-gray-600 bg-gray-100', Icon: Clock },
  IN_PROGRESS: { label: 'Running', color: 'text-blue-600 bg-blue-100', Icon: Loader2 },
  COMPLETED: { label: 'Completed', color: 'text-emerald-600 bg-emerald-100', Icon: CheckCircle },
  FAILED: { label: 'Failed', color: 'text-red-600 bg-red-100', Icon: XCircle },
};

export function AuditStatusCard({
  audit,
  isLoading,
  isAuditInProgress,
  onStartAudit,
  className,
}: AuditStatusCardProps) {
  if (isLoading) {
    return <AuditStatusCardSkeleton />;
  }

  const showProgress = audit?.status === 'PENDING' || audit?.status === 'IN_PROGRESS';
  const progress = audit ? Math.round((audit.pagesCrawled / Math.max(audit.pagesCrawled + 10, 50)) * 100) : 0;

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
    >
      <Card className={cn('hover:shadow-md transition-shadow', className)}>
        <CardHeader className="pb-2">
          <div className="flex items-center justify-between">
            <CardTitle className="text-base font-semibold">SEO Audit</CardTitle>
            {audit && (() => {
              const config = statusConfig[audit.status];
              const StatusIcon = config.Icon;
              return (
                <Badge
                  variant="secondary"
                  className={cn(
                    'gap-1',
                    config.color
                  )}
                >
                  {audit.status === 'IN_PROGRESS' ? (
                    <Loader2 className="h-3 w-3 animate-spin" />
                  ) : (
                    <StatusIcon className="h-3 w-3" />
                  )}
                  {config.label}
                </Badge>
              );
            })()}
          </div>
        </CardHeader>
        <CardContent>
          {audit ? (
            <div className="space-y-4">
              {showProgress ? (
                <>
                  <div>
                    <div className="flex items-center justify-between text-sm mb-2">
                      <span className="text-muted-foreground">Pages crawled</span>
                      <span className="font-medium">{audit.pagesCrawled}</span>
                    </div>
                    <Progress value={progress} className="h-2" />
                  </div>
                  <p className="text-xs text-muted-foreground">
                    Crawling your website... This may take a few minutes.
                  </p>
                </>
              ) : (
                <>
                  <div className="grid grid-cols-2 gap-4 text-sm">
                    <div>
                      <p className="text-muted-foreground">Pages Crawled</p>
                      <p className="text-lg font-semibold">{audit.pagesCrawled}</p>
                    </div>
                    <div>
                      <p className="text-muted-foreground">Issues Found</p>
                      <p className="text-lg font-semibold">{audit.totalIssues}</p>
                    </div>
                  </div>
                  {audit.completedAt && (
                    <p className="text-xs text-muted-foreground">
                      Last audit: {formatDistanceToNow(new Date(audit.completedAt), { addSuffix: true })}
                    </p>
                  )}
                </>
              )}

              {!showProgress && onStartAudit && (
                <div className="flex gap-2">
                  <Button
                    variant="outline"
                    size="sm"
                    className="flex-1"
                    onClick={() => onStartAudit('QUICK')}
                    disabled={isAuditInProgress}
                  >
                    <RefreshCw className="h-4 w-4 mr-2" />
                    Quick Audit
                  </Button>
                  <Button
                    size="sm"
                    className="flex-1"
                    onClick={() => onStartAudit('FULL')}
                    disabled={isAuditInProgress}
                  >
                    {isAuditInProgress ? (
                      <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                    ) : (
                      <Play className="h-4 w-4 mr-2" />
                    )}
                    Full Audit
                  </Button>
                </div>
              )}
            </div>
          ) : (
            <div className="text-center py-4">
              <p className="text-sm text-muted-foreground mb-4">
                No audit has been run yet. Start your first audit to discover SEO issues.
              </p>
              {onStartAudit && (
                <Button onClick={() => onStartAudit('FULL')} disabled={isAuditInProgress}>
                  {isAuditInProgress ? (
                    <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                  ) : (
                    <Play className="h-4 w-4 mr-2" />
                  )}
                  Run First Audit
                </Button>
              )}
            </div>
          )}
        </CardContent>
      </Card>
    </motion.div>
  );
}

export function AuditStatusCardSkeleton() {
  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <Skeleton className="h-5 w-24" />
          <Skeleton className="h-6 w-20" />
        </div>
      </CardHeader>
      <CardContent>
        <div className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <Skeleton className="h-4 w-20 mb-1" />
              <Skeleton className="h-7 w-16" />
            </div>
            <div>
              <Skeleton className="h-4 w-20 mb-1" />
              <Skeleton className="h-7 w-16" />
            </div>
          </div>
          <Skeleton className="h-3 w-32" />
          <div className="flex gap-2">
            <Skeleton className="h-9 flex-1" />
            <Skeleton className="h-9 flex-1" />
          </div>
        </div>
      </CardContent>
    </Card>
  );
}
