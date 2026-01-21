'use client';

import { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { PageLayout } from '@/components/layouts/page-layout';
import { Skeleton } from '@/components/ui/skeleton';
import {
  ArrowLeft,
  FileText,
  Target,
  Users,
  BookOpen,
  Link2,
  ExternalLink,
  Lightbulb,
  Sparkles,
  Play,
  Edit3,
  CheckCircle2,
  Clock,
  HelpCircle,
  List,
  BarChart3,
} from 'lucide-react';
import { Progress } from '@/components/ui/progress';
import { useBrief, useGenerateArticle, useApproveBrief, useGenerationStatus } from '@/hooks/useContent';
import { formatNumber } from '@/lib/utils';
import type { ContentBrief, BriefStatus } from '@/types/content';

const statusConfig: Record<BriefStatus, { label: string; color: string; icon: React.ComponentType<{ className?: string }> }> = {
  DRAFT: { label: 'Draft', color: 'bg-amber-100 text-amber-700', icon: Clock },
  APPROVED: { label: 'Approved', color: 'bg-blue-100 text-blue-700', icon: CheckCircle2 },
  IN_PROGRESS: { label: 'In Progress', color: 'bg-purple-100 text-purple-700', icon: Edit3 },
  COMPLETED: { label: 'Completed', color: 'bg-emerald-100 text-emerald-700', icon: CheckCircle2 },
};

const contentTypeLabels: Record<string, string> = {
  BLOG_POST: 'Blog Post',
  LANDING_PAGE: 'Landing Page',
  GUIDE: 'Guide',
  LISTICLE: 'Listicle',
  COMPARISON: 'Comparison',
  HOW_TO: 'How-To',
  NEWS: 'News',
  CASE_STUDY: 'Case Study',
  FAQ: 'FAQ',
};

export default function BriefDetailPage({ params }: { params: { briefId: string } }) {
  const { briefId } = params;
  const [mounted, setMounted] = useState(false);
  const [generationTaskId, setGenerationTaskId] = useState<string | null>(null);
  const { data: brief, isLoading, error } = useBrief(briefId);
  const generateArticle = useGenerateArticle();
  const approveBrief = useApproveBrief();

  // Poll for generation status when we have a task ID
  const { data: generationStatus } = useGenerationStatus(generationTaskId, {
    refetchInterval: generationTaskId ? 2000 : false,
  });

  useEffect(() => {
    setMounted(true);
  }, []);

  // Navigate to article when generation completes
  useEffect(() => {
    if (generationStatus?.status === 'COMPLETED' && generationStatus?.article?.id) {
      window.location.href = `/content/articles/${generationStatus.article.id}/edit`;
    }
  }, [generationStatus]);

  const handleGenerateArticle = async () => {
    if (!brief) return;
    const result = await generateArticle.mutateAsync({
      briefId: brief.id,
      options: {
        targetWordCount: brief.targetWordCount,
        includeFaq: true,
        citeSources: true,
      },
    });
    // Store task ID to start polling
    if (result?.taskId) {
      setGenerationTaskId(result.taskId);
    }
  };

  const isGenerating = generationTaskId !== null && generationStatus?.status !== 'COMPLETED' && generationStatus?.status !== 'FAILED';

  const handleApprove = async () => {
    if (!brief) return;
    await approveBrief.mutateAsync(brief.id);
  };

  // Prevent hydration mismatch by returning null on server
  if (!mounted) {
    return null;
  }

  if (isLoading) {
    return (
      <PageLayout title="Loading Brief..." description="">
        <div className="space-y-6">
          <Skeleton className="h-32 w-full" />
          <div className="grid gap-6 md:grid-cols-2">
            <Skeleton className="h-64" />
            <Skeleton className="h-64" />
          </div>
        </div>
      </PageLayout>
    );
  }

  if (error || !brief) {
    return (
      <PageLayout title="Brief Not Found" description="">
        <Card>
          <CardContent className="py-12 text-center">
            <FileText className="mx-auto h-12 w-12 text-muted-foreground mb-4" />
            <h3 className="text-lg font-semibold mb-2">Brief not found</h3>
            <p className="text-muted-foreground mb-4">The content brief you're looking for doesn't exist or has been deleted.</p>
            <Button onClick={() => window.location.href = '/content/strategy'}>
              <ArrowLeft className="mr-2 h-4 w-4" />
              Back to Strategy
            </Button>
          </CardContent>
        </Card>
      </PageLayout>
    );
  }

  const StatusIcon = statusConfig[brief.status]?.icon || Clock;

  return (
    <PageLayout
      title={brief.title}
      description={`${contentTypeLabels[brief.contentType] || brief.contentType} - ${formatNumber(brief.targetWordCount)} words target`}
      actions={
        <div className="flex gap-2">
          <Button variant="outline" onClick={() => window.location.href = '/content/strategy'}>
            <ArrowLeft className="mr-2 h-4 w-4" />
            Back
          </Button>
          {brief.status === 'DRAFT' && (
            <Button variant="outline" onClick={handleApprove} disabled={approveBrief.isPending}>
              <CheckCircle2 className="mr-2 h-4 w-4" />
              {approveBrief.isPending ? 'Approving...' : 'Approve Brief'}
            </Button>
          )}
          {(brief.status === 'APPROVED' || brief.status === 'DRAFT') && (
            <Button onClick={handleGenerateArticle} disabled={generateArticle.isPending || isGenerating}>
              <Sparkles className="mr-2 h-4 w-4" />
              {isGenerating ? `Generating... ${generationStatus?.progress || 0}%` : generateArticle.isPending ? 'Starting...' : 'Generate Article'}
            </Button>
          )}
        </div>
      }
    >
      {/* Generation Progress */}
      {isGenerating && (
        <motion.div
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          className="bg-primary/5 border border-primary/20 rounded-lg p-4"
        >
          <div className="flex items-center gap-3 mb-2">
            <Sparkles className="h-5 w-5 text-primary animate-pulse" />
            <div className="flex-1">
              <p className="font-medium text-sm">Generating Article...</p>
              <p className="text-xs text-muted-foreground">{generationStatus?.currentStep || 'Starting generation...'}</p>
            </div>
            <span className="text-sm font-medium">{generationStatus?.progress || 0}%</span>
          </div>
          <Progress value={generationStatus?.progress || 0} className="h-2" />
        </motion.div>
      )}

      {/* Status and Meta */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-wrap items-center gap-3"
      >
        <Badge className={statusConfig[brief.status]?.color}>
          <StatusIcon className="mr-1 h-3 w-3" />
          {statusConfig[brief.status]?.label}
        </Badge>
        <Badge variant="outline">{contentTypeLabels[brief.contentType] || brief.contentType}</Badge>
        <Badge variant="outline">
          <Target className="mr-1 h-3 w-3" />
          {formatNumber(brief.targetWordCount)} words
        </Badge>
        {brief.targetAudience && (
          <Badge variant="outline">
            <Users className="mr-1 h-3 w-3" />
            {brief.targetAudience}
          </Badge>
        )}
      </motion.div>

      <div className="grid gap-6 lg:grid-cols-3">
        {/* Main Content */}
        <div className="lg:col-span-2 space-y-6">
          {/* Outline */}
          {brief.outline?.sections && brief.outline.sections.length > 0 && (
            <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.1 }}>
              <Card>
                <CardHeader>
                  <CardTitle className="flex items-center gap-2">
                    <List className="h-5 w-5" />
                    Content Outline
                  </CardTitle>
                  <CardDescription>Structured sections for the article</CardDescription>
                </CardHeader>
                <CardContent>
                  <div className="space-y-4">
                    {brief.outline.sections.map((section, idx) => (
                      <div key={idx} className="border-l-2 border-primary/20 pl-4">
                        <div className="flex items-center justify-between">
                          <h4 className="font-medium">{section.heading}</h4>
                          <Badge variant="secondary" className="text-xs">
                            ~{section.targetWords} words
                          </Badge>
                        </div>
                        {section.points && section.points.length > 0 && (
                          <ul className="mt-2 space-y-1">
                            {section.points.map((point, pidx) => (
                              <li key={pidx} className="text-sm text-muted-foreground flex items-start gap-2">
                                <span className="text-primary">•</span>
                                {point}
                              </li>
                            ))}
                          </ul>
                        )}
                      </div>
                    ))}
                  </div>
                </CardContent>
              </Card>
            </motion.div>
          )}

          {/* Key Points */}
          {brief.keyPoints && brief.keyPoints.length > 0 && (
            <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.15 }}>
              <Card>
                <CardHeader>
                  <CardTitle className="flex items-center gap-2">
                    <Lightbulb className="h-5 w-5" />
                    Key Points to Cover
                  </CardTitle>
                </CardHeader>
                <CardContent>
                  <ul className="space-y-2">
                    {brief.keyPoints.map((point, idx) => (
                      <li key={idx} className="flex items-start gap-2">
                        <CheckCircle2 className="h-4 w-4 text-emerald-500 mt-0.5 flex-shrink-0" />
                        <span className="text-sm">{point}</span>
                      </li>
                    ))}
                  </ul>
                </CardContent>
              </Card>
            </motion.div>
          )}

          {/* Questions to Answer */}
          {brief.questionsToAnswer && brief.questionsToAnswer.length > 0 && (
            <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.2 }}>
              <Card>
                <CardHeader>
                  <CardTitle className="flex items-center gap-2">
                    <HelpCircle className="h-5 w-5" />
                    Questions to Answer
                  </CardTitle>
                </CardHeader>
                <CardContent>
                  <ul className="space-y-2">
                    {brief.questionsToAnswer.map((q, idx) => (
                      <li key={idx} className="flex items-start gap-2">
                        <span className="text-primary font-medium">Q{idx + 1}.</span>
                        <span className="text-sm">{q}</span>
                      </li>
                    ))}
                  </ul>
                </CardContent>
              </Card>
            </motion.div>
          )}

          {/* Competitor Analysis */}
          {brief.competitorContent && brief.competitorContent.length > 0 && (
            <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.25 }}>
              <Card>
                <CardHeader>
                  <CardTitle className="flex items-center gap-2">
                    <BarChart3 className="h-5 w-5" />
                    Competitor Analysis
                  </CardTitle>
                  <CardDescription>Top ranking content to beat</CardDescription>
                </CardHeader>
                <CardContent>
                  <div className="space-y-4">
                    {brief.competitorContent.map((comp, idx) => (
                      <div key={idx} className="border rounded-lg p-4">
                        <div className="flex items-start justify-between gap-4">
                          <div className="flex-1 min-w-0">
                            <a
                              href={comp.url}
                              target="_blank"
                              rel="noopener noreferrer"
                              className="font-medium hover:text-primary transition-colors line-clamp-1"
                            >
                              {comp.title}
                            </a>
                            <p className="text-xs text-muted-foreground mt-1">{formatNumber(comp.wordCount)} words</p>
                          </div>
                          <Button variant="ghost" size="icon" asChild>
                            <a href={comp.url} target="_blank" rel="noopener noreferrer">
                              <ExternalLink className="h-4 w-4" />
                            </a>
                          </Button>
                        </div>
                        {comp.strengths && comp.strengths.length > 0 && (
                          <div className="mt-3">
                            <p className="text-xs font-medium text-emerald-600 mb-1">Strengths:</p>
                            <div className="flex flex-wrap gap-1">
                              {comp.strengths.map((s, sidx) => (
                                <Badge key={sidx} variant="secondary" className="text-xs">{s}</Badge>
                              ))}
                            </div>
                          </div>
                        )}
                        {comp.gaps && comp.gaps.length > 0 && (
                          <div className="mt-2">
                            <p className="text-xs font-medium text-amber-600 mb-1">Gaps to exploit:</p>
                            <div className="flex flex-wrap gap-1">
                              {comp.gaps.map((g, gidx) => (
                                <Badge key={gidx} variant="outline" className="text-xs">{g}</Badge>
                              ))}
                            </div>
                          </div>
                        )}
                      </div>
                    ))}
                  </div>
                </CardContent>
              </Card>
            </motion.div>
          )}
        </div>

        {/* Sidebar */}
        <div className="space-y-6">
          {/* Target Keyword */}
          {brief.targetKeyword && (
            <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.1 }}>
              <Card>
                <CardHeader className="pb-3">
                  <CardTitle className="text-sm flex items-center gap-2">
                    <Target className="h-4 w-4" />
                    Target Keyword
                  </CardTitle>
                </CardHeader>
                <CardContent>
                  <p className="font-medium">{brief.targetKeyword.keyword}</p>
                  <div className="flex gap-4 mt-2 text-xs text-muted-foreground">
                    <span>Vol: {formatNumber(brief.targetKeyword.searchVolume)}</span>
                    <span>KD: {brief.targetKeyword.keywordDifficulty}</span>
                  </div>
                </CardContent>
              </Card>
            </motion.div>
          )}

          {/* Title Suggestions */}
          {brief.titleSuggestions && brief.titleSuggestions.length > 0 && (
            <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.15 }}>
              <Card>
                <CardHeader className="pb-3">
                  <CardTitle className="text-sm flex items-center gap-2">
                    <Sparkles className="h-4 w-4" />
                    Title Suggestions
                  </CardTitle>
                </CardHeader>
                <CardContent>
                  <ul className="space-y-2">
                    {brief.titleSuggestions.map((title, idx) => (
                      <li key={idx} className="text-sm p-2 bg-muted rounded-md">{title}</li>
                    ))}
                  </ul>
                </CardContent>
              </Card>
            </motion.div>
          )}

          {/* Meta Description */}
          {brief.metaDescriptionSuggestion && (
            <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.2 }}>
              <Card>
                <CardHeader className="pb-3">
                  <CardTitle className="text-sm flex items-center gap-2">
                    <FileText className="h-4 w-4" />
                    Meta Description
                  </CardTitle>
                </CardHeader>
                <CardContent>
                  <p className="text-sm text-muted-foreground">{brief.metaDescriptionSuggestion}</p>
                  <p className="text-xs text-muted-foreground mt-2">
                    {brief.metaDescriptionSuggestion.length}/160 characters
                  </p>
                </CardContent>
              </Card>
            </motion.div>
          )}

          {/* Internal Links */}
          {brief.internalLinksSuggested && brief.internalLinksSuggested.length > 0 && (
            <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.25 }}>
              <Card>
                <CardHeader className="pb-3">
                  <CardTitle className="text-sm flex items-center gap-2">
                    <Link2 className="h-4 w-4" />
                    Internal Links
                  </CardTitle>
                </CardHeader>
                <CardContent>
                  <ul className="space-y-2">
                    {brief.internalLinksSuggested.map((link, idx) => (
                      <li key={idx} className="text-sm">
                        <span className="text-primary">{link.text}</span>
                        <span className="text-muted-foreground"> → {link.targetPage}</span>
                      </li>
                    ))}
                  </ul>
                </CardContent>
              </Card>
            </motion.div>
          )}

          {/* External Sources */}
          {brief.externalSources && brief.externalSources.length > 0 && (
            <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.3 }}>
              <Card>
                <CardHeader className="pb-3">
                  <CardTitle className="text-sm flex items-center gap-2">
                    <ExternalLink className="h-4 w-4" />
                    External Sources
                  </CardTitle>
                </CardHeader>
                <CardContent>
                  <ul className="space-y-2">
                    {brief.externalSources.map((source, idx) => (
                      <li key={idx}>
                        <a
                          href={source.url}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="text-sm hover:text-primary transition-colors line-clamp-1"
                        >
                          {source.title}
                        </a>
                        <Badge variant="outline" className="ml-2 text-xs">{source.authority}</Badge>
                      </li>
                    ))}
                  </ul>
                </CardContent>
              </Card>
            </motion.div>
          )}

          {/* AI Recommendations */}
          {brief.aiRecommendations && (
            <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.35 }}>
              <Card>
                <CardHeader className="pb-3">
                  <CardTitle className="text-sm flex items-center gap-2">
                    <Sparkles className="h-4 w-4" />
                    AI Recommendations
                  </CardTitle>
                </CardHeader>
                <CardContent className="space-y-3">
                  {brief.aiRecommendations.uniqueAngle && (
                    <div>
                      <p className="text-xs font-medium text-muted-foreground">Unique Angle</p>
                      <p className="text-sm">{brief.aiRecommendations.uniqueAngle}</p>
                    </div>
                  )}
                  {brief.aiRecommendations.toneGuidance && (
                    <div>
                      <p className="text-xs font-medium text-muted-foreground">Tone</p>
                      <p className="text-sm">{brief.aiRecommendations.toneGuidance}</p>
                    </div>
                  )}
                  {brief.aiRecommendations.keyDifferentiators && brief.aiRecommendations.keyDifferentiators.length > 0 && (
                    <div>
                      <p className="text-xs font-medium text-muted-foreground">Key Differentiators</p>
                      <ul className="mt-1 space-y-1">
                        {brief.aiRecommendations.keyDifferentiators.map((diff, idx) => (
                          <li key={idx} className="text-sm flex items-start gap-2">
                            <span className="text-primary">•</span>
                            {diff}
                          </li>
                        ))}
                      </ul>
                    </div>
                  )}
                </CardContent>
              </Card>
            </motion.div>
          )}
        </div>
      </div>
    </PageLayout>
  );
}
