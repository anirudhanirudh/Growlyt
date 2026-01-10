'use client';

import { useState, useEffect, useRef } from 'react';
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
import { Textarea } from '@/components/ui/textarea';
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
  ArrowRight,
  ArrowLeft,
  Pencil,
  X,
  Clock,
  RefreshCw,
} from 'lucide-react';
import { useGenerateArticleFromTopic, useGenerationStatus } from '@/hooks/useContent';
import { useContentStore } from '@/stores/contentStore';
import { useAuthStore } from '@/stores/authStore';
import { articleApi } from '@/lib/api/content';
import type { ContentType } from '@/types/content';

const generateSchema = z.object({
  topic: z.string().min(3, 'Topic must be at least 3 characters').max(200, 'Topic is too long'),
  contentType: z.enum(['BLOG_POST', 'GUIDE', 'LISTICLE', 'HOW_TO', 'COMPARISON', 'CASE_STUDY', 'FAQ']).default('BLOG_POST'),
  tone: z.enum(['professional', 'casual', 'technical', 'conversational', 'authoritative']).default('professional'),
  targetWordCount: z.number().min(1000).max(10000).default(3000),
  includeImages: z.boolean().default(true),
  imageStyle: z.enum(['STOCK', 'AI_GENERATED', 'ILLUSTRATIONS']).default('AI_GENERATED'),
  generateImagesImmediately: z.boolean().default(false),
  includeFaq: z.boolean().default(true),
  faqCount: z.number().min(3).max(10).default(5),
  includeStats: z.boolean().default(true),
  citeSources: z.boolean().default(true),
});

type GenerateFormData = z.infer<typeof generateSchema>;

interface GenerateArticleModalProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onComplete?: (taskId: string) => void;
}

const toneOptions = [
  { value: 'professional', label: 'Professional', description: 'Formal and business-appropriate' },
  { value: 'casual', label: 'Casual', description: 'Friendly and approachable' },
  { value: 'technical', label: 'Technical', description: 'Detailed and precise' },
  { value: 'conversational', label: 'Conversational', description: 'Like talking to a friend' },
  { value: 'authoritative', label: 'Authoritative', description: 'Expert and confident' },
];

const contentTypeOptions = [
  { value: 'BLOG_POST', label: 'Blog Post', description: 'Standard informational article' },
  { value: 'GUIDE', label: 'Guide', description: 'In-depth comprehensive guide' },
  { value: 'LISTICLE', label: 'Listicle', description: 'List-based article (Top 10, Best X)' },
  { value: 'HOW_TO', label: 'How-To', description: 'Step-by-step tutorial' },
  { value: 'COMPARISON', label: 'Comparison', description: 'Compare products or services' },
  { value: 'CASE_STUDY', label: 'Case Study', description: 'Real-world example analysis' },
  { value: 'FAQ', label: 'FAQ', description: 'Frequently asked questions format' },
];

// Maximum wait time before showing timeout warning (5 minutes)
const MAX_WAIT_TIME_MS = 300000;

