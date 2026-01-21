'use client';

import * as React from 'react';
import { useParams } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import {
  ArrowLeft,
  ChevronRight,
  Search,
  BarChart3,
  Link2,
  CheckCircle2,
  ExternalLink,
  Info,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Alert, AlertDescription, AlertTitle } from '@/components/ui/alert';
import { Badge } from '@/components/ui/badge';
import {
  useUnifiedSite,
} from '@/lib/hooks/useUnifiedSites';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

interface IntegrationCardProps {
  title: string;
  description: string;
  icon: typeof Search;
  connected: boolean;
  onConnect: () => void;
  onDisconnect?: () => void;
  features: string[];
}

function IntegrationCard({
  title,
  description,
  icon: Icon,
  connected,
  onConnect,
  onDisconnect,
  features,
}: IntegrationCardProps) {
  return (
    <Card>
      <CardHeader>
        <div className="flex items-start justify-between">
          <div className="flex items-center gap-3">
            <div className={cn(
              'p-3 rounded-lg',
              connected ? 'bg-emerald-100 dark:bg-emerald-900/30' : 'bg-muted'
            )}>
              <Icon className={cn(
                'h-6 w-6',
                connected ? 'text-emerald-600' : 'text-muted-foreground'
              )} />
            </div>
            <div>
              <CardTitle className="text-lg flex items-center gap-2">
                {title}
                {connected && (
                  <Badge variant="outline" className="text-xs bg-emerald-50 text-emerald-700 border-emerald-200">
                    <CheckCircle2 className="h-3 w-3 mr-1" />
                    Connected
                  </Badge>
                )}
              </CardTitle>
              <CardDescription>{description}</CardDescription>
            </div>
          </div>
        </div>
      </CardHeader>
      <CardContent>
        <div className="space-y-4">
          <div className="grid grid-cols-2 gap-2">
            {features.map((feature) => (
              <div key={feature} className="flex items-center gap-2 text-sm text-muted-foreground">
                <CheckCircle2 className="h-4 w-4 text-primary" />
                <span>{feature}</span>
              </div>
            ))}
          </div>
          <div className="flex gap-2">
            {connected ? (
              <>
                <Button variant="outline" className="flex-1" disabled>
                  <CheckCircle2 className="h-4 w-4 mr-2" />
                  Connected
                </Button>
                {onDisconnect && (
                  <Button variant="ghost" size="sm" onClick={onDisconnect}>
                    Disconnect
                  </Button>
                )}
              </>
            ) : (
              <Button onClick={onConnect} className="w-full">
                <Link2 className="h-4 w-4 mr-2" />
                Connect {title}
              </Button>
            )}
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

export default function ExternalSiteIntegrationsPage() {
  const params = useParams();
  const siteId = params.siteId as string;

  const { data: site, isLoading: isLoadingSite } = useUnifiedSite(siteId);

  // For now, integration status comes from the site data
  // In a full implementation, these would have their own hooks/API calls
  const gscConnected = site?.isGscConnected || false;
  const ga4Connected = false; // Would come from site data

  const handleConnectGsc = () => {
    // In a full implementation, this would initiate OAuth flow
    toast.info('Google Search Console integration coming soon', {
      description: 'This feature is currently in development.',
    });
  };

  const handleConnectGa4 = () => {
    // In a full implementation, this would initiate OAuth flow
    toast.info('Google Analytics 4 integration coming soon', {
      description: 'This feature is currently in development.',
    });
  };

  if (isLoadingSite) {
    return <IntegrationsPageSkeleton />;
  }

  if (!site) {
    return (
      <div className="text-center py-12">
        <h2 className="text-xl font-semibold mb-2">Site not found</h2>
        <Button asChild>
          <Link href="/seo">
            <ArrowLeft className="h-4 w-4 mr-2" />
            Back to SEO
          </Link>
        </Button>
      </div>
    );
  }

  return (
    <div className="container max-w-6xl mx-auto py-8 px-4 space-y-6">
      {/* Breadcrumb */}
      <div className="flex items-center gap-2 text-sm text-muted-foreground">
        <Link href="/seo" className="hover:text-primary flex items-center gap-1">
          <ArrowLeft className="h-4 w-4" />
          SEO
        </Link>
        <ChevronRight className="h-4 w-4" />
        <span>{site.name}</span>
        <ChevronRight className="h-4 w-4" />
        <span className="text-foreground">Integrations</span>
      </div>

      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
      >
        <h1 className="text-2xl font-bold tracking-tight">Integrations</h1>
        <p className="text-muted-foreground">
          Connect your Google accounts to unlock powerful SEO insights for {site.name}
        </p>
      </motion.div>

      {/* Info Alert */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
      >
        <Alert>
          <Info className="h-4 w-4" />
          <AlertTitle>About integrations</AlertTitle>
          <AlertDescription>
            Connecting your Google accounts allows Growlyt to fetch real-time data about your
            website's search performance and traffic. Your credentials are stored securely and
            you can disconnect at any time.
          </AlertDescription>
        </Alert>
      </motion.div>

      {/* Integration Cards */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-6 lg:grid-cols-2"
      >
        <IntegrationCard
          title="Google Search Console"
          description="Track your website's search performance in Google"
          icon={Search}
          connected={gscConnected}
          onConnect={handleConnectGsc}
          features={[
            'Search queries & clicks',
            'Impressions & CTR',
            'Average position',
            'Index coverage',
          ]}
        />

        <IntegrationCard
          title="Google Analytics 4"
          description="Monitor traffic and user behavior on your site"
          icon={BarChart3}
          connected={ga4Connected}
          onConnect={handleConnectGa4}
          features={[
            'Traffic sources',
            'User sessions',
            'Page views',
            'Bounce rate',
          ]}
        />
      </motion.div>

      {/* Benefits Section */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
        className="grid gap-4 md:grid-cols-3 mt-8"
      >
        <Card>
          <CardContent className="pt-6">
            <Search className="h-8 w-8 text-primary mb-3" />
            <h3 className="font-medium mb-2">Search Performance</h3>
            <p className="text-sm text-muted-foreground">
              Track clicks, impressions, and average position for your pages in Google Search.
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-6">
            <BarChart3 className="h-8 w-8 text-primary mb-3" />
            <h3 className="font-medium mb-2">Traffic Analytics</h3>
            <p className="text-sm text-muted-foreground">
              Monitor visitor sessions, page views, and engagement metrics across your site.
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-6">
            <ExternalLink className="h-8 w-8 text-primary mb-3" />
            <h3 className="font-medium mb-2">Indexing Control</h3>
            <p className="text-sm text-muted-foreground">
              See which pages are indexed and request indexing for new or updated content.
            </p>
          </CardContent>
        </Card>
      </motion.div>
    </div>
  );
}

function IntegrationsPageSkeleton() {
  return (
    <div className="container max-w-6xl mx-auto py-8 px-4 space-y-6">
      <Skeleton className="h-4 w-48" />
      <div>
        <Skeleton className="h-8 w-32 mb-2" />
        <Skeleton className="h-4 w-64" />
      </div>
      <Skeleton className="h-20 w-full" />
      <div className="grid gap-6 lg:grid-cols-2">
        <Skeleton className="h-80" />
        <Skeleton className="h-80" />
      </div>
    </div>
  );
}
