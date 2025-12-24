'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Loader2,
  CheckCircle2,
  XCircle,
  AlertCircle,
  ArrowRight,
  RefreshCw,
  Wand2,
  Globe,
  FileText,
  Palette,
  Image,
  Users,
  Search,
  Settings,
} from 'lucide-react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Progress } from '@/components/ui/progress';
import { Skeleton } from '@/components/ui/skeleton';
import { cn } from '@/lib/utils';
import type { GenerationTask, GenerationStatus } from '@/types/models';

interface GenerationProgressProps {
  task: GenerationTask | null | undefined;
  isLoading?: boolean;
  onComplete?: () => void;
  onRetry?: () => void;
  onCancel?: () => void;
  showActions?: boolean;
  className?: string;
}

// Map step names to icons
const stepIcons: Record<string, React.ElementType> = {
  'Analyzing business profile': Search,
  'Generating website structure': Globe,
  'Creating homepage content': FileText,
  'Creating about page': FileText,
  'Creating services page': FileText,
  'Creating contact page': FileText,
  'Generating testimonials': Users,
  'Generating images': Image,
  'Applying theme': Palette,
  'Configuring SEO': Search,
  'Finalizing website': Settings,
};

function getStepIcon(step: string): React.ElementType {
  // Try exact match first
  if (stepIcons[step]) return stepIcons[step];

  // Try partial matches
  const lowerStep = step.toLowerCase();
  if (lowerStep.includes('page') || lowerStep.includes('content')) return FileText;
  if (lowerStep.includes('image')) return Image;
  if (lowerStep.includes('theme') || lowerStep.includes('style')) return Palette;
  if (lowerStep.includes('testimonial')) return Users;
  if (lowerStep.includes('seo')) return Search;
  if (lowerStep.includes('website') || lowerStep.includes('structure')) return Globe;

  return CheckCircle2;
}

const statusConfig: Record<GenerationStatus, { label: string; icon: React.ElementType; color: string }> = {
  PENDING: { label: 'Queued', icon: Loader2, color: 'text-muted-foreground' },
  IN_PROGRESS: { label: 'Generating', icon: Loader2, color: 'text-primary' },
  COMPLETED: { label: 'Complete', icon: CheckCircle2, color: 'text-green-500' },
  FAILED: { label: 'Failed', icon: XCircle, color: 'text-destructive' },
  CANCELLED: { label: 'Cancelled', icon: AlertCircle, color: 'text-muted-foreground' },
};

