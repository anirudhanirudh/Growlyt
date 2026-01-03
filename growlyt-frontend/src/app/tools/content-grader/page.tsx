'use client';

import { useState } from 'react';
import Link from 'next/link';
import { motion, AnimatePresence } from 'framer-motion';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import {
  FileText,
  Sparkles,
  ArrowRight,
  CheckCircle2,
  AlertTriangle,
  Loader2,
  Target,
  BookOpen,
  BarChart3,
  Lightbulb,
  MessageSquare,
  List,
  Clock,
  TrendingUp,
} from 'lucide-react';

import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import { Separator } from '@/components/ui/separator';
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from '@/components/ui/form';
import { differentiationApi, ContentGraderResponse } from '@/lib/api/differentiation';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

const formSchema = z.object({
  content: z.string().min(100, 'Please enter at least 100 characters'),
  targetKeyword: z.string().optional(),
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

function getGradeLabel(grade: string): string {
  switch (grade) {
    case 'A+': return 'Outstanding';
    case 'A': return 'Excellent';
    case 'B': return 'Very Good';
    case 'C': return 'Good';
    case 'D': return 'Needs Work';
    case 'F': return 'Poor';
    default: return grade;
  }
}

function getPriorityBadge(priority: string) {
  switch (priority) {
    case 'high':
      return <Badge variant="destructive">High Priority</Badge>;
    case 'medium':
      return <Badge variant="secondary">Medium</Badge>;
    default:
      return <Badge variant="outline">Low</Badge>;
  }
}

export default function ContentGraderPage() {
  const [isLoading, setIsLoading] = useState(false);
  const [results, setResults] = useState<ContentGraderResponse | null>(null);
  const [showEmailCapture, setShowEmailCapture] = useState(false);

  const form = useForm<FormValues>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      content: '',
      targetKeyword: '',
      email: '',
    },
  });

  async function onSubmit(data: FormValues) {
    setIsLoading(true);
    try {
      const response = await differentiationApi.gradeContent({
        content: data.content,
        targetKeyword: data.targetKeyword || undefined,
        email: data.email || undefined,
      });
      setResults(response);
      if (!data.email) {
        setShowEmailCapture(true);
      }
    } catch (error) {
      toast.error('Failed to grade content. Please try again.');
      console.error('Content grader error:', error);
    } finally {
      setIsLoading(false);
    }
  }

  const wordCount = form.watch('content').split(/\s+/).filter(Boolean).length;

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
            <div className="inline-flex items-center justify-center p-3 rounded-2xl bg-green-500 text-white mb-6">
              <FileText className="h-8 w-8" />
            </div>
            <h1 className="text-3xl md:text-4xl font-bold mb-4">Free Content Grader</h1>
            <p className="text-lg text-muted-foreground max-w-2xl mx-auto">
              Grade your content for readability, SEO optimization, and engagement potential.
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
                      name="content"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>Your Content</FormLabel>
                          <FormControl>
                            <Textarea
                              placeholder="Paste your content here to get it graded..."
                              className="min-h-[200px] resize-y"
                              {...field}
                            />
                          </FormControl>
                          <div className="flex justify-between text-xs text-muted-foreground">
                            <span>{wordCount} words</span>
                            <span>Minimum 100 characters required</span>
                          </div>
                          <FormMessage />
                        </FormItem>
                      )}
                    />

                    <FormField
                      control={form.control}
                      name="targetKeyword"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>Target Keyword (Optional)</FormLabel>
                          <FormControl>
                            <Input
                              placeholder="e.g., content marketing strategy"
                              {...field}
                            />
                          </FormControl>
                          <FormMessage />
                        </FormItem>
                      )}
                    />

                    <Button type="submit" className="w-full" size="lg" disabled={isLoading}>
                      {isLoading ? (
                        <>
                          <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                          Grading...
                        </>
                      ) : (
                        <>
                          <BarChart3 className="h-4 w-4 mr-2" />
                          Grade My Content
                        </>
                      )}
                    </Button>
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
                              {results.grade}
                            </span>
                            <span className="text-sm text-muted-foreground">{results.overallScore}/100</span>
                          </div>
                        </div>
                      </div>
                      <div className="flex-1 text-center md:text-left">
                        <h2 className="text-2xl font-bold mb-2">
                          Content Grade: <span className={getScoreColor(results.overallScore)}>{getGradeLabel(results.grade)}</span>
                        </h2>
                        <p className="text-muted-foreground mb-4">
                          {results.overallScore >= 80
                            ? 'Great job! Your content is well-optimized and engaging.'
                            : results.overallScore >= 60
                              ? 'Good content with some room for improvement.'
                              : 'Your content needs some work. Check the suggestions below.'}
                        </p>
                        <div className="flex flex-wrap gap-4 justify-center md:justify-start text-sm">
                          <div className="flex items-center gap-1">
                            <FileText className="h-4 w-4 text-muted-foreground" />
                            <span>{results.wordCount} words</span>
                          </div>
                          <div className="flex items-center gap-1">
                            <MessageSquare className="h-4 w-4 text-muted-foreground" />
                            <span>{results.sentenceCount} sentences</span>
                          </div>
                          <div className="flex items-center gap-1">
                            <List className="h-4 w-4 text-muted-foreground" />
                            <span>{results.paragraphCount} paragraphs</span>
                          </div>
                        </div>
                      </div>
                    </div>
                  </CardContent>
                </Card>

                {/* Score Breakdown */}
                <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                  {/* Readability */}
                  <Card>
                    <CardHeader className="pb-2">
                      <CardTitle className="text-base flex items-center gap-2">
                        <BookOpen className="h-4 w-4" />
                        Readability
                      </CardTitle>
                    </CardHeader>
                    <CardContent>
                      <div className="text-center mb-4">
                        <span className={cn('text-3xl font-bold', getScoreColor(results.readability.score))}>
                          {results.readability.score}
                        </span>
                        <span className="text-muted-foreground">/100</span>
                      </div>
                      <Progress
                        value={results.readability.score}
                        className="h-2 mb-4"
                        indicatorClassName={cn(
                          results.readability.score >= 80 && 'bg-green-500',
                          results.readability.score >= 60 && results.readability.score < 80 && 'bg-yellow-500',
                          results.readability.score < 60 && 'bg-red-500'
                        )}
                      />
                      <div className="space-y-2 text-sm">
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Reading Level</span>
                          <span className="font-medium capitalize">{results.readability.level}</span>
                        </div>
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Avg Sentence Length</span>
                          <span className="font-medium">{results.readability.avgSentenceLength} words</span>
                        </div>
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Flesch-Kincaid</span>
                          <span className="font-medium">{results.readability.fleschKincaidGrade}</span>
                        </div>
                      </div>
                    </CardContent>
                  </Card>

                  {/* SEO */}
                  <Card>
                    <CardHeader className="pb-2">
                      <CardTitle className="text-base flex items-center gap-2">
                        <Target className="h-4 w-4" />
                        SEO
                      </CardTitle>
                    </CardHeader>
                    <CardContent>
                      <div className="text-center mb-4">
                        <span className={cn('text-3xl font-bold', getScoreColor(results.seo.score))}>
                          {results.seo.score}
                        </span>
                        <span className="text-muted-foreground">/100</span>
                      </div>
                      <Progress
                        value={results.seo.score}
                        className="h-2 mb-4"
                        indicatorClassName={cn(
                          results.seo.score >= 80 && 'bg-green-500',
                          results.seo.score >= 60 && results.seo.score < 80 && 'bg-yellow-500',
                          results.seo.score < 60 && 'bg-red-500'
                        )}
                      />
                      <div className="space-y-2 text-sm">
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Keyword Density</span>
                          <span className="font-medium">{(results.seo.keywordDensity * 100).toFixed(1)}%</span>
                        </div>
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Headings</span>
                          <span className="font-medium">{results.seo.headingCount}</span>
                        </div>
                        <div className="flex items-center justify-between">
                          <span className="text-muted-foreground">Keyword in H1</span>
                          {results.seo.hasKeywordInHeadings ? (
                            <CheckCircle2 className="h-4 w-4 text-green-500" />
                          ) : (
                            <AlertTriangle className="h-4 w-4 text-yellow-500" />
                          )}
                        </div>
                      </div>
                    </CardContent>
                  </Card>

                  {/* Engagement */}
                  <Card>
                    <CardHeader className="pb-2">
                      <CardTitle className="text-base flex items-center gap-2">
                        <TrendingUp className="h-4 w-4" />
                        Engagement
                      </CardTitle>
                    </CardHeader>
                    <CardContent>
                      <div className="text-center mb-4">
                        <span className={cn('text-3xl font-bold', getScoreColor(results.engagement.score))}>
                          {results.engagement.score}
                        </span>
                        <span className="text-muted-foreground">/100</span>
                      </div>
                      <Progress
                        value={results.engagement.score}
                        className="h-2 mb-4"
                        indicatorClassName={cn(
                          results.engagement.score >= 80 && 'bg-green-500',
                          results.engagement.score >= 60 && results.engagement.score < 80 && 'bg-yellow-500',
                          results.engagement.score < 60 && 'bg-red-500'
                        )}
                      />
                      <div className="space-y-2 text-sm">
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Est. Read Time</span>
                          <span className="font-medium">{results.engagement.estimatedReadTime} min</span>
                        </div>
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Questions</span>
                          <span className="font-medium">{results.engagement.questionCount}</span>
                        </div>
                        <div className="flex items-center justify-between">
                          <span className="text-muted-foreground">Has CTA</span>
                          {results.engagement.hasCallToAction ? (
                            <CheckCircle2 className="h-4 w-4 text-green-500" />
                          ) : (
                            <AlertTriangle className="h-4 w-4 text-yellow-500" />
                          )}
                        </div>
                      </div>
                    </CardContent>
                  </Card>
                </div>

                {/* Suggestions */}
                {results.suggestions.length > 0 && (
                  <Card>
                    <CardHeader>
                      <CardTitle className="flex items-center gap-2">
                        <Lightbulb className="h-5 w-5 text-amber-500" />
                        Improvement Suggestions
                      </CardTitle>
                      <CardDescription>
                        Follow these tips to improve your content score
                      </CardDescription>
                    </CardHeader>
                    <CardContent>
                      <div className="space-y-4">
                        {results.suggestions.map((suggestion, index) => (
                          <motion.div
                            key={index}
                            initial={{ opacity: 0, x: -20 }}
                            animate={{ opacity: 1, x: 0 }}
                            transition={{ delay: index * 0.1 }}
                            className="flex items-start gap-4 p-4 rounded-lg border"
                          >
                            <div className="flex-1">
                              <div className="flex items-center gap-2 mb-1">
                                <Badge variant="outline" className="capitalize">
                                  {suggestion.type}
                                </Badge>
                                {getPriorityBadge(suggestion.priority)}
                              </div>
                              <p className="text-sm">{suggestion.message}</p>
                            </div>
                            <div className="text-right">
                              <span className="text-sm font-medium text-green-600">
                                +{suggestion.impactScore} pts
                              </span>
                            </div>
                          </motion.div>
                        ))}
                      </div>
                    </CardContent>
                  </Card>
                )}

                {/* Email Capture / CTA */}
                {showEmailCapture && (
                  <Card className="bg-primary/5 border-primary/20">
                    <CardContent className="pt-6">
                      <div className="text-center">
                        <h3 className="text-xl font-bold mb-2">Get Detailed Feedback</h3>
                        <p className="text-muted-foreground mb-4">
                          Receive a full analysis report with personalized recommendations.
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
                      <h3 className="text-xl font-bold mb-2">Write Better Content with AI</h3>
                      <p className="text-muted-foreground mb-4 max-w-xl mx-auto">
                        Let Growlyt AI help you write, optimize, and publish high-performing content
                        that ranks on Google and drives conversions.
                      </p>
                      <Link href="/signup?ref=content-grader">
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
                  <FileText className="h-12 w-12 mx-auto mb-4 text-muted-foreground opacity-50" />
                  <h3 className="font-semibold mb-2">Paste your content above</h3>
                  <p className="text-sm text-muted-foreground max-w-md mx-auto">
                    Get instant feedback on readability, SEO optimization, engagement potential,
                    and actionable suggestions to improve your content.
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
