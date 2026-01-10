'use client';

import * as React from 'react';
import { ExternalLink, CheckCircle2, Clock, AlertCircle, Loader2 } from 'lucide-react';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip';
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from '@/components/ui/popover';
import { useArticlePublishStatus } from '@/lib/hooks/useCmsPublish';
import type { PublishStatus, SitePublishInfo } from '@/types/cms-publish';
import { cn } from '@/lib/utils';

interface PublishStatusBadgeProps {
  articleId: string;
  variant?: 'badge' | 'compact' | 'full';
  className?: string;
}

const statusConfig: Record<
  PublishStatus,
  { label: string; color: string; icon: React.ReactNode }
> = {
  PENDING: {
    label: 'Pending',
    color: 'bg-yellow-100 text-yellow-800 border-yellow-200',
    icon: <Clock className="h-3 w-3" />,
  },
  PUBLISHING: {
    label: 'Publishing',
    color: 'bg-blue-100 text-blue-800 border-blue-200',
    icon: <Loader2 className="h-3 w-3 animate-spin" />,
  },
  PUBLISHED: {
    label: 'Published',
    color: 'bg-green-100 text-green-800 border-green-200',
    icon: <CheckCircle2 className="h-3 w-3" />,
  },
  FAILED: {
    label: 'Failed',
    color: 'bg-red-100 text-red-800 border-red-200',
    icon: <AlertCircle className="h-3 w-3" />,
  },
  UPDATED: {
    label: 'Updated',
    color: 'bg-green-100 text-green-800 border-green-200',
    icon: <CheckCircle2 className="h-3 w-3" />,
  },
  DELETED: {
    label: 'Deleted',
    color: 'bg-gray-100 text-gray-800 border-gray-200',
    icon: <AlertCircle className="h-3 w-3" />,
  },
  SCHEDULED: {
    label: 'Scheduled',
    color: 'bg-purple-100 text-purple-800 border-purple-200',
    icon: <Clock className="h-3 w-3" />,
  },
};

function formatDate(dateString?: string): string {
  if (!dateString) return '';
  const date = new Date(dateString);
  return date.toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function PublishStatusBadge({
  articleId,
  variant = 'badge',
  className,
}: PublishStatusBadgeProps) {
  const { data: publishStatus, isLoading } = useArticlePublishStatus(articleId);

  // Count published sites
  const publishedSites = React.useMemo(() => {
    if (!publishStatus?.sites) return [];
    return publishStatus.sites.filter((site) => site.isPublished);
  }, [publishStatus]);

  if (isLoading) {
    return variant === 'compact' ? null : (
      <Badge variant="outline" className={cn('gap-1', className)}>
        <Loader2 className="h-3 w-3 animate-spin" />
      </Badge>
    );
  }

  if (!publishStatus || publishedSites.length === 0) {
    return null; // Don't show anything if not published
  }

  // Compact variant - just shows count
  if (variant === 'compact') {
    return (
      <TooltipProvider>
        <Tooltip>
          <TooltipTrigger asChild>
            <Badge
              variant="outline"
              className={cn(
                'gap-1 bg-green-50 text-green-700 border-green-200',
                className
              )}
            >
              <ExternalLink className="h-3 w-3" />
              {publishedSites.length}
            </Badge>
          </TooltipTrigger>
          <TooltipContent>
            <p>Published to {publishedSites.length} external site(s)</p>
          </TooltipContent>
        </Tooltip>
      </TooltipProvider>
    );
  }

  // Badge variant - shows with popover for details
  if (variant === 'badge') {
    return (
      <Popover>
        <PopoverTrigger asChild>
          <Badge
            variant="outline"
            className={cn(
              'gap-1 cursor-pointer hover:bg-green-100 bg-green-50 text-green-700 border-green-200',
              className
            )}
          >
            <CheckCircle2 className="h-3 w-3" />
            External ({publishedSites.length})
          </Badge>
        </PopoverTrigger>
        <PopoverContent className="w-80" align="start">
          <div className="space-y-3">
            <h4 className="font-medium text-sm">Published to External Sites</h4>
            <div className="space-y-2">
              {publishStatus.sites.map((site) => (
                <SitePublishItem key={site.siteId} site={site} />
              ))}
            </div>
          </div>
        </PopoverContent>
      </Popover>
    );
  }

  // Full variant - shows all sites inline
  return (
    <div className={cn('space-y-2', className)}>
      <h4 className="text-sm font-medium">External Publishing Status</h4>
      <div className="space-y-2">
        {publishStatus.sites.map((site) => (
          <SitePublishItem key={site.siteId} site={site} />
        ))}
      </div>
    </div>
  );
}

function SitePublishItem({ site }: { site: SitePublishInfo }) {
  const config = site.lastStatus
    ? statusConfig[site.lastStatus]
    : statusConfig.PENDING;

  return (
    <div className="flex items-center justify-between p-2 rounded-lg border bg-muted/30">
      <div className="flex items-center gap-2 min-w-0">
        <Badge variant="outline" className={cn('gap-1 shrink-0', config.color)}>
          {config.icon}
          {config.label}
        </Badge>
        <span className="text-sm truncate">{site.siteName}</span>
      </div>
      {site.publishedUrl && (
        <Button variant="ghost" size="icon" className="h-6 w-6 shrink-0" asChild>
          <a href={site.publishedUrl} target="_blank" rel="noopener noreferrer">
            <ExternalLink className="h-3 w-3" />
          </a>
        </Button>
      )}
    </div>
  );
}

export default PublishStatusBadge;
