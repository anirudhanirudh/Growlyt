'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import {
  Building2,
  Users,
  TrendingUp,
  DollarSign,
  AlertCircle,
  Clock,
  Plus,
  ChevronRight,
  Activity,
  UserPlus,
} from 'lucide-react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { PageLayout } from '@/components/layouts/page-layout';
import { StatCard, StatCardGrid } from '@/components/ui/stat-card';
import { Skeleton } from '@/components/ui/skeleton';
import { agencyApi, AgencyDashboard, AlertItem, ClientSummary } from '@/lib/api/agency';
import { toast } from 'sonner';

function formatCurrency(amount: number) {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
    minimumFractionDigits: 0,
    maximumFractionDigits: 0,
  }).format(amount);
}

function formatDate(date: string | null) {
  if (!date) return 'Never';
  return new Intl.DateTimeFormat('en-US', {
    month: 'short',
    day: 'numeric',
    hour: 'numeric',
    minute: '2-digit',
  }).format(new Date(date));
}

export default function AgencyDashboardPage() {
  const router = useRouter();
  const [dashboard, setDashboard] = useState<AgencyDashboard | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadDashboard();
  }, []);

  async function loadDashboard() {
    try {
      setLoading(true);
      const data = await agencyApi.getDashboard();
      setDashboard(data);
    } catch (error) {
      toast.error('Failed to load dashboard');
      console.error('Error loading dashboard:', error);
    } finally {
      setLoading(false);
    }
  }

  if (loading) {
    return (
      <PageLayout title="Agency Dashboard" description="Loading...">
        <StatCardGrid columns={4}>
          {[1, 2, 3, 4].map((i) => (
            <Card key={i}>
              <CardContent className="p-6">
                <Skeleton className="h-4 w-24 mb-2" />
                <Skeleton className="h-8 w-16" />
              </CardContent>
            </Card>
          ))}
        </StatCardGrid>
      </PageLayout>
    );
  }

  if (!dashboard) {
    return (
      <PageLayout title="Agency Dashboard" description="Error loading dashboard">
        <Card>
          <CardContent className="p-6 text-center">
            <AlertCircle className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
            <p className="text-muted-foreground">Failed to load dashboard data.</p>
            <Button className="mt-4" onClick={loadDashboard}>
              Retry
            </Button>
          </CardContent>
        </Card>
      </PageLayout>
    );
  }

  const stats = [
    {
      title: 'Active Clients',
      value: dashboard.summary.activeClients.toString(),
      icon: Users,
      description: `${dashboard.agency.currentClients} / ${dashboard.agency.maxClients} slots used`,
    },
    {
      title: 'Monthly Revenue',
      value: formatCurrency(dashboard.billing.currentMonth.retailAmount),
      icon: DollarSign,
      change: {
        value: dashboard.billing.currentMonth.marginPercent,
        trend: 'up' as const,
        label: 'margin',
      },
    },
    {
      title: 'Total Seats',
      value: `${dashboard.summary.usedSeats}/${dashboard.summary.totalSeats}`,
      icon: UserPlus,
      description: 'Seats allocated',
    },
    {
      title: 'Avg Health Score',
      value: `${dashboard.metrics.avgHealthScore}%`,
      icon: Activity,
      variant: dashboard.metrics.avgHealthScore >= 70 ? 'success' as const : 'warning' as const,
    },
  ];

  return (
    <PageLayout
      title="Agency Dashboard"
      description={`Welcome back! Managing ${dashboard.agency.name}`}
      actions={
        <>
          <Button variant="outline" onClick={() => router.push('/agency/billing')}>
            View Billing
          </Button>
          <Button onClick={() => router.push('/agency/clients?action=new')}>
            <Plus className="h-4 w-4 mr-2" />
            Add Client
          </Button>
        </>
      }
    >
      {/* Agency Info Banner */}
      {!dashboard.agency.isVerified && (
        <Card className="mb-6 border-amber-200 bg-amber-50 dark:bg-amber-950/20 dark:border-amber-900">
          <CardContent className="p-4 flex items-center gap-4">
            <AlertCircle className="h-5 w-5 text-amber-600" />
            <div className="flex-1">
              <p className="text-sm font-medium text-amber-800 dark:text-amber-200">
                Complete agency verification to unlock all features
              </p>
              <p className="text-xs text-amber-600 dark:text-amber-400">
                Verified agencies get higher client limits and priority support
              </p>
            </div>
            <Button size="sm" variant="outline" className="border-amber-300">
              Verify Now
            </Button>
          </CardContent>
        </Card>
      )}

      {/* Stats Grid */}
      <StatCardGrid columns={4}>
        {stats.map((stat) => (
          <StatCard
            key={stat.title}
            title={stat.title}
            value={stat.value}
            icon={stat.icon}
            description={stat.description}
            change={stat.change}
            variant={stat.variant}
          />
        ))}
      </StatCardGrid>

      {/* Main Content Grid */}
      <div className="grid gap-6 md:grid-cols-3 mt-6">
        {/* Clients List */}
        <Card className="md:col-span-2">
          <CardHeader className="flex flex-row items-center justify-between">
            <div>
              <CardTitle className="text-lg">Recent Clients</CardTitle>
              <CardDescription>Your most active clients</CardDescription>
            </div>
            <Button
              variant="ghost"
              size="sm"
              onClick={() => router.push('/agency/clients')}
            >
              View All
              <ChevronRight className="h-4 w-4 ml-1" />
            </Button>
          </CardHeader>
          <CardContent>
            <div className="space-y-4">
              {dashboard.clients.length === 0 ? (
                <div className="text-center py-8">
                  <Building2 className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
                  <p className="text-muted-foreground">No clients yet</p>
                  <Button
                    className="mt-4"
                    onClick={() => router.push('/agency/clients?action=new')}
                  >
                    Add Your First Client
                  </Button>
                </div>
              ) : (
                dashboard.clients.map((client) => (
                  <ClientRow
                    key={client.id}
                    client={client}
                    onClick={() => router.push(`/agency/clients/${client.id}`)}
                  />
                ))
              )}
            </div>
          </CardContent>
        </Card>

        {/* Alerts & Actions */}
        <div className="space-y-6">
          {/* Billing Summary */}
          <Card>
            <CardHeader>
              <CardTitle className="text-lg">Billing Summary</CardTitle>
              <CardDescription>Current month projection</CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="flex justify-between items-center">
                <span className="text-sm text-muted-foreground">Wholesale Cost</span>
                <span className="font-medium">
                  {formatCurrency(dashboard.billing.currentMonth.wholesaleAmount)}
                </span>
              </div>
              <div className="flex justify-between items-center">
                <span className="text-sm text-muted-foreground">Client Revenue</span>
                <span className="font-medium">
                  {formatCurrency(dashboard.billing.currentMonth.retailAmount)}
                </span>
              </div>
              <div className="border-t pt-3 flex justify-between items-center">
                <span className="text-sm font-medium">Your Margin</span>
                <span className="font-semibold text-green-600">
                  {formatCurrency(dashboard.billing.currentMonth.marginAmount)}
                </span>
              </div>
            </CardContent>
          </Card>

          {/* Alerts */}
          {dashboard.alerts.length > 0 && (
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Alerts</CardTitle>
              </CardHeader>
              <CardContent className="space-y-3">
                {dashboard.alerts.map((alert, index) => (
                  <AlertRow key={index} alert={alert} />
                ))}
              </CardContent>
            </Card>
          )}

          {/* Quick Actions */}
          <Card>
            <CardHeader>
              <CardTitle className="text-lg">Quick Actions</CardTitle>
            </CardHeader>
            <CardContent className="space-y-2">
              <Button
                variant="outline"
                className="w-full justify-start"
                onClick={() => router.push('/agency/templates')}
              >
                <TrendingUp className="h-4 w-4 mr-2" />
                Apply Templates
              </Button>
              <Button
                variant="outline"
                className="w-full justify-start"
                onClick={() => router.push('/agency/white-label')}
              >
                <Building2 className="h-4 w-4 mr-2" />
                Customize Branding
              </Button>
            </CardContent>
          </Card>
        </div>
      </div>
    </PageLayout>
  );
}

