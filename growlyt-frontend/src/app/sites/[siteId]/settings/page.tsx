'use client';

import * as React from 'react';
import { useParams, useRouter } from 'next/navigation';
import {
  ArrowLeft,
  Globe,
  Plug2,
  RefreshCw,
  Trash2,
  ExternalLink,
  CheckCircle2,
  XCircle,
  AlertCircle,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Separator } from '@/components/ui/separator';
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
import { toast } from 'sonner';
import {
  useUnifiedSite,
  useCmsConnection,
  useDisconnectCms,
  useDeleteExternalSite,
  useVerifyCmsConnection,
} from '@/lib/hooks/useUnifiedSites';
import { CmsConnectionWizard } from '@/components/sites';
import { cn } from '@/lib/utils';

/**
 * External Site Settings Page
 *
 * Manage external site configuration including CMS connection,
 * sync settings, and site deletion.
 */
export default function ExternalSiteSettingsPage() {
  const params = useParams();
  const router = useRouter();
  const siteId = params.siteId as string;

  const [showConnectWizard, setShowConnectWizard] = React.useState(false);

  // Fetch site and CMS connection data
  const { data: site, isLoading: siteLoading, error: siteError } = useUnifiedSite(siteId);
  const { data: cmsConnection, isLoading: cmsLoading, refetch: refetchCms } = useCmsConnection(siteId);

  // Mutations
  const disconnectMutation = useDisconnectCms(siteId);
  const deleteMutation = useDeleteExternalSite();
  const verifyMutation = useVerifyCmsConnection(siteId);

  // Handlers
  const handleDisconnect = async () => {
    try {
      await disconnectMutation.mutateAsync();
      toast.success('CMS disconnected successfully');
      refetchCms();
    } catch (error) {
      toast.error('Failed to disconnect CMS');
    }
  };

  const handleVerify = async () => {
    try {
      const result = await verifyMutation.mutateAsync();
      if (result?.valid) {
        toast.success('Connection verified successfully');
      } else {
        toast.error(result?.message || 'Connection verification failed');
      }
      refetchCms();
    } catch (error) {
      toast.error('Failed to verify connection');
    }
  };

  const handleDelete = async () => {
    try {
      await deleteMutation.mutateAsync(siteId);
      toast.success('Site deleted successfully');
      router.push('/sites');
    } catch (error) {
      toast.error('Failed to delete site');
    }
  };

  const handleConnectSuccess = () => {
    setShowConnectWizard(false);
    refetchCms();
  };

  // Loading state
  if (siteLoading) {
    return (
      <div className="container max-w-3xl py-8">
        <Skeleton className="h-8 w-48 mb-8" />
        <div className="space-y-6">
          <Skeleton className="h-48 w-full" />
          <Skeleton className="h-48 w-full" />
        </div>
      </div>
    );
  }

  // Error state
  if (siteError || !site) {
    return (
      <div className="container max-w-3xl py-12 text-center">
        <h1 className="text-xl font-semibold mb-2">Site Not Found</h1>
        <p className="text-muted-foreground mb-4">
          The site you are looking for does not exist.
        </p>
        <Button onClick={() => router.push('/sites')}>
          <ArrowLeft className="h-4 w-4 mr-2" />
          Back to Sites
        </Button>
      </div>
    );
  }

  // Check if it's an external site
  if (site.hostingType !== 'EXTERNAL') {
    return (
      <div className="container max-w-3xl py-12 text-center">
        <h1 className="text-xl font-semibold mb-2">Growlyt Site</h1>
        <p className="text-muted-foreground mb-4">
          This is a Growlyt-hosted site. Please use the website editor for settings.
        </p>
        <Button onClick={() => router.push(`/websites/${siteId}/settings`)}>
          Go to Website Settings
        </Button>
      </div>
    );
  }

  const isConnected = cmsConnection?.status === 'CONNECTED';
  const connectionStatus = cmsConnection?.status || 'NOT_CONNECTED';

  return (
    <div className="container max-w-3xl py-8">
      {/* Header */}
      <div className="flex items-center gap-4 mb-8">
        <Button variant="ghost" size="icon" onClick={() => router.push('/sites')}>
          <ArrowLeft className="h-5 w-5" />
        </Button>
        <div className="flex-1">
          <h1 className="text-2xl font-bold">{site.name}</h1>
          <p className="text-muted-foreground">Site Settings</p>
        </div>
        <Button variant="outline" size="sm" asChild>
          <a href={site.url} target="_blank" rel="noopener noreferrer">
            <ExternalLink className="h-4 w-4 mr-2" />
            Visit Site
          </a>
        </Button>
      </div>

      <div className="space-y-6">
        {/* Site Information */}
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Globe className="h-5 w-5" />
              Site Information
            </CardTitle>
            <CardDescription>Basic information about your external site</CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="grid grid-cols-2 gap-4">
              <div>
                <p className="text-sm font-medium text-muted-foreground">Site Name</p>
                <p className="font-medium">{site.name}</p>
              </div>
              <div>
                <p className="text-sm font-medium text-muted-foreground">Platform</p>
                <Badge variant="outline">{site.platformType || 'Unknown'}</Badge>
              </div>
              <div>
                <p className="text-sm font-medium text-muted-foreground">Site URL</p>
                <p className="font-medium text-sm truncate">{site.url}</p>
              </div>
              <div>
                <p className="text-sm font-medium text-muted-foreground">Status</p>
                <Badge variant={site.isActive ? 'default' : 'secondary'}>
                  {site.isActive ? 'Active' : 'Inactive'}
                </Badge>
              </div>
            </div>
          </CardContent>
        </Card>

        {/* CMS Connection */}
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Plug2 className="h-5 w-5" />
              CMS Connection
            </CardTitle>
            <CardDescription>
              Connect your CMS to publish content directly from Growlyt
            </CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            {cmsLoading ? (
              <Skeleton className="h-24 w-full" />
            ) : cmsConnection ? (
              <>
                {/* Connection Status */}
                <div className="flex items-center justify-between p-4 rounded-lg border bg-muted/30">
                  <div className="flex items-center gap-3">
                    {isConnected ? (
                      <CheckCircle2 className="h-8 w-8 text-green-500" />
                    ) : connectionStatus === 'ERROR' ? (
                      <XCircle className="h-8 w-8 text-destructive" />
                    ) : (
                      <AlertCircle className="h-8 w-8 text-yellow-500" />
                    )}
                    <div>
                      <p className="font-medium">
                        {isConnected ? 'Connected' : `Status: ${connectionStatus}`}
                      </p>
                      <p className="text-sm text-muted-foreground">
                        {cmsConnection.cmsType} via {cmsConnection.authType}
                      </p>
                      {cmsConnection.errorMessage && (
                        <p className="text-sm text-destructive mt-1">
                          {cmsConnection.errorMessage}
                        </p>
                      )}
                    </div>
                  </div>
                  <Badge
                    variant={isConnected ? 'default' : 'destructive'}
                    className={cn(isConnected && 'bg-green-500')}
                  >
                    {connectionStatus}
                  </Badge>
                </div>

                {/* Capabilities */}
                {cmsConnection.capabilities && (
                  <div className="space-y-2">
                    <p className="text-sm font-medium">Capabilities</p>
                    <div className="flex flex-wrap gap-2">
                      {cmsConnection.capabilities.canPublishPosts && (
                        <Badge variant="outline">Posts</Badge>
                      )}
                      {cmsConnection.capabilities.canPublishPages && (
                        <Badge variant="outline">Pages</Badge>
                      )}
                      {cmsConnection.capabilities.canUploadMedia && (
                        <Badge variant="outline">Media</Badge>
                      )}
                      {cmsConnection.capabilities.canManageCategories && (
                        <Badge variant="outline">Categories</Badge>
                      )}
                    </div>
                  </div>
                )}

                {/* Actions */}
                <div className="flex gap-2 pt-2">
                  <Button
                    variant="outline"
                    size="sm"
                    onClick={handleVerify}
                    disabled={verifyMutation.isPending}
                  >
                    <RefreshCw className={cn(
                      'h-4 w-4 mr-2',
                      verifyMutation.isPending && 'animate-spin'
                    )} />
                    Verify Connection
                  </Button>
                  <AlertDialog>
                    <AlertDialogTrigger asChild>
                      <Button variant="outline" size="sm" className="text-destructive">
                        Disconnect
                      </Button>
                    </AlertDialogTrigger>
                    <AlertDialogContent>
                      <AlertDialogHeader>
                        <AlertDialogTitle>Disconnect CMS?</AlertDialogTitle>
                        <AlertDialogDescription>
                          This will remove the CMS connection. You won't be able to
                          publish content until you reconnect.
                        </AlertDialogDescription>
                      </AlertDialogHeader>
                      <AlertDialogFooter>
                        <AlertDialogCancel>Cancel</AlertDialogCancel>
                        <AlertDialogAction
                          onClick={handleDisconnect}
                          className="bg-destructive text-destructive-foreground"
                        >
                          Disconnect
                        </AlertDialogAction>
                      </AlertDialogFooter>
                    </AlertDialogContent>
                  </AlertDialog>
                </div>
              </>
            ) : (
              /* No Connection */
              <div className="text-center py-8">
                <Plug2 className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
                <h3 className="font-medium mb-2">No CMS Connected</h3>
                <p className="text-sm text-muted-foreground mb-4">
                  Connect your CMS to publish content directly from Growlyt
                </p>
                <Button onClick={() => setShowConnectWizard(true)}>
                  Connect CMS
                </Button>
              </div>
            )}
          </CardContent>
        </Card>

        {/* Danger Zone */}
        <Card className="border-destructive/50">
          <CardHeader>
            <CardTitle className="flex items-center gap-2 text-destructive">
              <Trash2 className="h-5 w-5" />
              Danger Zone
            </CardTitle>
            <CardDescription>
              Irreversible actions that affect your site
            </CardDescription>
          </CardHeader>
          <CardContent>
            <div className="flex items-center justify-between p-4 rounded-lg border border-destructive/30 bg-destructive/5">
              <div>
                <p className="font-medium">Delete Site</p>
                <p className="text-sm text-muted-foreground">
                  Remove this site from Growlyt. This will not affect your actual website.
                </p>
              </div>
              <AlertDialog>
                <AlertDialogTrigger asChild>
                  <Button variant="destructive" size="sm">
                    Delete Site
                  </Button>
                </AlertDialogTrigger>
                <AlertDialogContent>
                  <AlertDialogHeader>
                    <AlertDialogTitle>Delete {site.name}?</AlertDialogTitle>
                    <AlertDialogDescription>
                      This action cannot be undone. This will permanently remove the
                      site from Growlyt including all SEO audits, leads, and analytics data.
                      <br /><br />
                      <strong>Your actual website will not be affected.</strong>
                    </AlertDialogDescription>
                  </AlertDialogHeader>
                  <AlertDialogFooter>
                    <AlertDialogCancel>Cancel</AlertDialogCancel>
                    <AlertDialogAction
                      onClick={handleDelete}
                      className="bg-destructive text-destructive-foreground"
                      disabled={deleteMutation.isPending}
                    >
                      {deleteMutation.isPending ? 'Deleting...' : 'Delete Site'}
                    </AlertDialogAction>
                  </AlertDialogFooter>
                </AlertDialogContent>
              </AlertDialog>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* CMS Connection Wizard */}
      {site && (
        <CmsConnectionWizard
          open={showConnectWizard}
          onOpenChange={setShowConnectWizard}
          site={site}
          onSuccess={handleConnectSuccess}
        />
      )}
    </div>
  );
}
