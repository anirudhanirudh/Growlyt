'use client';

import { cn } from '@/lib/utils';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { SeoScoreGauge } from '../shared/SeoScoreGauge';
import { motion } from 'framer-motion';
import { TrendingUp, TrendingDown, Minus } from 'lucide-react';

interface HealthScoreCardProps {
  title: string;
  score: number | null;
  change: number | null;
  isLoading?: boolean;
  description?: string;
  className?: string;
}

export function HealthScoreCard({
  title,
  score,
  change,
  isLoading,
  description,
  className,
}: HealthScoreCardProps) {
  if (isLoading) {
    return (
      <Card className={className}>
        <CardHeader className="pb-2">
          <Skeleton className="h-4 w-24" />
        </CardHeader>
        <CardContent className="flex items-center justify-between">
          <Skeleton className="h-16 w-16 rounded-full" />
          <div className="text-right">
            <Skeleton className="h-6 w-16" />
            <Skeleton className="h-4 w-24 mt-1" />
          </div>
        </CardContent>
      </Card>
    );
  }

  const TrendIcon = change === null ? Minus : change > 0 ? TrendingUp : change < 0 ? TrendingDown : Minus;
  const trendColor = change === null ? 'text-gray-400' : change > 0 ? 'text-emerald-600' : change < 0 ? 'text-red-600' : 'text-gray-400';

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
    >
      <Card className={cn('hover:shadow-md transition-shadow', className)}>
        <CardHeader className="pb-2">
          <CardTitle className="text-sm font-medium text-muted-foreground">
            {title}
          </CardTitle>
        </CardHeader>
        <CardContent className="flex items-center justify-between">
          <SeoScoreGauge score={score} size="md" />
          <div className="text-right">
            <div className={cn('flex items-center justify-end gap-1', trendColor)}>
              <TrendIcon className="h-4 w-4" />
              <span className="text-lg font-semibold">
                {change !== null ? (change > 0 ? '+' : '') + change : '-'}
              </span>
            </div>
            {description && (
              <p className="text-xs text-muted-foreground mt-1">{description}</p>
            )}
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}

export function HealthScoreCardSkeleton() {
  return (
    <Card>
      <CardHeader className="pb-2">
        <Skeleton className="h-4 w-24" />
      </CardHeader>
      <CardContent className="flex items-center justify-between">
        <Skeleton className="h-16 w-16 rounded-full" />
        <div className="text-right">
          <Skeleton className="h-6 w-16" />
          <Skeleton className="h-4 w-24 mt-1" />
        </div>
      </CardContent>
    </Card>
  );
}
