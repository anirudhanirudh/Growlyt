'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Wand2,
  Building2,
  Newspaper,
  ArrowRight,
  ArrowLeft,
  CheckCircle2,
  Loader2,
  X,
  Sparkles,
  Image,
  Users,
  Palette,
} from 'lucide-react';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Progress } from '@/components/ui/progress';
import { Checkbox } from '@/components/ui/checkbox';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { cn } from '@/lib/utils';
import type { WebsiteType, WebsiteTheme, GenerationTask } from '@/types/models';

interface GenerateWebsiteModalProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  themes?: WebsiteTheme[];
  generationTask?: GenerationTask | null;
  onGenerate?: (config: GenerationConfig) => void;
  onCancel?: () => void;
  businessProfileId?: string;
}

interface GenerationConfig {
  websiteType: WebsiteType;
  themeId?: string;
  generateImages: boolean;
  imageStyle: 'STOCK' | 'AI_GENERATED' | 'ILLUSTRATIONS';
  generateTestimonials: boolean;
  testimonialCount: number;
}

type Step = 'type' | 'options' | 'generating';

export function GenerateWebsiteModal({
  open,
  onOpenChange,
  themes = [],
  generationTask,
  onGenerate,
  onCancel,
  businessProfileId,
}: GenerateWebsiteModalProps) {
  const [step, setStep] = React.useState<Step>('type');
  const [config, setConfig] = React.useState<GenerationConfig>({
    websiteType: 'COMPANY',
    generateImages: true,
    imageStyle: 'STOCK',
    generateTestimonials: true,
    testimonialCount: 5,
  });

  // Reset step when modal opens
  React.useEffect(() => {
    if (open) {
      setStep(generationTask ? 'generating' : 'type');
    }
  }, [open, generationTask]);

  // Update step when generation starts
  React.useEffect(() => {
    if (generationTask && generationTask.status !== 'COMPLETED' && generationTask.status !== 'FAILED') {
      setStep('generating');
    }
  }, [generationTask]);

  const handleSelectType = (type: WebsiteType) => {
    setConfig((prev) => ({ ...prev, websiteType: type }));
    setStep('options');
  };

  const handleBack = () => {
    if (step === 'options') {
      setStep('type');
    }
  };

  const handleGenerate = () => {
    onGenerate?.(config);
    setStep('generating');
  };

  const handleClose = () => {
    if (step === 'generating' && generationTask && generationTask.status !== 'COMPLETED' && generationTask.status !== 'FAILED') {
      // Don't close while generating
      return;
    }
    onOpenChange(false);
    // Reset after close animation
    setTimeout(() => setStep('type'), 300);
  };

  return (
    <Dialog open={open} onOpenChange={handleClose}>
      <DialogContent className="max-w-2xl">
        <AnimatePresence mode="wait">
          {step === 'type' && (
            <motion.div
              key="type"
              initial={{ opacity: 0, x: -20 }}
              animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: 20 }}
              transition={{ duration: 0.2 }}
            >
              <DialogHeader className="mb-6">
                <DialogTitle className="flex items-center gap-2 text-xl">
                  <Wand2 className="h-5 w-5 text-primary" />
                  Generate Website
                </DialogTitle>
                <DialogDescription>
                  Choose the type of website you want to create. Our AI will generate
                  content based on your business profile.
                </DialogDescription>
              </DialogHeader>

              <div className="grid gap-4 md:grid-cols-2">
                <Card
                  className={cn(
                    'cursor-pointer border-2 transition-all hover:shadow-lg',
                    config.websiteType === 'COMPANY' && 'border-primary'
                  )}
                  onClick={() => handleSelectType('COMPANY')}
                >
                  <CardHeader className="pb-3">
                    <div className="h-12 w-12 rounded-lg bg-blue-100 dark:bg-blue-900/30 flex items-center justify-center mb-2">
                      <Building2 className="h-6 w-6 text-blue-600 dark:text-blue-400" />
                    </div>
                    <CardTitle className="text-lg">Company Website</CardTitle>
                    <CardDescription>
                      Conversion-focused with services, testimonials, and lead forms.
                    </CardDescription>
                  </CardHeader>
                  <CardContent>
                    <div className="flex items-center justify-between text-sm">
                      <span className="text-muted-foreground">Est. time: 2-3 min</span>
                      <ArrowRight className="h-4 w-4 text-muted-foreground" />
                    </div>
                  </CardContent>
                </Card>

                <Card
                  className={cn(
                    'cursor-pointer border-2 transition-all hover:shadow-lg',
                    config.websiteType === 'BLOG' && 'border-primary'
                  )}
                  onClick={() => handleSelectType('BLOG')}
                >
                  <CardHeader className="pb-3">
                    <div className="h-12 w-12 rounded-lg bg-purple-100 dark:bg-purple-900/30 flex items-center justify-center mb-2">
                      <Newspaper className="h-6 w-6 text-purple-600 dark:text-purple-400" />
                    </div>
                    <CardTitle className="text-lg">Blog Website</CardTitle>
                    <CardDescription>
                      SEO-optimized with content structure and initial articles.
                    </CardDescription>
                  </CardHeader>
                  <CardContent>
                    <div className="flex items-center justify-between text-sm">
                      <span className="text-muted-foreground">Est. time: 4-5 min</span>
                      <ArrowRight className="h-4 w-4 text-muted-foreground" />
                    </div>
                  </CardContent>
                </Card>
              </div>
            </motion.div>
          )}

          {step === 'options' && (
            <motion.div
              key="options"
              initial={{ opacity: 0, x: 20 }}
              animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: -20 }}
              transition={{ duration: 0.2 }}
            >
              <DialogHeader className="mb-6">
                <DialogTitle className="flex items-center gap-2 text-xl">
                  <Sparkles className="h-5 w-5 text-primary" />
                  Generation Options
                </DialogTitle>
                <DialogDescription>
                  Customize how your {config.websiteType === 'COMPANY' ? 'company' : 'blog'} website
                  will be generated.
                </DialogDescription>
              </DialogHeader>

              <div className="space-y-6">
                {/* Theme Selection */}
                <div className="space-y-2">
                  <Label className="flex items-center gap-2">
                    <Palette className="h-4 w-4" />
                    Theme
                  </Label>
                  <Select
                    value={config.themeId || 'auto'}
                    onValueChange={(value) => setConfig((prev) => ({ ...prev, themeId: value === 'auto' ? undefined : value }))}
                  >
                    <SelectTrigger>
                      <SelectValue placeholder="Auto-select based on industry" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="auto">Auto-select based on industry</SelectItem>
                      {themes.map((theme) => (
                        <SelectItem key={theme.id} value={theme.id}>
                          {theme.name}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* Image Generation */}
                <div className="space-y-3">
                  <div className="flex items-center space-x-3">
                    <Checkbox
                      id="generateImages"
                      checked={config.generateImages}
                      onCheckedChange={(checked) =>
                        setConfig((prev) => ({ ...prev, generateImages: checked as boolean }))
                      }
                    />
                    <Label htmlFor="generateImages" className="flex items-center gap-2 cursor-pointer">
                      <Image className="h-4 w-4" />
                      Generate Images
                    </Label>
                  </div>
                  {config.generateImages && (
                    <div className="ml-7">
                      <Select
                        value={config.imageStyle}
                        onValueChange={(value) =>
                          setConfig((prev) => ({ ...prev, imageStyle: value as GenerationConfig['imageStyle'] }))
                        }
                      >
                        <SelectTrigger className="w-[200px]">
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="STOCK">Stock Photos</SelectItem>
                          <SelectItem value="AI_GENERATED">AI Generated</SelectItem>
                          <SelectItem value="ILLUSTRATIONS">Illustrations</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                  )}
                </div>

                {/* Testimonials */}
                <div className="space-y-3">
                  <div className="flex items-center space-x-3">
                    <Checkbox
                      id="generateTestimonials"
                      checked={config.generateTestimonials}
                      onCheckedChange={(checked) =>
                        setConfig((prev) => ({ ...prev, generateTestimonials: checked as boolean }))
                      }
                    />
                    <Label htmlFor="generateTestimonials" className="flex items-center gap-2 cursor-pointer">
                      <Users className="h-4 w-4" />
                      Generate Sample Testimonials
                    </Label>
                  </div>
                  {config.generateTestimonials && (
                    <div className="ml-7 flex items-center gap-2">
                      <Label className="text-sm text-muted-foreground">Number:</Label>
                      <Select
                        value={config.testimonialCount.toString()}
                        onValueChange={(value) =>
                          setConfig((prev) => ({ ...prev, testimonialCount: parseInt(value) }))
                        }
                      >
                        <SelectTrigger className="w-[80px]">
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          {[3, 5, 7, 10].map((num) => (
                            <SelectItem key={num} value={num.toString()}>
                              {num}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                    </div>
                  )}
                </div>
              </div>

              <div className="flex justify-between mt-8">
                <Button variant="outline" onClick={handleBack}>
                  <ArrowLeft className="h-4 w-4 mr-2" />
                  Back
                </Button>
                <Button onClick={handleGenerate}>
                  <Wand2 className="h-4 w-4 mr-2" />
                  Generate Website
                </Button>
              </div>
            </motion.div>
          )}

          {step === 'generating' && (
            <motion.div
              key="generating"
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.95 }}
              transition={{ duration: 0.2 }}
            >
              <DialogHeader className="mb-6">
                <DialogTitle className="flex items-center gap-2 text-xl">
                  {generationTask?.status === 'COMPLETED' ? (
                    <>
                      <CheckCircle2 className="h-5 w-5 text-green-500" />
                      Website Generated!
                    </>
                  ) : generationTask?.status === 'FAILED' ? (
                    <>
                      <X className="h-5 w-5 text-red-500" />
                      Generation Failed
                    </>
                  ) : (
                    <>
                      <Loader2 className="h-5 w-5 text-primary animate-spin" />
                      Generating Your Website
                    </>
                  )}
                </DialogTitle>
                <DialogDescription>
                  {generationTask?.status === 'COMPLETED'
                    ? 'Your website is ready to edit and publish.'
                    : generationTask?.status === 'FAILED'
                    ? generationTask?.errorMessage || 'An error occurred during generation.'
                    : 'This may take a few minutes. Please don\'t close this window.'}
                </DialogDescription>
              </DialogHeader>

              <div className="space-y-6">
                {generationTask?.status !== 'COMPLETED' && generationTask?.status !== 'FAILED' && (
                  <>
                    <Progress value={generationTask?.progressPercent || 0} className="h-3" />
                    <div className="flex justify-between text-sm text-muted-foreground">
                      <span>{generationTask?.currentStep || 'Initializing...'}</span>
                      <span>{generationTask?.progressPercent || 0}%</span>
                    </div>

                    {generationTask?.stepsCompleted && generationTask.stepsCompleted.length > 0 && (
                      <div className="space-y-2 max-h-40 overflow-y-auto">
                        {generationTask.stepsCompleted.map((step, index) => (
                          <div key={index} className="flex items-center gap-2 text-sm">
                            <CheckCircle2 className="h-4 w-4 text-green-500 flex-shrink-0" />
                            <span className="text-muted-foreground">{step}</span>
                          </div>
                        ))}
                      </div>
                    )}
                  </>
                )}

                {generationTask?.status === 'COMPLETED' && (
                  <div className="text-center py-4">
                    <CheckCircle2 className="h-16 w-16 text-green-500 mx-auto mb-4" />
                    <p className="text-muted-foreground mb-4">
                      Your {config.websiteType === 'COMPANY' ? 'company' : 'blog'} website has been
                      successfully generated with {generationTask.resultWebsite?.pageCount || 0} pages.
                    </p>
                  </div>
                )}

                {generationTask?.status === 'FAILED' && (
                  <div className="text-center py-4">
                    <X className="h-16 w-16 text-red-500 mx-auto mb-4" />
                    <p className="text-muted-foreground mb-4">
                      {generationTask.errorMessage || 'Something went wrong. Please try again.'}
                    </p>
                  </div>
                )}
              </div>

              <div className="flex justify-end mt-8">
                {generationTask?.status === 'COMPLETED' ? (
                  <Button onClick={handleClose}>
                    Edit Website
                    <ArrowRight className="h-4 w-4 ml-2" />
                  </Button>
                ) : generationTask?.status === 'FAILED' ? (
                  <div className="flex gap-2">
                    <Button variant="outline" onClick={handleClose}>
                      Close
                    </Button>
                    <Button onClick={() => setStep('type')}>
                      Try Again
                    </Button>
                  </div>
                ) : (
                  <Button variant="outline" onClick={onCancel}>
                    Cancel
                  </Button>
                )}
              </div>
            </motion.div>
          )}
        </AnimatePresence>
      </DialogContent>
    </Dialog>
  );
}
