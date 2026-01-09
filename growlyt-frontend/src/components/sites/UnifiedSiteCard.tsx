'use client';

import * as React from 'react';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { formatDistanceToNow } from 'date-fns';
import {
  Globe,
  ExternalLink,
  MoreHorizontal,
  Trash2,
  Settings,
  Search,
  FileText,
  Users,
  BarChart3,
  Plug2,
  CheckCircle2,
  AlertCircle,
  XCircle,
  RefreshCw,
} from 'lucide-react';
import { Card, CardContent } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { Tooltip, TooltipContent, TooltipTrigger, TooltipProvider } from '@/components/ui/tooltip';
import { HostingTypeBadge, getPlatformDisplayName } from './HostingTypeBadge';
import type { UnifiedSite } from '@/types/unified-sites';
import { cn } from '@/lib/utils';

interface UnifiedSiteCardProps {
  site: UnifiedSite;
  onSeoClick?: (site: UnifiedSite) => void;
  onContentClick?: (site: UnifiedSite) => void;
  onLeadsClick?: (site: UnifiedSite) => void;
  onAnalyticsClick?: (site: UnifiedSite) => void;
  onSettingsClick?: (site: UnifiedSite) => void;
  onDelete?: (site: UnifiedSite) => void;
  onConnectCms?: (site: UnifiedSite) => void;
  className?: string;
}

// SEO Score color helper
function getSeoScoreColor(score: number | null | undefined): string {
  if (!score) return 'text-muted-foreground';
  if (score >= 80) return 'text-green-600 dark:text-green-400';
  if (score >= 60) return 'text-yellow-600 dark:text-yellow-400';
  return 'text-red-600 dark:text-red-400';
}

// SEO Score background helper
function getSeoScoreBg(score: number | null | undefined): string {
  if (!score) return 'bg-muted';
  if (score >= 80) return 'bg-green-100 dark:bg-green-900/30';
  if (score >= 60) return 'bg-yellow-100 dark:bg-yellow-900/30';
  return 'bg-red-100 dark:bg-red-900/30';
}

