'use client';

import * as React from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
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
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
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
      <div className="space-y-8">
        <div>
          <Skeleton className="h-9 w-48 mb-2" />
          <Skeleton className="h-5 w-96" />
        </div>
        <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
          {Array.from({ length: 3 }).map((_, i) => (
            <Skeleton key={i} className="h-48" />
          ))}
        </div>
      </div>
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
      <div className="space-y-8">
        <motion.div
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
        >
          <h1 className="text-3xl font-bold tracking-tight">SEO</h1>
          <p className="text-muted-foreground">
            Monitor and improve your website's search engine optimization
          </p>
        </motion.div>

        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
        >
          <Card className="text-center py-12">
            <CardContent>
              <div className="flex justify-center mb-4">
                <div className="h-16 w-16 rounded-full bg-muted flex items-center justify-center">
                  <Globe className="h-8 w-8 text-muted-foreground" />
                </div>
              </div>
              <h2 className="text-xl font-semibold mb-2">No Websites Found</h2>
              <p className="text-muted-foreground mb-6 max-w-md mx-auto">
                Create a website first to start monitoring and improving your SEO performance.
              </p>
              <Button asChild>
                <Link href="/websites">
                  Go to Websites
                  <ArrowRight className="h-4 w-4 ml-2" />
                </Link>
              </Button>
            </CardContent>
          </Card>
        </motion.div>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
      >
        <div className="flex items-center gap-3 mb-2">
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10">
            <Search className="h-5 w-5 text-primary" />
          </div>
          <h1 className="text-3xl font-bold tracking-tight">SEO</h1>
        </div>
        <p className="text-muted-foreground">
          Select a website to monitor and improve its search engine optimization
        </p>
      </motion.div>

      {/* Website List */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-6 md:grid-cols-2 lg:grid-cols-3"
      >
        {websites.map((website, index) => (
          <motion.div
            key={website.id}
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 + index * 0.05 }}
          >
            <Link href={`/websites/${website.id}/seo`}>
              <Card className="h-full hover:shadow-lg hover:border-primary/50 transition-all cursor-pointer group">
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
          </motion.div>
        ))}
      </motion.div>

      {/* Quick Info */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.3 }}
      >
        <Card className="bg-muted/50">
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
      </motion.div>
    </div>
  );
}