export function GenerateArticleModal({
  open,
  onOpenChange,
  onComplete,
}: GenerateArticleModalProps) {
  const [step, setStep] = useState<'topic' | 'options' | 'generating' | 'timeout' | 'error' | 'complete'>('topic');
  const [simulatedProgress, setSimulatedProgress] = useState(0);
  const [generationStartTime, setGenerationStartTime] = useState<Date | null>(null);
  const [elapsedTime, setElapsedTime] = useState(0);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const organization = useAuthStore((s) => s.organization);
  const generateArticle = useGenerateArticleFromTopic();
  const { generationTaskId, isGenerating, generationProgress, generationStep, clearGeneration } = useContentStore((s) => ({
    generationTaskId: s.generationTaskId,
    isGenerating: s.isGenerating,
    generationProgress: s.generationProgress,
    generationStep: s.generationStep,
    clearGeneration: s.clearGeneration,
  }));

  const { data: generationStatus, error: pollingError } = useGenerationStatus(generationTaskId);

  const {
    register,
    handleSubmit,
    watch,
    setValue,
    trigger,
    reset,
    formState: { errors },
  } = useForm<GenerateFormData>({
    resolver: zodResolver(generateSchema),
    defaultValues: {
      topic: '',
      contentType: 'BLOG_POST',
      tone: 'professional',
      targetWordCount: 3000,
      includeImages: true,
      imageStyle: 'AI_GENERATED',
      generateImagesImmediately: false,
      includeFaq: true,
      faqCount: 5,
      includeStats: true,
      citeSources: true,
    },
  });

  const topic = watch('topic');
  const includeImages = watch('includeImages');
  const includeFaq = watch('includeFaq');

  // Simulated progress animation - slowly increment even when no updates
  useEffect(() => {
    if (step === 'generating' && simulatedProgress < 90) {
      const timer = setInterval(() => {
        setSimulatedProgress(prev => {
          // Slow down as we get higher
          const increment = prev < 30 ? 2 : prev < 60 ? 1 : 0.5;
          return Math.min(prev + increment, 90);
        });
      }, 2000);
      return () => clearInterval(timer);
    }
  }, [step, simulatedProgress]);

  // Track elapsed time
  useEffect(() => {
    if (step === 'generating' && generationStartTime) {
      const timer = setInterval(() => {
        setElapsedTime(Date.now() - generationStartTime.getTime());
      }, 1000);
      return () => clearInterval(timer);
    }
  }, [step, generationStartTime]);

  // Timeout check
  useEffect(() => {
    if (step === 'generating' && elapsedTime > MAX_WAIT_TIME_MS) {
      setStep('timeout');
    }
  }, [step, elapsedTime]);

  // Handle polling errors
  useEffect(() => {
    if (pollingError && step === 'generating') {
      setErrorMessage('Failed to check generation status. The process may still be running.');
    }
  }, [pollingError, step]);

  // Track generation progress from polling
  useEffect(() => {
    if (isGenerating && step !== 'generating' && step !== 'timeout' && step !== 'error' && step !== 'complete') {
      setStep('generating');
      setGenerationStartTime(new Date());
    }
    if (generationStatus?.status === 'COMPLETED' && step === 'generating') {
      setStep('complete');
      onComplete?.(generationTaskId || '');
    }
    if (generationStatus?.status === 'FAILED') {
      setErrorMessage(generationStatus.message || 'Article generation failed. Please try again.');
      setStep('error');
    }
  }, [isGenerating, generationStatus, step, generationTaskId, onComplete]);

  const handleTopicNext = async () => {
    const isValid = await trigger('topic');
    if (isValid) {
      setStep('options');
    }
  };

  const onSubmit = async (data: GenerateFormData) => {
    setErrorMessage(null);
    setSimulatedProgress(0);
    setElapsedTime(0);
    try {
      await generateArticle.mutateAsync({
        topic: data.topic,
        contentType: data.contentType as ContentType,
        tone: data.tone,
        targetWordCount: data.targetWordCount,
        includeImages: data.includeImages,
        imageStyle: data.imageStyle,
        generateImagesImmediately: data.generateImagesImmediately,
        includeFaq: data.includeFaq,
        faqCount: data.faqCount,
        includeStats: data.includeStats,
        citeSources: data.citeSources,
      });
      setGenerationStartTime(new Date());
      setStep('generating');
    } catch (error: any) {
      console.error('Failed to start generation:', error);
      setErrorMessage(error?.message || 'Failed to start article generation. Please try again.');
      setStep('error');
    }
  };

  const handleCancel = async () => {
    if (generationTaskId && organization?.id) {
      try {
        await articleApi.cancelGeneration(organization.id, generationTaskId);
      } catch (e) {
        console.error('Failed to cancel generation:', e);
      }
    }
    clearGeneration();
    setSimulatedProgress(0);
    setElapsedTime(0);
    setGenerationStartTime(null);
    setStep('topic');
  };

  const handleRetry = () => {
    setErrorMessage(null);
    setSimulatedProgress(0);
    setElapsedTime(0);
    setGenerationStartTime(null);
    setStep('options');
  };

  const handleClose = () => {
    if (step !== 'generating') {
      setStep('topic');
      setSimulatedProgress(0);
      setElapsedTime(0);
      setGenerationStartTime(null);
      setErrorMessage(null);
      reset();
      onOpenChange(false);
    }
  };

  // Use the highest of: real progress, polling progress, or simulated progress
  const realProgress = generationProgress || generationStatus?.progress || 0;
  const displayProgress = Math.max(realProgress, simulatedProgress);

  // Format elapsed time
  const formatTime = (ms: number) => {
    const seconds = Math.floor(ms / 1000);
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;
    return `${minutes}:${remainingSeconds.toString().padStart(2, '0')}`;
  };

  return (
    <Dialog open={open} onOpenChange={handleClose}>
      <DialogContent className="sm:max-w-2xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-gradient-to-br from-purple-500 to-indigo-500">
              <Wand2 className="h-4 w-4 text-white" />
            </div>
            {step === 'topic' && 'AI Article Generator'}
            {step === 'options' && 'Generation Options'}
            {step === 'generating' && 'Creating Your Article'}
            {step === 'timeout' && 'Taking Longer Than Expected'}
            {step === 'error' && 'Generation Failed'}
            {step === 'complete' && 'Article Generated!'}
          </DialogTitle>
          <DialogDescription>
            {step === 'topic' && 'Enter a topic and let AI create a complete SEO-optimized article.'}
            {step === 'options' && 'Configure how AI should generate your article.'}
            {step === 'generating' && 'AI is writing your article. This typically takes 2-5 minutes.'}
            {step === 'timeout' && 'The AI is still working but it\'s taking longer than usual.'}
            {step === 'error' && 'Something went wrong. Please try again.'}
            {step === 'complete' && 'Your article is ready for review.'}
          </DialogDescription>
        </DialogHeader>

        <AnimatePresence mode="wait">
          {/* Step 1: Topic Input */}
          {step === 'topic' && (
            <motion.div
              key="topic"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
              className="space-y-6 py-4"
            >
              <div className="space-y-4">
                <div className="flex items-center justify-center">
                  <div className="flex h-16 w-16 items-center justify-center rounded-full bg-gradient-to-br from-purple-100 to-indigo-100">
                    <Pencil className="h-8 w-8 text-purple-600" />
                  </div>
                </div>
                <div className="text-center">
                  <h3 className="text-lg font-semibold">What would you like to write about?</h3>
                  <p className="text-sm text-muted-foreground mt-1">
                    Enter a topic and AI will generate a complete article with SEO optimization
                  </p>
                </div>
              </div>

              <div className="space-y-2">
                <Textarea
                  {...register('topic')}
                  placeholder="e.g., how to make money online, best productivity apps for remote workers, beginner's guide to investing..."
                  className="text-lg min-h-[100px] resize-none"
                  autoFocus
                />
                {errors.topic && (
                  <p className="text-sm text-destructive">{errors.topic.message}</p>
                )}
              </div>

              <div className="rounded-lg border bg-muted/30 p-4 space-y-3">
                <h4 className="font-medium text-sm">What you'll get:</h4>
                <div className="grid grid-cols-2 gap-2 text-sm text-muted-foreground">
                  <div className="flex items-center gap-2">
                    <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                    <span>3000+ word article</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                    <span>SEO-optimized</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                    <span>Meta title & description</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                    <span>Focus keyphrase</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                    <span>H2/H3 structure</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                    <span>Image prompts per section</span>
                  </div>
                </div>
                <div className="flex items-center gap-2 pt-2 border-t text-sm text-muted-foreground">
                  <Clock className="h-4 w-4" />
                  <span>Estimated time: 2-5 minutes</span>
                </div>
              </div>

              <div className="flex justify-end gap-3">
                <Button type="button" variant="outline" onClick={handleClose}>
                  Cancel
                </Button>
                <Button
                  onClick={handleTopicNext}
                  disabled={!topic || topic.length < 3}
                  className="gap-2 bg-gradient-to-r from-purple-500 to-indigo-500 hover:from-purple-600 hover:to-indigo-600"
                >
                  Continue
                  <ArrowRight className="h-4 w-4" />
                </Button>
              </div>
            </motion.div>
          )}

          {/* Step 2: Options */}
          {step === 'options' && (
            <motion.form
              key="options"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
              onSubmit={handleSubmit(onSubmit)}
              className="space-y-6"
            >
              {/* Topic Preview */}
              <div className="rounded-lg border bg-muted/30 p-3">
                <div className="flex items-start gap-2">
                  <Lightbulb className="h-4 w-4 text-amber-500 mt-0.5 shrink-0" />
                  <div>
                    <p className="text-xs text-muted-foreground">Topic</p>
                    <p className="font-medium">{topic}</p>
                  </div>
                </div>
              </div>

              {/* Content Type Selection */}
              <div className="space-y-3">
                <Label className="flex items-center gap-2">
                  <FileText className="h-4 w-4 text-muted-foreground" />
                  Content Type
                </Label>
                <Select value={watch('contentType')} onValueChange={(v) => setValue('contentType', v as GenerateFormData['contentType'])}>
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    {contentTypeOptions.map((ct) => (
                      <SelectItem key={ct.value} value={ct.value}>
                        <div>
                          <p className="font-medium">{ct.label}</p>
                          <p className="text-xs text-muted-foreground">{ct.description}</p>
                        </div>
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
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
                  min={1000}
                  max={10000}
                  step={500}
                  className="py-2"
                />
                <div className="flex justify-between text-xs text-muted-foreground">
                  <span>1000 (Short)</span>
                  <span>3000 (Standard)</span>
                  <span>10000 (Long-form)</span>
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
                        Generate Image Prompts
                      </Label>
                    </div>
                    {includeImages && (
                      <div className="ml-7 space-y-3">
                        <Select value={watch('imageStyle')} onValueChange={(v) => setValue('imageStyle', v as GenerateFormData['imageStyle'])}>
                          <SelectTrigger>
                            <SelectValue />
                          </SelectTrigger>
                          <SelectContent>
                            <SelectItem value="STOCK">Stock Photos</SelectItem>
                            <SelectItem value="AI_GENERATED">AI Generated</SelectItem>
                            <SelectItem value="ILLUSTRATIONS">Illustrations</SelectItem>
                          </SelectContent>
                        </Select>
                        <div className="flex items-center gap-3">
                          <Checkbox
                            id="generateImagesImmediately"
                            checked={watch('generateImagesImmediately')}
                            onCheckedChange={(checked) => setValue('generateImagesImmediately', !!checked)}
                          />
                          <Label htmlFor="generateImagesImmediately" className="font-normal cursor-pointer text-sm">
                            Auto-generate images now
                            <span className="block text-xs text-muted-foreground">Adds ~2 min to generation time</span>
                          </Label>
                        </div>
                      </div>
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

              <div className="flex justify-between gap-3">
                <Button type="button" variant="outline" onClick={() => setStep('topic')} className="gap-2">
                  <ArrowLeft className="h-4 w-4" />
                  Back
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

          {/* Step 3: Generating */}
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
                <h3 className="text-lg font-semibold mb-2">AI is Writing Your Article</h3>
                <p className="text-muted-foreground">
                  {generationStep || generationStatus?.currentStep || 'Analyzing topic and researching...'}
                </p>
              </div>

              <div className="space-y-2">
                <div className="flex justify-between text-sm">
                  <span>Progress</span>
                  <span>{Math.round(displayProgress)}%</span>
                </div>
                <Progress value={displayProgress} className="h-3" />
              </div>

              {/* Elapsed time */}
              <div className="text-center text-sm text-muted-foreground">
                <Clock className="inline-block h-4 w-4 mr-1" />
                Elapsed: {formatTime(elapsedTime)} / Estimated: 2-5 minutes
              </div>

              <div className="grid grid-cols-2 gap-3">
                {[
                  { label: 'Analyzing topic', done: displayProgress >= 10 },
                  { label: 'Creating outline', done: displayProgress >= 30 },
                  { label: 'Writing content', done: displayProgress >= 60 },
                  { label: 'Generating image prompts', done: displayProgress >= 75 },
                  { label: 'Optimizing SEO', done: displayProgress >= 85 },
                  { label: 'Finalizing article', done: displayProgress >= 95 },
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

              <div className="flex flex-col items-center gap-3">
                <Button variant="ghost" size="sm" onClick={handleCancel} className="text-muted-foreground">
                  <X className="h-4 w-4 mr-2" />
                  Cancel Generation
                </Button>
              </div>
            </motion.div>
          )}

          {/* Step 3b: Timeout Warning */}
          {step === 'timeout' && (
            <motion.div
              key="timeout"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
              className="py-8 space-y-6"
            >
              <div className="flex flex-col items-center text-center">
                <div className="mb-4 flex h-16 w-16 items-center justify-center rounded-full bg-amber-100">
                  <Clock className="h-8 w-8 text-amber-600" />
                </div>
                <h3 className="text-lg font-semibold mb-2">Taking Longer Than Expected</h3>
                <p className="text-muted-foreground">
                  The AI is still working on your article, but it's taking longer than usual.
                  This can happen with complex topics or when the AI service is busy.
                </p>
              </div>

              <div className="space-y-2">
                <div className="flex justify-between text-sm">
                  <span>Progress</span>
                  <span>{Math.round(displayProgress)}%</span>
                </div>
                <Progress value={displayProgress} className="h-3" />
              </div>

              <div className="text-center text-sm text-muted-foreground">
                <Clock className="inline-block h-4 w-4 mr-1" />
                Elapsed: {formatTime(elapsedTime)}
              </div>

              <div className="flex justify-center gap-3">
                <Button variant="outline" onClick={handleCancel}>
                  <X className="h-4 w-4 mr-2" />
                  Cancel
                </Button>
                <Button onClick={() => setStep('generating')}>
                  <RefreshCw className="h-4 w-4 mr-2" />
                  Keep Waiting
                </Button>
              </div>
            </motion.div>
          )}

          {/* Step 3c: Error */}
          {step === 'error' && (
            <motion.div
              key="error"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
              className="py-8 space-y-6"
            >
              <div className="flex flex-col items-center text-center">
                <div className="mb-4 flex h-16 w-16 items-center justify-center rounded-full bg-red-100">
                  <AlertCircle className="h-8 w-8 text-red-600" />
                </div>
                <h3 className="text-lg font-semibold mb-2">Generation Failed</h3>
                <p className="text-muted-foreground">
                  {errorMessage || 'Something went wrong while generating your article. Please try again.'}
                </p>
              </div>

              <div className="flex justify-center gap-3">
                <Button variant="outline" onClick={handleClose}>
                  Close
                </Button>
                <Button onClick={handleRetry} className="gap-2">
                  <RefreshCw className="h-4 w-4" />
                  Try Again
                </Button>
              </div>
            </motion.div>
          )}

          {/* Step 4: Complete */}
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
                  Your SEO-optimized article is ready for review and editing.
                </p>
              </div>

              <div className="rounded-lg border p-4 space-y-3">
                <h4 className="font-semibold text-lg">{generationStatus.article.title}</h4>
                <div className="flex flex-wrap items-center gap-2">
                  <Badge>{generationStatus.article.contentType}</Badge>
                  <span className="text-sm text-muted-foreground">
                    {generationStatus.article.wordCount?.toLocaleString() || '---'} words
                  </span>
                  <span className="text-sm text-muted-foreground">
                    {generationStatus.article.readingTimeMinutes || '---'} min read
                  </span>
                </div>
                {generationStatus.article.focusKeyphrase && (
                  <div className="text-sm">
                    <span className="text-muted-foreground">Focus Keyphrase: </span>
                    <span className="font-medium">{generationStatus.article.focusKeyphrase}</span>
                  </div>
                )}
                {generationStatus.article.excerpt && (
                  <p className="text-sm text-muted-foreground line-clamp-3">
                    {generationStatus.article.excerpt}
                  </p>
                )}
              </div>

              <div className="grid grid-cols-3 gap-4 text-center">
                <div className="rounded-lg border p-3">
                  <div className="text-2xl font-bold text-emerald-600">
                    {generationStatus.article.seoScore || '---'}
                  </div>
                  <div className="text-xs text-muted-foreground">SEO Score</div>
                </div>
                <div className="rounded-lg border p-3">
                  <div className="text-2xl font-bold text-blue-600">
                    {generationStatus.article.readabilityScore || '---'}
                  </div>
                  <div className="text-xs text-muted-foreground">Readability</div>
                </div>
                <div className="rounded-lg border p-3">
                  <div className="text-2xl font-bold text-purple-600">
                    {generationStatus.article.contentScore || '---'}
                  </div>
                  <div className="text-xs text-muted-foreground">Content Score</div>
                </div>
              </div>

              {/* Section Images Info */}
              {generationStatus.article.sections && generationStatus.article.sections.length > 0 && (
                <div className="rounded-lg border bg-muted/30 p-3 text-sm">
                  <div className="flex items-center gap-2 mb-2">
                    <Image className="h-4 w-4 text-purple-500" />
                    <span className="font-medium">{generationStatus.article.sections.length} Sections with Image Prompts</span>
                  </div>
                  <p className="text-muted-foreground">
                    Each section has an AI image prompt ready. You can generate images in the editor.
                  </p>
                </div>
              )}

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
