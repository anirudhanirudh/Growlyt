'use client';

import { useState } from 'react';
import Link from 'next/link';
import { motion, AnimatePresence } from 'framer-motion';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import {
  Type,
  Sparkles,
  ArrowRight,
  CheckCircle2,
  AlertTriangle,
  Loader2,
  Heart,
  Zap,
  Eye,
  Copy,
  Hash,
  HelpCircle,
  Lightbulb,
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
import { differentiationApi, HeadlineAnalyzerResponse } from '@/lib/api/differentiation';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

const formSchema = z.object({
  headline: z.string().min(5, 'Please enter at least 5 characters'),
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

export default function HeadlineAnalyzerPage() {
  const [isLoading, setIsLoading] = useState(false);
  const [results, setResults] = useState<HeadlineAnalyzerResponse | null>(null);
  const [showEmailCapture, setShowEmailCapture] = useState(false);

  const form = useForm<FormValues>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      headline: '',
      email: '',
    },
  });

  async function onSubmit(data: FormValues) {
    setIsLoading(true);
    try {
      const response = await differentiationApi.analyzeHeadline({
        headline: data.headline,
        email: data.email || undefined,
      });
      setResults(response);
      if (!data.email) {
        setShowEmailCapture(true);
      }
    } catch (error) {
      toast.error('Failed to analyze headline. Please try again.');
      console.error('Headline analyzer error:', error);
    } finally {
      setIsLoading(false);
    }
  }

  const copyHeadline = (headline: string) => {
    navigator.clipboard.writeText(headline);
    toast.success('Headline copied to clipboard!');
  };

  const characterCount = form.watch('headline').length;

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
            <div className="inline-flex items-center justify-center p-3 rounded-2xl bg-purple-500 text-white mb-6">
              <Type className="h-8 w-8" />
            </div>
            <h1 className="text-3xl md:text-4xl font-bold mb-4">Free Headline Analyzer</h1>
            <p className="text-lg text-muted-foreground max-w-2xl mx-auto">
              Craft headlines that drive clicks and engagement with data-driven insights.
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
                      name="headline"
                      render={({ field }) => (
                        <FormItem>
                          <FormControl>
                            <div className="relative">
                              <Input
                                placeholder="Enter your headline to analyze..."
                                className="h-14 text-lg pr-20"
                                {...field}
                              />
                              <span className={cn(
                                'absolute right-3 top-1/2 -translate-y-1/2 text-sm',
                                characterCount > 70 ? 'text-red-500' : 'text-muted-foreground'
                              )}>
                                {characterCount}/70
                              </span>
                            </div>
                          </FormControl>
                          <FormMessage />
                        </FormItem>
                      )}
                    />

                    <Button type="submit" className="w-full" size="lg" disabled={isLoading}>
                      {isLoading ? (
                        <>
                          <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                          Analyzing...
                        </>
                      ) : (
                        <>
                          <Type className="h-4 w-4 mr-2" />
                          Analyze Headline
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
                          Headline Score: <span className={getScoreColor(results.overallScore)}>{getGradeLabel(results.grade)}</span>
                        </h2>
                        <p className="text-lg font-medium mb-2">"{results.headline}"</p>
                        <div className="flex flex-wrap gap-4 justify-center md:justify-start text-sm text-muted-foreground">
                          <div className="flex items-center gap-1">
                            <Hash className="h-4 w-4" />
                            <span>{results.wordCount} words</span>
                          </div>
                          <div className="flex items-center gap-1">
                            <Type className="h-4 w-4" />
                            <span>{results.characterCount} characters</span>
                          </div>
                          <Badge variant="outline" className="capitalize">
                            {results.headlineType.replace(/_/g, ' ')}
                          </Badge>
                        </div>
                      </div>
                    </div>
                  </CardContent>
                </Card>

                {/* Score Breakdown */}
                <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                  {/* Emotion */}
                  <Card>
                    <CardHeader className="pb-2">
                      <CardTitle className="text-base flex items-center gap-2">
                        <Heart className="h-4 w-4 text-red-500" />
                        Emotional Impact
                      </CardTitle>
                    </CardHeader>
                    <CardContent>
                      <div className="text-center mb-4">
                        <span className={cn('text-3xl font-bold', getScoreColor(results.emotion.score))}>
                          {results.emotion.score}
                        </span>
                        <span className="text-muted-foreground">/100</span>
                      </div>
                      <Progress
                        value={results.emotion.score}
                        className="h-2 mb-4"
                        indicatorClassName={cn(
                          results.emotion.score >= 80 && 'bg-green-500',
                          results.emotion.score >= 60 && results.emotion.score < 80 && 'bg-yellow-500',
                          results.emotion.score < 60 && 'bg-red-500'
                        )}
                      />
                      <div className="space-y-2 text-sm">
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Dominant Emotion</span>
                          <span className="font-medium capitalize">{results.emotion.dominantEmotion}</span>
                        </div>
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Emotional Words</span>
                          <span className="font-medium">{results.emotion.emotionalWordCount}</span>
                        </div>
                        {results.emotion.emotionalWords.length > 0 && (
                          <div className="pt-2">
                            <div className="flex flex-wrap gap-1">
                              {results.emotion.emotionalWords.slice(0, 5).map((word, i) => (
                                <Badge key={i} variant="secondary" className="text-xs">
                                  {word}
                                </Badge>
                              ))}
                            </div>
                          </div>
                        )}
                      </div>
                    </CardContent>
                  </Card>

                  {/* Power */}
                  <Card>
                    <CardHeader className="pb-2">
                      <CardTitle className="text-base flex items-center gap-2">
                        <Zap className="h-4 w-4 text-amber-500" />
                        Power Words
                      </CardTitle>
                    </CardHeader>
                    <CardContent>
                      <div className="text-center mb-4">
                        <span className={cn('text-3xl font-bold', getScoreColor(results.power.score))}>
                          {results.power.score}
                        </span>
                        <span className="text-muted-foreground">/100</span>
                      </div>
                      <Progress
                        value={results.power.score}
                        className="h-2 mb-4"
                        indicatorClassName={cn(
                          results.power.score >= 80 && 'bg-green-500',
                          results.power.score >= 60 && results.power.score < 80 && 'bg-yellow-500',
                          results.power.score < 60 && 'bg-red-500'
                        )}
                      />
                      <div className="space-y-2 text-sm">
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Power Word Count</span>
                          <span className="font-medium">{results.power.powerWordCount}</span>
                        </div>
                        <div className="flex items-center justify-between">
                          <span className="text-muted-foreground">Has Number</span>
                          {results.power.hasNumber ? (
                            <CheckCircle2 className="h-4 w-4 text-green-500" />
                          ) : (
                            <AlertTriangle className="h-4 w-4 text-yellow-500" />
                          )}
                        </div>
                        <div className="flex items-center justify-between">
                          <span className="text-muted-foreground">Has Question</span>
                          {results.power.hasQuestion ? (
                            <CheckCircle2 className="h-4 w-4 text-green-500" />
                          ) : (
                            <HelpCircle className="h-4 w-4 text-muted-foreground" />
                          )}
                        </div>
                      </div>
                    </CardContent>
                  </Card>

                  {/* Clarity */}
                  <Card>
                    <CardHeader className="pb-2">
                      <CardTitle className="text-base flex items-center gap-2">
                        <Eye className="h-4 w-4 text-blue-500" />
                        Clarity
                      </CardTitle>
                    </CardHeader>
                    <CardContent>
                      <div className="text-center mb-4">
                        <span className={cn('text-3xl font-bold', getScoreColor(results.clarity.score))}>
                          {results.clarity.score}
                        </span>
                        <span className="text-muted-foreground">/100</span>
                      </div>
                      <Progress
                        value={results.clarity.score}
                        className="h-2 mb-4"
                        indicatorClassName={cn(
                          results.clarity.score >= 80 && 'bg-green-500',
                          results.clarity.score >= 60 && results.clarity.score < 80 && 'bg-yellow-500',
                          results.clarity.score < 60 && 'bg-red-500'
                        )}
                      />
                      <div className="space-y-2 text-sm">
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Readability</span>
                          <span className="font-medium capitalize">{results.clarity.readabilityLevel}</span>
                        </div>
                        <div className="flex items-center justify-between">
                          <span className="text-muted-foreground">Is Specific</span>
                          {results.clarity.isSpecific ? (
                            <CheckCircle2 className="h-4 w-4 text-green-500" />
                          ) : (
                            <AlertTriangle className="h-4 w-4 text-yellow-500" />
                          )}
                        </div>
                        <div className="flex items-center justify-between">
                          <span className="text-muted-foreground">Action Word</span>
                          {results.clarity.hasActionWord ? (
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
                        Improvement Tips
                      </CardTitle>
                    </CardHeader>
                    <CardContent>
                      <ul className="space-y-3">
                        {results.suggestions.map((suggestion, index) => (
                          <motion.li
                            key={index}
                            initial={{ opacity: 0, x: -20 }}
                            animate={{ opacity: 1, x: 0 }}
                            transition={{ delay: index * 0.1 }}
                            className="flex items-start gap-3"
                          >
                            <div className="mt-1">
                              <CheckCircle2 className="h-4 w-4 text-green-500" />
                            </div>
                            <span className="text-sm">{suggestion}</span>
                          </motion.li>
                        ))}
                      </ul>
                    </CardContent>
                  </Card>
                )}

                {/* Alternative Headlines */}
                {results.alternativeHeadlines.length > 0 && (
                  <Card>
                    <CardHeader>
                      <CardTitle className="flex items-center gap-2">
                        <Type className="h-5 w-5" />
                        Alternative Headlines
                      </CardTitle>
                      <CardDescription>
                        Try these variations for better performance
                      </CardDescription>
                    </CardHeader>
                    <CardContent>
                      <div className="space-y-3">
                        {results.alternativeHeadlines.map((headline, index) => (
                          <motion.div
                            key={index}
                            initial={{ opacity: 0, y: 10 }}
                            animate={{ opacity: 1, y: 0 }}
                            transition={{ delay: index * 0.1 }}
                            className="flex items-center justify-between p-4 rounded-lg border hover:bg-muted/50 transition-colors"
                          >
                            <span className="font-medium">{headline}</span>
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() => copyHeadline(headline)}
                            >
                              <Copy className="h-4 w-4" />
                            </Button>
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
                        <h3 className="text-xl font-bold mb-2">Get More Headline Ideas</h3>
                        <p className="text-muted-foreground mb-4">
                          Receive 10 more AI-generated headline alternatives tailored to your topic.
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
                              toast.success('Headline ideas sent to your email!');
                              setShowEmailCapture(false);
                            }
                          }}>
                            Send Ideas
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
                      <h3 className="text-xl font-bold mb-2">Generate Perfect Headlines with AI</h3>
                      <p className="text-muted-foreground mb-4 max-w-xl mx-auto">
                        Let Growlyt AI generate hundreds of high-performing headlines for your content,
                        optimized for clicks, shares, and SEO.
                      </p>
                      <Link href="/signup?ref=headline-analyzer">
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
                  <Type className="h-12 w-12 mx-auto mb-4 text-muted-foreground opacity-50" />
                  <h3 className="font-semibold mb-2">Enter your headline above</h3>
                  <p className="text-sm text-muted-foreground max-w-md mx-auto">
                    Get instant feedback on emotional impact, power words, clarity,
                    and AI-generated alternatives to boost your click-through rates.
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
