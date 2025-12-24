'use client';

import * as React from 'react';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { formatDistanceToNow } from 'date-fns';
import {
  Globe,
  ExternalLink,
  Eye,
  Edit2,
  MoreHorizontal,
  Trash2,
  Copy,
  Settings,
  BarChart3,
  FileText,
  Loader2,
  Building2,
  Newspaper,
  CheckCircle2,
  AlertCircle,
  Clock,
  Pause,
  Archive,
} from 'lucide-react';
import { Card, CardContent } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import { Skeleton } from '@/components/ui/skeleton';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import type { WebsiteListItem, WebsiteStatus, WebsiteType } from '@/types/models';
import { cn } from '@/lib/utils';

interface WebsiteCardProps {
  website: WebsiteListItem;
  onEdit?: (website: WebsiteListItem) => void;
  onPreview?: (website: WebsiteListItem) => void;
  onDelete?: (website: WebsiteListItem) => void;
  onDuplicate?: (website: WebsiteListItem) => void;
  onSettings?: (website: WebsiteListItem) => void;
  className?: string;
}

const statusConfig: Record<WebsiteStatus, { label: string; icon: React.ElementType; variant: 'default' | 'secondary' | 'destructive' | 'outline'; className?: string }> = {
  DRAFT: { label: 'Draft', icon: Clock, variant: 'secondary', className: 'bg-muted text-muted-foreground' },
  GENERATING: { label: 'Generating', icon: Loader2, variant: 'default', className: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400' },
  PUBLISHED: { label: 'Published', icon: CheckCircle2, variant: 'default', className: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400' },
  PAUSED: { label: 'Paused', icon: Pause, variant: 'outline', className: 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-400' },
  ARCHIVED: { label: 'Archived', icon: Archive, variant: 'secondary', className: 'bg-muted text-muted-foreground' },
};

const typeConfig: Record<WebsiteType, { label: string; icon: React.ElementType; color: string }> = {
  COMPANY: { label: 'Company Site', icon: Building2, color: 'text-blue-600 dark:text-blue-400' },
  BLOG: { label: 'Blog Site', icon: Newspaper, color: 'text-purple-600 dark:text-purple-400' },
};

export function WebsiteCard({
  website,
  onEdit,
  onPreview,
  onDelete,
  onDuplicate,
  onSettings,
  className,
}: WebsiteCardProps) {
  const status = statusConfig[website.status];
  const type = typeConfig[website.type];
  const StatusIcon = status.icon;
  const TypeIcon = type.icon;

  const isGenerating = website.status === 'GENERATING';
  const displayUrl = website.customDomain || website.subdomain ? `${website.subdomain || ''}.growlyt.site` : null;

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
    >
      <Card className={cn('group relative overflow-hidden transition-all hover:shadow-lg', className)}>
        {/* Website Screenshot Preview */}
        <div className="relative aspect-video w-full bg-gradient-to-br from-muted/50 to-muted overflow-hidden">
          {/* Placeholder for website screenshot */}
          <div className="absolute inset-0 flex items-center justify-center">
            <div className="text-center">
              <Globe className="h-12 w-12 mx-auto text-muted-foreground/30" />
              <p className="text-sm text-muted-foreground/50 mt-2">Website Preview</p>
            </div>
          </div>

          {/* Type Badge */}
          <div className="absolute top-3 left-3">
            <Badge variant="secondary" className="bg-background/80 backdrop-blur-sm">
              <TypeIcon className={cn('h-3 w-3 mr-1', type.color)} />
              {type.label}
            </Badge>
          </div>

          {/* Hover Actions */}
          <div className="absolute inset-0 bg-black/50 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-2">
            <Button
              size="sm"
              variant="secondary"
              onClick={() => onPreview?.(website)}
              className="gap-1.5"
            >
              <Eye className="h-4 w-4" />
              Preview
            </Button>
            <Button
              size="sm"
              onClick={() => onEdit?.(website)}
              className="gap-1.5"
            >
              <Edit2 className="h-4 w-4" />
              Edit
            </Button>
          </div>

          {/* Generation Progress Overlay */}
          {isGenerating && (
            <div className="absolute inset-0 bg-background/90 flex flex-col items-center justify-center gap-3">
              <Loader2 className="h-8 w-8 animate-spin text-primary" />
              <p className="text-sm font-medium">Generating your website...</p>
              {website.generationProgress !== undefined && (
                <div className="w-2/3">
                  <Progress value={website.generationProgress} className="h-2" />
                  <p className="text-xs text-muted-foreground text-center mt-1">
                    {website.generationProgress}% complete
                  </p>
                </div>
              )}
            </div>
          )}
        </div>

        <CardContent className="p-4">
          <div className="flex items-start justify-between gap-2">
            <div className="min-w-0 flex-1">
              <h3 className="font-semibold text-lg truncate">{website.name}</h3>
              {displayUrl && (
                <a
                  href={website.liveUrl || website.previewUrl || `https://${displayUrl}`}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-sm text-muted-foreground hover:text-primary flex items-center gap-1 truncate"
                >
                  {website.customDomain || displayUrl}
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
                <DropdownMenuItem onClick={() => onEdit?.(website)}>
                  <Edit2 className="h-4 w-4 mr-2" />
                  Edit Website
                </DropdownMenuItem>
                <DropdownMenuItem onClick={() => onPreview?.(website)}>
                  <Eye className="h-4 w-4 mr-2" />
                  Preview
                </DropdownMenuItem>
                <DropdownMenuItem onClick={() => onSettings?.(website)}>
                  <Settings className="h-4 w-4 mr-2" />
                  Settings
                </DropdownMenuItem>
                <DropdownMenuSeparator />
                <DropdownMenuItem onClick={() => onDuplicate?.(website)}>
                  <Copy className="h-4 w-4 mr-2" />
                  Duplicate
                </DropdownMenuItem>
                <DropdownMenuSeparator />
                <DropdownMenuItem
                  onClick={() => onDelete?.(website)}
                  className="text-destructive focus:text-destructive"
                >
                  <Trash2 className="h-4 w-4 mr-2" />
                  Delete
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          </div>

          <div className="mt-4 flex items-center justify-between">
            <Badge className={cn('gap-1', status.className)}>
              <StatusIcon className={cn('h-3 w-3', isGenerating && 'animate-spin')} />
              {status.label}
            </Badge>

            <div className="flex items-center gap-3 text-sm text-muted-foreground">
              <span className="flex items-center gap-1">
                <FileText className="h-3.5 w-3.5" />
                {website.pageCount} pages
              </span>
            </div>
          </div>

          {website.lastPublishedAt && (
            <p className="text-xs text-muted-foreground mt-3">
              Updated {formatDistanceToNow(new Date(website.lastPublishedAt), { addSuffix: true })}
            </p>
          )}
        </CardContent>
      </Card>
    </motion.div>
  );
}

export function WebsiteCardSkeleton() {
  return (
    <Card className="overflow-hidden">
      <div className="aspect-video w-full">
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
        <div className="mt-4 flex items-center justify-between">
          <Skeleton className="h-5 w-20" />
          <Skeleton className="h-4 w-16" />
        </div>
        <Skeleton className="h-3 w-32 mt-3" />
      </CardContent>
    </Card>
  );
}
