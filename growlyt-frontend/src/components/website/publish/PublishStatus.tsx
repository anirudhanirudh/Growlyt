'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import {
  CheckCircle2,
  Clock,
  XCircle,
  AlertCircle,
  Loader2,
  Globe,
  User,
  Calendar,
} from 'lucide-react';
import { Badge } from '@/components/ui/badge';
import type { WebsiteStatus, PublishStatusType } from '@/types/models';
import { cn } from '@/lib/utils';

interface PublishStatusProps {
  status: WebsiteStatus;
  publishedAt?: string;
  lastPublishedAt?: string;
  publishedBy?: string;
  className?: string;
}

function getStatusConfig(status: WebsiteStatus) {
  switch (status) {
    case 'PUBLISHED':
      return {
        icon: CheckCircle2,
        color: 'text-green-600',
        bgColor: 'bg-green-100 dark:bg-green-900/30',
        label: 'Published',
        description: 'Your website is live and accessible',
      };
    case 'DRAFT':
      return {
        icon: Clock,
        color: 'text-yellow-600',
        bgColor: 'bg-yellow-100 dark:bg-yellow-900/30',
        label: 'Draft',
        description: 'Your website has not been published yet',
      };
    case 'GENERATING':
      return {
        icon: Loader2,
        color: 'text-blue-600',
        bgColor: 'bg-blue-100 dark:bg-blue-900/30',
        label: 'Generating',
        description: 'Your website is being generated',
      };
    case 'PAUSED':
      return {
        icon: AlertCircle,
        color: 'text-orange-600',
        bgColor: 'bg-orange-100 dark:bg-orange-900/30',
        label: 'Paused',
        description: 'Your website is temporarily offline',
      };
    case 'ARCHIVED':
      return {
        icon: XCircle,
        color: 'text-gray-600',
        bgColor: 'bg-gray-100 dark:bg-gray-900/30',
        label: 'Archived',
        description: 'Your website has been archived',
      };
    default:
      return {
        icon: Clock,
        color: 'text-gray-600',
        bgColor: 'bg-gray-100',
        label: 'Unknown',
        description: 'Status unknown',
      };
  }
}

export function PublishStatus({
  status,
  publishedAt,
  lastPublishedAt,
  publishedBy,
  className,
}: PublishStatusProps) {
  const config = getStatusConfig(status);
  const Icon = config.icon;
  const displayDate = lastPublishedAt || publishedAt;

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      className={cn('p-4 rounded-lg border bg-card', className)}
    >
      <div className="flex items-start gap-4">
        <div
          className={cn(
            'h-12 w-12 rounded-full flex items-center justify-center',
            config.bgColor
          )}
        >
          <Icon
            className={cn(
              'h-6 w-6',
              config.color,
              status === 'GENERATING' && 'animate-spin'
            )}
          />
        </div>

        <div className="flex-1">
          <div className="flex items-center gap-2 mb-1">
            <h3 className="font-semibold text-lg">{config.label}</h3>
            <Badge
              variant={status === 'PUBLISHED' ? 'default' : 'secondary'}
              className={cn(
                status === 'PUBLISHED' && 'bg-green-600'
              )}
            >
              {config.label}
            </Badge>
          </div>
          <p className="text-sm text-muted-foreground">{config.description}</p>

          {displayDate && (
            <div className="flex items-center gap-4 mt-3 text-sm text-muted-foreground">
              <div className="flex items-center gap-1">
                <Calendar className="h-4 w-4" />
                <span>
                  {new Date(displayDate).toLocaleDateString('en-US', {
                    year: 'numeric',
                    month: 'long',
                    day: 'numeric',
                    hour: 'numeric',
                    minute: '2-digit',
                  })}
                </span>
              </div>
              {publishedBy && (
                <div className="flex items-center gap-1">
                  <User className="h-4 w-4" />
                  <span>{publishedBy}</span>
                </div>
              )}
            </div>
          )}
        </div>
      </div>
    </motion.div>
  );
}
