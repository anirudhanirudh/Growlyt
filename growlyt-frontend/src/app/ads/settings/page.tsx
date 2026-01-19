'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
  AlertDialogTrigger,
} from '@/components/ui/alert-dialog';
import {
  Settings,
  Link2,
  Unlink,
  RefreshCw,
  CheckCircle2,
  XCircle,
  AlertTriangle,
  Clock,
  Loader2,
  ExternalLink,
  Sparkles,
  Cpu,
} from 'lucide-react';
import { useRouter } from 'next/navigation';
import { toast } from 'sonner';
import {
  useAdPlatformConnections,
  useDisconnectAdPlatform,
  useSyncAdPlatform,
  useTestAdPlatformConnection,
  useAdProviders,
} from '@/hooks/useAds';
import { useAuthStore } from '@/stores/authStore';
import { adPlatformApi } from '@/lib/api/ads';

// Platform icons/logos as SVGs or use lucide icons
const platformIcons: Record<string, React.ReactNode> = {
  GOOGLE_ADS: (
    <svg viewBox="0 0 24 24" className="h-6 w-6" fill="none">
      <path d="M22.7 13.5L12 4.5l-2 1.5L20.5 15l2.2-1.5z" fill="#FBBC04"/>
      <path d="M12 4.5L1.3 13.5 3.5 15 12 8l9-6.5-2-1.5z" fill="#4285F4"/>
      <path d="M3.5 15l-2.2 1.5 4.4 3L12 15l-8.5-6.5L1.3 10 3.5 15z" fill="#34A853"/>
      <path d="M12 15l6.3 4.5 2.2-1.5-6.5-5L12 15z" fill="#EA4335"/>
    </svg>
  ),
  META: (
    <svg viewBox="0 0 24 24" className="h-6 w-6" fill="#1877F2">
      <path d="M12 2C6.477 2 2 6.477 2 12c0 4.991 3.657 9.128 8.438 9.879V14.89h-2.54V12h2.54V9.797c0-2.506 1.492-3.89 3.777-3.89 1.094 0 2.238.195 2.238.195v2.46h-1.26c-1.243 0-1.63.771-1.63 1.562V12h2.773l-.443 2.89h-2.33v6.989C18.343 21.129 22 16.99 22 12c0-5.523-4.477-10-10-10z"/>
    </svg>
  ),
  LINKEDIN: (
    <svg viewBox="0 0 24 24" className="h-6 w-6" fill="#0A66C2">
      <path d="M20.447 20.452h-3.554v-5.569c0-1.328-.027-3.037-1.852-3.037-1.853 0-2.136 1.445-2.136 2.939v5.667H9.351V9h3.414v1.561h.046c.477-.9 1.637-1.85 3.37-1.85 3.601 0 4.267 2.37 4.267 5.455v6.286zM5.337 7.433c-1.144 0-2.063-.926-2.063-2.065 0-1.138.92-2.063 2.063-2.063 1.14 0 2.064.925 2.064 2.063 0 1.139-.925 2.065-2.064 2.065zm1.782 13.019H3.555V9h3.564v11.452zM22.225 0H1.771C.792 0 0 .774 0 1.729v20.542C0 23.227.792 24 1.771 24h20.451C23.2 24 24 23.227 24 22.271V1.729C24 .774 23.2 0 22.222 0h.003z"/>
    </svg>
  ),
  TWITTER: (
    <svg viewBox="0 0 24 24" className="h-6 w-6" fill="#000000">
      <path d="M18.244 2.25h3.308l-7.227 8.26 8.502 11.24H16.17l-5.214-6.817L4.99 21.75H1.68l7.73-8.835L1.254 2.25H8.08l4.713 6.231zm-1.161 17.52h1.833L7.084 4.126H5.117z"/>
    </svg>
  ),
  TIKTOK: (
    <svg viewBox="0 0 24 24" className="h-6 w-6" fill="#000000">
      <path d="M12.525.02c1.31-.02 2.61-.01 3.91-.02.08 1.53.63 3.09 1.75 4.17 1.12 1.11 2.7 1.62 4.24 1.79v4.03c-1.44-.05-2.89-.35-4.2-.97-.57-.26-1.1-.59-1.62-.93-.01 2.92.01 5.84-.02 8.75-.08 1.4-.54 2.79-1.35 3.94-1.31 1.92-3.58 3.17-5.91 3.21-1.43.08-2.86-.31-4.08-1.03-2.02-1.19-3.44-3.37-3.65-5.71-.02-.5-.03-1-.01-1.49.18-1.9 1.12-3.72 2.58-4.96 1.66-1.44 3.98-2.13 6.15-1.72.02 1.48-.04 2.96-.04 4.44-.99-.32-2.15-.23-3.02.37-.63.41-1.11 1.04-1.36 1.75-.21.51-.15 1.07-.14 1.61.24 1.64 1.82 3.02 3.5 2.87 1.12-.01 2.19-.66 2.77-1.61.19-.33.4-.67.41-1.06.1-1.79.06-3.57.07-5.36.01-4.03-.01-8.05.02-12.07z"/>
    </svg>
  ),
};

