'use client';

import * as React from 'react';
import { useRouter, useSearchParams } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { ArrowLeft, Wand2 } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { GenerationProgress } from '@/components/website/generation';
import { useWebsiteGenerationStatus, useActiveGenerationTask } from '@/hooks/website/useWebsiteGeneration';
import { useCancelGeneration } from '@/hooks/website';

export default function GenerateWebsitePage() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const taskIdParam = searchParams.get('taskId');

  // Get active task from localStorage if no taskId in URL
  const { taskId: storedTaskId, clearTaskId } = useActiveGenerationTask();
  const activeTaskId = taskIdParam || storedTaskId;

  const cancelGeneration = useCancelGeneration();

  // Track generation status
  const {
    task,
    isLoading,
    isComplete,
    isFailed,
    isCancelled,
  } = useWebsiteGenerationStatus(activeTaskId, {
    redirectOnComplete: true,
    onComplete: () => {
      clearTaskId();
    },
    onError: () => {
      // Keep task ID so user can see error and retry
    },
  });

  const handleComplete = () => {
    if (task?.websiteId) {
      clearTaskId();
      router.push(`/websites/${task.websiteId}`);
    }
  };

  const handleRetry = () => {
    clearTaskId();
    router.push('/websites');
  };

  const handleCancel = async () => {
    if (activeTaskId) {
      try {
        await cancelGeneration.mutateAsync(activeTaskId);
        clearTaskId();
        router.push('/websites');
      } catch {
        // Error handled by mutation
      }
    }
  };

  // Redirect if no active task
  React.useEffect(() => {
    if (!activeTaskId && !isLoading) {
      router.push('/websites');
    }
  }, [activeTaskId, isLoading, router]);

  if (!activeTaskId) {
    return null;
  }

  return (
    <div className="container max-w-2xl py-8">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="mb-8"
      >
        <Button variant="ghost" size="sm" asChild className="mb-4">
          <Link href="/websites">
            <ArrowLeft className="h-4 w-4 mr-2" />
            Back to Websites
          </Link>
        </Button>
        <div className="flex items-center gap-3">
          <div className="h-12 w-12 rounded-lg bg-primary/10 flex items-center justify-center">
            <Wand2 className="h-6 w-6 text-primary" />
          </div>
          <div>
            <h1 className="text-2xl font-bold tracking-tight">Website Generation</h1>
            <p className="text-muted-foreground">
              {isComplete
                ? 'Your website has been generated'
                : isFailed || isCancelled
                ? 'Generation did not complete'
                : 'Creating your website with AI'}
            </p>
          </div>
        </div>
      </motion.div>

      {/* Progress Card */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <GenerationProgress
          task={task}
          isLoading={isLoading}
          onComplete={handleComplete}
          onRetry={handleRetry}
          onCancel={handleCancel}
          showActions={true}
        />
      </motion.div>

      {/* Additional Info */}
      {task?.status === 'IN_PROGRESS' && (
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ delay: 0.3 }}
          className="mt-6 p-4 rounded-lg bg-muted/50 text-sm text-muted-foreground"
        >
          <p>
            <strong>Tip:</strong> You can safely navigate away from this page.
            The generation will continue in the background, and you can check
            its status from the Websites dashboard.
          </p>
        </motion.div>
      )}
    </div>
  );
}
