'use client';

import * as React from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import {
  ArrowLeft,
  RefreshCw,
  AlertCircle,
  AlertTriangle,
  XCircle,
  Info,
  ExternalLink,
  ChevronRight,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import {
  useUnifiedSite,
  useExternalSeoIssues,
  useStartExternalSeoAudit,
} from '@/lib/hooks/useUnifiedSites';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

type IssueSeverity = 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW';

interface SeoIssue {
  id: string;
  title: string;
  description: string;
  severity: IssueSeverity;
  category: string;
  affectedUrl?: string;
  recommendation?: string;
}

const severityConfig: Record<IssueSeverity, { icon: typeof AlertCircle; color: string; bgColor: string }> = {
  CRITICAL: { icon: XCircle, color: 'text-red-600', bgColor: 'bg-red-100 dark:bg-red-900/30' },
  HIGH: { icon: AlertTriangle, color: 'text-orange-600', bgColor: 'bg-orange-100 dark:bg-orange-900/30' },
  MEDIUM: { icon: AlertCircle, color: 'text-yellow-600', bgColor: 'bg-yellow-100 dark:bg-yellow-900/30' },
  LOW: { icon: Info, color: 'text-blue-600', bgColor: 'bg-blue-100 dark:bg-blue-900/30' },
};

export default function ExternalSiteIssuesPage() {
  const params = useParams();
  const router = useRouter();
  const siteId = params.siteId as string;
  const [severityFilter, setSeverityFilter] = React.useState<IssueSeverity | 'ALL'>('ALL');

  const { data: site, isLoading: isLoadingSite } = useUnifiedSite(siteId);
  const { data: issuesData, isLoading: isLoadingIssues, refetch } = useExternalSeoIssues(siteId);
  const startAuditMutation = useStartExternalSeoAudit(siteId);

  const issues = React.useMemo(() => {
    const allIssues = issuesData?.content || [];
    if (severityFilter === 'ALL') return allIssues;
    return allIssues.filter((issue: SeoIssue) => issue.severity === severityFilter);
  }, [issuesData, severityFilter]);

  const issueCounts = React.useMemo(() => {
    const allIssues = issuesData?.content || [];
    return {
      CRITICAL: allIssues.filter((i: SeoIssue) => i.severity === 'CRITICAL').length,
      HIGH: allIssues.filter((i: SeoIssue) => i.severity === 'HIGH').length,
      MEDIUM: allIssues.filter((i: SeoIssue) => i.severity === 'MEDIUM').length,
      LOW: allIssues.filter((i: SeoIssue) => i.severity === 'LOW').length,
    };
  }, [issuesData]);

  const handleRunAudit = () => {
    startAuditMutation.mutate(
      { auditType: 'FULL' },
      {
        onSuccess: () => {
          toast.success('SEO audit started', {
            description: 'The audit is running in the background.',
          });
        },
        onError: (error: Error) => {
          toast.error('Failed to start audit', {
            description: error.message,
          });
        },
      }
    );
  };

  if (isLoadingSite) {
    return <IssuesPageSkeleton />;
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
        <span className="text-foreground">Issues</span>
      </div>

      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <h1 className="text-2xl font-bold tracking-tight">SEO Issues</h1>
          <p className="text-muted-foreground">
            {issuesData?.totalElements || 0} issues found on {site.name}
          </p>
        </div>

        <div className="flex items-center gap-2">
          <Button
            variant="outline"
            onClick={() => refetch()}
            className="gap-2"
          >
            <RefreshCw className="h-4 w-4" />
            Refresh
          </Button>
          <Button
            onClick={handleRunAudit}
            disabled={startAuditMutation.isPending}
            className="gap-2"
          >
            <RefreshCw className={`h-4 w-4 ${startAuditMutation.isPending ? 'animate-spin' : ''}`} />
            {startAuditMutation.isPending ? 'Running...' : 'Run New Audit'}
          </Button>
        </div>
      </motion.div>

      {/* Severity Filter */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="flex flex-wrap gap-2"
      >
        <Button
          variant={severityFilter === 'ALL' ? 'default' : 'outline'}
          size="sm"
          onClick={() => setSeverityFilter('ALL')}
        >
          All ({issuesData?.totalElements || 0})
        </Button>
        {(['CRITICAL', 'HIGH', 'MEDIUM', 'LOW'] as IssueSeverity[]).map((severity) => {
          const config = severityConfig[severity];
          const Icon = config.icon;
          return (
            <Button
              key={severity}
              variant={severityFilter === severity ? 'default' : 'outline'}
              size="sm"
              onClick={() => setSeverityFilter(severity)}
              className="gap-1"
            >
              <Icon className={`h-4 w-4 ${severityFilter !== severity ? config.color : ''}`} />
              {severity.charAt(0) + severity.slice(1).toLowerCase()} ({issueCounts[severity]})
            </Button>
          );
        })}
      </motion.div>

      {/* Issues List */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="space-y-4"
      >
        {isLoadingIssues ? (
          Array.from({ length: 5 }).map((_, i) => (
            <Skeleton key={i} className="h-32" />
          ))
        ) : issues.length === 0 ? (
          <Card>
            <CardContent className="py-12 text-center">
              <AlertCircle className="h-12 w-12 mx-auto mb-4 text-muted-foreground opacity-50" />
              <h3 className="font-semibold mb-2">No issues found</h3>
              <p className="text-sm text-muted-foreground">
                {severityFilter === 'ALL'
                  ? 'Great! No SEO issues were detected on your site.'
                  : `No ${severityFilter.toLowerCase()} severity issues found.`}
              </p>
            </CardContent>
          </Card>
        ) : (
          issues.map((issue: SeoIssue) => {
            const config = severityConfig[issue.severity];
            const Icon = config.icon;
            return (
              <Card key={issue.id} className="overflow-hidden">
                <div className={cn('border-l-4', {
                  'border-l-red-500': issue.severity === 'CRITICAL',
                  'border-l-orange-500': issue.severity === 'HIGH',
                  'border-l-yellow-500': issue.severity === 'MEDIUM',
                  'border-l-blue-500': issue.severity === 'LOW',
                })}>
                  <CardHeader className="pb-2">
                    <div className="flex items-start justify-between">
                      <div className="flex items-start gap-3">
                        <div className={cn('p-2 rounded-lg', config.bgColor)}>
                          <Icon className={cn('h-5 w-5', config.color)} />
                        </div>
                        <div>
                          <CardTitle className="text-base">{issue.title}</CardTitle>
                          <CardDescription className="mt-1">
                            {issue.description}
                          </CardDescription>
                        </div>
                      </div>
                      <Badge variant="outline" className="text-xs capitalize">
                        {issue.category}
                      </Badge>
                    </div>
                  </CardHeader>
                  <CardContent className="pt-0">
                    {issue.affectedUrl && (
                      <div className="flex items-center gap-2 text-sm text-muted-foreground mt-2">
                        <ExternalLink className="h-4 w-4" />
                        <a
                          href={issue.affectedUrl}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="hover:text-primary truncate max-w-md"
                        >
                          {issue.affectedUrl}
                        </a>
                      </div>
                    )}
                    {issue.recommendation && (
                      <div className="mt-3 p-3 bg-muted/50 rounded-lg">
                        <p className="text-sm">
                          <span className="font-medium text-primary">Fix: </span>
                          {issue.recommendation}
                        </p>
                      </div>
                    )}
                  </CardContent>
                </div>
              </Card>
            );
          })
        )}
      </motion.div>
    </div>
  );
}

function IssuesPageSkeleton() {
  return (
    <div className="container max-w-6xl mx-auto py-8 px-4 space-y-6">
      <Skeleton className="h-4 w-48" />
      <div className="flex items-center justify-between">
        <div>
          <Skeleton className="h-8 w-32 mb-2" />
          <Skeleton className="h-4 w-48" />
        </div>
        <div className="flex gap-2">
          <Skeleton className="h-10 w-24" />
          <Skeleton className="h-10 w-32" />
        </div>
      </div>
      <div className="flex gap-2">
        {Array.from({ length: 5 }).map((_, i) => (
          <Skeleton key={i} className="h-9 w-24" />
        ))}
      </div>
      {Array.from({ length: 5 }).map((_, i) => (
        <Skeleton key={i} className="h-32" />
      ))}
    </div>
  );
}
