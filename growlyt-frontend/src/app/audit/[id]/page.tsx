'use client';

import { useEffect, useState } from 'react';
import { useRouter, useParams } from 'next/navigation';
import { motion } from 'framer-motion';
import {
  ArrowLeft,
  Download,
  Share2,
  ExternalLink,
  AlertCircle,
  Check,
  X,
  TrendingUp,
  TrendingDown,
  Search,
  FileText,
  Smartphone,
  Zap,
  Users,
  Globe,
  BarChart3,
  Loader2,
  ChevronDown,
  ChevronUp,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Skeleton } from '@/components/ui/skeleton';
import { useQuery } from '@tanstack/react-query';
import { getAudit } from '@/lib/api/onboarding';
import { useAuthStore } from '@/stores/authStore';
import type { MarketingAudit, AuditScores, AuditRecommendation } from '@/types/onboarding';
import { cn, formatDate } from '@/lib/utils';

// Score categories with icons
const scoreCategories = [
  { key: 'seo', label: 'SEO', icon: Search, description: 'Search engine optimization' },
  { key: 'content', label: 'Content', icon: FileText, description: 'Content quality and structure' },
  { key: 'technical', label: 'Technical', icon: Zap, description: 'Technical performance' },
  { key: 'mobile', label: 'Mobile', icon: Smartphone, description: 'Mobile responsiveness' },
  { key: 'performance', label: 'Performance', icon: BarChart3, description: 'Page speed and loading' },
  { key: 'conversion', label: 'Conversion', icon: Users, description: 'Conversion optimization' },
  { key: 'ux', label: 'UX', icon: Users, description: 'User experience' },
  { key: 'social', label: 'Social', icon: Globe, description: 'Social media presence' },
] as const;

export default function AuditReportPage() {
  const router = useRouter();
  const params = useParams();
  const auditId = params.id as string;
  const { isAuthenticated, isInitialized } = useAuthStore();

  const { data: audit, isLoading, error } = useQuery({
    queryKey: ['audit', auditId],
    queryFn: () => getAudit(auditId),
    enabled: !!auditId && isAuthenticated,
  });

  // Redirect to login if not authenticated
  useEffect(() => {
    if (isInitialized && !isAuthenticated) {
      router.replace('/login');
    }
  }, [isAuthenticated, isInitialized, router]);

  // Loading state
  if (isLoading || !isInitialized) {
    return <AuditReportSkeleton />;
  }

  // Error state
  if (error || !audit) {
    return (
      <div className="min-h-screen flex items-center justify-center p-4">
        <Card className="p-8 max-w-md text-center">
          <AlertCircle className="w-12 h-12 text-destructive mx-auto mb-4" />
          <h2 className="text-xl font-semibold mb-2">Audit Not Found</h2>
          <p className="text-muted-foreground mb-6">
            The audit you&apos;re looking for doesn&apos;t exist or you don&apos;t have permission to view it.
          </p>
          <Button onClick={() => router.back()}>Go Back</Button>
        </Card>
      </div>
    );
  }

  return <AuditReport audit={audit} />;
}

