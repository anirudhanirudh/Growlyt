'use client';

import { Badge } from '@/components/ui/badge';
import { cn } from '@/lib/utils';
import type { ContentStatus, CalendarEntryStatus, RefreshTaskStatus } from '@/types/content';

interface ContentStatusBadgeProps {
  status: ContentStatus | CalendarEntryStatus | RefreshTaskStatus | string;
  size?: 'sm' | 'default';
}

const statusConfig: Record<string, { label: string; className: string }> = {
  // Content Status
  IDEA: { label: 'Idea', className: 'bg-slate-100 text-slate-700 hover:bg-slate-100' },
  BRIEF: { label: 'Brief', className: 'bg-purple-100 text-purple-700 hover:bg-purple-100' },
  DRAFT: { label: 'Draft', className: 'bg-amber-100 text-amber-700 hover:bg-amber-100' },
  REVIEW: { label: 'Review', className: 'bg-blue-100 text-blue-700 hover:bg-blue-100' },
  SCHEDULED: { label: 'Scheduled', className: 'bg-cyan-100 text-cyan-700 hover:bg-cyan-100' },
  PUBLISHED: { label: 'Published', className: 'bg-emerald-100 text-emerald-700 hover:bg-emerald-100' },
  ARCHIVED: { label: 'Archived', className: 'bg-gray-100 text-gray-500 hover:bg-gray-100' },

  // Calendar Status
  DRAFT_DUE: { label: 'Draft Due', className: 'bg-amber-100 text-amber-700 hover:bg-amber-100' },
  REVIEW_DUE: { label: 'Review Due', className: 'bg-blue-100 text-blue-700 hover:bg-blue-100' },
  MISSED: { label: 'Missed', className: 'bg-red-100 text-red-700 hover:bg-red-100' },

  // Refresh Status
  PENDING: { label: 'Pending', className: 'bg-amber-100 text-amber-700 hover:bg-amber-100' },
  IN_PROGRESS: { label: 'In Progress', className: 'bg-blue-100 text-blue-700 hover:bg-blue-100' },
  COMPLETED: { label: 'Completed', className: 'bg-emerald-100 text-emerald-700 hover:bg-emerald-100' },
  SKIPPED: { label: 'Skipped', className: 'bg-gray-100 text-gray-500 hover:bg-gray-100' },
  FAILED: { label: 'Failed', className: 'bg-red-100 text-red-700 hover:bg-red-100' },
  CANCELLED: { label: 'Cancelled', className: 'bg-gray-100 text-gray-500 hover:bg-gray-100' },
};

export function ContentStatusBadge({ status, size = 'default' }: ContentStatusBadgeProps) {
  const config = statusConfig[status] || { label: status, className: 'bg-gray-100 text-gray-600' };

  return (
    <Badge
      variant="secondary"
      className={cn(
        config.className,
        size === 'sm' && 'text-xs px-1.5 py-0'
      )}
    >
      {config.label}
    </Badge>
  );
}
