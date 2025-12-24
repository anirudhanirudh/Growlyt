'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import { formatDistanceToNow } from 'date-fns';
import {
  FileText,
  Globe,
  Upload,
  Settings,
  Trash2,
  Plus,
  Edit2,
  CheckCircle2,
  Eye,
  RefreshCw,
} from 'lucide-react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { cn } from '@/lib/utils';

interface Activity {
  id: string;
  type: 'page_created' | 'page_updated' | 'page_deleted' | 'page_published' | 'website_published' | 'media_uploaded' | 'settings_updated' | 'theme_changed';
  title: string;
  description: string;
  websiteId?: string;
  websiteName?: string;
  pageId?: string;
  pageName?: string;
  timestamp: string;
  actor?: {
    id: string;
    name: string;
    avatarUrl?: string;
  };
}

interface ActivityFeedProps {
  activities?: Activity[];
  isLoading?: boolean;
  onViewAll?: () => void;
  className?: string;
}

const activityTypeConfig: Record<Activity['type'], { icon: React.ElementType; color: string; bgColor: string }> = {
  page_created: { icon: Plus, color: 'text-green-600 dark:text-green-400', bgColor: 'bg-green-100 dark:bg-green-900/30' },
  page_updated: { icon: Edit2, color: 'text-blue-600 dark:text-blue-400', bgColor: 'bg-blue-100 dark:bg-blue-900/30' },
  page_deleted: { icon: Trash2, color: 'text-red-600 dark:text-red-400', bgColor: 'bg-red-100 dark:bg-red-900/30' },
  page_published: { icon: CheckCircle2, color: 'text-green-600 dark:text-green-400', bgColor: 'bg-green-100 dark:bg-green-900/30' },
  website_published: { icon: Globe, color: 'text-purple-600 dark:text-purple-400', bgColor: 'bg-purple-100 dark:bg-purple-900/30' },
  media_uploaded: { icon: Upload, color: 'text-orange-600 dark:text-orange-400', bgColor: 'bg-orange-100 dark:bg-orange-900/30' },
  settings_updated: { icon: Settings, color: 'text-gray-600 dark:text-gray-400', bgColor: 'bg-gray-100 dark:bg-gray-900/30' },
  theme_changed: { icon: RefreshCw, color: 'text-pink-600 dark:text-pink-400', bgColor: 'bg-pink-100 dark:bg-pink-900/30' },
};

export function ActivityFeed({
  activities = [],
  isLoading = false,
  onViewAll,
  className,
}: ActivityFeedProps) {
  // Mock activities for demo
  const mockActivities: Activity[] = activities.length > 0 ? activities : [
    {
      id: '1',
      type: 'page_published',
      title: 'Published "Services" page',
      description: 'Updated pricing section and added testimonials',
      websiteId: '1',
      websiteName: 'Acme Corp Website',
      timestamp: new Date(Date.now() - 2 * 60 * 60 * 1000).toISOString(),
    },
    {
      id: '2',
      type: 'page_updated',
      title: 'Updated "Home" page',
      description: 'Changed hero headline and CTA text',
      websiteId: '1',
      websiteName: 'Acme Corp Website',
      timestamp: new Date(Date.now() - 4 * 60 * 60 * 1000).toISOString(),
    },
    {
      id: '3',
      type: 'media_uploaded',
      title: 'Uploaded 3 new images',
      description: 'Team photos for About page',
      websiteId: '1',
      websiteName: 'Acme Corp Website',
      timestamp: new Date(Date.now() - 24 * 60 * 60 * 1000).toISOString(),
    },
    {
      id: '4',
      type: 'website_published',
      title: 'Published website updates',
      description: 'Full site publish with 8 pages',
      websiteId: '1',
      websiteName: 'Acme Corp Website',
      timestamp: new Date(Date.now() - 48 * 60 * 60 * 1000).toISOString(),
    },
    {
      id: '5',
      type: 'page_created',
      title: 'Created "Case Studies" page',
      description: 'New page from template',
      websiteId: '1',
      websiteName: 'Acme Corp Website',
      timestamp: new Date(Date.now() - 72 * 60 * 60 * 1000).toISOString(),
    },
  ];

  const displayActivities = mockActivities;

  if (isLoading) {
    return <ActivityFeedSkeleton />;
  }

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
    >
      <Card className={className}>
        <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
          <div>
            <CardTitle className="text-lg">Recent Activity</CardTitle>
            <CardDescription>Latest changes across your websites</CardDescription>
          </div>
          {onViewAll && (
            <Button variant="ghost" size="sm" onClick={onViewAll}>
              View All
            </Button>
          )}
        </CardHeader>
        <CardContent>
          <div className="space-y-4">
            {displayActivities.map((activity, index) => {
              const config = activityTypeConfig[activity.type];
              const Icon = config.icon;

              return (
                <motion.div
                  key={activity.id}
                  initial={{ opacity: 0, x: -10 }}
                  animate={{ opacity: 1, x: 0 }}
                  transition={{ delay: index * 0.05, duration: 0.2 }}
                  className="flex items-start gap-4 py-2 border-b last:border-0"
                >
                  <div className={cn('h-9 w-9 rounded-full flex items-center justify-center flex-shrink-0', config.bgColor)}>
                    <Icon className={cn('h-4 w-4', config.color)} />
                  </div>
                  <div className="flex-1 min-w-0">
                    <p className="text-sm font-medium truncate">{activity.title}</p>
                    <p className="text-xs text-muted-foreground truncate">{activity.description}</p>
                    <div className="flex items-center gap-2 mt-1">
                      <span className="text-xs text-muted-foreground">
                        {formatDistanceToNow(new Date(activity.timestamp), { addSuffix: true })}
                      </span>
                      {activity.websiteName && (
                        <>
                          <span className="text-xs text-muted-foreground">-</span>
                          <span className="text-xs text-muted-foreground truncate">{activity.websiteName}</span>
                        </>
                      )}
                    </div>
                  </div>
                  <Button variant="ghost" size="sm" className="flex-shrink-0">
                    <Eye className="h-4 w-4" />
                  </Button>
                </motion.div>
              );
            })}

            {displayActivities.length === 0 && (
              <div className="text-center py-8 text-muted-foreground">
                <FileText className="h-12 w-12 mx-auto mb-3 opacity-30" />
                <p className="text-sm">No recent activity</p>
                <p className="text-xs">Activity will appear here as you make changes</p>
              </div>
            )}
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}

function ActivityFeedSkeleton() {
  return (
    <Card>
      <CardHeader>
        <Skeleton className="h-6 w-32" />
        <Skeleton className="h-4 w-48" />
      </CardHeader>
      <CardContent>
        <div className="space-y-4">
          {[1, 2, 3, 4, 5].map((i) => (
            <div key={i} className="flex items-start gap-4 py-2 border-b last:border-0">
              <Skeleton className="h-9 w-9 rounded-full flex-shrink-0" />
              <div className="flex-1">
                <Skeleton className="h-4 w-3/4 mb-2" />
                <Skeleton className="h-3 w-1/2 mb-2" />
                <Skeleton className="h-3 w-24" />
              </div>
              <Skeleton className="h-8 w-8" />
            </div>
          ))}
        </div>
      </CardContent>
    </Card>
  );
}