// Main Audit Report Component
function AuditReport({ audit }: { audit: MarketingAudit }) {
  const router = useRouter();
  const [activeTab, setActiveTab] = useState('overview');

  // Get score color
  const getScoreColor = (score: number) => {
    if (score >= 80) return 'text-green-600';
    if (score >= 60) return 'text-yellow-600';
    if (score >= 40) return 'text-orange-500';
    return 'text-red-500';
  };

  const getScoreBarColor = (score: number) => {
    if (score >= 80) return 'bg-green-500';
    if (score >= 60) return 'bg-yellow-500';
    if (score >= 40) return 'bg-orange-500';
    return 'bg-red-500';
  };

  const getScoreLabel = (score: number) => {
    if (score >= 80) return 'Excellent';
    if (score >= 60) return 'Good';
    if (score >= 40) return 'Needs Work';
    return 'Critical';
  };

  const handleExport = () => {
    // TODO: Implement PDF export
    console.log('Export PDF');
  };

  const handleShare = () => {
    // TODO: Implement share functionality
    navigator.clipboard.writeText(window.location.href);
  };

  return (
    <div className="min-h-screen bg-background">
      {/* Header */}
      <header className="sticky top-0 z-50 bg-background/80 backdrop-blur-sm border-b">
        <div className="container mx-auto px-4 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-4">
              <Button variant="ghost" size="sm" onClick={() => router.back()}>
                <ArrowLeft className="w-4 h-4 mr-2" />
                Back
              </Button>
              <div className="hidden sm:block">
                <h1 className="text-lg font-semibold">Marketing Audit Report</h1>
                <p className="text-sm text-muted-foreground flex items-center gap-2">
                  <ExternalLink className="w-3 h-3" />
                  {audit.auditUrl}
                </p>
              </div>
            </div>
            <div className="flex items-center gap-2">
              <Button variant="outline" size="sm" onClick={handleShare}>
                <Share2 className="w-4 h-4 mr-2" />
                Share
              </Button>
              <Button size="sm" onClick={handleExport}>
                <Download className="w-4 h-4 mr-2" />
                Export PDF
              </Button>
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="container mx-auto px-4 py-8 max-w-5xl">
        {/* Overall Score Hero */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
        >
          <Card className="p-8 mb-8">
            <div className="flex flex-col md:flex-row items-center gap-8">
              {/* Score Circle */}
              <div className="relative w-40 h-40 shrink-0">
                <svg className="w-full h-full transform -rotate-90" viewBox="0 0 100 100">
                  <circle
                    cx="50"
                    cy="50"
                    r="45"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="8"
                    className="text-muted"
                  />
                  <motion.circle
                    cx="50"
                    cy="50"
                    r="45"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="8"
                    strokeLinecap="round"
                    className={getScoreColor(audit.overallScore || 0)}
                    initial={{ strokeDasharray: '0 283' }}
                    animate={{
                      strokeDasharray: `${(audit.overallScore || 0) * 2.83} 283`,
                    }}
                    transition={{ duration: 1, ease: 'easeOut' }}
                  />
                </svg>
                <div className="absolute inset-0 flex flex-col items-center justify-center">
                  <motion.span
                    className={cn('text-5xl font-bold', getScoreColor(audit.overallScore || 0))}
                    initial={{ opacity: 0 }}
                    animate={{ opacity: 1 }}
                    transition={{ delay: 0.5 }}
                  >
                    {audit.overallScore || 0}
                  </motion.span>
                  <span className="text-sm text-muted-foreground">/100</span>
                </div>
              </div>

              {/* Summary */}
              <div className="flex-1 text-center md:text-left">
                <Badge
                  className={cn(
                    'mb-2',
                    (audit.overallScore || 0) >= 80 && 'bg-green-100 text-green-700',
                    (audit.overallScore || 0) >= 60 &&
                      (audit.overallScore || 0) < 80 &&
                      'bg-yellow-100 text-yellow-700',
                    (audit.overallScore || 0) >= 40 &&
                      (audit.overallScore || 0) < 60 &&
                      'bg-orange-100 text-orange-700',
                    (audit.overallScore || 0) < 40 && 'bg-red-100 text-red-700'
                  )}
                >
                  {getScoreLabel(audit.overallScore || 0)}
                </Badge>
                <h2 className="text-2xl font-bold mb-2">Your Marketing Health Score</h2>
                <p className="text-muted-foreground mb-4">
                  {(audit.overallScore || 0) >= 80
                    ? "Great job! Your website is well-optimized. Here's how to make it even better."
                    : (audit.overallScore || 0) >= 60
                      ? 'Good progress! There are some key areas to focus on for improvement.'
                      : (audit.overallScore || 0) >= 40
                        ? "Your website needs attention in several areas. Let's prioritize the fixes."
                        : 'Critical issues found. Addressing these will significantly improve your results.'}
                </p>
                <div className="flex flex-wrap gap-4 justify-center md:justify-start text-sm">
                  <div>
                    <span className="text-muted-foreground">Analyzed:</span>{' '}
                    <span className="font-medium">{formatDate(audit.createdAt)}</span>
                  </div>
                  {audit.pagesAnalyzed && (
                    <div>
                      <span className="text-muted-foreground">Pages:</span>{' '}
                      <span className="font-medium">{audit.pagesAnalyzed}</span>
                    </div>
                  )}
                  {audit.processingTimeMs && (
                    <div>
                      <span className="text-muted-foreground">Time:</span>{' '}
                      <span className="font-medium">
                        {Math.round(audit.processingTimeMs / 1000)}s
                      </span>
                    </div>
                  )}
                </div>
              </div>
            </div>
          </Card>
        </motion.div>

        {/* Tabs */}
        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList className="grid grid-cols-4 mb-6">
            <TabsTrigger value="overview">Overview</TabsTrigger>
            <TabsTrigger value="issues">Issues</TabsTrigger>
            <TabsTrigger value="recommendations">Recommendations</TabsTrigger>
            <TabsTrigger value="details">Details</TabsTrigger>
          </TabsList>

          {/* Overview Tab */}
          <TabsContent value="overview">
            <div className="space-y-6">
              {/* Category Scores */}
              <motion.div
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ delay: 0.1 }}
              >
                <Card className="p-6">
                  <h3 className="font-semibold mb-6">Category Breakdown</h3>
                  <div className="grid sm:grid-cols-2 gap-6">
                    {scoreCategories.map(({ key, label, icon: Icon, description }) => {
                      const score = audit.scores?.[key as keyof AuditScores] || 0;
                      return (
                        <div key={key} className="space-y-2">
                          <div className="flex items-center justify-between">
                            <div className="flex items-center gap-2">
                              <Icon className="w-4 h-4 text-muted-foreground" />
                              <span className="font-medium">{label}</span>
                            </div>
                            <span className={cn('font-bold', getScoreColor(score))}>
                              {score}
                            </span>
                          </div>
                          <div className="h-2 bg-muted rounded-full overflow-hidden">
                            <motion.div
                              className={cn('h-full rounded-full', getScoreBarColor(score))}
                              initial={{ width: 0 }}
                              animate={{ width: `${score}%` }}
                              transition={{ duration: 0.5, delay: 0.2 }}
                            />
                          </div>
                          <p className="text-xs text-muted-foreground">{description}</p>
                        </div>
                      );
                    })}
                  </div>
                </Card>
              </motion.div>

              {/* Quick Wins */}
              {audit.quickWins && audit.quickWins.length > 0 && (
                <motion.div
                  initial={{ opacity: 0, y: 20 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: 0.2 }}
                >
                  <Card className="p-6">
                    <h3 className="font-semibold mb-4 flex items-center gap-2">
                      <Zap className="w-5 h-5 text-yellow-500" />
                      Quick Wins (fix in &lt; 1 day)
                    </h3>
                    <div className="space-y-3">
                      {audit.quickWins.map((win, i) => (
                        <div
                          key={i}
                          className="flex items-start gap-3 p-3 bg-green-50 dark:bg-green-900/20 rounded-lg"
                        >
                          <Check className="w-5 h-5 text-green-600 shrink-0 mt-0.5" />
                          <span className="text-sm">{win}</span>
                        </div>
                      ))}
                    </div>
                  </Card>
                </motion.div>
              )}
            </div>
          </TabsContent>

          {/* Issues Tab */}
          <TabsContent value="issues">
            <IssuesList recommendations={audit.recommendations || []} />
          </TabsContent>

          {/* Recommendations Tab */}
          <TabsContent value="recommendations">
            <RecommendationsList
              recommendations={audit.recommendations || []}
              longTermImprovements={audit.longTermImprovements || []}
            />
          </TabsContent>

          {/* Details Tab */}
          <TabsContent value="details">
            <DetailedResults audit={audit} />
          </TabsContent>
        </Tabs>
      </main>
    </div>
  );
}