const platformGradients: Record<string, string> = {
  GOOGLE_ADS: 'from-yellow-50 to-orange-50 dark:from-yellow-950/30 dark:to-orange-950/30',
  META: 'from-blue-50 to-indigo-50 dark:from-blue-950/30 dark:to-indigo-950/30',
  LINKEDIN: 'from-sky-50 to-blue-50 dark:from-sky-950/30 dark:to-blue-950/30',
  TWITTER: 'from-gray-50 to-slate-50 dark:from-gray-950/30 dark:to-slate-950/30',
  TIKTOK: 'from-pink-50 to-red-50 dark:from-pink-950/30 dark:to-red-950/30',
};

export default function AdsSettingsPage() {
  const router = useRouter();
  const organization = useAuthStore((s) => s.organization);
  const [connectingPlatform, setConnectingPlatform] = useState<string | null>(null);
  const [syncingConnection, setSyncingConnection] = useState<string | null>(null);

  const { data: connections, isLoading: connectionsLoading, refetch: refetchConnections } = useAdPlatformConnections();
  const { data: providers, isLoading: providersLoading } = useAdProviders();
  const disconnectPlatform = useDisconnectAdPlatform();
  const syncPlatform = useSyncAdPlatform();
  const testConnection = useTestAdPlatformConnection();

  // Available platforms (hardcoded for now, could come from API)
  const availablePlatforms = [
    {
      platform: 'GOOGLE_ADS',
      displayName: 'Google Ads',
      description: 'Connect your Google Ads account to manage search, display, and video campaigns.',
      isConfigured: true,
    },
    {
      platform: 'META',
      displayName: 'Meta (Facebook/Instagram)',
      description: 'Connect to Facebook and Instagram Ads through Meta Business Suite.',
      isConfigured: true,
    },
    {
      platform: 'LINKEDIN',
      displayName: 'LinkedIn',
      description: 'Connect your LinkedIn Campaign Manager for B2B advertising.',
      isConfigured: true,
    },
    {
      platform: 'TWITTER',
      displayName: 'Twitter/X',
      description: 'Connect your Twitter Ads account to manage promoted content.',
      isConfigured: false,
    },
    {
      platform: 'TIKTOK',
      displayName: 'TikTok',
      description: 'Connect TikTok Ads Manager for short-form video advertising.',
      isConfigured: false,
    },
  ];

  // Get connection for a platform
  const getConnection = (platform: string) => {
    return connections?.find((c) => c.platform === platform);
  };

  // Handle OAuth connection
  const handleConnect = async (platform: string) => {
    if (!organization?.id) {
      toast.error('No organization selected');
      return;
    }

    setConnectingPlatform(platform);

    try {
      const response = await adPlatformApi.getOAuthUrl(organization.id, platform);
      // Redirect to OAuth URL
      window.location.href = response.authUrl;
    } catch (error) {
      toast.error('Failed to initiate connection');
      setConnectingPlatform(null);
    }
  };

  // Handle disconnect
  const handleDisconnect = async (connectionId: string) => {
    try {
      await disconnectPlatform.mutateAsync(connectionId);
      refetchConnections();
    } catch (error) {
      toast.error('Failed to disconnect platform');
    }
  };

  // Handle sync
  const handleSync = async (connectionId: string) => {
    setSyncingConnection(connectionId);
    try {
      await syncPlatform.mutateAsync(connectionId);
      refetchConnections();
    } catch (error) {
      toast.error('Failed to sync platform');
    } finally {
      setSyncingConnection(null);
    }
  };

  // Handle test connection
  const handleTestConnection = async (connectionId: string) => {
    try {
      await testConnection.mutateAsync(connectionId);
    } catch (error) {
      toast.error('Failed to test connection');
    }
  };

  // Format date
  const formatDate = (dateString?: string) => {
    if (!dateString) return 'Never';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  // Get status badge
  const getStatusBadge = (connection: { isConnected: boolean; needsReconnect?: boolean }) => {
    if (connection.needsReconnect) {
      return (
        <Badge className="bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-400">
          <AlertTriangle className="h-3 w-3 mr-1" />
          Needs Reconnect
        </Badge>
      );
    }
    if (connection.isConnected) {
      return (
        <Badge className="bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400">
          <CheckCircle2 className="h-3 w-3 mr-1" />
          Connected
        </Badge>
      );
    }
    return (
      <Badge className="bg-gray-100 text-gray-700 dark:bg-gray-800 dark:text-gray-300">
        <XCircle className="h-3 w-3 mr-1" />
        Disconnected
      </Badge>
    );
  };

  return (
    <PageLayout
      title="Ads Settings"
      description="Manage platform connections and AI providers for paid advertising"
      actions={
        <Button
          variant="outline"
          onClick={() => router.push('/ads')}
        >
          Back to Dashboard
        </Button>
      }
    >
      <Tabs defaultValue="platforms" className="space-y-6">
        <TabsList className="grid w-full max-w-md grid-cols-2">
          <TabsTrigger value="platforms" className="flex items-center gap-2">
            <Link2 className="h-4 w-4" />
            Platform Connections
          </TabsTrigger>
          <TabsTrigger value="providers" className="flex items-center gap-2">
            <Cpu className="h-4 w-4" />
            AI Providers
          </TabsTrigger>
        </TabsList>

        {/* Platform Connections Tab */}
        <TabsContent value="platforms" className="space-y-6">
          {/* Sync Status Overview */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
          >
            <Card>
              <CardHeader className="flex flex-row items-center justify-between">
                <div>
                  <CardTitle className="flex items-center gap-2">
                    <RefreshCw className="h-5 w-5" />
                    Sync Status
                  </CardTitle>
                  <CardDescription>
                    Data synchronization status across all connected platforms
                  </CardDescription>
                </div>
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => refetchConnections()}
                  disabled={connectionsLoading}
                >
                  <RefreshCw className={`h-4 w-4 mr-2 ${connectionsLoading ? 'animate-spin' : ''}`} />
                  Refresh
                </Button>
              </CardHeader>
              <CardContent>
                {connectionsLoading ? (
                  <div className="space-y-4">
                    {Array.from({ length: 3 }).map((_, i) => (
                      <div key={i} className="flex items-center gap-4">
                        <Skeleton className="h-10 w-10 rounded-lg" />
                        <div className="flex-1 space-y-2">
                          <Skeleton className="h-4 w-32" />
                          <Skeleton className="h-3 w-24" />
                        </div>
                        <Skeleton className="h-8 w-20" />
                      </div>
                    ))}
                  </div>
                ) : connections && connections.length > 0 ? (
                  <div className="space-y-4">
                    {connections.filter((c) => c.isConnected).map((connection) => (
                      <div
                        key={connection.id}
                        className="flex items-center gap-4 p-3 rounded-lg bg-muted/30"
                      >
                        <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-white dark:bg-gray-800 shadow-sm">
                          {platformIcons[connection.platform] || <Link2 className="h-5 w-5" />}
                        </div>
                        <div className="flex-1 min-w-0">
                          <div className="flex items-center gap-2">
                            <h4 className="font-medium">{connection.accountName || connection.platform}</h4>
                            {getStatusBadge(connection)}
                          </div>
                          <div className="flex items-center gap-4 mt-1 text-sm text-muted-foreground">
                            <span className="flex items-center gap-1">
                              <Clock className="h-3 w-3" />
                              Last sync: {formatDate(connection.lastSyncedAt)}
                            </span>
                          </div>
                        </div>
                        <div className="flex items-center gap-2">
                          <Button
                            variant="ghost"
                            size="sm"
                            onClick={() => handleSync(connection.id)}
                            disabled={syncingConnection === connection.id}
                          >
                            {syncingConnection === connection.id ? (
                              <Loader2 className="h-4 w-4 animate-spin" />
                            ) : (
                              <RefreshCw className="h-4 w-4" />
                            )}
                          </Button>
                        </div>
                      </div>
                    ))}
                  </div>
                ) : (
                  <div className="text-center py-8">
                    <Link2 className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                    <p className="text-muted-foreground">No platforms connected yet</p>
                    <p className="text-sm text-muted-foreground mt-1">
                      Connect your ad platforms below to start syncing campaigns
                    </p>
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>

          {/* Available Platforms */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Settings className="h-5 w-5" />
                  Platform Connections
                </CardTitle>
                <CardDescription>
                  Connect your advertising accounts to manage campaigns from Growlyt
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div className="grid gap-4 md:grid-cols-2">
                  {availablePlatforms.map((platform, index) => {
                    const connection = getConnection(platform.platform);
                    const isConnected = connection?.isConnected;

                    return (
                      <motion.div
                        key={platform.platform}
                        initial={{ opacity: 0, y: 10 }}
                        animate={{ opacity: 1, y: 0 }}
                        transition={{ delay: 0.1 + index * 0.05 }}
                      >
                        <Card className={`border-0 ${platformGradients[platform.platform] || 'bg-gray-50 dark:bg-gray-900'}`}>
                          <CardContent className="p-5">
                            <div className="flex items-start gap-4">
                              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-white dark:bg-gray-800 shadow-sm">
                                {platformIcons[platform.platform] || <Link2 className="h-6 w-6" />}
                              </div>
                              <div className="flex-1 min-w-0">
                                <div className="flex items-center gap-2 mb-1">
                                  <h3 className="font-semibold">{platform.displayName}</h3>
                                  {isConnected && getStatusBadge(connection!)}
                                </div>
                                <p className="text-sm text-muted-foreground mb-3">
                                  {platform.description}
                                </p>
                                {isConnected ? (
                                  <div className="space-y-2">
                                    <div className="text-xs text-muted-foreground">
                                      <p>Account: {connection?.accountName || connection?.accountId}</p>
                                      <p>Last synced: {formatDate(connection?.lastSyncedAt)}</p>
                                    </div>
                                    <div className="flex items-center gap-2">
                                      <Button
                                        variant="outline"
                                        size="sm"
                                        onClick={() => handleSync(connection!.id)}
                                        disabled={syncingConnection === connection?.id}
                                      >
                                        {syncingConnection === connection?.id ? (
                                          <Loader2 className="h-4 w-4 mr-1 animate-spin" />
                                        ) : (
                                          <RefreshCw className="h-4 w-4 mr-1" />
                                        )}
                                        Sync Now
                                      </Button>
                                      <Button
                                        variant="ghost"
                                        size="sm"
                                        onClick={() => handleTestConnection(connection!.id)}
                                      >
                                        <CheckCircle2 className="h-4 w-4 mr-1" />
                                        Test
                                      </Button>
                                      <AlertDialog>
                                        <AlertDialogTrigger asChild>
                                          <Button variant="ghost" size="sm" className="text-red-600 hover:text-red-700">
                                            <Unlink className="h-4 w-4 mr-1" />
                                            Disconnect
                                          </Button>
                                        </AlertDialogTrigger>
                                        <AlertDialogContent>
                                          <AlertDialogHeader>
                                            <AlertDialogTitle>Disconnect {platform.displayName}?</AlertDialogTitle>
                                            <AlertDialogDescription>
                                              This will disconnect your {platform.displayName} account from Growlyt.
                                              Your campaigns will remain in your ad account but won't be managed here anymore.
                                            </AlertDialogDescription>
                                          </AlertDialogHeader>
                                          <AlertDialogFooter>
                                            <AlertDialogCancel>Cancel</AlertDialogCancel>
                                            <AlertDialogAction
                                              onClick={() => handleDisconnect(connection!.id)}
                                              className="bg-red-600 hover:bg-red-700"
                                            >
                                              Disconnect
                                            </AlertDialogAction>
                                          </AlertDialogFooter>
                                        </AlertDialogContent>
                                      </AlertDialog>
                                    </div>
                                  </div>
                                ) : (
                                  <Button
                                    onClick={() => handleConnect(platform.platform)}
                                    disabled={!platform.isConfigured || connectingPlatform === platform.platform}
                                    className="gap-2"
                                  >
                                    {connectingPlatform === platform.platform ? (
                                      <Loader2 className="h-4 w-4 animate-spin" />
                                    ) : (
                                      <Link2 className="h-4 w-4" />
                                    )}
                                    {platform.isConfigured ? 'Connect' : 'Coming Soon'}
                                  </Button>
                                )}
                              </div>
                            </div>
                          </CardContent>
                        </Card>
                      </motion.div>
                    );
                  })}
                </div>
              </CardContent>
            </Card>
          </motion.div>

          {/* Connection Tips */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.2 }}
          >
            <Card className="border-dashed">
              <CardContent className="p-6">
                <div className="flex items-start gap-4">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
                    <Sparkles className="h-5 w-5 text-blue-600 dark:text-blue-400" />
                  </div>
                  <div>
                    <h4 className="font-semibold mb-1">Connection Tips</h4>
                    <ul className="text-sm text-muted-foreground space-y-1">
                      <li>- Ensure you have admin access to the ad account before connecting</li>
                      <li>- For Google Ads, use your Google Ads Manager account for multi-account access</li>
                      <li>- Campaigns sync automatically every 15 minutes</li>
                      <li>- Performance data is synced daily at 3 AM for the previous 30 days</li>
                    </ul>
                  </div>
                </div>
              </CardContent>
            </Card>
          </motion.div>
        </TabsContent>

        {/* AI Providers Tab */}
        <TabsContent value="providers" className="space-y-6">
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
          >
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Cpu className="h-5 w-5" />
                  AI Providers for Ad Generation
                </CardTitle>
                <CardDescription>
                  Configure AI providers for generating ad copy, images, and video content
                </CardDescription>
              </CardHeader>
              <CardContent>
                {providersLoading ? (
                  <div className="space-y-4">
                    {Array.from({ length: 4 }).map((_, i) => (
                      <div key={i} className="flex items-center gap-4">
                        <Skeleton className="h-10 w-10 rounded-lg" />
                        <div className="flex-1 space-y-2">
                          <Skeleton className="h-4 w-32" />
                          <Skeleton className="h-3 w-48" />
                        </div>
                        <Skeleton className="h-8 w-24" />
                      </div>
                    ))}
                  </div>
                ) : providers && providers.length > 0 ? (
                  <div className="space-y-4">
                    {providers.map((provider) => (
                      <div
                        key={provider.id}
                        className="flex items-center gap-4 p-4 rounded-lg bg-muted/30"
                      >
                        <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-gradient-to-br from-purple-500 to-pink-500">
                          <Sparkles className="h-5 w-5 text-white" />
                        </div>
                        <div className="flex-1 min-w-0">
                          <div className="flex items-center gap-2">
                            <h4 className="font-medium">{provider.name}</h4>
                            <Badge variant="outline" className="text-xs">
                              {provider.providerType.replace('AD_', '').toLowerCase()}
                            </Badge>
                            {provider.isEnabled ? (
                              <Badge className="bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400">
                                Active
                              </Badge>
                            ) : (
                              <Badge variant="secondary">Disabled</Badge>
                            )}
                            {provider.isFallback && (
                              <Badge variant="outline">Fallback</Badge>
                            )}
                          </div>
                          <p className="text-sm text-muted-foreground mt-1">
                            {provider.tier === 'FREE' && 'Free tier - '}
                            {provider.freeGenerationsMonthly && `${provider.freeGenerationsMonthly} free/month`}
                            {provider.costPerGeneration && ` - $${provider.costPerGeneration}/generation`}
                          </p>
                        </div>
                        <div className="flex items-center gap-2">
                          {provider.healthStatus === 'HEALTHY' ? (
                            <CheckCircle2 className="h-4 w-4 text-green-500" />
                          ) : (
                            <AlertTriangle className="h-4 w-4 text-yellow-500" />
                          )}
                          <Button variant="outline" size="sm">
                            Configure
                          </Button>
                        </div>
                      </div>
                    ))}
                  </div>
                ) : (
                  <div className="text-center py-8">
                    <Cpu className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                    <p className="text-muted-foreground mb-2">No AI providers configured</p>
                    <p className="text-sm text-muted-foreground mb-4">
                      Add AI providers to generate ad copy and images with AI
                    </p>
                    <Button variant="outline">
                      <Sparkles className="h-4 w-4 mr-2" />
                      Add Provider
                    </Button>
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>

          {/* Default Providers Info */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <Card className="border-dashed">
              <CardContent className="p-6">
                <div className="flex items-start gap-4">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100 dark:bg-purple-900/30">
                    <Sparkles className="h-5 w-5 text-purple-600 dark:text-purple-400" />
                  </div>
                  <div>
                    <h4 className="font-semibold mb-1">Default AI Providers</h4>
                    <p className="text-sm text-muted-foreground mb-2">
                      Growlyt includes free AI providers by default:
                    </p>
                    <ul className="text-sm text-muted-foreground space-y-1">
                      <li>- <strong>Groq</strong> - Fast LLM for ad copy generation (free tier)</li>
                      <li>- <strong>Pollinations</strong> - Free image generation</li>
                      <li>- <strong>Together AI</strong> - Alternative LLM option</li>
                    </ul>
                    <p className="text-sm text-muted-foreground mt-2">
                      You can add your own API keys for higher limits or self-hosted models.
                    </p>
                  </div>
                </div>
              </CardContent>
            </Card>
          </motion.div>
        </TabsContent>
      </Tabs>
    </PageLayout>
  );
}
