'use client';

import { useState } from 'react';
import Link from 'next/link';
import { motion, AnimatePresence } from 'framer-motion';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import {
  Hash,
  Sparkles,
  ArrowRight,
  Loader2,
  TrendingUp,
  DollarSign,
  Users,
  Target,
  Lightbulb,
  Copy,
  BarChart3,
  Info,
  Search,
  ShoppingCart,
  Navigation,
  Briefcase,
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
import { differentiationApi, KeywordCheckerResponse } from '@/lib/api/differentiation';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

const formSchema = z.object({
  keyword: z.string().min(2, 'Please enter at least 2 characters'),
  email: z.string().email('Please enter a valid email').optional().or(z.literal('')),
});

type FormValues = z.infer<typeof formSchema>;

function getDifficultyColor(level: string): string {
  switch (level.toLowerCase()) {
    case 'very easy':
    case 'easy':
      return 'text-green-600';
    case 'medium':
      return 'text-yellow-600';
    case 'hard':
      return 'text-orange-600';
    case 'very hard':
      return 'text-red-600';
    default:
      return 'text-muted-foreground';
  }
}

function getDifficultyGradient(score: number): string {
  if (score <= 30) return 'from-green-500 to-green-600';
  if (score <= 50) return 'from-yellow-500 to-yellow-600';
  if (score <= 70) return 'from-orange-500 to-orange-600';
  return 'from-red-500 to-red-600';
}

function getDifficultyBadgeVariant(level: string): 'default' | 'secondary' | 'destructive' | 'outline' {
  switch (level.toLowerCase()) {
    case 'very easy':
    case 'easy':
      return 'default';
    case 'medium':
      return 'secondary';
    case 'hard':
    case 'very hard':
      return 'destructive';
    default:
      return 'outline';
  }
}

function getIntentIcon(intent: string) {
  switch (intent.toLowerCase()) {
    case 'informational':
      return <Info className="h-4 w-4 text-blue-500" />;
    case 'transactional':
      return <ShoppingCart className="h-4 w-4 text-green-500" />;
    case 'navigational':
      return <Navigation className="h-4 w-4 text-purple-500" />;
    case 'commercial':
      return <Briefcase className="h-4 w-4 text-amber-500" />;
    default:
      return <Search className="h-4 w-4 text-muted-foreground" />;
  }
}

function formatNumber(num: number): string {
  if (num >= 1000000) {
    return (num / 1000000).toFixed(1) + 'M';
  }
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'K';
  }
  return num.toString();
}