// Issues List Component
function IssuesList({ recommendations }: { recommendations: AuditRecommendation[] }) {
  const [expandedIndex, setExpandedIndex] = useState<number | null>(null);

  // Group by priority
  const highPriority = recommendations.filter((r) => r.impact === 'HIGH');
  const mediumPriority = recommendations.filter((r) => r.impact === 'MEDIUM');
  const lowPriority = recommendations.filter((r) => r.impact === 'LOW');

  const renderIssueGroup = (
    issues: AuditRecommendation[],
    label: string,
    color: string,
    bgColor: string
  ) => {
    if (issues.length === 0) return null;

    return (
      <Card className="p-6 mb-6">
        <div className="flex items-center gap-2 mb-4">
          <Badge className={cn(color, bgColor)}>{label}</Badge>
          <span className="text-sm text-muted-foreground">{issues.length} issues</span>
        </div>
        <div className="space-y-3">
          {issues.map((issue, index) => (
            <motion.div
              key={index}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: index * 0.05 }}
            >
              <div
                className={cn(
                  'p-4 border rounded-lg cursor-pointer transition-colors hover:bg-muted/50',
                  expandedIndex === recommendations.indexOf(issue) && 'bg-muted/50'
                )}
                onClick={() =>
                  setExpandedIndex(
                    expandedIndex === recommendations.indexOf(issue)
                      ? null
                      : recommendations.indexOf(issue)
                  )
                }
              >
                <div className="flex items-start justify-between">
                  <div className="flex items-start gap-3 flex-1">
                    <AlertCircle className={cn('w-5 h-5 shrink-0 mt-0.5', color)} />
                    <div className="flex-1">
                      <p className="font-medium">{issue.issue}</p>
                      {expandedIndex === recommendations.indexOf(issue) && (
                        <motion.div
                          initial={{ opacity: 0, height: 0 }}
                          animate={{ opacity: 1, height: 'auto' }}
                          className="mt-3 pt-3 border-t"
                        >
                          <p className="text-sm text-muted-foreground">{issue.recommendation}</p>
                          <div className="flex items-center gap-4 mt-3 text-xs">
                            <span className="text-muted-foreground">
                              Category: <span className="font-medium">{issue.category}</span>
                            </span>
                            {issue.effort && (
                              <span className="text-muted-foreground">
                                Effort: <span className="font-medium">{issue.effort}</span>
                              </span>
                            )}
                          </div>
                        </motion.div>
                      )}
                    </div>
                  </div>
                  {expandedIndex === recommendations.indexOf(issue) ? (
                    <ChevronUp className="w-5 h-5 text-muted-foreground shrink-0" />
                  ) : (
                    <ChevronDown className="w-5 h-5 text-muted-foreground shrink-0" />
                  )}
                </div>
              </div>
            </motion.div>
          ))}
        </div>
      </Card>
    );
  };

  return (
    <div>
      {renderIssueGroup(highPriority, 'Critical', 'text-red-700', 'bg-red-100 dark:bg-red-900/30')}
      {renderIssueGroup(
        mediumPriority,
        'Important',
        'text-yellow-700',
        'bg-yellow-100 dark:bg-yellow-900/30'
      )}
      {renderIssueGroup(lowPriority, 'Minor', 'text-blue-700', 'bg-blue-100 dark:bg-blue-900/30')}

      {recommendations.length === 0 && (
        <Card className="p-8 text-center">
          <Check className="w-12 h-12 text-green-500 mx-auto mb-4" />
          <h3 className="text-lg font-semibold mb-2">No Issues Found</h3>
          <p className="text-muted-foreground">
            Great job! Your website is performing well in all areas.
          </p>
        </Card>
      )}
    </div>
  );
}

