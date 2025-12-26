'use client';

import { cn } from '@/lib/utils';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { motion } from 'framer-motion';
import { AlertCircle, AlertTriangle, MinusCircle, Info, Wand2, ArrowRight } from 'lucide-react';
import type { IssueSummary } from '@/types/seo';

interface IssueSummaryCardProps {
  summary: IssueSummary | null;
  isLoading?: boolean;
  onViewIssues?: () => void;
  onAutoFix?: () => void;
  className?: string;
}

export function IssueSummaryCard({
  summary,
  isLoading,
  onViewIssues,
  onAutoFix,
  className,
}: IssueSummaryCardProps) {
  if (isLoading) {
    return <IssueSummaryCardSkeleton />;
  }

  if (!summary) {
    return null;
  }

  const issueTypes = [
    { label: 'Critical', count: summary.critical, color: 'bg-red-500', Icon: AlertCircle },
    { label: 'High', count: summary.high, color: 'bg-orange-500', Icon: AlertTriangle },
    { label: 'Medium', count: summary.medium, color: 'bg-amber-500', Icon: MinusCircle },
    { label: 'Low', count: summary.low, color: 'bg-blue-500', Icon: Info },
  ];

  const openIssues = summary.total - summary.fixed;
  const fixedPercentage = summary.total > 0 ? Math.round((summary.fixed / summary.total) * 100) : 100;

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
    >
      <Card className={cn('hover:shadow-md transition-shadow', className)}>
        <CardHeader className="pb-2">
          <div className="flex items-center justify-between">
            <CardTitle className="text-base font-semibold">Issues Overview</CardTitle>
            {onViewIssues && (
              <Button variant="ghost" size="sm" onClick={onViewIssues} className="text-xs">
                View All
                <ArrowRight className="h-3 w-3 ml-1" />
              </Button>
            )}
          </div>
        </CardHeader>
        <CardContent>
          {/* Issue Type Breakdown */}
          <div className="grid grid-cols-4 gap-3 mb-4">
            {issueTypes.map((type) => (
              <div key={type.label} className="text-center">
                <div
                  className={cn(
                    'mx-auto flex h-10 w-10 items-center justify-center rounded-full mb-1',
                    type.count > 0 ? `${type.color}/10` : 'bg-gray-100'
                  )}
                >
                  <type.Icon
                    className={cn(
                      'h-5 w-5',
                      type.count > 0 ? type.color.replace('bg-', 'text-') : 'text-gray-400'
                    )}
                  />
                </div>
                <p className="text-lg font-bold">{type.count}</p>
                <p className="text-xs text-muted-foreground">{type.label}</p>
              </div>
            ))}
          </div>

          {/* Progress Bar */}
          <div className="mb-4">
            <div className="flex items-center justify-between text-sm mb-2">
              <span className="text-muted-foreground">Issues Fixed</span>
              <span className="font-medium">{summary.fixed} / {summary.total}</span>
            </div>
            <Progress value={fixedPercentage} className="h-2" />
          </div>

          {/* Auto-Fix Button */}
          {summary.autoFixable > 0 && onAutoFix && (
            <Button
              variant="outline"
              size="sm"
              onClick={onAutoFix}
              className="w-full gap-2"
            >
              <Wand2 className="h-4 w-4" />
              Auto-fix {summary.autoFixable} issue{summary.autoFixable > 1 ? 's' : ''}
            </Button>
          )}
        </CardContent>
      </Card>
    </motion.div>
  );
}

export function IssueSummaryCardSkeleton() {
  return (
    <Card>
      <CardHeader className="pb-2">
        <Skeleton className="h-5 w-32" />
      </CardHeader>
      <CardContent>
        <div className="grid grid-cols-4 gap-3 mb-4">
          {Array.from({ length: 4 }).map((_, i) => (
            <div key={i} className="text-center">
              <Skeleton className="h-10 w-10 rounded-full mx-auto mb-1" />
              <Skeleton className="h-6 w-8 mx-auto" />
              <Skeleton className="h-3 w-12 mx-auto mt-1" />
            </div>
          ))}
        </div>
        <Skeleton className="h-2 w-full mb-4" />
        <Skeleton className="h-9 w-full" />
      </CardContent>
    </Card>
  );
}
