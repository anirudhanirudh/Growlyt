'use client';

import { useEffect, useState, useCallback } from 'react';
import { useParams, useRouter } from 'next/navigation';
import {
  Building2,
  ArrowLeft,
  Pencil,
  Trash2,
  Activity,
  DollarSign,
  Users,
  Calendar,
  ExternalLink,
  RefreshCw,
  AlertCircle,
  CheckCircle2,
  Clock,
  TrendingUp,
  Globe,
  Mail,
  Tag,
} from 'lucide-react';
import { toast } from 'sonner';

import { PageLayout } from '@/components/layouts/page-layout';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { Separator } from '@/components/ui/separator';
import { Progress } from '@/components/ui/progress';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import { agencyApi, AgencyClient } from '@/lib/api/agency';
import { cn } from '@/lib/utils';

function formatDate(date: string | null) {
  if (!date) return 'N/A';
  return new Intl.DateTimeFormat('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  }).format(new Date(date));
}

function formatCurrency(amount: number) {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
    minimumFractionDigits: 0,
    maximumFractionDigits: 0,
  }).format(amount);
}

function getStatusColor(status: string) {
  switch (status) {
    case 'active':
      return 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400';
    case 'paused':
      return 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400';
    case 'churned':
      return 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400';
    default:
      return 'bg-gray-100 text-gray-800 dark:bg-gray-900/30 dark:text-gray-400';
  }
}

function getHealthColor(score: number) {
  if (score >= 80) return 'text-green-600';
  if (score >= 60) return 'text-yellow-600';
  return 'text-red-600';
}