// Recommendations List Component
function RecommendationsList({
  recommendations,
  longTermImprovements,
}: {
  recommendations: AuditRecommendation[];
  longTermImprovements: string[];
}) {
  // Sort by priority (impact + effort)
  const sorted = [...recommendations].sort((a, b) => {
    const impactOrder = { HIGH: 0, MEDIUM: 1, LOW: 2 };
    const effortOrder = { LOW: 0, MEDIUM: 1, HIGH: 2 };
    return (
      impactOrder[a.impact] - impactOrder[b.impact] ||
      (effortOrder[a.effort || 'MEDIUM'] || 0) - (effortOrder[b.effort || 'MEDIUM'] || 0)
    );
  });

  return (
    <div className="space-y-6">
      {/* Priority Matrix */}
      <Card className="p-6">
        <h3 className="font-semibold mb-4">Prioritized Action Plan</h3>
        <div className="space-y-4">
          {sorted.slice(0, 10).map((rec, index) => (
            <motion.div
              key={index}
              initial={{ opacity: 0, x: -20 }}
              animate={{ opacity: 1, x: 0 }}
              transition={{ delay: index * 0.05 }}
              className="flex items-start gap-4 p-4 border rounded-lg"
            >
              <div
                className={cn(
                  'w-8 h-8 rounded-full flex items-center justify-center shrink-0 font-bold text-sm',
                  index < 3 && 'bg-red-100 text-red-700',
                  index >= 3 && index < 6 && 'bg-yellow-100 text-yellow-700',
                  index >= 6 && 'bg-green-100 text-green-700'
                )}
              >
                {index + 1}
              </div>
              <div className="flex-1">
                <p className="font-medium">{rec.issue}</p>
                <p className="text-sm text-muted-foreground mt-1">{rec.recommendation}</p>
                <div className="flex items-center gap-3 mt-2">
                  <Badge
                    variant="outline"
                    className={cn(
                      rec.impact === 'HIGH' && 'border-red-300 text-red-700',
                      rec.impact === 'MEDIUM' && 'border-yellow-300 text-yellow-700',
                      rec.impact === 'LOW' && 'border-blue-300 text-blue-700'
                    )}
                  >
                    {rec.impact} Impact
                  </Badge>
                  {rec.effort && (
                    <Badge variant="outline">
                      {rec.effort} Effort
                    </Badge>
                  )}
                </div>
              </div>
            </motion.div>
          ))}
        </div>
      </Card>

      {/* Long Term Improvements */}
      {longTermImprovements.length > 0 && (
        <Card className="p-6">
          <h3 className="font-semibold mb-4">Long-Term Improvements</h3>
          <div className="space-y-3">
            {longTermImprovements.map((improvement, i) => (
              <div
                key={i}
                className="flex items-start gap-3 p-3 bg-muted/50 rounded-lg"
              >
                <TrendingUp className="w-5 h-5 text-primary shrink-0 mt-0.5" />
                <span className="text-sm">{improvement}</span>
              </div>
            ))}
          </div>
        </Card>
      )}
    </div>
  );
}

