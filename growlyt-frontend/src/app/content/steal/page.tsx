'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import {
  Search,
  Link as LinkIcon,
  ArrowRight,
  Sparkles,
  FileText,
  Target,
  TrendingUp,
  BarChart3,
  CheckCircle2,
  AlertTriangle,
  Clock,
  Loader2,
  ChevronRight,
  Lightbulb,
  Zap,
  Plus,
  ExternalLink,
  RefreshCw,
} from 'lucide-react';
import { toast } from 'sonner';

import { Card, CardContent, CardDescription, CardHeader, CardTitle, CardFooter } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Checkbox } from '@/components/ui/checkbox';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Separator } from '@/components/ui/separator';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { PageLayout } from '@/components/layouts/page-layout';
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

import { differentiationApi } from '@/lib/api/differentiation';
import type { ContentStealAnalysis, ContentStealJob } from '@/lib/api/differentiation';
import { useAuthStore } from '@/stores/authStore';

// Form schemas
const analyzeFormSchema = z.object({
  sourceUrl: z.string().url('Please enter a valid URL'),
  targetKeyword: z.string().optional(),
});

type AnalyzeFormValues = z.infer<typeof analyzeFormSchema>;

const executeFormSchema = z.object({
  improvementStrategy: z.string(),
  targetWordCount: z.number().min(500).max(10000),
  includeStatistics: z.boolean(),
  includeExamples: z.boolean(),
  updateYearReferences: z.boolean(),
  additionalSections: z.array(z.string()),
});

type ExecuteFormValues = z.infer<typeof executeFormSchema>;

interface JobStatusBadgeProps {
  status: string;
}

function JobStatusBadge({ status }: JobStatusBadgeProps) {
  const config = {
    COMPLETED: { color: 'bg-green-500/10 text-green-700', icon: CheckCircle2 },
    PENDING: { color: 'bg-yellow-500/10 text-yellow-700', icon: Clock },
    ANALYZING: { color: 'bg-blue-500/10 text-blue-700', icon: Search },
    GENERATING: { color: 'bg-purple-500/10 text-purple-700', icon: Sparkles },
    FAILED: { color: 'bg-red-500/10 text-red-700', icon: AlertTriangle },
  }[status] || { color: 'bg-gray-500/10 text-gray-700', icon: Clock };

  const Icon = config.icon;

  return (
    <Badge variant="outline" className={config.color}>
      <Icon className={`h-3 w-3 mr-1 ${status === 'ANALYZING' || status === 'GENERATING' ? 'animate-pulse' : ''}`} />
      {status.toLowerCase()}
    </Badge>
  );
}

interface SuggestionCardProps {
  suggestion: {
    type: string;
    title: string;
    description: string;
    impactScore: number;
  };
}

function SuggestionCard({ suggestion }: SuggestionCardProps) {
  const impactColor = suggestion.impactScore >= 80
    ? 'text-green-500'
    : suggestion.impactScore >= 50
    ? 'text-yellow-500'
    : 'text-gray-500';

  return (
    <div className="flex items-start gap-3 p-4 rounded-lg border bg-card">
      <div className="p-2 rounded-md bg-primary/10">
        <Lightbulb className="h-4 w-4 text-primary" />
      </div>
      <div className="flex-1">
        <div className="flex items-center gap-2 mb-1">
          <span className="font-medium">{suggestion.title}</span>
          <Badge variant="outline" className="text-xs">
            {suggestion.type}
          </Badge>
        </div>
        <p className="text-sm text-muted-foreground">{suggestion.description}</p>
      </div>
      <div className="text-right">
        <p className={`font-bold ${impactColor}`}>{suggestion.impactScore}</p>
        <p className="text-xs text-muted-foreground">impact</p>
      </div>
    </div>
  );
}

