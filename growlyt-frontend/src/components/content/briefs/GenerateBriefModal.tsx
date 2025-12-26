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
import {
  Search,
  FileText,
  Sparkles,
  Loader2,
  CheckCircle2,
  Target,
  ListChecks,
  Link2,
  Users,
} from 'lucide-react';
import { useKeywords, useGenerateBrief } from '@/hooks/useContent';
import type { ContentBrief, ContentType, Keyword } from '@/types/content';

const briefSchema = z.object({
  targetKeywordId: z.string().min(1, 'Select a target keyword'),
  contentType: z.enum(['BLOG_POST', 'LANDING_PAGE', 'GUIDE', 'LISTICLE', 'COMPARISON', 'HOW_TO', 'NEWS', 'CASE_STUDY', 'FAQ']),
  targetWordCount: z.number().min(300).max(10000).default(1500),
  targetAudience: z.string().optional(),
  analyzeCompetitors: z.boolean().default(true),
});

type BriefFormData = z.infer<typeof briefSchema>;

interface GenerateBriefModalProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onComplete?: (brief: ContentBrief) => void;
  preselectedKeywordId?: string;
}

const contentTypes: { value: ContentType; label: string; description: string }[] = [
  { value: 'BLOG_POST', label: 'Blog Post', description: 'Standard blog article' },
  { value: 'GUIDE', label: 'Ultimate Guide', description: 'Comprehensive, in-depth content' },
  { value: 'LISTICLE', label: 'Listicle', description: 'List-based article (Top 10, Best X)' },
  { value: 'HOW_TO', label: 'How-To Tutorial', description: 'Step-by-step instructions' },
  { value: 'COMPARISON', label: 'Comparison', description: 'Compare products or services' },
  { value: 'CASE_STUDY', label: 'Case Study', description: 'Real-world success story' },
  { value: 'FAQ', label: 'FAQ Page', description: 'Frequently asked questions' },
];

