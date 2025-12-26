'use client';

import { cn } from '@/lib/utils';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { SeverityBadge } from '../shared/SeverityBadge';
import { motion } from 'framer-motion';
import { ArrowRight, ExternalLink, Wand2 } from 'lucide-react';
import type { SeoIssue } from '@/types/seo';

interface TopIssuesListProps {
  issues: SeoIssue[];
  isLoading?: boolean;
  onViewAll?: () => void;
  onIssueClick?: (issue: SeoIssue) => void;
  className?: string;
}

export function TopIssuesList({
  issues,
  isLoading,
  onViewAll,
  onIssueClick,
  className,
}: TopIssuesListProps) {
  if (isLoading) {
    return <TopIssuesListSkeleton />;
  }

  if (issues.length === 0) {
    return (
      <Card className={className}>
        <CardHeader>
          <CardTitle className="text-base font-semibold">Top Issues</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="text-center py-6">
            <p className="text-sm text-muted-foreground">No issues found</p>
          </div>
        </CardContent>
      </Card>
    );
  }

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
    >
      <Card className={cn('hover:shadow-md transition-shadow', className)}>
        <CardHeader className="pb-2">
          <div className="flex items-center justify-between">
            <CardTitle className="text-base font-semibold">Top Issues</CardTitle>
            {onViewAll && (
              <Button variant="ghost" size="sm" onClick={onViewAll} className="text-xs">
                View All
                <ArrowRight className="h-3 w-3 ml-1" />
              </Button>
            )}
          </div>
        </CardHeader>
        <CardContent className="space-y-3">
          {issues.slice(0, 5).map((issue, index) => (
            <motion.div
              key={issue.id}
              initial={{ opacity: 0, x: -10 }}
              animate={{ opacity: 1, x: 0 }}
              transition={{ duration: 0.2, delay: index * 0.05 }}
              className={cn(
                'flex items-start gap-3 p-3 rounded-lg border bg-card hover:bg-muted/50 cursor-pointer transition-colors',
                onIssueClick && 'cursor-pointer'
              )}
              onClick={() => onIssueClick?.(issue)}
            >
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-1">
                  <SeverityBadge severity={issue.severity} size="sm" />
                  {issue.autoFixable && (
                    <span className="flex items-center gap-1 text-xs text-purple-600">
                      <Wand2 className="h-3 w-3" />
                      Auto-fix
                    </span>
                  )}
                </div>
                <h4 className="text-sm font-medium truncate">{issue.title}</h4>
                {issue.affectedUrl && (
                  <p className="text-xs text-muted-foreground truncate flex items-center gap-1 mt-1">
                    <ExternalLink className="h-3 w-3 flex-shrink-0" />
                    {issue.affectedUrl}
                  </p>
                )}
              </div>
              {issue.occurrences > 1 && (
                <div className="flex-shrink-0 bg-gray-100 rounded-full px-2 py-0.5 text-xs font-medium text-gray-600">
                  {issue.occurrences}x
                </div>
              )}
            </motion.div>
          ))}
        </CardContent>
      </Card>
    </motion.div>
  );
}

export function TopIssuesListSkeleton() {
  return (
    <Card>
      <CardHeader className="pb-2">
        <Skeleton className="h-5 w-24" />
      </CardHeader>
      <CardContent className="space-y-3">
        {Array.from({ length: 5 }).map((_, i) => (
          <div key={i} className="flex items-start gap-3 p-3 rounded-lg border">
            <div className="flex-1 min-w-0">
              <Skeleton className="h-5 w-16 mb-1" />
              <Skeleton className="h-4 w-full" />
              <Skeleton className="h-3 w-3/4 mt-1" />
            </div>
          </div>
        ))}
      </CardContent>
    </Card>
  );
}
