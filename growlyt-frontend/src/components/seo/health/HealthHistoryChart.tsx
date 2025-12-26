'use client';

import { cn } from '@/lib/utils';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { motion } from 'framer-motion';
import { useState } from 'react';
import type { SeoHealthHistory } from '@/types/seo';

interface HealthHistoryChartProps {
  history: SeoHealthHistory[];
  isLoading?: boolean;
  className?: string;
}

type MetricType = 'overall' | 'technical' | 'content' | 'performance' | 'mobile' | 'security';

const metricConfig: Record<MetricType, { label: string; color: string }> = {
  overall: { label: 'Overall Score', color: 'bg-blue-500' },
  technical: { label: 'Technical', color: 'bg-cyan-500' },
  content: { label: 'Content', color: 'bg-purple-500' },
  performance: { label: 'Performance', color: 'bg-amber-500' },
  mobile: { label: 'Mobile', color: 'bg-emerald-500' },
  security: { label: 'Security', color: 'bg-red-500' },
};

export function HealthHistoryChart({
  history,
  isLoading,
  className,
}: HealthHistoryChartProps) {
  const [selectedMetric, setSelectedMetric] = useState<MetricType>('overall');

  if (isLoading) {
    return <HealthHistoryChartSkeleton />;
  }

  if (history.length === 0) {
    return (
      <Card className={className}>
        <CardHeader>
          <CardTitle className="text-base font-semibold">Score History</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="text-center py-8">
            <p className="text-sm text-muted-foreground">
              No historical data available yet. Run an audit to start tracking.
            </p>
          </div>
        </CardContent>
      </Card>
    );
  }

  const getMetricValue = (item: SeoHealthHistory) => {
    switch (selectedMetric) {
      case 'overall':
        return item.overallScore;
      case 'technical':
        return item.technicalScore;
      case 'content':
        return item.contentScore;
      case 'performance':
        return item.performanceScore;
      case 'mobile':
        return item.mobileScore;
      case 'security':
        return item.securityScore;
      default:
        return item.overallScore;
    }
  };

  const sortedHistory = [...history].sort(
    (a, b) => new Date(a.recordedDate).getTime() - new Date(b.recordedDate).getTime()
  );

  const maxValue = 100;
  const chartHeight = 160;

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
    >
      <Card className={cn('hover:shadow-md transition-shadow', className)}>
        <CardHeader className="pb-2">
          <div className="flex items-center justify-between">
            <CardTitle className="text-base font-semibold">Score History</CardTitle>
            <Select
              value={selectedMetric}
              onValueChange={(v) => setSelectedMetric(v as MetricType)}
            >
              <SelectTrigger className="w-[140px] h-8">
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                {Object.entries(metricConfig).map(([key, config]) => (
                  <SelectItem key={key} value={key}>
                    {config.label}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
        </CardHeader>
        <CardContent>
          <div className="relative" style={{ height: chartHeight }}>
            {/* Y-axis labels */}
            <div className="absolute left-0 top-0 bottom-0 flex flex-col justify-between text-xs text-muted-foreground">
              <span>100</span>
              <span>50</span>
              <span>0</span>
            </div>

            {/* Chart area */}
            <div className="ml-8 h-full relative">
              {/* Grid lines */}
              <div className="absolute inset-0 flex flex-col justify-between pointer-events-none">
                {[0, 1, 2].map((i) => (
                  <div key={i} className="border-t border-gray-100" />
                ))}
              </div>

              {/* Bars */}
              <div className="flex items-end justify-between h-full gap-1 relative z-10">
                {sortedHistory.slice(-14).map((item, index) => {
                  const value = getMetricValue(item);
                  const height = value !== null ? (value / maxValue) * 100 : 0;
                  const date = new Date(item.recordedDate);
                  const dayLabel = date.toLocaleDateString('en-US', { day: 'numeric' });

                  return (
                    <div
                      key={item.id}
                      className="flex-1 flex flex-col items-center group"
                    >
                      <motion.div
                        className={cn(
                          'w-full rounded-t transition-opacity',
                          metricConfig[selectedMetric].color,
                          'group-hover:opacity-80'
                        )}
                        initial={{ height: 0 }}
                        animate={{ height: `${height}%` }}
                        transition={{ duration: 0.5, delay: index * 0.02 }}
                        title={`${date.toLocaleDateString()}: ${value ?? 'N/A'}`}
                      />
                      <span className="text-[10px] text-muted-foreground mt-1">
                        {dayLabel}
                      </span>
                    </div>
                  );
                })}
              </div>
            </div>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}

export function HealthHistoryChartSkeleton() {
  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <Skeleton className="h-5 w-28" />
          <Skeleton className="h-8 w-32" />
        </div>
      </CardHeader>
      <CardContent>
        <Skeleton className="h-40 w-full" />
      </CardContent>
    </Card>
  );
}