export default function ClientDetailPage() {
  const params = useParams();
  const router = useRouter();
  const clientId = params.clientId as string;

  const [client, setClient] = useState<AgencyClient | null>(null);
  const [loading, setLoading] = useState(true);
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false);
  const [deleting, setDeleting] = useState(false);

  const loadClient = useCallback(async () => {
    try {
      setLoading(true);
      const data = await agencyApi.getClient(clientId);
      setClient(data);
    } catch (error) {
      toast.error('Failed to load client details');
      console.error('Error loading client:', error);
    } finally {
      setLoading(false);
    }
  }, [clientId]);

  useEffect(() => {
    loadClient();
  }, [loadClient]);

  const handleDelete = async () => {
    try {
      setDeleting(true);
      await agencyApi.deleteClient(clientId);
      toast.success('Client deleted successfully');
      router.push('/agency/clients');
    } catch (error) {
      toast.error('Failed to delete client');
      console.error('Error deleting client:', error);
    } finally {
      setDeleting(false);
      setDeleteDialogOpen(false);
    }
  };

  const handleImpersonate = async () => {
    try {
      const response = await agencyApi.startImpersonation(clientId);
      toast.success(`Now viewing as ${response.clientName}`);
      // Redirect to dashboard or client portal
      if (client?.portalUrl) {
        window.open(client.portalUrl, '_blank');
      }
    } catch (error) {
      toast.error('Failed to start impersonation session');
      console.error('Error impersonating client:', error);
    }
  };

  if (loading) {
    return (
      <PageLayout title="Client Details" description="Loading...">
        <div className="space-y-6">
          <Skeleton className="h-8 w-48" />
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            <Skeleton className="h-32" />
            <Skeleton className="h-32" />
            <Skeleton className="h-32" />
          </div>
          <Skeleton className="h-64" />
        </div>
      </PageLayout>
    );
  }

  if (!client) {
    return (
      <PageLayout title="Client Not Found" description="The requested client could not be found">
        <Card>
          <CardContent className="py-12 text-center">
            <AlertCircle className="h-12 w-12 mx-auto mb-4 text-muted-foreground opacity-50" />
            <h3 className="font-semibold mb-2">Client Not Found</h3>
            <p className="text-sm text-muted-foreground mb-4">
              The client you're looking for doesn't exist or has been deleted.
            </p>
            <Button onClick={() => router.push('/agency/clients')}>
              <ArrowLeft className="h-4 w-4 mr-2" />
              Back to Clients
            </Button>
          </CardContent>
        </Card>
      </PageLayout>
    );
  }

  return (
    <PageLayout
      title={client.name}
      description={`Client details and management`}
      actions={
        <div className="flex items-center gap-2">
          <Button variant="outline" onClick={() => router.push('/agency/clients')}>
            <ArrowLeft className="h-4 w-4 mr-2" />
            Back
          </Button>
          <Button variant="outline" onClick={loadClient}>
            <RefreshCw className="h-4 w-4 mr-2" />
            Refresh
          </Button>
          <Button variant="outline" onClick={handleImpersonate}>
            <ExternalLink className="h-4 w-4 mr-2" />
            View as Client
          </Button>
          <Button variant="destructive" onClick={() => setDeleteDialogOpen(true)}>
            <Trash2 className="h-4 w-4 mr-2" />
            Delete
          </Button>
        </div>
      }
    >
      {/* Status and Plan Header */}
      <div className="flex items-center gap-4 mb-6">
        <Badge className={cn('capitalize', getStatusColor(client.status))}>
          {client.status === 'active' && <CheckCircle2 className="h-3 w-3 mr-1" />}
          {client.status === 'paused' && <Clock className="h-3 w-3 mr-1" />}
          {client.status}
        </Badge>
        <Badge variant="outline" className="capitalize">
          {client.plan} Plan
        </Badge>
        {client.tags?.map((tag) => (
          <Badge key={tag} variant="secondary">
            <Tag className="h-3 w-3 mr-1" />
            {tag}
          </Badge>
        ))}
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <Card>
          <CardContent className="p-6">
            <div className="flex items-start justify-between">
              <div className="space-y-1">
                <p className="text-sm text-muted-foreground">Monthly Fee</p>
                <p className="text-2xl font-bold">{formatCurrency(client.monthlyFee)}</p>
              </div>
              <div className="h-10 w-10 rounded-lg bg-primary/10 flex items-center justify-center">
                <DollarSign className="h-5 w-5 text-primary" />
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-6">
            <div className="flex items-start justify-between">
              <div className="space-y-1">
                <p className="text-sm text-muted-foreground">Seats</p>
                <p className="text-2xl font-bold">
                  {client.seatsUsed} / {client.seatsAllocated}
                </p>
                <Progress
                  value={(client.seatsUsed / client.seatsAllocated) * 100}
                  className="h-1.5 mt-2"
                />
              </div>
              <div className="h-10 w-10 rounded-lg bg-primary/10 flex items-center justify-center">
                <Users className="h-5 w-5 text-primary" />
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-6">
            <div className="flex items-start justify-between">
              <div className="space-y-1">
                <p className="text-sm text-muted-foreground">Health Score</p>
                <p className={cn('text-2xl font-bold', getHealthColor(client.metrics?.healthScore || 0))}>
                  {client.metrics?.healthScore || 0}%
                </p>
              </div>
              <div className="h-10 w-10 rounded-lg bg-primary/10 flex items-center justify-center">
                <Activity className="h-5 w-5 text-primary" />
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-6">
            <div className="flex items-start justify-between">
              <div className="space-y-1">
                <p className="text-sm text-muted-foreground">Monthly Traffic</p>
                <p className="text-2xl font-bold">
                  {(client.metrics?.traffic || 0).toLocaleString()}
                </p>
              </div>
              <div className="h-10 w-10 rounded-lg bg-primary/10 flex items-center justify-center">
                <TrendingUp className="h-5 w-5 text-primary" />
              </div>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Details Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Client Information */}
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Building2 className="h-5 w-5" />
              Client Information
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="grid grid-cols-2 gap-4">
              <div>
                <p className="text-sm text-muted-foreground">Organization ID</p>
                <p className="font-mono text-sm">{client.organizationId}</p>
              </div>
              <div>
                <p className="text-sm text-muted-foreground">Slug</p>
                <p className="font-medium">{client.slug || 'N/A'}</p>
              </div>
              <div>
                <p className="text-sm text-muted-foreground">Onboarded</p>
                <p className="font-medium">{formatDate(client.onboardedAt)}</p>
              </div>
              <div>
                <p className="text-sm text-muted-foreground">Last Activity</p>
                <p className="font-medium">{formatDate(client.lastActivityAt)}</p>
              </div>
              <div>
                <p className="text-sm text-muted-foreground">Created</p>
                <p className="font-medium">{formatDate(client.createdAt)}</p>
              </div>
              <div>
                <p className="text-sm text-muted-foreground">Updated</p>
                <p className="font-medium">{formatDate(client.updatedAt)}</p>
              </div>
            </div>

            {client.notes && (
              <>
                <Separator />
                <div>
                  <p className="text-sm text-muted-foreground mb-2">Notes</p>
                  <p className="text-sm">{client.notes}</p>
                </div>
              </>
            )}
          </CardContent>
        </Card>

        {/* Performance Metrics */}
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Activity className="h-5 w-5" />
              Performance Metrics
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <span className="text-sm text-muted-foreground">Monthly Traffic</span>
                <span className="font-semibold">{(client.metrics?.traffic || 0).toLocaleString()}</span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-sm text-muted-foreground">Monthly Leads</span>
                <span className="font-semibold">{(client.metrics?.leads || 0).toLocaleString()}</span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-sm text-muted-foreground">Tracked Keywords</span>
                <span className="font-semibold">{(client.metrics?.keywords || 0).toLocaleString()}</span>
              </div>
              <Separator />
              <div className="flex items-center justify-between">
                <span className="text-sm text-muted-foreground">Health Score</span>
                <div className="flex items-center gap-2">
                  <Progress
                    value={client.metrics?.healthScore || 0}
                    className="w-24 h-2"
                  />
                  <span className={cn('font-semibold', getHealthColor(client.metrics?.healthScore || 0))}>
                    {client.metrics?.healthScore || 0}%
                  </span>
                </div>
              </div>
            </div>

            {client.portalUrl && (
              <>
                <Separator />
                <div>
                  <p className="text-sm text-muted-foreground mb-2">Portal URL</p>
                  <a
                    href={client.portalUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="text-sm text-primary hover:underline flex items-center gap-1"
                  >
                    <Globe className="h-3 w-3" />
                    {client.portalUrl}
                  </a>
                </div>
              </>
            )}
          </CardContent>
        </Card>
      </div>

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Client</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete "{client.name}"? This action cannot be undone
              and will remove all associated data.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel disabled={deleting}>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDelete}
              disabled={deleting}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              {deleting ? 'Deleting...' : 'Delete'}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </PageLayout>
  );
}