export function GenerateBriefModal({
  open,
  onOpenChange,
  onComplete,
  preselectedKeywordId,
}: GenerateBriefModalProps) {
  const [step, setStep] = useState<'form' | 'generating' | 'complete'>('form');
  const [searchQuery, setSearchQuery] = useState('');
  const [generatedBrief, setGeneratedBrief] = useState<ContentBrief | null>(null);
  const [progress, setProgress] = useState(0);

  const { data: keywordsData, isLoading: keywordsLoading } = useKeywords({ search: searchQuery, size: 20 });
  const generateBrief = useGenerateBrief();

  const keywords = keywordsData?.content || [];

  const {
    register,
    handleSubmit,
    watch,
    setValue,
    formState: { errors },
  } = useForm<BriefFormData>({
    resolver: zodResolver(briefSchema),
    defaultValues: {
      targetKeywordId: preselectedKeywordId || '',
      contentType: 'BLOG_POST',
      targetWordCount: 1500,
      analyzeCompetitors: true,
    },
  });

  const selectedKeywordId = watch('targetKeywordId');
  const selectedKeyword = keywords.find((k) => k.id === selectedKeywordId);
  const contentType = watch('contentType');
  const analyzeCompetitors = watch('analyzeCompetitors');

  const onSubmit = async (data: BriefFormData) => {
    try {
      setStep('generating');
      setProgress(0);

      // Simulate progress
      const progressInterval = setInterval(() => {
        setProgress((p) => Math.min(p + 10, 90));
      }, 500);

      const brief = await generateBrief.mutateAsync({
        targetKeywordId: data.targetKeywordId,
        contentType: data.contentType,
        targetWordCount: data.targetWordCount,
        targetAudience: data.targetAudience,
        analyzeCompetitors: data.analyzeCompetitors,
      });

      clearInterval(progressInterval);
      setProgress(100);
      setGeneratedBrief(brief);
      setStep('complete');
      onComplete?.(brief);
    } catch (error) {
      console.error('Failed to generate brief:', error);
      setStep('form');
    }
  };

  const handleClose = () => {
    setStep('form');
    setProgress(0);
    setGeneratedBrief(null);
    onOpenChange(false);
  };

  return (
    <Dialog open={open} onOpenChange={handleClose}>
      <DialogContent className="sm:max-w-2xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary/10">
              <FileText className="h-4 w-4 text-primary" />
            </div>
            {step === 'form' && 'Generate Content Brief'}
            {step === 'generating' && 'Creating Your Brief'}
            {step === 'complete' && 'Brief Ready!'}
          </DialogTitle>
          <DialogDescription>
            {step === 'form' && 'AI will analyze competitors and create a comprehensive content brief.'}
            {step === 'generating' && 'Analyzing search results and competitors...'}
            {step === 'complete' && 'Your content brief is ready for review.'}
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
              {/* Keyword Selection */}
              <div className="space-y-3">
                <Label className="flex items-center gap-2">
                  <Target className="h-4 w-4 text-muted-foreground" />
                  Target Keyword
                </Label>
                <div className="relative">
                  <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                  <Input
                    placeholder="Search keywords..."
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    className="pl-9"
                  />
                </div>
                {keywordsLoading ? (
                  <div className="text-sm text-muted-foreground">Loading keywords...</div>
                ) : keywords.length > 0 ? (
                  <div className="max-h-40 overflow-y-auto rounded-lg border divide-y">
                    {keywords.map((keyword) => (
                      <button
                        key={keyword.id}
                        type="button"
                        onClick={() => setValue('targetKeywordId', keyword.id)}
                        className={`w-full flex items-center justify-between p-3 text-left hover:bg-muted/50 transition-colors ${
                          selectedKeywordId === keyword.id ? 'bg-primary/10' : ''
                        }`}
                      >
                        <div>
                          <p className="font-medium">{keyword.keyword}</p>
                          <p className="text-xs text-muted-foreground">
                            Volume: {keyword.searchVolume.toLocaleString()} | Difficulty: {keyword.keywordDifficulty}
                          </p>
                        </div>
                        {selectedKeywordId === keyword.id && (
                          <CheckCircle2 className="h-5 w-5 text-primary" />
                        )}
                      </button>
                    ))}
                  </div>
                ) : searchQuery ? (
                  <div className="text-sm text-muted-foreground text-center py-4">
                    No keywords found. Try a different search term.
                  </div>
                ) : null}
                {errors.targetKeywordId && (
                  <p className="text-sm text-destructive">{errors.targetKeywordId.message}</p>
                )}
              </div>

              {/* Content Type */}
              <div className="space-y-3">
                <Label className="flex items-center gap-2">
                  <FileText className="h-4 w-4 text-muted-foreground" />
                  Content Type
                </Label>
                <Select value={contentType} onValueChange={(v) => setValue('contentType', v as ContentType)}>
                  <SelectTrigger>
                    <SelectValue placeholder="Select content type" />
                  </SelectTrigger>
                  <SelectContent>
                    {contentTypes.map((type) => (
                      <SelectItem key={type.value} value={type.value}>
                        <div>
                          <p className="font-medium">{type.label}</p>
                          <p className="text-xs text-muted-foreground">{type.description}</p>
                        </div>
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              {/* Word Count */}
              <div className="space-y-3">
                <Label className="flex items-center gap-2">
                  <ListChecks className="h-4 w-4 text-muted-foreground" />
                  Target Word Count: {watch('targetWordCount')}
                </Label>
                <Input
                  type="range"
                  min={500}
                  max={5000}
                  step={100}
                  {...register('targetWordCount', { valueAsNumber: true })}
                  className="w-full"
                />
                <div className="flex justify-between text-xs text-muted-foreground">
                  <span>500 (Short)</span>
                  <span>2500 (Medium)</span>
                  <span>5000 (Long)</span>
                </div>
              </div>

              {/* Target Audience */}
              <div className="space-y-3">
                <Label className="flex items-center gap-2">
                  <Users className="h-4 w-4 text-muted-foreground" />
                  Target Audience (Optional)
                </Label>
                <Textarea
                  placeholder="e.g., Marketing managers at SaaS companies, looking for automation solutions..."
                  {...register('targetAudience')}
                  rows={2}
                />
              </div>

              {/* Options */}
              <div className="flex items-center gap-3 rounded-lg border p-4">
                <Checkbox
                  id="analyzeCompetitors"
                  checked={analyzeCompetitors}
                  onCheckedChange={(checked) => setValue('analyzeCompetitors', !!checked)}
                />
                <Label htmlFor="analyzeCompetitors" className="flex-1 cursor-pointer">
                  <div className="flex items-center gap-2">
                    <Link2 className="h-4 w-4 text-muted-foreground" />
                    <span>Analyze top 10 competitors</span>
                  </div>
                  <p className="text-xs text-muted-foreground mt-0.5">
                    Find content gaps and opportunities from ranking pages
                  </p>
                </Label>
              </div>

              <div className="flex justify-end gap-3">
                <Button type="button" variant="outline" onClick={handleClose}>
                  Cancel
                </Button>
                <Button type="submit" disabled={!selectedKeywordId || generateBrief.isPending}>
                  {generateBrief.isPending ? (
                    <>
                      <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                      Generating...
                    </>
                  ) : (
                    <>
                      <Sparkles className="mr-2 h-4 w-4" />
                      Generate Brief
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
                  transition={{ duration: 2, repeat: Infinity, ease: 'linear' }}
                  className="mb-4"
                >
                  <div className="flex h-16 w-16 items-center justify-center rounded-full bg-primary/10">
                    <Sparkles className="h-8 w-8 text-primary" />
                  </div>
                </motion.div>
                <h3 className="text-lg font-semibold mb-2">Generating Content Brief</h3>
                <p className="text-muted-foreground">
                  Analyzing competitors and creating your comprehensive brief...
                </p>
              </div>

              <div className="space-y-2">
                <div className="flex justify-between text-sm">
                  <span>Progress</span>
                  <span>{Math.round(progress)}%</span>
                </div>
                <Progress value={progress} className="h-2" />
              </div>

              <div className="grid grid-cols-2 gap-3">
                {[
                  { label: 'Analyzing SERP', done: progress >= 25 },
                  { label: 'Extracting key topics', done: progress >= 50 },
                  { label: 'Finding content gaps', done: progress >= 75 },
                  { label: 'Building outline', done: progress >= 90 },
                ].map((step, i) => (
                  <div
                    key={i}
                    className={`flex items-center gap-2 text-sm p-2 rounded-lg ${
                      step.done ? 'bg-emerald-50 text-emerald-700' : 'bg-muted text-muted-foreground'
                    }`}
                  >
                    {step.done ? (
                      <CheckCircle2 className="h-4 w-4" />
                    ) : (
                      <div className="h-4 w-4 rounded-full border-2 border-current border-t-transparent animate-spin" />
                    )}
                    {step.label}
                  </div>
                ))}
              </div>
            </motion.div>
          )}

          {step === 'complete' && generatedBrief && (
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
                <h3 className="text-lg font-semibold mb-2">Brief Generated!</h3>
                <p className="text-muted-foreground max-w-md">
                  Your comprehensive content brief is ready. Review the outline and start writing!
                </p>
              </div>

              <div className="rounded-lg border p-4 space-y-4">
                <div>
                  <h4 className="font-semibold text-lg">{generatedBrief.title}</h4>
                  <div className="flex items-center gap-2 mt-1">
                    <Badge variant="secondary">{contentTypes.find((t) => t.value === generatedBrief.contentType)?.label}</Badge>
                    <span className="text-sm text-muted-foreground">
                      {generatedBrief.targetWordCount.toLocaleString()} words target
                    </span>
                  </div>
                </div>

                <div>
                  <p className="text-sm font-medium mb-2">Outline ({generatedBrief.outline?.sections?.length || 0} sections)</p>
                  <ul className="text-sm space-y-1 text-muted-foreground">
                    {generatedBrief.outline?.sections?.slice(0, 4).map((section, i) => (
                      <li key={i}>- {section.heading}</li>
                    ))}
                    {(generatedBrief.outline?.sections?.length || 0) > 4 && (
                      <li className="text-primary">
                        +{(generatedBrief.outline?.sections?.length || 0) - 4} more sections
                      </li>
                    )}
                  </ul>
                </div>

                {generatedBrief.titleSuggestions && generatedBrief.titleSuggestions.length > 0 && (
                  <div>
                    <p className="text-sm font-medium mb-2">Title Suggestions</p>
                    <ul className="text-sm space-y-1">
                      {generatedBrief.titleSuggestions.slice(0, 3).map((title, i) => (
                        <li key={i} className="text-muted-foreground">
                          {i + 1}. {title}
                        </li>
                      ))}
                    </ul>
                  </div>
                )}
              </div>

              <div className="flex justify-end gap-3">
                <Button variant="outline" onClick={handleClose}>
                  Close
                </Button>
                <Button onClick={() => window.location.href = `/content/strategy/${generatedBrief.id}`}>
                  View Full Brief
                </Button>
              </div>
            </motion.div>
          )}
        </AnimatePresence>
      </DialogContent>
    </Dialog>
  );
}
