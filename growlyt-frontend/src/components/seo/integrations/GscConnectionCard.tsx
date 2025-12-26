'use client';

import { cn } from '@/lib/utils';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { motion } from 'framer-motion';
import {
  Check,
  X,
  ExternalLink,
  RefreshCw,
  Link2Off,
  Clock,
  AlertTriangle,
} from 'lucide-react';
import type { GscConnection } from '@/types/seo';
import { formatDistanceToNow } from 'date-fns';

interface GscConnectionCardProps {
  connection: GscConnection | null;
  isLoading?: boolean;
  isConnecting?: boolean;
  onConnect: () => void;
  onDisconnect: () => void;
  onSync: () => void;
  className?: string;
}

export function GscConnectionCard({
  connection,
  isLoading,
  isConnecting,
  onConnect,
  onDisconnect,
  onSync,
  className,
}: GscConnectionCardProps) {
  if (isLoading) {
    return <GscConnectionCardSkeleton />;
  }

  const isConnected = connection?.isConnected;

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
    >
      <Card className={cn('hover:shadow-md transition-shadow', className)}>
        <CardHeader>
          <div className="flex items-start justify-between">
            <div className="flex items-center gap-3">
              {/* Google Search Console Logo */}
              <div className="flex h-12 w-12 items-center justify-center rounded-lg bg-gradient-to-br from-[#4285F4] to-[#34A853]">
                <svg className="h-7 w-7 text-white" viewBox="0 0 24 24" fill="currentColor">
                  <path d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z" />
                  <path d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z" />
                  <path d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z" />
                  <path d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z" />
                </svg>
              </div>
              <div>
                <CardTitle className="text-lg">Google Search Console</CardTitle>
                <CardDescription>
                  {isConnected
                    ? 'Connected to your search property'
                    : 'Connect to track search performance'}
                </CardDescription>
              </div>
            </div>
            <Badge
              variant={isConnected ? 'default' : 'secondary'}
              className={cn(
                'gap-1',
                isConnected
                  ? 'bg-emerald-100 text-emerald-700 hover:bg-emerald-100'
                  : ''
              )}
            >
              {isConnected ? (
                <>
                  <Check className="h-3 w-3" />
                  Connected
                </>
              ) : (
                <>
                  <X className="h-3 w-3" />
                  Not Connected
                </>
              )}
            </Badge>
          </div>
        </CardHeader>
        <CardContent className="space-y-4">
          {isConnected && connection ? (
            <>
              {/* Property Info */}
              <div className="p-4 bg-muted/50 rounded-lg space-y-3">
                <div className="flex items-center justify-between">
                  <span className="text-sm text-muted-foreground">Property</span>
                  <div className="flex items-center gap-2">
                    <span className="text-sm font-medium">{connection.propertyUrl}</span>
                    <a
                      href={`https://search.google.com/search-console?resource_id=${encodeURIComponent(connection.propertyUrl)}`}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="text-primary"
                    >
                      <ExternalLink className="h-3.5 w-3.5" />
                    </a>
                  </div>
                </div>
                {connection.googleAccountEmail && (
                  <div className="flex items-center justify-between">
                    <span className="text-sm text-muted-foreground">Account</span>
                    <span className="text-sm">{connection.googleAccountEmail}</span>
                  </div>
                )}
                <div className="flex items-center justify-between">
                  <span className="text-sm text-muted-foreground">Last Synced</span>
                  <span className="text-sm">
                    {connection.lastSyncAt
                      ? formatDistanceToNow(new Date(connection.lastSyncAt), { addSuffix: true })
                      : 'Never'}
                  </span>
                </div>
                {connection.syncError && (
                  <div className="flex items-center gap-2 text-amber-600 text-sm">
                    <AlertTriangle className="h-4 w-4" />
                    {connection.syncError}
                  </div>
                )}
              </div>

              {/* Actions */}
              <div className="flex gap-2">
                <Button variant="outline" onClick={onSync} className="flex-1 gap-2">
                  <RefreshCw className="h-4 w-4" />
                  Sync Now
                </Button>
                <Button
                  variant="outline"
                  onClick={onDisconnect}
                  className="gap-2 text-red-600 hover:text-red-700 hover:bg-red-50"
                >
                  <Link2Off className="h-4 w-4" />
                  Disconnect
                </Button>
              </div>
            </>
          ) : (
            <>
              <div className="text-sm text-muted-foreground">
                <p className="mb-2">Connect your Google Search Console to:</p>
                <ul className="list-disc list-inside space-y-1">
                  <li>View search performance metrics</li>
                  <li>Track page indexing status</li>
                  <li>Request indexing for new pages</li>
                  <li>Monitor search queries and clicks</li>
                </ul>
              </div>
              <Button onClick={onConnect} disabled={isConnecting} className="w-full gap-2">
                {isConnecting ? (
                  <>
                    <RefreshCw className="h-4 w-4 animate-spin" />
                    Connecting...
                  </>
                ) : (
                  <>
                    <svg className="h-4 w-4" viewBox="0 0 24 24" fill="currentColor">
                      <path d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z" />
                      <path d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z" />
                      <path d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z" />
                      <path d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z" />
                    </svg>
                    Connect with Google
                  </>
                )}
              </Button>
            </>
          )}
        </CardContent>
      </Card>
    </motion.div>
  );
}

export function GscConnectionCardSkeleton() {
  return (
    <Card>
      <CardHeader>
        <div className="flex items-start justify-between">
          <div className="flex items-center gap-3">
            <Skeleton className="h-12 w-12 rounded-lg" />
            <div>
              <Skeleton className="h-5 w-40 mb-1" />
              <Skeleton className="h-4 w-56" />
            </div>
          </div>
          <Skeleton className="h-6 w-24" />
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        <Skeleton className="h-32 w-full" />
        <div className="flex gap-2">
          <Skeleton className="h-10 flex-1" />
          <Skeleton className="h-10 w-32" />
        </div>
      </CardContent>
    </Card>
  );
}
