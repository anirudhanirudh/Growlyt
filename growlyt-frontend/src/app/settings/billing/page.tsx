'use client';

import { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import {
  CreditCard,
  Download,
  ExternalLink,
  Check,
  AlertTriangle,
  Zap,
  TrendingUp,
  Users,
  FileText,
  Eye,
  Target,
  Sparkles,
} from 'lucide-react';
import { toast } from 'sonner';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Progress } from '@/components/ui/progress';
import { Badge } from '@/components/ui/badge';
import { Separator } from '@/components/ui/separator';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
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
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { useAuthStore } from '@/stores/authStore';
import {
  billingApi,
  PLANS,
  type Subscription,
  type Usage,
  type PaymentMethod,
  type Invoice,
  type Plan,
} from '@/lib/api/billing';
import type { ApiError } from '@/types/api';
import { cn } from '@/lib/utils';

export default function BillingSettingsPage() {
  const { organization } = useAuthStore();
  const [subscription, setSubscription] = useState<Subscription | null>(null);
  const [usage, setUsage] = useState<Usage | null>(null);
  const [paymentMethods, setPaymentMethods] = useState<PaymentMethod[]>([]);
  const [invoices, setInvoices] = useState<Invoice[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isPlanModalOpen, setIsPlanModalOpen] = useState(false);
  const [isCancelDialogOpen, setIsCancelDialogOpen] = useState(false);
  const [isChangingPlan, setIsChangingPlan] = useState(false);
  const [billingPeriod, setBillingPeriod] = useState<'monthly' | 'yearly'>('monthly');

  // Load billing data
  useEffect(() => {
    loadBillingData();
  }, []);

  const loadBillingData = async () => {
    setIsLoading(true);
    try {
      const [sub, usageData, methods, invs] = await Promise.all([
        billingApi.getSubscription(),
        billingApi.getUsage().catch(() => null),
        billingApi.getPaymentMethods().catch(() => []),
        billingApi.getInvoices().catch(() => []),
      ]);

      setSubscription(sub);
      setUsage(usageData);
      setPaymentMethods(methods);
      setInvoices(invs);
    } catch (error) {
      toast.error('Failed to load billing information');
    } finally {
      setIsLoading(false);
    }
  };

  const handleChangePlan = async (tier: string) => {
    setIsChangingPlan(true);
    try {
      const updatedSubscription = await billingApi.updateSubscription({
        tier: tier as Subscription['tier'],
      });
      setSubscription(updatedSubscription);
      setIsPlanModalOpen(false);
      toast.success('Plan updated', {
        description: 'Your subscription has been updated successfully.',
      });
    } catch (error) {
      const apiError = error as ApiError;
      toast.error('Failed to update plan', {
        description: apiError.message || 'Please try again.',
      });
    } finally {
      setIsChangingPlan(false);
    }
  };

  const handleCancelSubscription = async () => {
    try {
      const updatedSubscription = await billingApi.cancelSubscription();
      setSubscription(updatedSubscription);
      setIsCancelDialogOpen(false);
      toast.success('Subscription cancelled', {
        description: 'Your subscription will remain active until the end of the billing period.',
      });
    } catch (error) {
      const apiError = error as ApiError;
      toast.error('Failed to cancel subscription', {
        description: apiError.message || 'Please try again.',
      });
    }
  };

  const handleOpenBillingPortal = async () => {
    try {
      const { url } = await billingApi.getBillingPortalUrl();
      window.open(url, '_blank');
    } catch (error) {
      toast.error('Failed to open billing portal');
    }
  };

  const currentPlan = PLANS.find((p) => p.tier === subscription?.tier) || PLANS[0];

  if (isLoading) {
    return <BillingSkeleton />;
  }

  return (
    <PageLayout
      title="Billing & Subscription"
      description="Manage your subscription and payment settings"
    >
      {/* Current plan */}
      <Card>
        <CardHeader>
          <div className="flex items-start justify-between">
            <div>
              <CardTitle>Current Plan</CardTitle>
              <CardDescription>
                Manage your subscription and billing settings
              </CardDescription>
            </div>
            {subscription?.cancelAtPeriodEnd && (
              <Badge variant="warning">
                <AlertTriangle className="mr-1 h-3 w-3" />
                Cancelling
              </Badge>
            )}
          </div>
        </CardHeader>
        <CardContent>
          <div className="flex flex-col lg:flex-row lg:items-center lg:justify-between gap-6">
            <div className="flex items-center gap-4">
              <div className="h-12 w-12 rounded-lg bg-primary/10 flex items-center justify-center">
                <Zap className="h-6 w-6 text-primary" />
              </div>
              <div>
                <h3 className="text-xl font-semibold">{currentPlan.name} Plan</h3>
                <p className="text-sm text-muted-foreground">
                  ${currentPlan.monthlyPrice}/month
                  {subscription?.currentPeriodEnd && (
                    <> &middot; Renews {new Date(subscription.currentPeriodEnd).toLocaleDateString()}</>
                  )}
                </p>
              </div>
            </div>

            <div className="flex flex-wrap gap-3">
              <Button variant="outline" onClick={handleOpenBillingPortal}>
                <ExternalLink className="mr-2 h-4 w-4" />
                Manage in Stripe
              </Button>
              <Button onClick={() => setIsPlanModalOpen(true)}>
                <TrendingUp className="mr-2 h-4 w-4" />
                Change Plan
              </Button>
            </div>
          </div>

          {subscription?.cancelAtPeriodEnd && (
            <div className="mt-4 rounded-lg bg-yellow-50 dark:bg-yellow-900/20 border border-yellow-200 dark:border-yellow-800 p-4">
              <p className="text-sm text-yellow-800 dark:text-yellow-200">
                Your subscription is set to cancel on{' '}
                {subscription.currentPeriodEnd &&
                  new Date(subscription.currentPeriodEnd).toLocaleDateString()}
                . You will lose access to premium features after this date.
              </p>
              <Button
                variant="outline"
                size="sm"
                className="mt-2"
                onClick={async () => {
                  try {
                    const updated = await billingApi.resumeSubscription();
                    setSubscription(updated);
                    toast.success('Subscription resumed');
                  } catch {
                    toast.error('Failed to resume subscription');
                  }
                }}
              >
                Resume Subscription
              </Button>
            </div>
          )}
        </CardContent>
      </Card>

      {/* Usage */}
      {usage && (
        <Card>
          <CardHeader>
            <CardTitle>Usage This Period</CardTitle>
            <CardDescription>
              Your resource usage for the current billing period
            </CardDescription>
          </CardHeader>
          <CardContent>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              <UsageItem
                icon={<FileText className="h-4 w-4" />}
                label="Articles"
                used={usage.articles.used}
                limit={usage.articles.limit}
              />
              <UsageItem
                icon={<Eye className="h-4 w-4" />}
                label="Page Views"
                used={usage.pageViews.used}
                limit={usage.pageViews.limit}
              />
              <UsageItem
                icon={<Users className="h-4 w-4" />}
                label="Leads"
                used={usage.leads.used}
                limit={usage.leads.limit}
              />
              <UsageItem
                icon={<Target className="h-4 w-4" />}
                label="Keywords"
                used={usage.keywords.used}
                limit={usage.keywords.limit}
              />
              <UsageItem
                icon={<Sparkles className="h-4 w-4" />}
                label="AI Credits"
                used={usage.aiCredits.used}
                limit={usage.aiCredits.limit}
              />
            </div>
          </CardContent>
        </Card>
      )}

      {/* Payment methods */}
      <Card>
        <CardHeader>
          <div className="flex items-center justify-between">
            <div>
              <CardTitle>Payment Method</CardTitle>
              <CardDescription>
                Manage your payment methods
              </CardDescription>
            </div>
            <Button variant="outline" onClick={handleOpenBillingPortal}>
              Update
            </Button>
          </div>
        </CardHeader>
        <CardContent>
          {paymentMethods.length > 0 ? (
            <div className="space-y-3">
              {paymentMethods.map((method) => (
                <div
                  key={method.id}
                  className="flex items-center justify-between p-3 rounded-lg border"
                >
                  <div className="flex items-center gap-3">
                    <div className="h-10 w-14 rounded bg-muted flex items-center justify-center">
                      <CreditCard className="h-5 w-5 text-muted-foreground" />
                    </div>
                    <div>
                      <p className="font-medium">
                        {method.brand?.charAt(0).toUpperCase()}
                        {method.brand?.slice(1)} ending in {method.last4}
                      </p>
                      {method.expiryMonth && method.expiryYear && (
                        <p className="text-sm text-muted-foreground">
                          Expires {method.expiryMonth}/{method.expiryYear}
                        </p>
                      )}
                    </div>
                  </div>
                  {method.isDefault && (
                    <Badge variant="secondary">Default</Badge>
                  )}
                </div>
              ))}
            </div>
          ) : (
            <div className="text-center py-8 text-muted-foreground">
              <CreditCard className="h-12 w-12 mx-auto mb-4 opacity-50" />
              <p>No payment method on file</p>
              <Button variant="outline" className="mt-4" onClick={handleOpenBillingPortal}>
                Add Payment Method
              </Button>
            </div>
          )}
        </CardContent>
      </Card>

      {/* Billing history */}
      <Card>
        <CardHeader>
          <CardTitle>Billing History</CardTitle>
          <CardDescription>
            View and download your past invoices
          </CardDescription>
        </CardHeader>
        <CardContent>
          {invoices.length > 0 ? (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead>
                  <tr className="border-b">
                    <th className="text-left py-3 text-sm font-medium text-muted-foreground">Date</th>
                    <th className="text-left py-3 text-sm font-medium text-muted-foreground">Description</th>
                    <th className="text-left py-3 text-sm font-medium text-muted-foreground">Amount</th>
                    <th className="text-left py-3 text-sm font-medium text-muted-foreground">Status</th>
                    <th className="text-right py-3 text-sm font-medium text-muted-foreground">Invoice</th>
                  </tr>
                </thead>
                <tbody>
                  {invoices.map((invoice) => (
                    <tr key={invoice.id} className="border-b last:border-0">
                      <td className="py-3 text-sm">
                        {new Date(invoice.createdAt).toLocaleDateString()}
                      </td>
                      <td className="py-3 text-sm">{invoice.description}</td>
                      <td className="py-3 text-sm font-medium">
                        ${(invoice.amount / 100).toFixed(2)}
                      </td>
                      <td className="py-3">
                        <Badge
                          variant={
                            invoice.status === 'paid'
                              ? 'success'
                              : invoice.status === 'open'
                              ? 'warning'
                              : 'secondary'
                          }
                        >
                          {invoice.status.charAt(0).toUpperCase() + invoice.status.slice(1)}
                        </Badge>
                      </td>
                      <td className="py-3 text-right">
                        {invoice.pdfUrl && (
                          <Button
                            variant="ghost"
                            size="sm"
                            asChild
                          >
                            <a href={invoice.pdfUrl} target="_blank" rel="noopener noreferrer">
                              <Download className="h-4 w-4" />
                            </a>
                          </Button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <div className="text-center py-8 text-muted-foreground">
              <FileText className="h-12 w-12 mx-auto mb-4 opacity-50" />
              <p>No invoices yet</p>
            </div>
          )}
        </CardContent>
      </Card>

      {/* Cancel subscription */}
      {subscription && !subscription.cancelAtPeriodEnd && (
        <Card className="border-destructive/50">
          <CardContent className="pt-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="font-medium">Cancel Subscription</p>
                <p className="text-sm text-muted-foreground">
                  Cancel your subscription at the end of the billing period
                </p>
              </div>
              <Button
                variant="outline"
                className="text-destructive border-destructive/50 hover:bg-destructive/10"
                onClick={() => setIsCancelDialogOpen(true)}
              >
                Cancel Subscription
              </Button>
            </div>
          </CardContent>
        </Card>
      )}

      {/* Change plan modal */}
      <Dialog open={isPlanModalOpen} onOpenChange={setIsPlanModalOpen}>
        <DialogContent className="max-w-4xl">
          <DialogHeader>
            <DialogTitle>Choose Your Plan</DialogTitle>
            <DialogDescription>
              Select the plan that best fits your needs
            </DialogDescription>
          </DialogHeader>

          <div className="space-y-6">
            {/* Billing period toggle */}
            <Tabs
              value={billingPeriod}
              onValueChange={(v) => setBillingPeriod(v as 'monthly' | 'yearly')}
              className="w-full"
            >
              <TabsList className="grid w-full max-w-xs mx-auto grid-cols-2">
                <TabsTrigger value="monthly">Monthly</TabsTrigger>
                <TabsTrigger value="yearly">
                  Yearly <Badge variant="secondary" className="ml-1">Save 17%</Badge>
                </TabsTrigger>
              </TabsList>
            </Tabs>

            {/* Plans grid */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              {PLANS.map((plan) => (
                <motion.div
                  key={plan.id}
                  initial={{ opacity: 0, y: 20 }}
                  animate={{ opacity: 1, y: 0 }}
                  className={cn(
                    'relative rounded-lg border p-6',
                    plan.highlighted && 'border-primary shadow-lg',
                    subscription?.tier === plan.tier && 'bg-muted/50'
                  )}
                >
                  {plan.highlighted && (
                    <Badge className="absolute -top-3 left-1/2 -translate-x-1/2">
                      Most Popular
                    </Badge>
                  )}

                  <div className="text-center mb-4">
                    <h3 className="text-lg font-semibold">{plan.name}</h3>
                    <p className="text-sm text-muted-foreground">{plan.description}</p>
                  </div>

                  <div className="text-center mb-6">
                    <span className="text-3xl font-bold">
                      ${billingPeriod === 'monthly' ? plan.monthlyPrice : Math.round(plan.yearlyPrice / 12)}
                    </span>
                    <span className="text-muted-foreground">/month</span>
                    {billingPeriod === 'yearly' && (
                      <p className="text-xs text-muted-foreground mt-1">
                        Billed annually (${plan.yearlyPrice}/year)
                      </p>
                    )}
                  </div>

                  <ul className="space-y-2 mb-6">
                    <PlanFeature>
                      {plan.features.maxArticles === -1 ? 'Unlimited' : plan.features.maxArticles} articles
                    </PlanFeature>
                    <PlanFeature>
                      {(plan.features.maxPageViews / 1000).toFixed(0)}K page views
                    </PlanFeature>
                    <PlanFeature>
                      {plan.features.maxLeads.toLocaleString()} leads
                    </PlanFeature>
                    <PlanFeature>
                      {plan.features.maxTeamMembers} team members
                    </PlanFeature>
                    <PlanFeature>
                      {plan.features.aiCredits} AI credits
                    </PlanFeature>
                    {plan.features.prioritySupport && (
                      <PlanFeature>Priority support</PlanFeature>
                    )}
                  </ul>

                  <Button
                    className="w-full"
                    variant={subscription?.tier === plan.tier ? 'secondary' : plan.highlighted ? 'default' : 'outline'}
                    disabled={subscription?.tier === plan.tier || isChangingPlan}
                    onClick={() => handleChangePlan(plan.tier)}
                  >
                    {subscription?.tier === plan.tier
                      ? 'Current Plan'
                      : PLANS.findIndex((p) => p.tier === subscription?.tier) <
                        PLANS.findIndex((p) => p.tier === plan.tier)
                      ? 'Upgrade'
                      : 'Downgrade'}
                  </Button>
                </motion.div>
              ))}
            </div>
          </div>
        </DialogContent>
      </Dialog>

      {/* Cancel subscription dialog */}
      <AlertDialog open={isCancelDialogOpen} onOpenChange={setIsCancelDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Cancel Subscription?</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to cancel your subscription? You will lose access to:
              <ul className="list-disc list-inside mt-2 space-y-1">
                <li>AI-powered content generation</li>
                <li>Advanced analytics and reporting</li>
                <li>Team collaboration features</li>
                <li>Priority support</li>
              </ul>
              <p className="mt-4">
                Your subscription will remain active until the end of your current billing period.
              </p>
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Keep Subscription</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleCancelSubscription}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              Cancel Subscription
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </PageLayout>
  );
}

function UsageItem({
  icon,
  label,
  used,
  limit,
}: {
  icon: React.ReactNode;
  label: string;
  used: number;
  limit: number;
}) {
  const percentage = limit === -1 ? 0 : Math.min((used / limit) * 100, 100);
  const isNearLimit = percentage >= 80;
  const isAtLimit = percentage >= 100;

  return (
    <div className="space-y-2">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2 text-sm font-medium">
          {icon}
          {label}
        </div>
        <span className={cn('text-sm', isAtLimit && 'text-destructive', isNearLimit && !isAtLimit && 'text-yellow-600')}>
          {used.toLocaleString()} / {limit === -1 ? 'Unlimited' : limit.toLocaleString()}
        </span>
      </div>
      <Progress
        value={percentage}
        className="h-2"
        indicatorClassName={cn(
          isAtLimit && 'bg-destructive',
          isNearLimit && !isAtLimit && 'bg-yellow-500'
        )}
      />
    </div>
  );
}

function PlanFeature({ children }: { children: React.ReactNode }) {
  return (
    <li className="flex items-center gap-2 text-sm">
      <Check className="h-4 w-4 text-green-500 flex-shrink-0" />
      {children}
    </li>
  );
}

function BillingSkeleton() {
  return (
    <div className="space-y-6">
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-32" />
          <Skeleton className="h-4 w-64 mt-1" />
        </CardHeader>
        <CardContent>
          <div className="flex items-center gap-4">
            <Skeleton className="h-12 w-12 rounded-lg" />
            <div className="space-y-2">
              <Skeleton className="h-6 w-32" />
              <Skeleton className="h-4 w-48" />
            </div>
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-40" />
          <Skeleton className="h-4 w-56 mt-1" />
        </CardHeader>
        <CardContent>
          <div className="grid grid-cols-3 gap-6">
            {[1, 2, 3].map((i) => (
              <div key={i} className="space-y-2">
                <Skeleton className="h-4 w-24" />
                <Skeleton className="h-2 w-full" />
              </div>
            ))}
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-36" />
        </CardHeader>
        <CardContent>
          <Skeleton className="h-16 w-full" />
        </CardContent>
      </Card>
    </div>
  );
}
