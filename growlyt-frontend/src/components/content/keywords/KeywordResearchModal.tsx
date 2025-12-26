'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Checkbox } from '@/components/ui/checkbox';
import { Progress } from '@/components/ui/progress';
import { Badge } from '@/components/ui/badge';
import {
  Search,
  Plus,
  X,
  Loader2,
  Globe,
  MessageSquareText,
  Link2,
  Sparkles,
  CheckCircle2,
  AlertCircle,
} from 'lucide-react';
import { useStartKeywordResearch, useKeywordResearchStatus } from '@/hooks/useContent';
import type { KeywordResearchResult } from '@/types/content';

const researchSchema = z.object({
  seedKeywords: z.array(z.string()).min(1, 'Enter at least one seed keyword'),
  competitorUrls: z.array(z.string().url().optional()).optional(),
  includeQuestions: z.boolean().default(true),
  includeRelated: z.boolean().default(true),
  maxKeywords: z.number().min(10).max(500).default(100),
});

type ResearchFormData = z.infer<typeof researchSchema>;

interface KeywordResearchModalProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onComplete?: (result: KeywordResearchResult) => void;
}

export function KeywordResearchModal({
  open,
  onOpenChange,
  onComplete,
}: KeywordResearchModalProps) {
  const [step, setStep] = useState<'form' | 'researching' | 'complete'>('form');
  const [taskId, setTaskId] = useState<string | null>(null);
  const [seedInput, setSeedInput] = useState('');
  const [urlInput, setUrlInput] = useState('');
  const [seedKeywords, setSeedKeywords] = useState<string[]>([]);
  const [competitorUrls, setCompetitorUrls] = useState<string[]>([]);

  const startResearch = useStartKeywordResearch();
  const { data: researchStatus } = useKeywordResearchStatus(taskId, {
    refetchInterval: step === 'researching' ? 2000 : undefined,
  });

  const {
    register,
    handleSubmit,
    formState: { errors },
    watch,
    setValue,
  } = useForm<ResearchFormData>({
    resolver: zodResolver(researchSchema),
    defaultValues: {
      seedKeywords: [],
      competitorUrls: [],
      includeQuestions: true,
      includeRelated: true,
      maxKeywords: 100,
    },
  });

  const includeQuestions = watch('includeQuestions');
  const includeRelated = watch('includeRelated');

  const addSeedKeyword = () => {
    const keyword = seedInput.trim().toLowerCase();
    if (keyword && !seedKeywords.includes(keyword)) {
      const updated = [...seedKeywords, keyword];
      setSeedKeywords(updated);
      setValue('seedKeywords', updated);
      setSeedInput('');
    }
  };

  const removeSeedKeyword = (keyword: string) => {
    const updated = seedKeywords.filter((k) => k !== keyword);
    setSeedKeywords(updated);
    setValue('seedKeywords', updated);
  };

  const addCompetitorUrl = () => {
    try {
      const url = new URL(urlInput.trim());
      if (!competitorUrls.includes(url.href)) {
        const updated = [...competitorUrls, url.href];
        setCompetitorUrls(updated);
        setValue('competitorUrls', updated);
        setUrlInput('');
      }
    } catch {
      // Invalid URL, ignore
    }
  };

  const removeCompetitorUrl = (url: string) => {
    const updated = competitorUrls.filter((u) => u !== url);
    setCompetitorUrls(updated);
    setValue('competitorUrls', updated);
  };

  const onSubmit = async (data: ResearchFormData) => {
    try {
      const result = await startResearch.mutateAsync({
        seedKeywords: data.seedKeywords,
        competitorUrls: data.competitorUrls?.filter(Boolean) as string[],
        includeQuestions: data.includeQuestions,
        includeRelated: data.includeRelated,
        maxKeywords: data.maxKeywords,
      });
      setTaskId(result.taskId);
      setStep('researching');
    } catch (error) {
      console.error('Failed to start research:', error);
    }
  };

  // Handle research completion
  if (researchStatus?.status === 'COMPLETED' && step === 'researching') {
    setStep('complete');
    onComplete?.(researchStatus);
  }

  const handleClose = () => {
    setStep('form');
    setTaskId(null);
    setSeedKeywords([]);
    setCompetitorUrls([]);
    setSeedInput('');
    setUrlInput('');
    onOpenChange(false);
  };

  const progress = researchStatus?.status === 'IN_PROGRESS'
    ? Math.min(90, (researchStatus.totalKeywordsFound || 0) / 2)
    : researchStatus?.status === 'COMPLETED'
    ? 100
    : 10;

  return (
    <Dialog open={open} onOpenChange={handleClose}>
      <DialogContent className="sm:max-w-2xl">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary/10">
              <Sparkles className="h-4 w-4 text-primary" />
            </div>
            AI Keyword Research
          </DialogTitle>
          <DialogDescription>
            {step === 'form' && 'Enter seed keywords and competitor URLs to discover high-value keyword opportunities.'}
            {step === 'researching' && 'Analyzing search data and discovering keyword opportunities...'}
            {step === 'complete' && 'Research complete! Review your discovered keywords.'}
          </DialogDescription>
        </DialogHeader>

        <AnimatePresence mode="wait">
          {step === 'form' && (
            <motion.form
              key="form"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
              onSubmit={handleSubmit(onSubmit)}
              className="space-y-6"
            >
              {/* Seed Keywords */}
              <div className="space-y-3">
                <Label className="flex items-center gap-2">
                  <Search className="h-4 w-4 text-muted-foreground" />
                  Seed Keywords
                </Label>
                <div className="flex gap-2">
                  <Input
                    value={seedInput}
                    onChange={(e) => setSeedInput(e.target.value)}
                    onKeyDown={(e) => {
                      if (e.key === 'Enter') {
                        e.preventDefault();
                        addSeedKeyword();
                      }
                    }}
                    placeholder="Enter a keyword and press Enter"
                    className="flex-1"
                  />
                  <Button type="button" variant="outline" onClick={addSeedKeyword}>
                    <Plus className="h-4 w-4" />
                  </Button>
                </div>
                {seedKeywords.length > 0 && (
                  <div className="flex flex-wrap gap-2">
                    {seedKeywords.map((keyword) => (
                      <Badge key={keyword} variant="secondary" className="gap-1">
                        {keyword}
                        <button
                          type="button"
                          onClick={() => removeSeedKeyword(keyword)}
                          className="ml-1 hover:text-destructive"
                        >
                          <X className="h-3 w-3" />
                        </button>
                      </Badge>
                    ))}
                  </div>
                )}
                {errors.seedKeywords && (
                  <p className="text-sm text-destructive">{errors.seedKeywords.message}</p>
                )}
              </div>

              {/* Competitor URLs */}
              <div className="space-y-3">
                <Label className="flex items-center gap-2">
                  <Link2 className="h-4 w-4 text-muted-foreground" />
                  Competitor URLs (Optional)
                </Label>
                <div className="flex gap-2">
                  <Input
                    value={urlInput}
                    onChange={(e) => setUrlInput(e.target.value)}
                    onKeyDown={(e) => {
                      if (e.key === 'Enter') {
                        e.preventDefault();
                        addCompetitorUrl();
                      }
                    }}
                    placeholder="https://competitor.com"
                    className="flex-1"
                  />
                  <Button type="button" variant="outline" onClick={addCompetitorUrl}>
                    <Plus className="h-4 w-4" />
                  </Button>
                </div>
                {competitorUrls.length > 0 && (
                  <div className="flex flex-wrap gap-2">
                    {competitorUrls.map((url) => (
                      <Badge key={url} variant="outline" className="gap-1 max-w-xs truncate">
                        <Globe className="h-3 w-3 flex-shrink-0" />
                        <span className="truncate">{new URL(url).hostname}</span>
                        <button
                          type="button"
                          onClick={() => removeCompetitorUrl(url)}
                          className="ml-1 hover:text-destructive flex-shrink-0"
                        >
                          <X className="h-3 w-3" />
                        </button>
                      </Badge>
                    ))}
                  </div>
                )}
              </div>

              {/* Options */}
              <div className="space-y-4 rounded-lg border p-4">
                <Label className="text-base font-medium">Research Options</Label>
                <div className="grid gap-4 sm:grid-cols-2">
                  <div className="flex items-center gap-3">
                    <Checkbox
                      id="includeQuestions"
                      checked={includeQuestions}
                      onCheckedChange={(checked) => setValue('includeQuestions', !!checked)}
                    />
                    <Label htmlFor="includeQuestions" className="flex items-center gap-2 font-normal cursor-pointer">
                      <MessageSquareText className="h-4 w-4 text-muted-foreground" />
                      Include Questions
                    </Label>
                  </div>
                  <div className="flex items-center gap-3">
                    <Checkbox
                      id="includeRelated"
                      checked={includeRelated}
                      onCheckedChange={(checked) => setValue('includeRelated', !!checked)}
                    />
                    <Label htmlFor="includeRelated" className="flex items-center gap-2 font-normal cursor-pointer">
                      <Search className="h-4 w-4 text-muted-foreground" />
                      Include Related Terms
                    </Label>
                  </div>
                </div>
                <div className="space-y-2">
                  <Label htmlFor="maxKeywords">Max Keywords: {watch('maxKeywords')}</Label>
                  <Input
                    id="maxKeywords"
                    type="range"
                    min={10}
                    max={500}
                    step={10}
                    {...register('maxKeywords', { valueAsNumber: true })}
                    className="w-full"
                  />
                  <div className="flex justify-between text-xs text-muted-foreground">
                    <span>10</span>
                    <span>500</span>
                  </div>
                </div>
              </div>

              <div className="flex justify-end gap-3">
                <Button type="button" variant="outline" onClick={handleClose}>
                  Cancel
                </Button>
                <Button type="submit" disabled={seedKeywords.length === 0 || startResearch.isPending}>
                  {startResearch.isPending ? (
                    <>
                      <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                      Starting...
                    </>
                  ) : (
                    <>
                      <Sparkles className="mr-2 h-4 w-4" />
                      Start Research
                    </>
                  )}
                </Button>
              </div>
            </motion.form>
          )}

          {step === 'researching' && (
            <motion.div
              key="researching"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
              className="py-8 space-y-6"
            >
              <div className="flex flex-col items-center text-center">
                <motion.div
                  animate={{ rotate: 360 }}
                  transition={{ duration: 2, repeat: Infinity, ease: 'linear' }}
                  className="mb-4"
                >
                  <div className="flex h-16 w-16 items-center justify-center rounded-full bg-primary/10">
                    <Search className="h-8 w-8 text-primary" />
                  </div>
                </motion.div>
                <h3 className="text-lg font-semibold mb-2">Researching Keywords</h3>
                <p className="text-muted-foreground">
                  {researchStatus?.message || 'Analyzing search data and competition...'}
                </p>
              </div>

              <div className="space-y-2">
                <div className="flex justify-between text-sm">
                  <span>Progress</span>
                  <span>{Math.round(progress)}%</span>
                </div>
                <Progress value={progress} className="h-2" />
              </div>

              {researchStatus && (
                <div className="grid grid-cols-3 gap-4 text-center">
                  <div className="rounded-lg border p-4">
                    <div className="text-2xl font-bold text-primary">
                      {researchStatus.totalKeywordsFound || 0}
                    </div>
                    <div className="text-xs text-muted-foreground">Keywords Found</div>
                  </div>
                  <div className="rounded-lg border p-4">
                    <div className="text-2xl font-bold text-emerald-600">
                      {researchStatus.quickWins?.length || 0}
                    </div>
                    <div className="text-xs text-muted-foreground">Quick Wins</div>
                  </div>
                  <div className="rounded-lg border p-4">
                    <div className="text-2xl font-bold text-purple-600">
                      {researchStatus.clusters?.length || 0}
                    </div>
                    <div className="text-xs text-muted-foreground">Clusters</div>
                  </div>
                </div>
              )}
            </motion.div>
          )}

          {step === 'complete' && researchStatus && (
            <motion.div
              key="complete"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
              className="py-6 space-y-6"
            >
              <div className="flex flex-col items-center text-center">
                <div className="mb-4 flex h-16 w-16 items-center justify-center rounded-full bg-emerald-100">
                  <CheckCircle2 className="h-8 w-8 text-emerald-600" />
                </div>
                <h3 className="text-lg font-semibold mb-2">Research Complete!</h3>
                <p className="text-muted-foreground">
                  Discovered {researchStatus.totalKeywordsFound} keywords in{' '}
                  {(researchStatus.processingTimeMs || 0) / 1000}s
                </p>
              </div>

              <div className="grid grid-cols-3 gap-4 text-center">
                <div className="rounded-lg border p-4 bg-primary/5">
                  <div className="text-2xl font-bold text-primary">
                    {researchStatus.totalKeywordsFound}
                  </div>
                  <div className="text-xs text-muted-foreground">Total Keywords</div>
                </div>
                <div className="rounded-lg border p-4 bg-emerald-50">
                  <div className="text-2xl font-bold text-emerald-600">
                    {researchStatus.quickWins?.length || 0}
                  </div>
                  <div className="text-xs text-muted-foreground">Quick Wins</div>
                </div>
                <div className="rounded-lg border p-4 bg-purple-50">
                  <div className="text-2xl font-bold text-purple-600">
                    {researchStatus.clusters?.length || 0}
                  </div>
                  <div className="text-xs text-muted-foreground">Clusters</div>
                </div>
              </div>

              {researchStatus.contentGaps && researchStatus.contentGaps.length > 0 && (
                <div className="rounded-lg border p-4">
                  <h4 className="font-medium mb-2 flex items-center gap-2">
                    <AlertCircle className="h-4 w-4 text-amber-500" />
                    Content Gaps Identified
                  </h4>
                  <ul className="space-y-1 text-sm text-muted-foreground">
                    {researchStatus.contentGaps.slice(0, 3).map((gap, i) => (
                      <li key={i}>{gap.topic}: {gap.reason}</li>
                    ))}
                  </ul>
                </div>
              )}

              <div className="flex justify-end gap-3">
                <Button variant="outline" onClick={handleClose}>
                  Close
                </Button>
                <Button onClick={handleClose}>
                  View Keywords
                </Button>
              </div>
            </motion.div>
          )}
        </AnimatePresence>
      </DialogContent>
    </Dialog>
  );
}