export function UnifiedSiteCard({
  site,
  onSeoClick,
  onContentClick,
  onLeadsClick,
  onAnalyticsClick,
  onSettingsClick,
  onDelete,
  onConnectCms,
  className,
}: UnifiedSiteCardProps) {
  const isExternal = site.hostingType === 'EXTERNAL';
  const displayUrl = site.domain || site.url;
  const platformLabel = getPlatformDisplayName(site.hostingType, site.platformType);

  // Status display for Growlyt vs External sites
  const getStatusDisplay = () => {
    if (isExternal) {
      if (site.isCmsConnected) {
        return {
          label: 'CMS Connected',
          icon: CheckCircle2,
          className: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
        };
      }
      return {
        label: 'CMS Not Connected',
        icon: AlertCircle,
        className: 'bg-amber-100 text-amber-700 dark:bg-amber-900/30 dark:text-amber-400',
      };
    }
    // Growlyt sites
    if (site.isActive) {
      return {
        label: 'Published',
        icon: CheckCircle2,
        className: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
      };
    }
    return {
      label: 'Draft',
      icon: AlertCircle,
      className: 'bg-muted text-muted-foreground',
    };
  };

  const statusConfig = getStatusDisplay();
  const StatusIcon = statusConfig.icon;

  return (
    <TooltipProvider>
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3 }}
      >
        <Card className={cn('group relative overflow-hidden transition-all hover:shadow-lg', className)}>
          {/* Site Preview / Header Area */}
          <div className="relative h-32 bg-gradient-to-br from-muted/50 to-muted overflow-hidden">
            {/* Placeholder for website screenshot */}
            <div className="absolute inset-0 flex items-center justify-center">
              <div className="text-center">
                <Globe className="h-10 w-10 mx-auto text-muted-foreground/30" />
                <p className="text-xs text-muted-foreground/50 mt-1">Site Preview</p>
              </div>
            </div>

            {/* Type Badge */}
            <div className="absolute top-3 left-3 flex items-center gap-2">
              <HostingTypeBadge
                type={site.hostingType}
                platform={site.platformType}
                size="md"
              />
            </div>

            {/* SEO Score Badge */}
            {site.seoScore !== null && site.seoScore !== undefined && (
              <div className="absolute top-3 right-3">
                <Tooltip>
                  <TooltipTrigger asChild>
                    <div
                      className={cn(
                        'flex items-center gap-1 rounded-md px-2 py-1 text-xs font-semibold',
                        getSeoScoreBg(site.seoScore),
                        getSeoScoreColor(site.seoScore)
                      )}
                    >
                      <span>{site.seoScore}</span>
                      <span className="text-[10px] opacity-70">/100</span>
                    </div>
                  </TooltipTrigger>
                  <TooltipContent>SEO Health Score</TooltipContent>
                </Tooltip>
              </div>
            )}

            {/* Hover Quick Actions */}
            <div className="absolute inset-0 bg-black/50 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-2">
              <Tooltip>
                <TooltipTrigger asChild>
                  <Button
                    size="sm"
                    variant="secondary"
                    onClick={() => onSeoClick?.(site)}
                    className="h-8 w-8 p-0"
                  >
                    <Search className="h-4 w-4" />
                  </Button>
                </TooltipTrigger>
                <TooltipContent>View SEO</TooltipContent>
              </Tooltip>

              <Tooltip>
                <TooltipTrigger asChild>
                  <Button
                    size="sm"
                    variant="secondary"
                    onClick={() => onContentClick?.(site)}
                    className="h-8 w-8 p-0"
                  >
                    <FileText className="h-4 w-4" />
                  </Button>
                </TooltipTrigger>
                <TooltipContent>View Content</TooltipContent>
              </Tooltip>

              <Tooltip>
                <TooltipTrigger asChild>
                  <Button
                    size="sm"
                    variant="secondary"
                    onClick={() => onLeadsClick?.(site)}
                    className="h-8 w-8 p-0"
                  >
                    <Users className="h-4 w-4" />
                  </Button>
                </TooltipTrigger>
                <TooltipContent>View Leads</TooltipContent>
              </Tooltip>

              <Tooltip>
                <TooltipTrigger asChild>
                  <Button
                    size="sm"
                    variant="secondary"
                    onClick={() => onAnalyticsClick?.(site)}
                    className="h-8 w-8 p-0"
                  >
                    <BarChart3 className="h-4 w-4" />
                  </Button>
                </TooltipTrigger>
                <TooltipContent>View Analytics</TooltipContent>
              </Tooltip>
            </div>
          </div>

          <CardContent className="p-4">
            <div className="flex items-start justify-between gap-2">
              <div className="min-w-0 flex-1">
                <h3 className="font-semibold text-lg truncate">{site.name}</h3>
                {displayUrl && (
                  <a
                    href={site.url.startsWith('http') ? site.url : `https://${site.url}`}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="text-sm text-muted-foreground hover:text-primary flex items-center gap-1 truncate"
                  >
                    {displayUrl}
                    <ExternalLink className="h-3 w-3 flex-shrink-0" />
                  </a>
                )}
              </div>

              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <Button variant="ghost" size="icon" className="h-8 w-8 flex-shrink-0">
                    <MoreHorizontal className="h-4 w-4" />
                  </Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent align="end" className="w-48">
                  <DropdownMenuItem onClick={() => onSettingsClick?.(site)}>
                    <Settings className="h-4 w-4 mr-2" />
                    Settings
                  </DropdownMenuItem>
                  {isExternal && !site.isCmsConnected && (
                    <DropdownMenuItem onClick={() => onConnectCms?.(site)}>
                      <Plug2 className="h-4 w-4 mr-2" />
                      Connect CMS
                    </DropdownMenuItem>
                  )}
                  <DropdownMenuSeparator />
                  <DropdownMenuItem
                    onClick={() => onDelete?.(site)}
                    className="text-destructive focus:text-destructive"
                  >
                    <Trash2 className="h-4 w-4 mr-2" />
                    Delete
                  </DropdownMenuItem>
                </DropdownMenuContent>
              </DropdownMenu>
            </div>

            {/* Metrics Row */}
            <div className="mt-4 flex items-center gap-4 text-sm">
              {/* SEO Score */}
              <div className="flex items-center gap-1.5">
                <Search className="h-3.5 w-3.5 text-muted-foreground" />
                <span className={cn('font-medium', getSeoScoreColor(site.seoScore))}>
                  {site.seoScore ?? '--'}
                </span>
                <span className="text-muted-foreground">/100</span>
              </div>

              {/* Lead Count */}
              <div className="flex items-center gap-1.5">
                <Users className="h-3.5 w-3.5 text-muted-foreground" />
                <span className="font-medium">{site.leadCount ?? 0}</span>
                <span className="text-muted-foreground">leads</span>
              </div>

              {/* Page Count (if available) */}
              {site.pageCount !== undefined && (
                <div className="flex items-center gap-1.5">
                  <FileText className="h-3.5 w-3.5 text-muted-foreground" />
                  <span className="font-medium">{site.pageCount}</span>
                  <span className="text-muted-foreground">pages</span>
                </div>
              )}
            </div>

            {/* Status Row */}
            <div className="mt-4 flex items-center justify-between">
              <Badge className={cn('gap-1', statusConfig.className)}>
                <StatusIcon className="h-3 w-3" />
                {statusConfig.label}
              </Badge>

              {/* Last Activity */}
              {(site.lastAuditAt || site.lastPublishAt || site.updatedAt) && (
                <span className="text-xs text-muted-foreground">
                  Updated{' '}
                  {formatDistanceToNow(
                    new Date(site.lastAuditAt || site.lastPublishAt || site.updatedAt || site.createdAt),
                    { addSuffix: true }
                  )}
                </span>
              )}
            </div>

            {/* External Site CMS Connection Prompt */}
            {isExternal && !site.isCmsConnected && (
              <div className="mt-4 p-3 rounded-lg border border-dashed bg-muted/50">
                <div className="flex items-center gap-2 text-sm">
                  <Plug2 className="h-4 w-4 text-muted-foreground" />
                  <span className="text-muted-foreground">
                    Connect your CMS to publish content directly
                  </span>
                </div>
                <Button
                  size="sm"
                  variant="outline"
                  className="mt-2 w-full"
                  onClick={() => onConnectCms?.(site)}
                >
                  Connect {platformLabel}
                </Button>
              </div>
            )}
          </CardContent>
        </Card>
      </motion.div>
    </TooltipProvider>
  );
}

/**
 * Skeleton loader for UnifiedSiteCard
 */
export function UnifiedSiteCardSkeleton() {
  return (
    <Card className="overflow-hidden">
      <div className="h-32">
        <Skeleton className="h-full w-full" />
      </div>
      <CardContent className="p-4">
        <div className="flex items-start justify-between gap-2">
          <div className="flex-1">
            <Skeleton className="h-6 w-3/4 mb-2" />
            <Skeleton className="h-4 w-1/2" />
          </div>
          <Skeleton className="h-8 w-8 rounded" />
        </div>
        <div className="mt-4 flex items-center gap-4">
          <Skeleton className="h-4 w-16" />
          <Skeleton className="h-4 w-16" />
        </div>
        <div className="mt-4 flex items-center justify-between">
          <Skeleton className="h-5 w-24" />
          <Skeleton className="h-3 w-20" />
        </div>
      </CardContent>
    </Card>
  );
}

export default UnifiedSiteCard;
