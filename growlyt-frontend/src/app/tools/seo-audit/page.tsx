'use client';

import { useState } from 'react';
import Link from 'next/link';
import { motion, AnimatePresence } from 'framer-motion';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import {
  Search,
  Sparkles,
  ArrowRight,
  CheckCircle2,
  AlertTriangle,
  XCircle,
  Loader2,
  Globe,
  Smartphone,
  FileText,
  Image,
  Link2,
  Shield,
  Clock,
  Gauge,
  ExternalLink,
} from 'lucide-react';

import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import { Separator } from '@/components/ui/separator';
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormMessage,
} from '@/components/ui/form';
import { differentiationApi, SeoAuditResponse } from '@/lib/api/differentiation';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

const formSchema = z.object({
  url: z.string().url('Please enter a valid URL'),
  email: z.string().email('Please enter a valid email').optional().or(z.literal('')),
});

type FormValues = z.infer<typeof formSchema>;

function getScoreColor(score: number): string {
  if (score >= 80) return 'text-green-600';
  if (score >= 60) return 'text-yellow-600';
  return 'text-red-600';
}

function getScoreGradient(score: number): string {
  if (score >= 80) return 'from-green-500 to-green-600';
  if (score >= 60) return 'from-yellow-500 to-yellow-600';
  return 'from-red-500 to-red-600';
}

function getScoreLabel(score: number): string {
  if (score >= 90) return 'Excellent';
  if (score >= 80) return 'Very Good';
  if (score >= 70) return 'Good';
  if (score >= 60) return 'Fair';
  if (score >= 50) return 'Needs Work';
  return 'Poor';
}

function getSeverityIcon(severity: string) {
  switch (severity) {
    case 'critical':
      return <XCircle className="h-5 w-5 text-red-500" />;
    case 'warning':
      return <AlertTriangle className="h-5 w-5 text-yellow-500" />;
    case 'info':
      return <CheckCircle2 className="h-5 w-5 text-blue-500" />;
    default:
      return <CheckCircle2 className="h-5 w-5 text-green-500" />;
  }
}

function getCategoryIcon(category: string) {
  switch (category.toLowerCase()) {
    case 'technical':
      return <Shield className="h-4 w-4" />;
    case 'content':
      return <FileText className="h-4 w-4" />;
    case 'performance':
      return <Gauge className="h-4 w-4" />;
    case 'mobile':
      return <Smartphone className="h-4 w-4" />;
    default:
      return <Globe className="h-4 w-4" />;
  }
}

