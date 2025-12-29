'use client';

import { useState, useEffect } from 'react';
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
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Checkbox } from '@/components/ui/checkbox';
import { Progress } from '@/components/ui/progress';
import { Badge } from '@/components/ui/badge';
import { Slider } from '@/components/ui/slider';
import {
  Wand2,
  Sparkles,
  Loader2,
  CheckCircle2,
  FileText,
  Image,
  MessageSquare,
  Link2,
  BookOpen,
  Lightbulb,
  AlertCircle,
} from 'lucide-react';
import { useBriefs, useGenerateArticle, useGenerationStatus } from '@/hooks/useContent';
import { useContentStore } from '@/stores/contentStore';
import type { ContentBrief, GenerationTask } from '@/types/content';

const generateSchema = z.object({
  briefId: z.string().optional(),
  targetKeywordId: z.string().optional(),
  contentType: z.enum(['BLOG_POST', 'GUIDE', 'LISTICLE', 'HOW_TO', 'COMPARISON', 'CASE_STUDY', 'FAQ']).default('BLOG_POST'),
  tone: z.enum(['professional', 'casual', 'technical', 'conversational', 'authoritative']).default('professional'),
  targetWordCount: z.number().min(500).max(5000).default(1500),
  includeImages: z.boolean().default(true),
  imageStyle: z.enum(['STOCK', 'AI_GENERATED', 'ILLUSTRATIONS']).default('AI_GENERATED'),
  includeFaq: z.boolean().default(true),
  faqCount: z.number().min(3).max(10).default(5),
  includeStats: z.boolean().default(true),
  citeSources: z.boolean().default(true),
  internalLinkingEnabled: z.boolean().default(true),
});

type GenerateFormData = z.infer<typeof generateSchema>;

interface GenerateArticleModalProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  preselectedBriefId?: string;
  onComplete?: (taskId: string) => void;
}

const toneOptions = [
  { value: 'professional', label: 'Professional', description: 'Formal and business-appropriate' },
  { value: 'casual', label: 'Casual', description: 'Friendly and approachable' },
  { value: 'technical', label: 'Technical', description: 'Detailed and precise' },
  { value: 'conversational', label: 'Conversational', description: 'Like talking to a friend' },
  { value: 'authoritative', label: 'Authoritative', description: 'Expert and confident' },
];

