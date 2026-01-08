'use client';

import { Badge } from '@/components/ui/badge';
import { cn } from '@/lib/utils';
import { Zap, Crown, Clock, Eye } from 'lucide-react';
import type { KeywordPriority } from '@/types/content';

interface PriorityBadgeProps {
  priority: KeywordPriority | null | undefined;
  showIcon?: boolean;
  size?: 'sm' | 'default';
}

const priorityConfig: Record<KeywordPriority, { label: string; icon: typeof Zap; className: string }> = {
  QUICK_WIN: {
    label: 'Quick Win',
    icon: Zap,
    className: 'bg-emerald-100 text-emerald-700 hover:bg-emerald-100',
  },
  AUTHORITY_BUILDER: {
    label: 'Authority',
    icon: Crown,
    className: 'bg-purple-100 text-purple-700 hover:bg-purple-100',
  },
  LONG_TERM: {
    label: 'Long Term',
    icon: Clock,
    className: 'bg-blue-100 text-blue-700 hover:bg-blue-100',
  },
  MONITOR: {
    label: 'Monitor',
    icon: Eye,
    className: 'bg-gray-100 text-gray-600 hover:bg-gray-100',
  },
};

export function PriorityBadge({ priority, showIcon = true, size = 'default' }: PriorityBadgeProps) {
  if (!priority) {
    return (
      <Badge
        variant="secondary"
        className={cn(
          'bg-gray-100 text-gray-500 hover:bg-gray-100 gap-1',
          size === 'sm' && 'text-xs px-1.5 py-0'
        )}
      >
        -
      </Badge>
    );
  }
  const config = priorityConfig[priority];
  const Icon = config.icon;

  return (
    <Badge
      variant="secondary"
      className={cn(
        config.className,
        'gap-1',
        size === 'sm' && 'text-xs px-1.5 py-0'
      )}
    >
      {showIcon && <Icon className={cn('h-3 w-3', size === 'sm' && 'h-2.5 w-2.5')} />}
      {config.label}
    </Badge>
  );
}
