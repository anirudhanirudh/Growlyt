'use client';

import { cn } from '@/lib/utils';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { motion } from 'framer-motion';
import { CheckCircle, XCircle, Clock, Search } from 'lucide-react';

interface IndexSummaryCardsProps {
  summary: {
    totalPages: number;
    indexedPages: number;
    notIndexedPages: number;
    indexRate: number;
  } | null;
  isLoading?: boolean;
  className?: string;
}

export function IndexSummaryCards({
  summary,
  isLoading,
  className,
}: IndexSummaryCardsProps) {
  if (isLoading) {
    return (
      <div className={cn('grid gap-4 md:grid-cols-4', className)}>
        {Array.from({ length: 4 }).map((_, i) => (
          <IndexSummaryCardSkeleton key={i} />
        ))}
      </div>
    );
  }

  if (!summary) {
    return null;
  }

  const stats = [
    {
      label: 'Total Pages',
      value: summary.totalPages,
      icon: Search,
      color: 'text-blue-600',
      bgColor: 'bg-blue-100',
    },
    {
      label: 'Indexed',
      value: summary.indexedPages,
      icon: CheckCircle,
      color: 'text-emerald-600',
      bgColor: 'bg-emerald-100',
    },
    {
      label: 'Not Indexed',
      value: summary.notIndexedPages,
      icon: XCircle,
      color: 'text-red-600',
      bgColor: 'bg-red-100',
    },
    {
      label: 'Index Rate',
      value: `${summary.indexRate}%`,
      icon: Clock,
      color: summary.indexRate >= 80 ? 'text-emerald-600' : summary.indexRate >= 50 ? 'text-amber-600' : 'text-red-600',
      bgColor: summary.indexRate >= 80 ? 'bg-emerald-100' : summary.indexRate >= 50 ? 'bg-amber-100' : 'bg-red-100',
      isProgress: true,
      progressValue: summary.indexRate,
    },
  ];

  return (
    <div className={cn('grid gap-4 md:grid-cols-4', className)}>
      {stats.map((stat, index) => (
        <motion.div
          key={stat.label}
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.3, delay: index * 0.05 }}
        >
          <Card className="hover:shadow-md transition-shadow">
            <CardContent className="pt-6">
              <div className="flex items-center gap-4">
                <div className={cn('p-3 rounded-lg', stat.bgColor)}>
                  <stat.icon className={cn('h-6 w-6', stat.color)} />
                </div>
                <div className="flex-1">
                  <p className="text-sm text-muted-foreground">{stat.label}</p>
                  <p className="text-2xl font-bold">{stat.value}</p>
                  {stat.isProgress && (
                    <Progress value={stat.progressValue} className="h-1.5 mt-2" />
                  )}
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>
      ))}
    </div>
  );
}

function IndexSummaryCardSkeleton() {
  return (
    <Card>
      <CardContent className="pt-6">
        <div className="flex items-center gap-4">
          <Skeleton className="h-12 w-12 rounded-lg" />
          <div className="flex-1">
            <Skeleton className="h-4 w-20 mb-1" />
            <Skeleton className="h-8 w-16" />
          </div>
        </div>
      </CardContent>
    </Card>
  );
}