function ClientRow({
  client,
  onClick,
}: {
  client: ClientSummary;
  onClick: () => void;
}) {
  return (
    <div
      className="flex items-center gap-4 p-3 rounded-lg border hover:bg-muted/50 cursor-pointer transition-colors"
      onClick={onClick}
    >
      <div className="h-10 w-10 rounded-full bg-primary/10 flex items-center justify-center">
        <Building2 className="h-5 w-5 text-primary" />
      </div>
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2">
          <p className="text-sm font-medium truncate">{client.name}</p>
          <Badge
            variant={
              client.status === 'active'
                ? 'default'
                : client.status === 'paused'
                ? 'secondary'
                : 'destructive'
            }
            className="text-xs"
          >
            {client.status}
          </Badge>
        </div>
        <div className="flex items-center gap-3 text-xs text-muted-foreground">
          <span className="capitalize">{client.plan}</span>
          <span className="flex items-center gap-1">
            <Clock className="h-3 w-3" />
            {formatDate(client.lastActivity)}
          </span>
        </div>
      </div>
      <ChevronRight className="h-4 w-4 text-muted-foreground" />
    </div>
  );
}

function AlertRow({ alert }: { alert: AlertItem }) {
  const colors = {
    info: 'bg-blue-50 border-blue-200 text-blue-800 dark:bg-blue-950/20 dark:border-blue-900 dark:text-blue-200',
    warning:
      'bg-amber-50 border-amber-200 text-amber-800 dark:bg-amber-950/20 dark:border-amber-900 dark:text-amber-200',
    error:
      'bg-red-50 border-red-200 text-red-800 dark:bg-red-950/20 dark:border-red-900 dark:text-red-200',
  };

  return (
    <div className={`p-3 rounded-lg border ${colors[alert.type]}`}>
      <div className="flex items-start gap-2">
        <AlertCircle className="h-4 w-4 mt-0.5 shrink-0" />
        <div className="flex-1 min-w-0">
          <p className="text-sm">{alert.message}</p>
          {alert.clientName && (
            <p className="text-xs opacity-70 mt-1">{alert.clientName}</p>
          )}
        </div>
      </div>
    </div>
  );
}