export default function ContentStealPage() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const organization = useAuthStore((state) => state.organization);

  const [analysis, setAnalysis] = useState<ContentStealAnalysis | null>(null);
  const [selectedSections, setSelectedSections] = useState<string[]>([]);

  const organizationId = organization?.id || '';

  // Fetch past jobs
  const { data: jobs, isLoading: jobsLoading } = useQuery({
    queryKey: ['content-steal-jobs', organizationId],
    queryFn: () => differentiationApi.listContentStealJobs(organizationId),
    enabled: !!organizationId,
  });

  // Analyze mutation
  const analyzeMutation = useMutation({
    mutationFn: (data: AnalyzeFormValues) =>
      differentiationApi.analyzeContent(organizationId, {
        sourceUrl: data.sourceUrl,
        targetKeyword: data.targetKeyword,
      }),
    onSuccess: (result) => {
      setAnalysis(result);
      setSelectedSections(result.suggestedAdditionalSections || []);
      toast.success('Analysis complete');
    },
    onError: () => {
      toast.error('Failed to analyze content');
    },
  });

  // Execute mutation
  const executeMutation = useMutation({
    mutationFn: (data: ExecuteFormValues) =>
      differentiationApi.executeSteal(organizationId, {
        jobId: analysis!.jobId,
        improvementStrategy: data.improvementStrategy,
        targetWordCount: data.targetWordCount,
        additionalSections: data.additionalSections,
        includeStatistics: data.includeStatistics,
        includeExamples: data.includeExamples,
        updateYearReferences: data.updateYearReferences,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['content-steal-jobs', organizationId] });
      toast.success('Content generation started');
      setAnalysis(null);
    },
    onError: () => {
      toast.error('Failed to start generation');
    },
  });

  // Analyze form
  const analyzeForm = useForm<AnalyzeFormValues>({
    resolver: zodResolver(analyzeFormSchema),
    defaultValues: {
      sourceUrl: '',
      targetKeyword: '',
    },
  });

  // Execute form
  const executeForm = useForm<ExecuteFormValues>({
    resolver: zodResolver(executeFormSchema),
    defaultValues: {
      improvementStrategy: 'COMPREHENSIVE',
      targetWordCount: 2000,
      includeStatistics: true,
      includeExamples: true,
      updateYearReferences: true,
      additionalSections: [],
    },
  });

  const onAnalyzeSubmit = (data: AnalyzeFormValues) => {
    analyzeMutation.mutate(data);
  };

  const onExecuteSubmit = (data: ExecuteFormValues) => {
    executeMutation.mutate({
      ...data,
      additionalSections: selectedSections,
    });
  };

  const toggleSection = (section: string) => {
    setSelectedSections((prev) =>
      prev.includes(section)
        ? prev.filter((s) => s !== section)
        : [...prev, section]
    );
  };

  if (!organizationId) {
    return (
      <PageLayout title="Content Steal" description="Analyze and improve competitor content">
        <Card>
          <CardContent className="flex items-center justify-center py-12">
            <p className="text-muted-foreground">Please select an organization first.</p>
          </CardContent>
        </Card>
      </PageLayout>
    );
  }

  return (
    <PageLayout
      title="Content Steal"
      description="Analyze competitor content and create improved versions"
    >
      <Tabs defaultValue="analyze" className="space-y-6">
        <TabsList>
          <TabsTrigger value="analyze" className="flex items-center gap-2">
            <Search className="h-4 w-4" />
            Analyze
          </TabsTrigger>
          <TabsTrigger value="history" className="flex items-center gap-2">
            <Clock className="h-4 w-4" />
            History
            {jobs?.content && jobs.content.length > 0 && (
              <Badge variant="secondary" className="ml-1">{jobs.content.length}</Badge>
            )}
          </TabsTrigger>
        </TabsList>

        {/* Analyze Tab */}
        <TabsContent value="analyze" className="space-y-6">
          <AnimatePresence mode="wait">
            {!analysis ? (
              <motion.div
                key="analyze-form"
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -10 }}
              >
                <Card>
                  <CardHeader>
                    <CardTitle>Analyze Competitor Content</CardTitle>
                    <CardDescription>
                      Enter a URL to analyze the content and get suggestions for improvement
                    </CardDescription>
                  </CardHeader>
                  <CardContent>
                    <form onSubmit={analyzeForm.handleSubmit(onAnalyzeSubmit)} className="space-y-4">
                      <div className="space-y-2">
                        <Label htmlFor="sourceUrl">Competitor URL</Label>
                        <div className="relative">
                          <LinkIcon className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                          <Input
                            id="sourceUrl"
                            placeholder="https://competitor.com/blog/article"
                            className="pl-10"
                            {...analyzeForm.register('sourceUrl')}
                          />
                        </div>
                        {analyzeForm.formState.errors.sourceUrl && (
                          <p className="text-sm text-destructive">
                            {analyzeForm.formState.errors.sourceUrl.message}
                          </p>
                        )}
                      </div>

                      <div className="space-y-2">
                        <Label htmlFor="targetKeyword">Target Keyword (optional)</Label>
                        <Input
                          id="targetKeyword"
                          placeholder="e.g., content marketing strategy"
                          {...analyzeForm.register('targetKeyword')}
                        />
                        <p className="text-xs text-muted-foreground">
                          Specify a keyword to focus the analysis on
                        </p>
                      </div>

                      <Button
                        type="submit"
                        className="w-full"
                        disabled={analyzeMutation.isPending}
                      >
                        {analyzeMutation.isPending ? (
                          <>
                            <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                            Analyzing...
                          </>
                        ) : (
                          <>
                            <Search className="h-4 w-4 mr-2" />
                            Analyze Content
                          </>
                        )}
                      </Button>
                    </form>
                  </CardContent>
                </Card>

                {/* How It Works */}
                <Card className="bg-muted/30">
                  <CardHeader>
                    <CardTitle className="text-lg">How It Works</CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="grid gap-4 md:grid-cols-3">
                      <div className="flex items-start gap-3">
                        <div className="flex-shrink-0 w-8 h-8 rounded-full bg-primary/10 flex items-center justify-center text-primary font-bold">
                          1
                        </div>
                        <div>
                          <p className="font-medium">Analyze</p>
                          <p className="text-sm text-muted-foreground">
                            We analyze the competitor's content structure, keywords, and gaps
                          </p>
                        </div>
                      </div>
                      <div className="flex items-start gap-3">
                        <div className="flex-shrink-0 w-8 h-8 rounded-full bg-primary/10 flex items-center justify-center text-primary font-bold">
                          2
                        </div>
                        <div>
                          <p className="font-medium">Improve</p>
                          <p className="text-sm text-muted-foreground">
                            Select improvements like adding statistics, examples, and new sections
                          </p>
                        </div>
                      </div>
                      <div className="flex items-start gap-3">
                        <div className="flex-shrink-0 w-8 h-8 rounded-full bg-primary/10 flex items-center justify-center text-primary font-bold">
                          3
                        </div>
                        <div>
                          <p className="font-medium">Generate</p>
                          <p className="text-sm text-muted-foreground">
                            AI creates a superior version with better SEO and more value
                          </p>
                        </div>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              </motion.div>
            ) : (
              <motion.div
                key="analysis-results"
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -10 }}
                className="space-y-6"
              >
                {/* Analysis Summary */}
                <Card>
                  <CardHeader>
                    <div className="flex items-start justify-between">
                      <div>
                        <CardTitle>{analysis.sourceTitle}</CardTitle>
                        <CardDescription className="flex items-center gap-2 mt-1">
                          <LinkIcon className="h-3 w-3" />
                          {analysis.sourceUrl}
                        </CardDescription>
                      </div>
                      <Button
                        variant="outline"
                        size="sm"
                        onClick={() => setAnalysis(null)}
                      >
                        <RefreshCw className="h-4 w-4 mr-2" />
                        Analyze Another
                      </Button>
                    </div>
                  </CardHeader>
                  <CardContent>
                    <div className="grid gap-4 md:grid-cols-4">
                      <div className="text-center p-4 rounded-lg bg-muted">
                        <p className="text-2xl font-bold">{analysis.wordCount}</p>
                        <p className="text-sm text-muted-foreground">words</p>
                      </div>
                      <div className="text-center p-4 rounded-lg bg-muted">
                        <p className="text-2xl font-bold">{analysis.headingsCount}</p>
                        <p className="text-sm text-muted-foreground">headings</p>
                      </div>
                      <div className="text-center p-4 rounded-lg bg-muted">
                        <p className="text-2xl font-bold">{analysis.estimatedSeoScore || 'N/A'}</p>
                        <p className="text-sm text-muted-foreground">SEO score</p>
                      </div>
                      <div className="text-center p-4 rounded-lg bg-muted">
                        <p className="text-2xl font-bold">#{analysis.estimatedPosition || 'N/A'}</p>
                        <p className="text-sm text-muted-foreground">est. position</p>
                      </div>
                    </div>
                  </CardContent>
                </Card>

                {/* Improvement Suggestions */}
                <Card>
                  <CardHeader>
                    <CardTitle>Improvement Suggestions</CardTitle>
                    <CardDescription>
                      Opportunities to create better content
                    </CardDescription>
                  </CardHeader>
                  <CardContent className="space-y-3">
                    {analysis.suggestions.map((suggestion, index) => (
                      <SuggestionCard key={index} suggestion={suggestion} />
                    ))}
                  </CardContent>
                </Card>

                {/* Configuration */}
                <Card>
                  <CardHeader>
                    <CardTitle>Configure Generation</CardTitle>
                    <CardDescription>
                      Customize how the improved content will be generated
                    </CardDescription>
                  </CardHeader>
                  <CardContent>
                    <form onSubmit={executeForm.handleSubmit(onExecuteSubmit)} className="space-y-6">
                      <div className="grid gap-4 md:grid-cols-2">
                        <div className="space-y-2">
                          <Label>Improvement Strategy</Label>
                          <Select
                            value={executeForm.watch('improvementStrategy')}
                            onValueChange={(value) => executeForm.setValue('improvementStrategy', value)}
                          >
                            <SelectTrigger>
                              <SelectValue />
                            </SelectTrigger>
                            <SelectContent>
                              <SelectItem value="COMPREHENSIVE">Comprehensive (Best)</SelectItem>
                              <SelectItem value="QUICK_WIN">Quick Win (Faster)</SelectItem>
                              <SelectItem value="SEO_FOCUS">SEO Focused</SelectItem>
                              <SelectItem value="DEPTH_FOCUS">Depth Focused</SelectItem>
                            </SelectContent>
                          </Select>
                        </div>

                        <div className="space-y-2">
                          <Label>Target Word Count: {executeForm.watch('targetWordCount')}</Label>
                          <Input
                            type="range"
                            min={500}
                            max={5000}
                            step={100}
                            value={executeForm.watch('targetWordCount')}
                            onChange={(e) => executeForm.setValue('targetWordCount', parseInt(e.target.value))}
                          />
                          <p className="text-xs text-muted-foreground">
                            Suggested: {analysis.suggestedWordCount} words
                          </p>
                        </div>
                      </div>

                      <Separator />

                      <div className="space-y-3">
                        <Label>Enhancements</Label>
                        <div className="flex flex-wrap gap-4">
                          <div className="flex items-center space-x-2">
                            <Checkbox
                              id="includeStatistics"
                              checked={executeForm.watch('includeStatistics')}
                              onCheckedChange={(checked) =>
                                executeForm.setValue('includeStatistics', checked as boolean)
                              }
                            />
                            <label htmlFor="includeStatistics" className="text-sm cursor-pointer">
                              Include statistics & data
                            </label>
                          </div>
                          <div className="flex items-center space-x-2">
                            <Checkbox
                              id="includeExamples"
                              checked={executeForm.watch('includeExamples')}
                              onCheckedChange={(checked) =>
                                executeForm.setValue('includeExamples', checked as boolean)
                              }
                            />
                            <label htmlFor="includeExamples" className="text-sm cursor-pointer">
                              Include examples
                            </label>
                          </div>
                          <div className="flex items-center space-x-2">
                            <Checkbox
                              id="updateYearReferences"
                              checked={executeForm.watch('updateYearReferences')}
                              onCheckedChange={(checked) =>
                                executeForm.setValue('updateYearReferences', checked as boolean)
                              }
                            />
                            <label htmlFor="updateYearReferences" className="text-sm cursor-pointer">
                              Update to {new Date().getFullYear()}
                            </label>
                          </div>
                        </div>
                      </div>

                      <Separator />

                      <div className="space-y-3">
                        <Label>Additional Sections to Add</Label>
                        <div className="flex flex-wrap gap-2">
                          {analysis.suggestedAdditionalSections.map((section) => (
                            <Badge
                              key={section}
                              variant={selectedSections.includes(section) ? 'default' : 'outline'}
                              className="cursor-pointer"
                              onClick={() => toggleSection(section)}
                            >
                              {selectedSections.includes(section) && (
                                <CheckCircle2 className="h-3 w-3 mr-1" />
                              )}
                              {section}
                            </Badge>
                          ))}
                        </div>
                      </div>

                      <Button
                        type="submit"
                        className="w-full"
                        size="lg"
                        disabled={executeMutation.isPending}
                      >
                        {executeMutation.isPending ? (
                          <>
                            <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                            Generating...
                          </>
                        ) : (
                          <>
                            <Sparkles className="h-4 w-4 mr-2" />
                            Generate Improved Content
                          </>
                        )}
                      </Button>
                    </form>
                  </CardContent>
                </Card>
              </motion.div>
            )}
          </AnimatePresence>
        </TabsContent>

        {/* History Tab */}
        <TabsContent value="history">
          <Card>
            <CardHeader>
              <CardTitle>Job History</CardTitle>
              <CardDescription>
                Past content steal jobs and their results
              </CardDescription>
            </CardHeader>
            <CardContent>
              {jobsLoading ? (
                <div className="space-y-3">
                  {[...Array(5)].map((_, i) => (
                    <Skeleton key={i} className="h-16" />
                  ))}
                </div>
              ) : jobs?.content && jobs.content.length > 0 ? (
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Source</TableHead>
                      <TableHead>Status</TableHead>
                      <TableHead>Improvement</TableHead>
                      <TableHead>Created</TableHead>
                      <TableHead></TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {jobs.content.map((job) => (
                      <TableRow key={job.id}>
                        <TableCell>
                          <div className="max-w-xs">
                            <p className="font-medium truncate">{job.sourceTitle || 'Untitled'}</p>
                            <p className="text-xs text-muted-foreground truncate">
                              {job.sourceUrl}
                            </p>
                          </div>
                        </TableCell>
                        <TableCell>
                          <JobStatusBadge status={job.status} />
                        </TableCell>
                        <TableCell>
                          {job.improvementScore ? (
                            <span className="text-green-500 font-medium">
                              +{job.improvementScore}%
                            </span>
                          ) : (
                            <span className="text-muted-foreground">-</span>
                          )}
                        </TableCell>
                        <TableCell className="text-sm text-muted-foreground">
                          {new Date(job.createdAt).toLocaleDateString()}
                        </TableCell>
                        <TableCell>
                          {job.generatedArticleId && (
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() => router.push(`/content/articles/${job.generatedArticleId}`)}
                            >
                              View
                              <ChevronRight className="h-4 w-4 ml-1" />
                            </Button>
                          )}
                        </TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              ) : (
                <div className="text-center py-12">
                  <Search className="h-12 w-12 mx-auto text-muted-foreground/50 mb-4" />
                  <p className="text-muted-foreground">No content steal jobs yet</p>
                  <p className="text-sm text-muted-foreground">
                    Analyze a competitor's content to get started
                  </p>
                </div>
              )}
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </PageLayout>
  );
}
