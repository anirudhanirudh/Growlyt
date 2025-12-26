'use client';

import { motion } from 'framer-motion';
import { Card, CardContent } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Search,
  Zap,
  TrendingUp,
  Target,
  Star,
  Layers,
} from 'lucide-react';
import { formatNumber } from '@/lib/utils';
import type { Keyword, KeywordCluster } from '@/types/content';

interface KeywordStatsCardsProps {
  keywords: Keyword[];
  clusters: KeywordCluster[];
  isLoading?: boolean;
}

export function KeywordStatsCards({ keywords, clusters, isLoading }: KeywordStatsCardsProps) {
  if (isLoading) {
    return (
      <div className="grid gap-4 md:grid-cols-3 lg:grid-cols-6">
        {Array.from({ length: 6 }).map((_, i) => (
          <Card key={i}>
            <CardContent className="p-4">
              <Skeleton className="h-4 w-20 mb-2" />
              <Skeleton className="h-8 w-16" />
            </CardContent>
          </Card>
        ))}
      </div>
    );
  }

  const totalVolume = keywords.reduce((acc, k) => acc + k.searchVolume, 0);
  const trackedCount = keywords.filter((k) => k.isTracked).length;
  const quickWins = keywords.filter((k) => k.priority === 'QUICK_WIN');
  const avgDifficulty = keywords.length > 0
    ? Math.round(keywords.reduce((acc, k) => acc + k.keywordDifficulty, 0) / keywords.length)
    : 0;
  const rankedKeywords = keywords.filter((k) => k.serpPosition && k.serpPosition <= 100);
  const top10Keywords = keywords.filter((k) => k.serpPosition && k.serpPosition <= 10);

  const stats = [
    {
      label: 'Total Keywords',
      value: formatNumber(keywords.length),
      icon: Search,
      color: 'text-blue-600',
      bgColor: 'bg-blue-100',
    },
    {
      label: 'Total Volume',
      value: formatNumber(totalVolume),
      icon: TrendingUp,
      color: 'text-purple-600',
      bgColor: 'bg-purple-100',
    },
    {
      label: 'Quick Wins',
      value: quickWins.length.toString(),
      icon: Zap,
      color: 'text-emerald-600',
      bgColor: 'bg-emerald-100',
    },
    {
      label: 'Tracked',
      value: trackedCount.toString(),
      icon: Star,
      color: 'text-amber-600',
      bgColor: 'bg-amber-100',
    },
    {
      label: 'Clusters',
      value: clusters.length.toString(),
      icon: Layers,
      color: 'text-indigo-600',
      bgColor: 'bg-indigo-100',
    },
    {
      label: 'Top 10 Rankings',
      value: top10Keywords.length.toString(),
      icon: Target,
      color: 'text-rose-600',
      bgColor: 'bg-rose-100',
      subtitle: rankedKeywords.length > 0 ? `of ${rankedKeywords.length} ranked` : undefined,
    },
  ];

  return (
    <div className="grid gap-4 md:grid-cols-3 lg:grid-cols-6">
      {stats.map((stat, index) => (
        <motion.div
          key={stat.label}
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: index * 0.05 }}
        >
          <Card className="hover:shadow-md transition-shadow">
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className={`flex h-10 w-10 items-center justify-center rounded-lg ${stat.bgColor}`}>
                  <stat.icon className={`h-5 w-5 ${stat.color}`} />
                </div>
                <div>
                  <p className="text-xs text-muted-foreground">{stat.label}</p>
                  <p className="text-xl font-bold tabular-nums">{stat.value}</p>
                  {stat.subtitle && (
                    <p className="text-xs text-muted-foreground">{stat.subtitle}</p>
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