export function GenerateArticleModal({
  open,
  onOpenChange,
  preselectedBriefId,
  onComplete,
}: GenerateArticleModalProps) {
  const [step, setStep] = useState<'form' | 'generating' | 'complete'>('form');

  const { data: briefsData, isLoading: briefsLoading } = useBriefs({ status: 'APPROVED' });
  const generateArticle = useGenerateArticle();
  const { generationTaskId, isGenerating, generationProgress, generationStep } = useContentStore((s) => ({
    generationTaskId: s.generationTaskId,
    isGenerating: s.isGenerating,
    generationProgress: s.generationProgress,
    generationStep: s.generationStep,
  }));

  const { data: generationStatus } = useGenerationStatus(generationTaskId);

  const briefs = briefsData?.content || [];

  const {
    register,
    handleSubmit,
    watch,
    setValue,
    formState: { errors },
  } = useForm<GenerateFormData>({
    resolver: zodResolver(generateSchema),
    defaultValues: {
      briefId: preselectedBriefId || '',
      contentType: 'BLOG_POST',
      tone: 'professional',
      targetWordCount: 1500,
      includeImages: true,
      imageStyle: 'AI_GENERATED',
      includeFaq: true,
      faqCount: 5,
      includeStats: true,
      citeSources: true,
      internalLinkingEnabled: true,
    },
  });

  const selectedBriefId = watch('briefId');
  const selectedBrief = briefs.find((b) => b.id === selectedBriefId);
  const includeImages = watch('includeImages');
  const includeFaq = watch('includeFaq');

  // Track generation progress
  useEffect(() => {
    if (isGenerating && !step.includes('generating')) {
      setStep('generating');
    }
    if (generationStatus?.status === 'COMPLETED' && step === 'generating') {
      setStep('complete');
      onComplete?.(generationTaskId || '');
    }
  }, [isGenerating, generationStatus, step, generationTaskId, onComplete]);

  const onSubmit = async (data: GenerateFormData) => {
    try {
      await generateArticle.mutateAsync({
        briefId: data.briefId || undefined,
        contentType: data.contentType,
        options: {
          tone: data.tone,
          targetWordCount: data.targetWordCount,
          includeImages: data.includeImages,
          imageStyle: data.imageStyle,
          includeFaq: data.includeFaq,
          faqCount: data.faqCount,
          includeStats: data.includeStats,
          citeSources: data.citeSources,
          internalLinkingEnabled: data.internalLinkingEnabled,
        },
      });
      setStep('generating');
    } catch (error) {
      console.error('Failed to start generation:', error);
    }
  };

  const handleClose = () => {
    if (step !== 'generating') {
      setStep('form');
      onOpenChange(false);
    }
  };

  const progress = generationProgress || (generationStatus?.progress || 0);

  return (
    <Dialog open={open} onOpenChange={handleClose}>
      <DialogContent className="sm:max-w-2xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-gradient-to-br from-purple-500 to-indigo-500">
              <Wand2 className="h-4 w-4 text-white" />
            </div>
            {step === 'form' && 'Generate Article with AI'}
            {step === 'generating' && 'Creating Your Article'}
            {step === 'complete' && 'Article Generated!'}
          </DialogTitle>
          <DialogDescription>
            {step === 'form' && 'Configure your AI article generation settings.'}
            {step === 'generating' && 'AI is writing your article...'}
            {step === 'complete' && 'Your article is ready for review.'}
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
              {/* Brief Selection */}
              <div className="space-y-3">
                <Label className="flex items-center gap-2">
                  <FileText className="h-4 w-4 text-muted-foreground" />
                  Content Brief (Optional)
                </Label>
                <Select value={selectedBriefId || 'no-brief'} onValueChange={(v) => setValue('briefId', v === 'no-brief' ? '' : v)}>
                  <SelectTrigger>
                    <SelectValue placeholder="Select a brief or generate from scratch" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="no-brief">Generate without brief</SelectItem>
                    {briefs.map((brief) => (
                      <SelectItem key={brief.id} value={brief.id}>
                        {brief.title}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
                {selectedBrief && (
                  <div className="rounded-lg border bg-muted/30 p-3 text-sm">
                    <p className="font-medium">{selectedBrief.title}</p>
                    <p className="text-muted-foreground mt-1">
                      {selectedBrief.targetWordCount} words target | {selectedBrief.outline?.sections?.length || 0} sections
                    </p>
                  </div>
                )}
              </div>

              {/* Tone Selection */}
              <div className="space-y-3">
                <Label className="flex items-center gap-2">
                  <BookOpen className="h-4 w-4 text-muted-foreground" />
                  Writing Tone
                </Label>
                <Select value={watch('tone')} onValueChange={(v) => setValue('tone', v as GenerateFormData['tone'])}>
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    {toneOptions.map((tone) => (
                      <SelectItem key={tone.value} value={tone.value}>
                        <div>
                          <p className="font-medium">{tone.label}</p>
                          <p className="text-xs text-muted-foreground">{tone.description}</p>
                        </div>
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              {/* Word Count */}
              <div className="space-y-3">
                <Label className="flex items-center justify-between">
                  <span className="flex items-center gap-2">
                    <FileText className="h-4 w-4 text-muted-foreground" />
                    Target Word Count
                  </span>
                  <span className="font-semibold">{watch('targetWordCount').toLocaleString()} words</span>
                </Label>
                <Slider
                  value={[watch('targetWordCount')]}
                  onValueChange={([value]) => setValue('targetWordCount', value)}
                  min={500}
                  max={5000}
                  step={100}
                  className="py-2"
                />
                <div className="flex justify-between text-xs text-muted-foreground">
                  <span>500 (Short)</span>
                  <span>2500 (Medium)</span>
                  <span>5000 (Long)</span>
                </div>
              </div>

              {/* Content Options */}
              <div className="space-y-4 rounded-lg border p-4">
                <Label className="text-base font-medium">Content Enhancements</Label>

                <div className="grid gap-4 sm:grid-cols-2">
                  {/* Images */}
                  <div className="space-y-3">
                    <div className="flex items-center gap-3">
                      <Checkbox
                        id="includeImages"
                        checked={includeImages}
                        onCheckedChange={(checked) => setValue('includeImages', !!checked)}
                      />
                      <Label htmlFor="includeImages" className="flex items-center gap-2 font-normal cursor-pointer">
                        <Image className="h-4 w-4 text-muted-foreground" />
                        Include Images
                      </Label>
                    </div>
                    {includeImages && (
                      <Select value={watch('imageStyle')} onValueChange={(v) => setValue('imageStyle', v as GenerateFormData['imageStyle'])}>
                        <SelectTrigger className="ml-7">
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="STOCK">Stock Photos</SelectItem>
                          <SelectItem value="AI_GENERATED">AI Generated</SelectItem>
                          <SelectItem value="ILLUSTRATIONS">Illustrations</SelectItem>
                        </SelectContent>
                      </Select>
                    )}
                  </div>

                  {/* FAQ */}
                  <div className="space-y-3">
                    <div className="flex items-center gap-3">
                      <Checkbox
                        id="includeFaq"
                        checked={includeFaq}
                        onCheckedChange={(checked) => setValue('includeFaq', !!checked)}
                      />
                      <Label htmlFor="includeFaq" className="flex items-center gap-2 font-normal cursor-pointer">
                        <MessageSquare className="h-4 w-4 text-muted-foreground" />
                        Include FAQ Section
                      </Label>
                    </div>
                    {includeFaq && (
                      <div className="ml-7 flex items-center gap-2">
                        <Input
                          type="number"
                          min={3}
                          max={10}
                          value={watch('faqCount')}
                          onChange={(e) => setValue('faqCount', parseInt(e.target.value) || 5)}
                          className="w-16"
                        />
                        <span className="text-sm text-muted-foreground">questions</span>
                      </div>
                    )}
                  </div>

                  {/* Stats */}
                  <div className="flex items-center gap-3">
                    <Checkbox
                      id="includeStats"
                      checked={watch('includeStats')}
                      onCheckedChange={(checked) => setValue('includeStats', !!checked)}
                    />
                    <Label htmlFor="includeStats" className="flex items-center gap-2 font-normal cursor-pointer">
                      <Lightbulb className="h-4 w-4 text-muted-foreground" />
                      Include Statistics
                    </Label>
                  </div>

                  {/* Sources */}
                  <div className="flex items-center gap-3">
                    <Checkbox
                      id="citeSources"
                      checked={watch('citeSources')}
                      onCheckedChange={(checked) => setValue('citeSources', !!checked)}
                    />
                    <Label htmlFor="citeSources" className="flex items-center gap-2 font-normal cursor-pointer">
                      <Link2 className="h-4 w-4 text-muted-foreground" />
                      Cite Sources
                    </Label>
                  </div>
                </div>
              </div>

              <div className="flex justify-end gap-3">
                <Button type="button" variant="outline" onClick={handleClose}>
                  Cancel
                </Button>
                <Button type="submit" disabled={generateArticle.isPending} className="gap-2 bg-gradient-to-r from-purple-500 to-indigo-500 hover:from-purple-600 hover:to-indigo-600">
                  {generateArticle.isPending ? (
                    <>
                      <Loader2 className="h-4 w-4 animate-spin" />
                      Starting...
                    </>
                  ) : (
                    <>
                      <Sparkles className="h-4 w-4" />
                      Generate Article
                    </>
                  )}
                </Button>
              </div>
            </motion.form>
          )}

          {step === 'generating' && (
            <motion.div
              key="generating"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
              className="py-8 space-y-6"
            >
              <div className="flex flex-col items-center text-center">
                <motion.div
                  animate={{ rotate: 360 }}
                  transition={{ duration: 3, repeat: Infinity, ease: 'linear' }}
                  className="mb-4 relative"
                >
                  <div className="flex h-20 w-20 items-center justify-center rounded-full bg-gradient-to-br from-purple-100 to-indigo-100">
                    <Wand2 className="h-10 w-10 text-purple-600" />
                  </div>
                  <motion.div
                    className="absolute -top-1 -right-1"
                    animate={{ scale: [1, 1.2, 1] }}
                    transition={{ duration: 1.5, repeat: Infinity }}
                  >
                    <Sparkles className="h-6 w-6 text-amber-500" />
                  </motion.div>
                </motion.div>
                <h3 className="text-lg font-semibold mb-2">Writing Your Article</h3>
                <p className="text-muted-foreground">
                  {generationStep || 'Initializing AI writer...'}
                </p>
              </div>

              <div className="space-y-2">
                <div className="flex justify-between text-sm">
                  <span>Progress</span>
                  <span>{Math.round(progress)}%</span>
                </div>
                <Progress value={progress} className="h-3" />
              </div>

              {generationStatus?.estimatedTimeRemaining && (
                <p className="text-center text-sm text-muted-foreground">
                  Estimated time remaining: {Math.ceil(generationStatus.estimatedTimeRemaining / 60)} minutes
                </p>
              )}

              <div className="grid grid-cols-2 gap-3">
                {[
                  { label: 'Research complete', done: progress >= 20 },
                  { label: 'Outline generated', done: progress >= 40 },
                  { label: 'Writing content', done: progress >= 60 },
                  { label: 'Optimizing SEO', done: progress >= 80 },
                ].map((s, i) => (
                  <div
                    key={i}
                    className={`flex items-center gap-2 text-sm p-3 rounded-lg transition-colors ${
                      s.done ? 'bg-emerald-50 text-emerald-700' : 'bg-muted text-muted-foreground'
                    }`}
                  >
                    {s.done ? (
                      <CheckCircle2 className="h-4 w-4" />
                    ) : (
                      <div className="h-4 w-4 rounded-full border-2 border-current border-t-transparent animate-spin" />
                    )}
                    {s.label}
                  </div>
                ))}
              </div>

              <div className="flex items-center justify-center gap-2 text-sm text-muted-foreground">
                <AlertCircle className="h-4 w-4" />
                Please don't close this window while generating
              </div>
            </motion.div>
          )}

          {step === 'complete' && generationStatus?.article && (
            <motion.div
              key="complete"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
              className="py-6 space-y-6"
            >
              <div className="flex flex-col items-center text-center">
                <motion.div
                  initial={{ scale: 0 }}
                  animate={{ scale: 1 }}
                  transition={{ type: 'spring', duration: 0.5 }}
                  className="mb-4 flex h-16 w-16 items-center justify-center rounded-full bg-emerald-100"
                >
                  <CheckCircle2 className="h-8 w-8 text-emerald-600" />
                </motion.div>
                <h3 className="text-lg font-semibold mb-2">Article Generated!</h3>
                <p className="text-muted-foreground">
                  Your article is ready for review and editing.
                </p>
              </div>

              <div className="rounded-lg border p-4 space-y-3">
                <h4 className="font-semibold text-lg">{generationStatus.article.title}</h4>
                <div className="flex flex-wrap items-center gap-2">
                  <Badge>{generationStatus.article.contentType}</Badge>
                  <span className="text-sm text-muted-foreground">
                    {generationStatus.article.wordCount.toLocaleString()} words
                  </span>
                  <span className="text-sm text-muted-foreground">
                    {generationStatus.article.readingTimeMinutes} min read
                  </span>
                </div>
                {generationStatus.article.excerpt && (
                  <p className="text-sm text-muted-foreground line-clamp-3">
                    {generationStatus.article.excerpt}
                  </p>
                )}
              </div>

              <div className="grid grid-cols-3 gap-4 text-center">
                <div className="rounded-lg border p-3">
                  <div className="text-2xl font-bold text-emerald-600">
                    {generationStatus.article.seoScore}
                  </div>
                  <div className="text-xs text-muted-foreground">SEO Score</div>
                </div>
                <div className="rounded-lg border p-3">
                  <div className="text-2xl font-bold text-blue-600">
                    {generationStatus.article.readabilityScore}
                  </div>
                  <div className="text-xs text-muted-foreground">Readability</div>
                </div>
                <div className="rounded-lg border p-3">
                  <div className="text-2xl font-bold text-purple-600">
                    {generationStatus.article.contentScore}
                  </div>
                  <div className="text-xs text-muted-foreground">Content Score</div>
                </div>
              </div>

              <div className="flex justify-end gap-3">
                <Button variant="outline" onClick={handleClose}>
                  Close
                </Button>
                <Button onClick={() => window.location.href = `/content/articles/${generationStatus.article?.id}/edit`}>
                  Edit Article
                </Button>
              </div>
            </motion.div>
          )}
        </AnimatePresence>
      </DialogContent>
    </Dialog>
  );
}
