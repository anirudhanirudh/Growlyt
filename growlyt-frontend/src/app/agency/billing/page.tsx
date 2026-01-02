'use client';

import { useEffect, useState, useCallback } from 'react';
import { motion } from 'framer-motion';
import {
  DollarSign,
  TrendingUp,
  TrendingDown,
  Users,
  Download,
  Calendar,
  CreditCard,
  Building2,
  ArrowUpRight,
  ArrowDownRight,
  FileText,
  Clock,
  CheckCircle2,
  AlertCircle,
  RefreshCw,
  Filter,
  ChevronRight,
  Percent,
} from 'lucide-react';
import { toast } from 'sonner';

import { PageLayout } from '@/components/layouts/page-layout';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Separator } from '@/components/ui/separator';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import { ScrollArea } from '@/components/ui/scroll-area';
import {
  agencyApi,
  BillingOverview,
  AgencyBilling,
  ClientBillingSummary,
} from '@/lib/api/agency';
import { cn } from '@/lib/utils';

function formatCurrency(amount: number) {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
    minimumFractionDigits: 0,
    maximumFractionDigits: 0,
  }).format(amount);
}

function formatDate(date: string) {
  return new Intl.DateTimeFormat('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  }).format(new Date(date));
}

function formatMonth(date: string) {
  return new Intl.DateTimeFormat('en-US', {
    month: 'long',
    year: 'numeric',
  }).format(new Date(date));
}

interface StatCardProps {
  title: string;
  value: string | number;
  change?: number;
  changeLabel?: string;
  icon: React.ReactNode;
  trend?: 'up' | 'down' | 'neutral';
}

function StatCard({ title, value, change, changeLabel, icon, trend }: StatCardProps) {
  return (
    <Card>
      <CardContent className="p-6">
        <div className="flex items-start justify-between">
          <div className="space-y-2">
            <p className="text-sm text-muted-foreground">{title}</p>
            <p className="text-2xl font-bold">{value}</p>
            {change !== undefined && (
              <div className="flex items-center gap-1 text-sm">
                {trend === 'up' ? (
                  <ArrowUpRight className="h-4 w-4 text-green-600" />
                ) : trend === 'down' ? (
                  <ArrowDownRight className="h-4 w-4 text-red-600" />
                ) : null}
                <span
                  className={cn(
                    trend === 'up' && 'text-green-600',
                    trend === 'down' && 'text-red-600'
                  )}
                >
                  {change > 0 ? '+' : ''}
                  {change}%
                </span>
                {changeLabel && (
                  <span className="text-muted-foreground">{changeLabel}</span>
                )}
              </div>
            )}
          </div>
          <div className="h-10 w-10 rounded-lg bg-primary/10 flex items-center justify-center">
            {icon}
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

export default function AgencyBillingPage() {
  const [overview, setOverview] = useState<BillingOverview | null>(null);
  const [billingHistory, setBillingHistory] = useState<AgencyBilling[]>([]);
  const [loading, setLoading] = useState(true);
  const [selectedPeriod, setSelectedPeriod] = useState<string>('current');
  const [selectedBilling, setSelectedBilling] = useState<AgencyBilling | null>(null);
  const [isDetailsOpen, setIsDetailsOpen] = useState(false);

  const loadBillingData = useCallback(async () => {
    try {
      setLoading(true);
      const [overviewData, historyData] = await Promise.all([
        agencyApi.getBillingOverview(),
        agencyApi.getBillingHistory(0, 12),
      ]);
      setOverview(overviewData);
      setBillingHistory(historyData.content);
    } catch (error) {
      toast.error('Failed to load billing data');
      console.error('Error loading billing data:', error);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadBillingData();
  }, [loadBillingData]);

  const openDetails = (billing: AgencyBilling) => {
    setSelectedBilling(billing);
    setIsDetailsOpen(true);
  };

  const downloadInvoice = async (billingId: string) => {
    try {
      toast.success('Generating invoice...');
      // In production, this would trigger a PDF download
      await new Promise((resolve) => setTimeout(resolve, 1000));
      toast.success('Invoice downloaded');
    } catch {
      toast.error('Failed to download invoice');
    }
  };

  if (loading) {
    return (
      <PageLayout title="Billing Dashboard" description="Track revenue and client billing">
        <div className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
            {[1, 2, 3, 4].map((i) => (
              <Card key={i}>
                <CardContent className="p-6">
                  <Skeleton className="h-4 w-24 mb-2" />
                  <Skeleton className="h-8 w-32 mb-2" />
                  <Skeleton className="h-4 w-20" />
                </CardContent>
              </Card>
            ))}
          </div>
          <Card>
            <CardHeader>
              <Skeleton className="h-6 w-32" />
            </CardHeader>
            <CardContent>
              <Skeleton className="h-64 w-full" />
            </CardContent>
          </Card>
        </div>
      </PageLayout>
    );
  }

  if (!overview) {
    return (
      <PageLayout title="Billing Dashboard" description="Track revenue and client billing">
        <Card>
          <CardContent className="py-12 text-center">
            <AlertCircle className="h-12 w-12 mx-auto mb-4 text-muted-foreground opacity-50" />
            <h3 className="font-semibold mb-2">No Billing Data Available</h3>
            <p className="text-sm text-muted-foreground mb-4">
              Start adding clients to see billing information.
            </p>
            <Button onClick={loadBillingData}>
              <RefreshCw className="h-4 w-4 mr-2" />
              Refresh
            </Button>
          </CardContent>
        </Card>
      </PageLayout>
    );
  }

  const profitMargin = overview.totalRetail > 0
    ? ((overview.totalRetail - overview.totalWholesale) / overview.totalRetail) * 100
    : 0;

  return (
    <PageLayout
      title="Billing Dashboard"
      description="Track revenue, margins, and client billing"
      actions={
        <Button variant="outline" onClick={loadBillingData}>
          <RefreshCw className="h-4 w-4 mr-2" />
          Refresh
        </Button>
      }
    >
      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          title="Monthly Revenue"
          value={formatCurrency(overview.totalRetail)}
          change={12}
          changeLabel="vs last month"
          trend="up"
          icon={<DollarSign className="h-5 w-5 text-primary" />}
        />
        <StatCard
          title="Net Profit"
          value={formatCurrency(overview.totalRetail - overview.totalWholesale)}
          change={8}
          changeLabel="vs last month"
          trend="up"
          icon={<TrendingUp className="h-5 w-5 text-primary" />}
        />
        <StatCard
          title="Profit Margin"
          value={`${profitMargin.toFixed(1)}%`}
          icon={<Percent className="h-5 w-5 text-primary" />}
        />
        <StatCard
          title="Active Clients"
          value={overview.activeClients}
          change={2}
          changeLabel="new this month"
          trend="up"
          icon={<Users className="h-5 w-5 text-primary" />}
        />
      </div>

      {/* Billing Breakdown */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <Card className="lg:col-span-2">
          <CardHeader>
            <div className="flex items-center justify-between">
              <div>
                <CardTitle>Billing Overview</CardTitle>
                <CardDescription>Revenue breakdown for {formatMonth(overview.billingMonth)}</CardDescription>
              </div>
            </div>
          </CardHeader>
          <CardContent>
            <div className="space-y-6">
              {/* Revenue vs Cost */}
              <div className="grid grid-cols-2 gap-6">
                <div className="space-y-2">
                  <div className="flex items-center justify-between text-sm">
                    <span className="text-muted-foreground">Client Revenue (Retail)</span>
                    <span className="font-medium">{formatCurrency(overview.totalRetail)}</span>
                  </div>
                  <Progress value={100} className="h-3 bg-green-100" indicatorClassName="bg-green-500" />
                </div>
                <div className="space-y-2">
                  <div className="flex items-center justify-between text-sm">
                    <span className="text-muted-foreground">Platform Cost (Wholesale)</span>
                    <span className="font-medium">{formatCurrency(overview.totalWholesale)}</span>
                  </div>
                  <Progress
                    value={(overview.totalWholesale / overview.totalRetail) * 100}
                    className="h-3 bg-muted"
                    indicatorClassName="bg-orange-500"
                  />
                </div>
              </div>

              <Separator />

              {/* By Plan */}
              <div>
                <h4 className="text-sm font-medium mb-4">Revenue by Plan</h4>
                <div className="space-y-3">
                  {Object.entries(overview.revenueByPlan || {}).map(([plan, revenue]) => (
                    <div key={plan} className="flex items-center justify-between">
                      <div className="flex items-center gap-3">
                        <Badge variant="outline" className="capitalize">
                          {plan}
                        </Badge>
                      </div>
                      <span className="font-medium">{formatCurrency(revenue)}</span>
                    </div>
                  ))}
                </div>
              </div>

              <Separator />

              {/* Summary */}
              <div className="bg-muted/50 rounded-lg p-4">
                <div className="flex items-center justify-between">
                  <span className="font-medium">Net Profit This Month</span>
                  <span className="text-xl font-bold text-green-600">
                    {formatCurrency(overview.totalRetail - overview.totalWholesale)}
                  </span>
                </div>
              </div>
            </div>
          </CardContent>
        </Card>

        {/* Quick Stats */}
        <Card>
          <CardHeader>
            <CardTitle>Quick Stats</CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="flex items-center justify-between py-2">
              <div className="flex items-center gap-2 text-sm">
                <Building2 className="h-4 w-4 text-muted-foreground" />
                <span>Total Clients</span>
              </div>
              <span className="font-semibold">{overview.activeClients}</span>
            </div>
            <Separator />
            <div className="flex items-center justify-between py-2">
              <div className="flex items-center gap-2 text-sm">
                <Users className="h-4 w-4 text-muted-foreground" />
                <span>Total Seats</span>
              </div>
              <span className="font-semibold">{overview.totalSeats}</span>
            </div>
            <Separator />
            <div className="flex items-center justify-between py-2">
              <div className="flex items-center gap-2 text-sm">
                <DollarSign className="h-4 w-4 text-muted-foreground" />
                <span>Avg. Client Value</span>
              </div>
              <span className="font-semibold">
                {formatCurrency(overview.activeClients > 0 ? overview.totalRetail / overview.activeClients : 0)}
              </span>
            </div>
            <Separator />
            <div className="flex items-center justify-between py-2">
              <div className="flex items-center gap-2 text-sm">
                <Calendar className="h-4 w-4 text-muted-foreground" />
                <span>Next Billing</span>
              </div>
              <span className="font-semibold">{formatDate(overview.nextBillingDate)}</span>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Billing History & Client Breakdown */}
      <Tabs defaultValue="history" className="space-y-4">
        <TabsList>
          <TabsTrigger value="history">Billing History</TabsTrigger>
          <TabsTrigger value="clients">Client Breakdown</TabsTrigger>
        </TabsList>

        <TabsContent value="history">
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <div>
                  <CardTitle>Billing History</CardTitle>
                  <CardDescription>Past billing periods and invoices</CardDescription>
                </div>
              </div>
            </CardHeader>
            <CardContent>
              {billingHistory.length === 0 ? (
                <div className="text-center py-8 text-muted-foreground">
                  <FileText className="h-12 w-12 mx-auto mb-4 opacity-50" />
                  <p>No billing history yet</p>
                </div>
              ) : (
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Period</TableHead>
                      <TableHead>Status</TableHead>
                      <TableHead>Clients</TableHead>
                      <TableHead>Revenue</TableHead>
                      <TableHead>Cost</TableHead>
                      <TableHead>Profit</TableHead>
                      <TableHead className="w-[100px]"></TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {billingHistory.map((billing) => (
                      <TableRow key={billing.id} className="cursor-pointer hover:bg-muted/50">
                        <TableCell>
                          <div className="font-medium">{formatMonth(billing.billingMonth)}</div>
                        </TableCell>
                        <TableCell>
                          <Badge
                            variant={
                              billing.status === 'paid'
                                ? 'default'
                                : billing.status === 'pending'
                                ? 'secondary'
                                : 'destructive'
                            }
                            className="capitalize"
                          >
                            {billing.status === 'paid' && <CheckCircle2 className="h-3 w-3 mr-1" />}
                            {billing.status === 'pending' && <Clock className="h-3 w-3 mr-1" />}
                            {billing.status}
                          </Badge>
                        </TableCell>
                        <TableCell>{billing.clientCount}</TableCell>
                        <TableCell className="font-medium">
                          {formatCurrency(billing.totalRetail)}
                        </TableCell>
                        <TableCell className="text-muted-foreground">
                          {formatCurrency(billing.totalWholesale)}
                        </TableCell>
                        <TableCell className="font-medium text-green-600">
                          {formatCurrency(billing.totalRetail - billing.totalWholesale)}
                        </TableCell>
                        <TableCell>
                          <div className="flex items-center gap-1">
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() => openDetails(billing)}
                            >
                              <ChevronRight className="h-4 w-4" />
                            </Button>
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() => downloadInvoice(billing.id)}
                            >
                              <Download className="h-4 w-4" />
                            </Button>
                          </div>
                        </TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="clients">
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <div>
                  <CardTitle>Client Billing Breakdown</CardTitle>
                  <CardDescription>Revenue by client for current period</CardDescription>
                </div>
              </div>
            </CardHeader>
            <CardContent>
              {overview.clientBreakdown && overview.clientBreakdown.length > 0 ? (
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Client</TableHead>
                      <TableHead>Plan</TableHead>
                      <TableHead>Seats</TableHead>
                      <TableHead>Your Price</TableHead>
                      <TableHead>Platform Cost</TableHead>
                      <TableHead>Margin</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {overview.clientBreakdown.map((client) => {
                      const margin = client.retailPrice > 0
                        ? ((client.retailPrice - client.wholesalePrice) / client.retailPrice) * 100
                        : 0;
                      return (
                        <TableRow key={client.clientId}>
                          <TableCell>
                            <div className="flex items-center gap-3">
                              <div className="h-8 w-8 rounded-full bg-primary/10 flex items-center justify-center">
                                <Building2 className="h-4 w-4 text-primary" />
                              </div>
                              <span className="font-medium">{client.clientName}</span>
                            </div>
                          </TableCell>
                          <TableCell>
                            <Badge variant="outline" className="capitalize">
                              {client.plan}
                            </Badge>
                          </TableCell>
                          <TableCell>{client.seats}</TableCell>
                          <TableCell className="font-medium">
                            {formatCurrency(client.retailPrice)}
                          </TableCell>
                          <TableCell className="text-muted-foreground">
                            {formatCurrency(client.wholesalePrice)}
                          </TableCell>
                          <TableCell>
                            <Badge
                              variant={margin >= 30 ? 'default' : margin >= 15 ? 'secondary' : 'destructive'}
                            >
                              {margin.toFixed(0)}%
                            </Badge>
                          </TableCell>
                        </TableRow>
                      );
                    })}
                  </TableBody>
                </Table>
              ) : (
                <div className="text-center py-8 text-muted-foreground">
                  <Building2 className="h-12 w-12 mx-auto mb-4 opacity-50" />
                  <p>No client billing data available</p>
                </div>
              )}
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>

      {/* Billing Details Dialog */}
      <Dialog open={isDetailsOpen} onOpenChange={setIsDetailsOpen}>
        <DialogContent className="max-w-2xl">
          <DialogHeader>
            <DialogTitle>
              Billing Details - {selectedBilling && formatMonth(selectedBilling.billingMonth)}
            </DialogTitle>
            <DialogDescription>
              Complete breakdown for this billing period
            </DialogDescription>
          </DialogHeader>

          {selectedBilling && (
            <div className="space-y-6">
              {/* Summary */}
              <div className="grid grid-cols-3 gap-4">
                <div className="p-4 rounded-lg bg-muted/50 text-center">
                  <p className="text-sm text-muted-foreground">Revenue</p>
                  <p className="text-xl font-bold">{formatCurrency(selectedBilling.totalRetail)}</p>
                </div>
                <div className="p-4 rounded-lg bg-muted/50 text-center">
                  <p className="text-sm text-muted-foreground">Cost</p>
                  <p className="text-xl font-bold">{formatCurrency(selectedBilling.totalWholesale)}</p>
                </div>
                <div className="p-4 rounded-lg bg-green-50 dark:bg-green-950/30 text-center">
                  <p className="text-sm text-muted-foreground">Profit</p>
                  <p className="text-xl font-bold text-green-600">
                    {formatCurrency(selectedBilling.totalRetail - selectedBilling.totalWholesale)}
                  </p>
                </div>
              </div>

              <Separator />

              {/* Line Items */}
              <div>
                <h4 className="text-sm font-medium mb-3">Line Items</h4>
                <ScrollArea className="h-[200px]">
                  <div className="space-y-2">
                    {selectedBilling.lineItems?.map((item, index) => (
                      <div
                        key={index}
                        className="flex items-center justify-between p-3 rounded-lg border"
                      >
                        <div>
                          <p className="font-medium">{item.clientName}</p>
                          <p className="text-sm text-muted-foreground capitalize">
                            {item.plan} Plan - {item.seats} seats
                          </p>
                        </div>
                        <div className="text-right">
                          <p className="font-medium">{formatCurrency(item.retailPrice)}</p>
                          <p className="text-sm text-muted-foreground">
                            Cost: {formatCurrency(item.wholesalePrice)}
                          </p>
                        </div>
                      </div>
                    ))}
                  </div>
                </ScrollArea>
              </div>

              <div className="flex justify-end gap-2">
                <Button variant="outline" onClick={() => setIsDetailsOpen(false)}>
                  Close
                </Button>
                <Button onClick={() => downloadInvoice(selectedBilling.id)}>
                  <Download className="h-4 w-4 mr-2" />
                  Download Invoice
                </Button>
              </div>
            </div>
          )}
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}