// Detailed Results Component
function DetailedResults({ audit }: { audit: MarketingAudit }) {
  const sections = [
    { key: 'seoResults', label: 'SEO Analysis', icon: Search },
    { key: 'contentResults', label: 'Content Analysis', icon: FileText },
    { key: 'technicalResults', label: 'Technical Analysis', icon: Zap },
    { key: 'mobileResults', label: 'Mobile Analysis', icon: Smartphone },
    { key: 'performanceResults', label: 'Performance Analysis', icon: BarChart3 },
  ];

  return (
    <div className="space-y-6">
      {sections.map(({ key, label, icon: Icon }) => {
        const data = audit[key as keyof MarketingAudit] as Record<string, unknown> | undefined;
        if (!data) return null;

        return (
          <Card key={key} className="p-6">
            <h3 className="font-semibold mb-4 flex items-center gap-2">
              <Icon className="w-5 h-5 text-primary" />
              {label}
            </h3>
            <pre className="text-xs bg-muted p-4 rounded-lg overflow-x-auto">
              {JSON.stringify(data, null, 2)}
            </pre>
          </Card>
        );
      })}
    </div>
  );
}

// Skeleton Loading
function AuditReportSkeleton() {
  return (
    <div className="min-h-screen bg-background">
      <header className="sticky top-0 z-50 bg-background/80 backdrop-blur-sm border-b">
        <div className="container mx-auto px-4 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-4">
              <Skeleton className="w-20 h-8" />
              <div>
                <Skeleton className="w-40 h-5 mb-1" />
                <Skeleton className="w-32 h-4" />
              </div>
            </div>
            <div className="flex gap-2">
              <Skeleton className="w-24 h-9" />
              <Skeleton className="w-28 h-9" />
            </div>
          </div>
        </div>
      </header>

      <main className="container mx-auto px-4 py-8 max-w-5xl">
        <Card className="p-8 mb-8">
          <div className="flex flex-col md:flex-row items-center gap-8">
            <Skeleton className="w-40 h-40 rounded-full" />
            <div className="flex-1 space-y-4">
              <Skeleton className="w-24 h-6" />
              <Skeleton className="w-64 h-8" />
              <Skeleton className="w-full h-16" />
            </div>
          </div>
        </Card>

        <div className="space-y-6">
          <Skeleton className="w-full h-12" />
          <Card className="p-6">
            <div className="grid sm:grid-cols-2 gap-6">
              {[1, 2, 3, 4, 5, 6].map((i) => (
                <div key={i} className="space-y-2">
                  <Skeleton className="w-32 h-5" />
                  <Skeleton className="w-full h-2" />
                  <Skeleton className="w-48 h-4" />
                </div>
              ))}
            </div>
          </Card>
        </div>
      </main>
    </div>
  );
}