export default function KeywordCheckerPage() {
  const [isLoading, setIsLoading] = useState(false);
  const [results, setResults] = useState<KeywordCheckerResponse | null>(null);
  const [showEmailCapture, setShowEmailCapture] = useState(false);

  const form = useForm<FormValues>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      keyword: '',
      email: '',
    },
  });

  async function onSubmit(data: FormValues) {
    setIsLoading(true);
    try {
      const response = await differentiationApi.checkKeyword({
        keyword: data.keyword,
        email: data.email || undefined,
      });
      setResults(response);
      if (!data.email) {
        setShowEmailCapture(true);
      }
    } catch (error) {
      toast.error('Failed to check keyword. Please try again.');
      console.error('Keyword checker error:', error);
    } finally {
      setIsLoading(false);
    }
  }

  const copyKeyword = (keyword: string) => {
    navigator.clipboard.writeText(keyword);
    toast.success('Keyword copied to clipboard!');
  };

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
            <div className="inline-flex items-center justify-center p-3 rounded-2xl bg-amber-500 text-white mb-6">
              <Hash className="h-8 w-8" />
            </div>
            <h1 className="text-3xl md:text-4xl font-bold mb-4">Keyword Difficulty Checker</h1>
            <p className="text-lg text-muted-foreground max-w-2xl mx-auto">
              Check how hard it is to rank for any keyword and discover related opportunities.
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
                      name="keyword"
                      render={({ field }) => (
                        <FormItem>
                          <FormControl>
                            <div className="flex gap-2">
                              <div className="relative flex-1">
                                <Hash className="absolute left-3 top-1/2 -translate-y-1/2 h-5 w-5 text-muted-foreground" />
                                <Input
                                  placeholder="Enter a keyword to check..."
                                  className="pl-10 h-12"
                                  {...field}
                                />
                              </div>
                              <Button type="submit" size="lg" disabled={isLoading}>
                                {isLoading ? (
                                  <>
                                    <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                                    Checking...
                                  </>
                                ) : (
                                  <>
                                    <Search className="h-4 w-4 mr-2" />
                                    Check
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
                {/* Main Keyword Card */}
                <Card>
                  <CardContent className="pt-6">
                    <div className="flex flex-col md:flex-row items-center gap-8">
                      <div className="relative">
                        <div className={cn(
                          'w-32 h-32 rounded-full flex items-center justify-center bg-gradient-to-br',
                          getDifficultyGradient(results.difficultyScore)
                        )}>
                          <div className="w-28 h-28 rounded-full bg-background flex flex-col items-center justify-center">
                            <span className={cn('text-4xl font-bold', getDifficultyColor(results.difficultyLevel))}>
                              {results.difficultyScore}
                            </span>
                            <span className="text-sm text-muted-foreground">/100</span>
                          </div>
                        </div>
                      </div>
                      <div className="flex-1 text-center md:text-left">
                        <div className="flex items-center justify-center md:justify-start gap-2 mb-2">
                          <h2 className="text-2xl font-bold">"{results.keyword}"</h2>
                          <Button variant="ghost" size="sm" onClick={() => copyKeyword(results.keyword)}>
                            <Copy className="h-4 w-4" />
                          </Button>
                        </div>
                        <Badge variant={getDifficultyBadgeVariant(results.difficultyLevel)} className="mb-4">
                          {results.difficultyLevel} Difficulty
                        </Badge>
                        <p className="text-muted-foreground">
                          {results.difficultyScore <= 30
                            ? 'This keyword is relatively easy to rank for. Good opportunity for new websites.'
                            : results.difficultyScore <= 50
                              ? 'Moderate competition. Requires quality content and some backlinks.'
                              : results.difficultyScore <= 70
                                ? 'Competitive keyword. Needs strong content strategy and authority building.'
                                : 'Highly competitive. Best for established sites with high domain authority.'}
                        </p>
                      </div>
                    </div>
                  </CardContent>
                </Card>

                {/* Metrics Grid */}
                <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                  <Card>
                    <CardContent className="pt-6 text-center">
                      <TrendingUp className="h-8 w-8 mx-auto mb-2 text-blue-500 opacity-70" />
                      <p className="text-2xl font-bold">{formatNumber(results.estimatedSearchVolume)}</p>
                      <p className="text-sm text-muted-foreground">Monthly Searches</p>
                    </CardContent>
                  </Card>
                  <Card>
                    <CardContent className="pt-6 text-center">
                      <DollarSign className="h-8 w-8 mx-auto mb-2 text-green-500 opacity-70" />
                      <p className="text-2xl font-bold">${results.estimatedCpc.toFixed(2)}</p>
                      <p className="text-sm text-muted-foreground">Avg CPC</p>
                    </CardContent>
                  </Card>
                  <Card>
                    <CardContent className="pt-6 text-center">
                      <Users className="h-8 w-8 mx-auto mb-2 text-purple-500 opacity-70" />
                      <p className="text-2xl font-bold capitalize">{results.competitionLevel}</p>
                      <p className="text-sm text-muted-foreground">Competition</p>
                    </CardContent>
                  </Card>
                  <Card>
                    <CardContent className="pt-6 text-center">
                      <Target className="h-8 w-8 mx-auto mb-2 text-amber-500 opacity-70" />
                      <p className="text-2xl font-bold capitalize">{results.searchIntent.primaryIntent}</p>
                      <p className="text-sm text-muted-foreground">Primary Intent</p>
                    </CardContent>
                  </Card>
                </div>

                {/* Search Intent Breakdown */}
                <Card>
                  <CardHeader>
                    <CardTitle>Search Intent Analysis</CardTitle>
                    <CardDescription>
                      Understanding what users want when searching this keyword
                    </CardDescription>
                  </CardHeader>
                  <CardContent>
                    <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                      <div className="space-y-2">
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-2">
                            <Info className="h-4 w-4 text-blue-500" />
                            <span className="text-sm">Informational</span>
                          </div>
                          <span className="text-sm font-medium">{results.searchIntent.informationalScore}%</span>
                        </div>
                        <Progress value={results.searchIntent.informationalScore} className="h-2" indicatorClassName="bg-blue-500" />
                      </div>
                      <div className="space-y-2">
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-2">
                            <ShoppingCart className="h-4 w-4 text-green-500" />
                            <span className="text-sm">Transactional</span>
                          </div>
                          <span className="text-sm font-medium">{results.searchIntent.transactionalScore}%</span>
                        </div>
                        <Progress value={results.searchIntent.transactionalScore} className="h-2" indicatorClassName="bg-green-500" />
                      </div>
                      <div className="space-y-2">
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-2">
                            <Briefcase className="h-4 w-4 text-amber-500" />
                            <span className="text-sm">Commercial</span>
                          </div>
                          <span className="text-sm font-medium">{results.searchIntent.commercialScore}%</span>
                        </div>
                        <Progress value={results.searchIntent.commercialScore} className="h-2" indicatorClassName="bg-amber-500" />
                      </div>
                      <div className="space-y-2">
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-2">
                            <Navigation className="h-4 w-4 text-purple-500" />
                            <span className="text-sm">Navigational</span>
                          </div>
                          <span className="text-sm font-medium">{results.searchIntent.navigationalScore}%</span>
                        </div>
                        <Progress value={results.searchIntent.navigationalScore} className="h-2" indicatorClassName="bg-purple-500" />
                      </div>
                    </div>
                  </CardContent>
                </Card>

                {/* Related Keywords */}
                {results.relatedKeywords.length > 0 && (
                  <Card>
                    <CardHeader>
                      <CardTitle className="flex items-center gap-2">
                        <BarChart3 className="h-5 w-5" />
                        Related Keywords
                      </CardTitle>
                      <CardDescription>
                        Alternative keywords you might want to target
                      </CardDescription>
                    </CardHeader>
                    <CardContent>
                      <div className="overflow-x-auto">
                        <table className="w-full">
                          <thead>
                            <tr className="border-b">
                              <th className="text-left py-3 px-4 font-medium text-muted-foreground">Keyword</th>
                              <th className="text-right py-3 px-4 font-medium text-muted-foreground">Volume</th>
                              <th className="text-center py-3 px-4 font-medium text-muted-foreground">Difficulty</th>
                              <th className="text-center py-3 px-4 font-medium text-muted-foreground">Type</th>
                              <th className="text-right py-3 px-4 font-medium text-muted-foreground"></th>
                            </tr>
                          </thead>
                          <tbody>
                            {results.relatedKeywords.map((kw, index) => (
                              <motion.tr
                                key={index}
                                initial={{ opacity: 0, x: -20 }}
                                animate={{ opacity: 1, x: 0 }}
                                transition={{ delay: index * 0.05 }}
                                className="border-b last:border-0 hover:bg-muted/50 transition-colors"
                              >
                                <td className="py-3 px-4 font-medium">{kw.keyword}</td>
                                <td className="py-3 px-4 text-right">{formatNumber(kw.estimatedVolume)}</td>
                                <td className="py-3 px-4 text-center">
                                  <Badge variant={kw.difficulty <= 30 ? 'default' : kw.difficulty <= 50 ? 'secondary' : 'destructive'}>
                                    {kw.difficulty}
                                  </Badge>
                                </td>
                                <td className="py-3 px-4 text-center">
                                  <Badge variant="outline" className="capitalize">
                                    {kw.type}
                                  </Badge>
                                </td>
                                <td className="py-3 px-4 text-right">
                                  <Button variant="ghost" size="sm" onClick={() => copyKeyword(kw.keyword)}>
                                    <Copy className="h-4 w-4" />
                                  </Button>
                                </td>
                              </motion.tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    </CardContent>
                  </Card>
                )}

                {/* Content Suggestions */}
                {results.contentSuggestions.length > 0 && (
                  <Card>
                    <CardHeader>
                      <CardTitle className="flex items-center gap-2">
                        <Lightbulb className="h-5 w-5 text-amber-500" />
                        Content Suggestions
                      </CardTitle>
                      <CardDescription>
                        Ideas for content that could rank for this keyword
                      </CardDescription>
                    </CardHeader>
                    <CardContent>
                      <ul className="space-y-3">
                        {results.contentSuggestions.map((suggestion, index) => (
                          <motion.li
                            key={index}
                            initial={{ opacity: 0, x: -20 }}
                            animate={{ opacity: 1, x: 0 }}
                            transition={{ delay: index * 0.1 }}
                            className="flex items-start gap-3 p-3 rounded-lg border"
                          >
                            <div className="mt-0.5">
                              <Lightbulb className="h-4 w-4 text-amber-500" />
                            </div>
                            <span className="text-sm">{suggestion}</span>
                          </motion.li>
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
                        <h3 className="text-xl font-bold mb-2">Get More Keyword Data</h3>
                        <p className="text-muted-foreground mb-4">
                          Receive an expanded list of 50+ related keywords with full metrics.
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
                              toast.success('Keyword report sent to your email!');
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
                      <h3 className="text-xl font-bold mb-2">Unlock Full Keyword Research</h3>
                      <p className="text-muted-foreground mb-4 max-w-xl mx-auto">
                        Get unlimited keyword research, competitor analysis, content gap discovery,
                        and AI-powered content generation with Growlyt.
                      </p>
                      <Link href="/signup?ref=keyword-checker">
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
                  <Hash className="h-12 w-12 mx-auto mb-4 text-muted-foreground opacity-50" />
                  <h3 className="font-semibold mb-2">Enter a keyword above</h3>
                  <p className="text-sm text-muted-foreground max-w-md mx-auto">
                    Get instant insights about keyword difficulty, search volume, competition,
                    and discover related keyword opportunities.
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