export default function SeoAuditPage() {
  const [isLoading, setIsLoading] = useState(false);
  const [results, setResults] = useState<SeoAuditResponse | null>(null);
  const [showEmailCapture, setShowEmailCapture] = useState(false);

  const form = useForm<FormValues>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      url: '',
      email: '',
    },
  });

  async function onSubmit(data: FormValues) {
    setIsLoading(true);
    try {
      const response = await differentiationApi.runSeoAudit({
        url: data.url,
        email: data.email || undefined,
      });
      setResults(response);
      if (!data.email) {
        setShowEmailCapture(true);
      }
    } catch (error) {
      toast.error('Failed to analyze URL. Please try again.');
      console.error('SEO audit error:', error);
    } finally {
      setIsLoading(false);
    }
  }

  return (
    <div className="min-h-screen">
      {/* Header */}
      <header className="border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60">
        <div className="container flex h-16 items-center justify-between px-4 md:px-8">
          <Link href="/tools" className="flex items-center gap-2">
            <Sparkles className="h-6 w-6 text-primary" />
            <span className="font-bold text-xl">Growlyt</span>
            <Badge variant="secondary" className="ml-2">Free Tools</Badge>
          </Link>
          <div className="flex items-center gap-4">
            <Link href="/login">
              <Button variant="ghost">Log in</Button>
            </Link>
            <Link href="/signup">
              <Button>Start Free Trial</Button>
            </Link>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="py-12 px-4 md:px-8">
        <div className="container max-w-4xl mx-auto">
          {/* Tool Header */}
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            className="text-center mb-12"
          >
            <div className="inline-flex items-center justify-center p-3 rounded-2xl bg-blue-500 text-white mb-6">
              <Search className="h-8 w-8" />
            </div>
            <h1 className="text-3xl md:text-4xl font-bold mb-4">Free SEO Audit Tool</h1>
            <p className="text-lg text-muted-foreground max-w-2xl mx-auto">
              Analyze any webpage and get detailed SEO recommendations to improve your search rankings.
            </p>
          </motion.div>

          {/* Input Form */}
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <Card className="mb-8">
              <CardContent className="pt-6">
                <Form {...form}>
                  <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
                    <FormField
                      control={form.control}
                      name="url"
                      render={({ field }) => (
                        <FormItem>
                          <FormControl>
                            <div className="flex gap-2">
                              <div className="relative flex-1">
                                <Globe className="absolute left-3 top-1/2 -translate-y-1/2 h-5 w-5 text-muted-foreground" />
                                <Input
                                  placeholder="https://example.com/page-to-analyze"
                                  className="pl-10 h-12"
                                  {...field}
                                />
                              </div>
                              <Button type="submit" size="lg" disabled={isLoading}>
                                {isLoading ? (
                                  <>
                                    <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                                    Analyzing...
                                  </>
                                ) : (
                                  <>
                                    <Search className="h-4 w-4 mr-2" />
                                    Analyze
                                  </>
                                )}
                              </Button>
                            </div>
                          </FormControl>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                  </form>
                </Form>
              </CardContent>
            </Card>
          </motion.div>

          {/* Results */}
          <AnimatePresence mode="wait">
            {results && (
              <motion.div
                key="results"
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -20 }}
                className="space-y-6"
              >
                {/* Score Card */}
                <Card>
                  <CardContent className="pt-6">
                    <div className="flex flex-col md:flex-row items-center gap-8">
                      <div className="relative">
                        <div className={cn(
                          'w-32 h-32 rounded-full flex items-center justify-center bg-gradient-to-br',
                          getScoreGradient(results.overallScore)
                        )}>
                          <div className="w-28 h-28 rounded-full bg-background flex flex-col items-center justify-center">
                            <span className={cn('text-4xl font-bold', getScoreColor(results.overallScore))}>
                              {results.overallScore}
                            </span>
                            <span className="text-sm text-muted-foreground">/100</span>
                          </div>
                        </div>
                      </div>
                      <div className="flex-1 text-center md:text-left">
                        <h2 className="text-2xl font-bold mb-2">
                          Your SEO Score: <span className={getScoreColor(results.overallScore)}>{results.grade}</span>
                        </h2>
                        <p className="text-muted-foreground mb-4">
                          {getScoreLabel(results.overallScore)} - {results.overallScore >= 70
                            ? 'Your page has good SEO fundamentals. Focus on the issues below to improve further.'
                            : 'There are several opportunities to improve your SEO. Review the recommendations below.'}
                        </p>
                        <div className="flex items-center gap-2 text-sm text-muted-foreground">
                          <ExternalLink className="h-4 w-4" />
                          <span className="truncate">{results.url}</span>
                        </div>
                      </div>
                    </div>
                  </CardContent>
                </Card>

                {/* Category Scores */}
                <Card>
                  <CardHeader>
                    <CardTitle>Score Breakdown</CardTitle>
                    <CardDescription>Performance across different SEO categories</CardDescription>
                  </CardHeader>
                  <CardContent>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                      {results.categories.map((category) => (
                        <div key={category.name} className="space-y-2">
                          <div className="flex items-center justify-between">
                            <div className="flex items-center gap-2">
                              {getCategoryIcon(category.name)}
                              <span className="font-medium capitalize">{category.name}</span>
                            </div>
                            <div className="flex items-center gap-2">
                              <span className={cn('font-bold', getScoreColor(category.score))}>
                                {category.score}
                              </span>
                              {category.issueCount > 0 && (
                                <Badge variant="secondary" className="text-xs">
                                  {category.issueCount} issues
                                </Badge>
                              )}
                            </div>
                          </div>
                          <Progress
                            value={category.score}
                            className="h-2"
                            indicatorClassName={cn(
                              category.score >= 80 && 'bg-green-500',
                              category.score >= 60 && category.score < 80 && 'bg-yellow-500',
                              category.score < 60 && 'bg-red-500'
                            )}
                          />
                        </div>
                      ))}
                    </div>
                  </CardContent>
                </Card>

                {/* Technical SEO Overview */}
                <Card>
                  <CardHeader>
                    <CardTitle>Technical Overview</CardTitle>
                    <CardDescription>Quick check of important technical factors</CardDescription>
                  </CardHeader>
                  <CardContent>
                    <div className="grid grid-cols-2 md:grid-cols-3 gap-4">
                      <div className="flex items-center gap-3 p-3 rounded-lg border">
                        {results.technicalSeo.hasHttps ? (
                          <CheckCircle2 className="h-5 w-5 text-green-500" />
                        ) : (
                          <XCircle className="h-5 w-5 text-red-500" />
                        )}
                        <span className="text-sm">HTTPS Secure</span>
                      </div>
                      <div className="flex items-center gap-3 p-3 rounded-lg border">
                        {results.technicalSeo.isMobileResponsive ? (
                          <CheckCircle2 className="h-5 w-5 text-green-500" />
                        ) : (
                          <XCircle className="h-5 w-5 text-red-500" />
                        )}
                        <span className="text-sm">Mobile Friendly</span>
                      </div>
                      <div className="flex items-center gap-3 p-3 rounded-lg border">
                        {results.technicalSeo.hasSitemap ? (
                          <CheckCircle2 className="h-5 w-5 text-green-500" />
                        ) : (
                          <AlertTriangle className="h-5 w-5 text-yellow-500" />
                        )}
                        <span className="text-sm">Sitemap Found</span>
                      </div>
                      <div className="flex items-center gap-3 p-3 rounded-lg border">
                        {results.technicalSeo.hasRobotsTxt ? (
                          <CheckCircle2 className="h-5 w-5 text-green-500" />
                        ) : (
                          <AlertTriangle className="h-5 w-5 text-yellow-500" />
                        )}
                        <span className="text-sm">Robots.txt</span>
                      </div>
                      <div className="flex items-center gap-3 p-3 rounded-lg border">
                        <Clock className="h-5 w-5 text-muted-foreground" />
                        <span className="text-sm">{results.technicalSeo.pageLoadTime}s Load</span>
                      </div>
                      <div className="flex items-center gap-3 p-3 rounded-lg border">
                        <Link2 className="h-5 w-5 text-muted-foreground" />
                        <span className="text-sm">{results.technicalSeo.brokenLinks} Broken Links</span>
                      </div>
                    </div>
                  </CardContent>
                </Card>

                {/* Content Analysis */}
                <Card>
                  <CardHeader>
                    <CardTitle>Content Analysis</CardTitle>
                    <CardDescription>How your content measures up</CardDescription>
                  </CardHeader>
                  <CardContent>
                    <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                      <div className="text-center p-4 rounded-lg bg-muted/50">
                        <p className="text-2xl font-bold">{results.contentAnalysis.wordCount}</p>
                        <p className="text-sm text-muted-foreground">Words</p>
                      </div>
                      <div className="text-center p-4 rounded-lg bg-muted/50">
                        <p className="text-2xl font-bold">{results.contentAnalysis.headingCount}</p>
                        <p className="text-sm text-muted-foreground">Headings</p>
                      </div>
                      <div className="text-center p-4 rounded-lg bg-muted/50">
                        <p className="text-2xl font-bold">{results.contentAnalysis.imageCount}</p>
                        <p className="text-sm text-muted-foreground">Images</p>
                      </div>
                      <div className="text-center p-4 rounded-lg bg-muted/50">
                        <p className="text-2xl font-bold">{results.contentAnalysis.readabilityScore}</p>
                        <p className="text-sm text-muted-foreground">Readability</p>
                      </div>
                    </div>

                    <Separator className="my-6" />

                    <div className="space-y-3">
                      <div className="flex items-center gap-3">
                        {results.contentAnalysis.hasMetaTitle ? (
                          <CheckCircle2 className="h-5 w-5 text-green-500" />
                        ) : (
                          <XCircle className="h-5 w-5 text-red-500" />
                        )}
                        <span>Meta Title {results.contentAnalysis.hasMetaTitle ? 'Present' : 'Missing'}</span>
                      </div>
                      <div className="flex items-center gap-3">
                        {results.contentAnalysis.hasMetaDescription ? (
                          <CheckCircle2 className="h-5 w-5 text-green-500" />
                        ) : (
                          <XCircle className="h-5 w-5 text-red-500" />
                        )}
                        <span>Meta Description {results.contentAnalysis.hasMetaDescription ? 'Present' : 'Missing'}</span>
                      </div>
                      <div className="flex items-center gap-3">
                        {results.contentAnalysis.imagesWithoutAlt === 0 ? (
                          <CheckCircle2 className="h-5 w-5 text-green-500" />
                        ) : (
                          <AlertTriangle className="h-5 w-5 text-yellow-500" />
                        )}
                        <span>
                          {results.contentAnalysis.imagesWithoutAlt === 0
                            ? 'All images have alt text'
                            : `${results.contentAnalysis.imagesWithoutAlt} images missing alt text`}
                        </span>
                      </div>
                    </div>
                  </CardContent>
                </Card>

                {/* Issues */}
                {results.issues.length > 0 && (
                  <Card>
                    <CardHeader>
                      <CardTitle>Issues Found</CardTitle>
                      <CardDescription>
                        {results.issues.length} issues detected that need attention
                      </CardDescription>
                    </CardHeader>
                    <CardContent>
                      <div className="space-y-4">
                        {results.issues.slice(0, 5).map((issue, index) => (
                          <motion.div
                            key={index}
                            initial={{ opacity: 0, x: -20 }}
                            animate={{ opacity: 1, x: 0 }}
                            transition={{ delay: index * 0.1 }}
                            className={cn(
                              'p-4 rounded-lg border-l-4',
                              issue.severity === 'critical' && 'border-l-red-500 bg-red-50/50 dark:bg-red-950/20',
                              issue.severity === 'warning' && 'border-l-yellow-500 bg-yellow-50/50 dark:bg-yellow-950/20',
                              issue.severity === 'info' && 'border-l-blue-500 bg-blue-50/50 dark:bg-blue-950/20'
                            )}
                          >
                            <div className="flex items-start gap-3">
                              {getSeverityIcon(issue.severity)}
                              <div className="flex-1">
                                <div className="flex items-center gap-2 mb-1">
                                  <h4 className="font-medium">{issue.title}</h4>
                                  <Badge variant="outline" className="text-xs capitalize">
                                    {issue.category}
                                  </Badge>
                                </div>
                                <p className="text-sm text-muted-foreground mb-2">
                                  {issue.description}
                                </p>
                                <p className="text-sm font-medium text-primary">
                                  Fix: {issue.howToFix}
                                </p>
                              </div>
                            </div>
                          </motion.div>
                        ))}

                        {results.issues.length > 5 && (
                          <div className="text-center py-4">
                            <p className="text-sm text-muted-foreground mb-2">
                              +{results.issues.length - 5} more issues found
                            </p>
                          </div>
                        )}
                      </div>
                    </CardContent>
                  </Card>
                )}

                {/* Recommendations */}
                {results.recommendations.length > 0 && (
                  <Card>
                    <CardHeader>
                      <CardTitle>Quick Wins</CardTitle>
                      <CardDescription>Top recommendations to improve your score</CardDescription>
                    </CardHeader>
                    <CardContent>
                      <ul className="space-y-3">
                        {results.recommendations.map((rec, index) => (
                          <li key={index} className="flex items-start gap-3">
                            <div className="mt-1">
                              <CheckCircle2 className="h-4 w-4 text-green-500" />
                            </div>
                            <span className="text-sm">{rec}</span>
                          </li>
                        ))}
                      </ul>
                    </CardContent>
                  </Card>
                )}

                {/* Email Capture / CTA */}
                {showEmailCapture && (
                  <Card className="bg-primary/5 border-primary/20">
                    <CardContent className="pt-6">
                      <div className="text-center">
                        <h3 className="text-xl font-bold mb-2">Want the Full Report?</h3>
                        <p className="text-muted-foreground mb-4">
                          Get a detailed PDF report with all issues and step-by-step fixes sent to your email.
                        </p>
                        <div className="flex flex-col sm:flex-row gap-2 max-w-md mx-auto">
                          <Input
                            type="email"
                            placeholder="Enter your email"
                            value={form.watch('email') || ''}
                            onChange={(e) => form.setValue('email', e.target.value)}
                            className="flex-1"
                          />
                          <Button onClick={() => {
                            if (form.watch('email')) {
                              toast.success('Full report sent to your email!');
                              setShowEmailCapture(false);
                            }
                          }}>
                            Send Report
                          </Button>
                        </div>
                      </div>
                    </CardContent>
                  </Card>
                )}

                {/* Upgrade CTA */}
                <Card className="border-2 border-dashed">
                  <CardContent className="pt-6">
                    <div className="text-center">
                      <Sparkles className="h-10 w-10 mx-auto mb-4 text-primary" />
                      <h3 className="text-xl font-bold mb-2">Fix Issues Automatically with Growlyt</h3>
                      <p className="text-muted-foreground mb-4 max-w-xl mx-auto">
                        Stop manually fixing SEO issues. Growlyt automatically optimizes your content,
                        generates SEO-friendly articles, and tracks your rankings.
                      </p>
                      <Link href="/signup?ref=seo-audit">
                        <Button size="lg">
                          Start Free Trial
                          <ArrowRight className="h-4 w-4 ml-2" />
                        </Button>
                      </Link>
                      <p className="text-xs text-muted-foreground mt-3">
                        14-day free trial. No credit card required.
                      </p>
                    </div>
                  </CardContent>
                </Card>
              </motion.div>
            )}
          </AnimatePresence>

          {/* Initial State */}
          {!results && !isLoading && (
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              transition={{ delay: 0.2 }}
            >
              <Card className="border-dashed">
                <CardContent className="py-12 text-center">
                  <Search className="h-12 w-12 mx-auto mb-4 text-muted-foreground opacity-50" />
                  <h3 className="font-semibold mb-2">Enter a URL to analyze</h3>
                  <p className="text-sm text-muted-foreground max-w-md mx-auto">
                    Get instant insights about your page SEO including meta tags, content quality,
                    technical issues, and actionable recommendations.
                  </p>
                </CardContent>
              </Card>
            </motion.div>
          )}
        </div>
      </main>
    </div>
  );
}
