'use client';

import * as React from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import {
  Search,
  Globe,
  ArrowRight,
  Loader2,
  BarChart3,
  AlertCircle,
  CheckCircle2,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { PageLayout } from '@/components/layouts/page-layout';
import { EmptyState } from '@/components/ui/empty-state';
import { useAllWebsites } from '@/hooks/website';

export default function SeoPage() {
  const router = useRouter();
  const { data: websites, isLoading } = useAllWebsites();

  // Auto-redirect if only one website
  React.useEffect(() => {
    if (!isLoading && websites && websites.length === 1) {
      router.replace(`/websites/${websites[0].id}/seo`);
    }
  }, [isLoading, websites, router]);

  if (isLoading) {
    return (
      <PageLayout
        title="SEO"
        description="Monitor and improve your website's search engine optimization"
      >
        <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
          {Array.from({ length: 3 }).map((_, i) => (
            <Card key={i} className="h-48 animate-pulse bg-muted" />
          ))}
        </div>
      </PageLayout>
    );
  }

  // If redirecting to single website, show loading
  if (websites && websites.length === 1) {
    return (
      <div className="flex items-center justify-center py-24">
        <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
      </div>
    );
  }

  // No websites
  if (!websites || websites.length === 0) {
    return (
      <PageLayout
        title="SEO"
        description="Monitor and improve your website's search engine optimization"
      >
        <Card className="py-12">
          <EmptyState
            icon={Globe}
            title="No Websites Found"
            description="Create a website first to start monitoring and improving your SEO performance."
            action={{
              label: 'Go to Websites',
              href: '/websites',
            }}
          />
        </Card>
      </PageLayout>
    );
  }

  return (
    <PageLayout
      title="SEO"
      description="Select a website to monitor and improve its search engine optimization"
    >
      {/* Website List */}
      <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
        {websites.map((website) => (
          <Link key={website.id} href={`/websites/${website.id}/seo`}>
            <Card variant="interactive" className="h-full group">
              <CardHeader className="pb-3">
                <div className="flex items-start justify-between">
                  <div className="flex items-center gap-3">
                    <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10 group-hover:bg-primary/20 transition-colors">
                      <Globe className="h-5 w-5 text-primary" />
                    </div>
                    <div>
                      <CardTitle className="text-lg group-hover:text-primary transition-colors">
                        {website.name}
                      </CardTitle>
                      <CardDescription className="text-xs">
                        {website.subdomain ? `${website.subdomain}.growlyt.com` : website.type}
                      </CardDescription>
                    </div>
                  </div>
                  <ArrowRight className="h-5 w-5 text-muted-foreground opacity-0 group-hover:opacity-100 group-hover:translate-x-1 transition-all" />
                </div>
              </CardHeader>
              <CardContent>
                {/* Website info */}
                <div className="space-y-3">
                  <div className="flex items-center gap-2">
                    <Badge variant={website.status === 'PUBLISHED' ? 'default' : 'secondary'}>
                      {website.status === 'PUBLISHED' ? 'Published' : website.status === 'DRAFT' ? 'Draft' : website.status}
                    </Badge>
                    <span className="text-xs text-muted-foreground">
                      {website.pageCount} {website.pageCount === 1 ? 'page' : 'pages'}
                    </span>
                  </div>

                  {/* SEO Features */}
                  <div className="grid grid-cols-2 gap-2 text-xs">
                    <div className="flex items-center gap-1.5 text-muted-foreground">
                      <BarChart3 className="h-3.5 w-3.5" />
                      <span>Health Monitoring</span>
                    </div>
                    <div className="flex items-center gap-1.5 text-muted-foreground">
                      <AlertCircle className="h-3.5 w-3.5" />
                      <span>Issue Tracking</span>
                    </div>
                    <div className="flex items-center gap-1.5 text-muted-foreground">
                      <CheckCircle2 className="h-3.5 w-3.5" />
                      <span>Core Web Vitals</span>
                    </div>
                    <div className="flex items-center gap-1.5 text-muted-foreground">
                      <Search className="h-3.5 w-3.5" />
                      <span>GSC Integration</span>
                    </div>
                  </div>
                </div>

                {/* Action hint */}
                <div className="mt-4 pt-3 border-t flex items-center justify-end">
                  <span className="text-xs text-primary font-medium group-hover:underline">
                    View SEO Dashboard
                  </span>
                </div>
              </CardContent>
            </Card>
          </Link>
        ))}
      </div>

      {/* Quick Info */}
      <Card className="mt-6 bg-muted/50">
        <CardContent className="py-4">
          <div className="flex items-start gap-3">
            <Search className="h-5 w-5 text-muted-foreground mt-0.5" />
            <div>
              <p className="text-sm font-medium">SEO Health Monitoring</p>
              <p className="text-sm text-muted-foreground">
                Each website has its own SEO dashboard where you can run audits, track Core Web Vitals,
                manage issues, and integrate with Google Search Console and Analytics.
              </p>
            </div>
          </div>
        </CardContent>
      </Card>
    </PageLayout>
  );
}
