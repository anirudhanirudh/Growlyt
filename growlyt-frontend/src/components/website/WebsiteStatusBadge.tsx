'use client';

import * as React from 'react';
import {
  CheckCircle2,
  Clock,
  Loader2,
  Pause,
  Archive,
  AlertCircle,
  ShieldCheck,
  ShieldX,
  ShieldAlert,
} from 'lucide-react';
import { Badge } from '@/components/ui/badge';
import type { WebsiteStatus, SslStatus, PublishStatusType } from '@/types/models';
import { cn } from '@/lib/utils';

interface WebsiteStatusBadgeProps {
  status: WebsiteStatus;
  className?: string;
}

const websiteStatusConfig: Record<WebsiteStatus, { label: string; icon: React.ElementType; className: string }> = {
  DRAFT: {
    label: 'Draft',
    icon: Clock,
    className: 'bg-muted text-muted-foreground hover:bg-muted/80',
  },
  GENERATING: {
    label: 'Generating',
    icon: Loader2,
    className: 'bg-blue-100 text-blue-700 hover:bg-blue-200 dark:bg-blue-900/30 dark:text-blue-400 dark:hover:bg-blue-900/50',
  },
  PUBLISHED: {
    label: 'Published',
    icon: CheckCircle2,
    className: 'bg-green-100 text-green-700 hover:bg-green-200 dark:bg-green-900/30 dark:text-green-400 dark:hover:bg-green-900/50',
  },
  PAUSED: {
    label: 'Paused',
    icon: Pause,
    className: 'bg-yellow-100 text-yellow-700 hover:bg-yellow-200 dark:bg-yellow-900/30 dark:text-yellow-400 dark:hover:bg-yellow-900/50',
  },
  ARCHIVED: {
    label: 'Archived',
    icon: Archive,
    className: 'bg-muted text-muted-foreground hover:bg-muted/80',
  },
};

export function WebsiteStatusBadge({ status, className }: WebsiteStatusBadgeProps) {
  const config = websiteStatusConfig[status];
  const Icon = config.icon;
  const isGenerating = status === 'GENERATING';

  return (
    <Badge className={cn('gap-1', config.className, className)}>
      <Icon className={cn('h-3 w-3', isGenerating && 'animate-spin')} />
      {config.label}
    </Badge>
  );
}

interface SslStatusBadgeProps {
  status: SslStatus;
  className?: string;
}

const sslStatusConfig: Record<SslStatus, { label: string; icon: React.ElementType; className: string }> = {
  PENDING: {
    label: 'SSL Pending',
    icon: Clock,
    className: 'bg-muted text-muted-foreground hover:bg-muted/80',
  },
  PROVISIONING: {
    label: 'Provisioning SSL',
    icon: Loader2,
    className: 'bg-blue-100 text-blue-700 hover:bg-blue-200 dark:bg-blue-900/30 dark:text-blue-400',
  },
  ACTIVE: {
    label: 'SSL Active',
    icon: ShieldCheck,
    className: 'bg-green-100 text-green-700 hover:bg-green-200 dark:bg-green-900/30 dark:text-green-400',
  },
  FAILED: {
    label: 'SSL Failed',
    icon: ShieldX,
    className: 'bg-red-100 text-red-700 hover:bg-red-200 dark:bg-red-900/30 dark:text-red-400',
  },
  EXPIRED: {
    label: 'SSL Expired',
    icon: ShieldAlert,
    className: 'bg-yellow-100 text-yellow-700 hover:bg-yellow-200 dark:bg-yellow-900/30 dark:text-yellow-400',
  },
};

export function SslStatusBadge({ status, className }: SslStatusBadgeProps) {
  const config = sslStatusConfig[status];
  const Icon = config.icon;
  const isProvisioning = status === 'PROVISIONING';

  return (
    <Badge className={cn('gap-1', config.className, className)}>
      <Icon className={cn('h-3 w-3', isProvisioning && 'animate-spin')} />
      {config.label}
    </Badge>
  );
}

interface PublishStatusBadgeProps {
  status: PublishStatusType;
  className?: string;
}

const publishStatusConfig: Record<PublishStatusType, { label: string; icon: React.ElementType; className: string }> = {
  PENDING: {
    label: 'Pending',
    icon: Clock,
    className: 'bg-muted text-muted-foreground hover:bg-muted/80',
  },
  IN_PROGRESS: {
    label: 'Publishing',
    icon: Loader2,
    className: 'bg-blue-100 text-blue-700 hover:bg-blue-200 dark:bg-blue-900/30 dark:text-blue-400',
  },
  COMPLETED: {
    label: 'Completed',
    icon: CheckCircle2,
    className: 'bg-green-100 text-green-700 hover:bg-green-200 dark:bg-green-900/30 dark:text-green-400',
  },
  FAILED: {
    label: 'Failed',
    icon: AlertCircle,
    className: 'bg-red-100 text-red-700 hover:bg-red-200 dark:bg-red-900/30 dark:text-red-400',
  },
};

export function PublishStatusBadge({ status, className }: PublishStatusBadgeProps) {
  const config = publishStatusConfig[status];
  const Icon = config.icon;
  const isInProgress = status === 'IN_PROGRESS';

  return (
    <Badge className={cn('gap-1', config.className, className)}>
      <Icon className={cn('h-3 w-3', isInProgress && 'animate-spin')} />
      {config.label}
    </Badge>
  );
}