export function GenerationProgress({
  task,
  isLoading = false,
  onComplete,
  onRetry,
  onCancel,
  showActions = true,
  className,
}: GenerationProgressProps) {
  if (isLoading) {
    return <GenerationProgressSkeleton />;
  }

  if (!task) {
    return (
      <Card className={cn('', className)}>
        <CardContent className="py-12 text-center">
          <AlertCircle className="h-12 w-12 text-muted-foreground mx-auto mb-4" />
          <p className="text-muted-foreground">No generation task found</p>
        </CardContent>
      </Card>
    );
  }

  const status = statusConfig[task.status];
  const StatusIcon = status.icon;
  const isTerminal = task.status === 'COMPLETED' || task.status === 'FAILED' || task.status === 'CANCELLED';

  return (
    <Card className={cn('', className)}>
      <CardHeader>
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div
              className={cn(
                'h-10 w-10 rounded-full flex items-center justify-center',
                task.status === 'COMPLETED' && 'bg-green-100 dark:bg-green-900/30',
                task.status === 'FAILED' && 'bg-destructive/10',
                task.status === 'IN_PROGRESS' && 'bg-primary/10',
                task.status === 'PENDING' && 'bg-muted',
                task.status === 'CANCELLED' && 'bg-muted'
              )}
            >
              <StatusIcon
                className={cn(
                  'h-5 w-5',
                  status.color,
                  (task.status === 'IN_PROGRESS' || task.status === 'PENDING') && 'animate-spin'
                )}
              />
            </div>
            <div>
              <CardTitle className="text-lg">
                {task.status === 'COMPLETED'
                  ? 'Website Generated!'
                  : task.status === 'FAILED'
                  ? 'Generation Failed'
                  : task.status === 'CANCELLED'
                  ? 'Generation Cancelled'
                  : 'Generating Your Website'}
              </CardTitle>
              <CardDescription>
                {task.status === 'COMPLETED'
                  ? 'Your website is ready to edit and publish'
                  : task.status === 'FAILED'
                  ? task.errorMessage || 'An error occurred during generation'
                  : task.status === 'CANCELLED'
                  ? 'The generation was cancelled'
                  : task.currentStep || 'Initializing...'}
              </CardDescription>
            </div>
          </div>

          {task.status === 'IN_PROGRESS' && task.estimatedTimeRemaining && (
            <div className="text-sm text-muted-foreground">
              ~{Math.ceil(task.estimatedTimeRemaining / 60)}min remaining
            </div>
          )}
        </div>
      </CardHeader>

      <CardContent className="space-y-6">
        {/* Progress Bar */}
        {!isTerminal && (
          <div className="space-y-2">
            <div className="flex justify-between text-sm">
              <span className="text-muted-foreground">Progress</span>
              <span className="font-medium">{task.progressPercent}%</span>
            </div>
            <Progress value={task.progressPercent} className="h-3" />
          </div>
        )}

        {/* Completed Steps */}
        {task.stepsCompleted && task.stepsCompleted.length > 0 && (
          <div className="space-y-3">
            <h4 className="text-sm font-medium text-muted-foreground">Steps Completed</h4>
            <div className="space-y-2 max-h-48 overflow-y-auto pr-2">
              <AnimatePresence mode="popLayout">
                {task.stepsCompleted.map((step, index) => {
                  const StepIcon = getStepIcon(step);
                  return (
                    <motion.div
                      key={step}
                      initial={{ opacity: 0, x: -10 }}
                      animate={{ opacity: 1, x: 0 }}
                      transition={{ delay: index * 0.05 }}
                      className="flex items-center gap-3 p-2 rounded-lg bg-muted/50"
                    >
                      <div className="h-8 w-8 rounded-full bg-green-100 dark:bg-green-900/30 flex items-center justify-center flex-shrink-0">
                        <StepIcon className="h-4 w-4 text-green-600 dark:text-green-400" />
                      </div>
                      <span className="text-sm flex-1">{step}</span>
                      <CheckCircle2 className="h-4 w-4 text-green-500 flex-shrink-0" />
                    </motion.div>
                  );
                })}
              </AnimatePresence>
            </div>
          </div>
        )}

        {/* Current Step Animation */}
        {task.status === 'IN_PROGRESS' && task.currentStep && (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            className="flex items-center gap-3 p-3 rounded-lg border border-primary/20 bg-primary/5"
          >
            <div className="h-8 w-8 rounded-full bg-primary/20 flex items-center justify-center flex-shrink-0">
              <Loader2 className="h-4 w-4 text-primary animate-spin" />
            </div>
            <span className="text-sm font-medium">{task.currentStep}</span>
          </motion.div>
        )}

        {/* Completion Message */}
        {task.status === 'COMPLETED' && task.resultWebsite && (
          <motion.div
            initial={{ opacity: 0, scale: 0.95 }}
            animate={{ opacity: 1, scale: 1 }}
            className="p-4 rounded-lg bg-green-50 dark:bg-green-900/20 border border-green-200 dark:border-green-800"
          >
            <div className="flex items-center gap-3">
              <Globe className="h-8 w-8 text-green-600 dark:text-green-400" />
              <div>
                <p className="font-medium text-green-900 dark:text-green-100">
                  {task.resultWebsite.name}
                </p>
                <p className="text-sm text-green-700 dark:text-green-300">
                  {task.resultWebsite.pageCount} pages created
                </p>
              </div>
            </div>
          </motion.div>
        )}

        {/* Error Message */}
        {task.status === 'FAILED' && (
          <motion.div
            initial={{ opacity: 0, scale: 0.95 }}
            animate={{ opacity: 1, scale: 1 }}
            className="p-4 rounded-lg bg-destructive/10 border border-destructive/20"
          >
            <div className="flex items-start gap-3">
              <XCircle className="h-5 w-5 text-destructive flex-shrink-0 mt-0.5" />
              <div>
                <p className="font-medium text-destructive">Generation Failed</p>
                <p className="text-sm text-muted-foreground mt-1">
                  {task.errorMessage || 'An unexpected error occurred. Please try again.'}
                </p>
              </div>
            </div>
          </motion.div>
        )}

        {/* Action Buttons */}
        {showActions && (
          <div className="flex justify-end gap-2 pt-4 border-t">
            {task.status === 'COMPLETED' && onComplete && (
              <Button onClick={onComplete}>
                Edit Website
                <ArrowRight className="h-4 w-4 ml-2" />
              </Button>
            )}

            {task.status === 'FAILED' && (
              <>
                {onRetry && (
                  <Button variant="outline" onClick={onRetry}>
                    <RefreshCw className="h-4 w-4 mr-2" />
                    Try Again
                  </Button>
                )}
              </>
            )}

            {(task.status === 'IN_PROGRESS' || task.status === 'PENDING') && onCancel && (
              <Button variant="outline" onClick={onCancel}>
                Cancel
              </Button>
            )}
          </div>
        )}
      </CardContent>
    </Card>
  );
}

export function GenerationProgressSkeleton() {
  return (
    <Card>
      <CardHeader>
        <div className="flex items-center gap-3">
          <Skeleton className="h-10 w-10 rounded-full" />
          <div>
            <Skeleton className="h-5 w-48 mb-2" />
            <Skeleton className="h-4 w-32" />
          </div>
        </div>
      </CardHeader>
      <CardContent className="space-y-6">
        <div className="space-y-2">
          <div className="flex justify-between">
            <Skeleton className="h-4 w-16" />
            <Skeleton className="h-4 w-8" />
          </div>
          <Skeleton className="h-3 w-full" />
        </div>
        <div className="space-y-3">
          <Skeleton className="h-4 w-32" />
          <Skeleton className="h-12 w-full rounded-lg" />
          <Skeleton className="h-12 w-full rounded-lg" />
          <Skeleton className="h-12 w-full rounded-lg" />
        </div>
      </CardContent>
    </Card>
  );
}

/**
 * Compact inline generation progress for cards/lists
 */
interface GenerationProgressInlineProps {
  task: GenerationTask | null | undefined;
  className?: string;
}

export function GenerationProgressInline({ task, className }: GenerationProgressInlineProps) {
  if (!task || task.status === 'COMPLETED' || task.status === 'CANCELLED') {
    return null;
  }

  const isGenerating = task.status === 'IN_PROGRESS' || task.status === 'PENDING';

  return (
    <div className={cn('space-y-2', className)}>
      <div className="flex items-center gap-2 text-sm">
        {isGenerating ? (
          <>
            <Loader2 className="h-4 w-4 animate-spin text-primary" />
            <span className="text-muted-foreground">{task.currentStep || 'Generating...'}</span>
          </>
        ) : task.status === 'FAILED' ? (
          <>
            <XCircle className="h-4 w-4 text-destructive" />
            <span className="text-destructive">Generation failed</span>
          </>
        ) : null}
      </div>
      {isGenerating && (
        <Progress value={task.progressPercent} className="h-1.5" />
      )}
    </div>
  );
}
