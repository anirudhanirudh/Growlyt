'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Rocket,
  Check,
  FileText,
  Loader2,
  CheckCircle2,
  XCircle,
  RefreshCcw,
} from 'lucide-react';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogDescription,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { Checkbox } from '@/components/ui/checkbox';
import { Label } from '@/components/ui/label';
import { Progress } from '@/components/ui/progress';
import type { PageListItem, PublishStatusType } from '@/types/models';
import { cn } from '@/lib/utils';

interface PublishConfirmModalProps {
  isOpen: boolean;
  onClose: () => void;
  pages: PageListItem[];
  onPublish: (options: { purgeCache: boolean }) => Promise<void>;
}

type PublishStep = 'confirm' | 'publishing' | 'success' | 'error';

export function PublishConfirmModal({
  isOpen,
  onClose,
  pages,
  onPublish,
}: PublishConfirmModalProps) {
  const [step, setStep] = React.useState<PublishStep>('confirm');
  const [selectedPages, setSelectedPages] = React.useState<Set<string>>(
    new Set(pages.map((p) => p.id))
  );
  const [purgeCache, setPurgeCache] = React.useState(true);
  const [progress, setProgress] = React.useState(0);
  const [error, setError] = React.useState<string | null>(null);

  const resetState = () => {
    setStep('confirm');
    setSelectedPages(new Set(pages.map((p) => p.id)));
    setPurgeCache(true);
    setProgress(0);
    setError(null);
  };

  const handleClose = () => {
    if (step !== 'publishing') {
      resetState();
      onClose();
    }
  };

  const handleTogglePage = (pageId: string) => {
    setSelectedPages((prev) => {
      const newSet = new Set(prev);
      if (newSet.has(pageId)) {
        newSet.delete(pageId);
      } else {
        newSet.add(pageId);
      }
      return newSet;
    });
  };

  const handleToggleAll = () => {
    if (selectedPages.size === pages.length) {
      setSelectedPages(new Set());
    } else {
      setSelectedPages(new Set(pages.map((p) => p.id)));
    }
  };

  const handlePublish = async () => {
    setStep('publishing');
    setProgress(0);
    setError(null);

    // Simulate progress
    const progressInterval = setInterval(() => {
      setProgress((prev) => Math.min(prev + 10, 90));
    }, 200);

    try {
      await onPublish({ purgeCache });
      clearInterval(progressInterval);
      setProgress(100);
      setStep('success');
    } catch (err) {
      clearInterval(progressInterval);
      setError((err as Error).message || 'Failed to publish');
      setStep('error');
    }
  };

  const handleRetry = () => {
    setStep('confirm');
    setError(null);
    setProgress(0);
  };

  return (
    <Dialog open={isOpen} onOpenChange={handleClose}>
      <DialogContent className="max-w-md">
        <AnimatePresence mode="wait">
          {step === 'confirm' && (
            <motion.div
              key="confirm"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
            >
              <DialogHeader>
                <DialogTitle className="flex items-center gap-2">
                  <Rocket className="h-5 w-5" />
                  Publish Changes
                </DialogTitle>
                <DialogDescription>
                  You're about to publish {selectedPages.size} {selectedPages.size === 1 ? 'change' : 'changes'}.
                </DialogDescription>
              </DialogHeader>

              <div className="mt-4 space-y-4">
                {/* Page selection */}
                <div className="space-y-2">
                  <div className="flex items-center justify-between">
                    <Label className="text-sm font-medium">Pages to publish</Label>
                    <Button
                      variant="ghost"
                      size="sm"
                      onClick={handleToggleAll}
                    >
                      {selectedPages.size === pages.length ? 'Deselect All' : 'Select All'}
                    </Button>
                  </div>
                  <div className="max-h-48 overflow-auto border rounded-lg">
                    {pages.map((page) => (
                      <div
                        key={page.id}
                        className="flex items-center gap-3 p-3 border-b last:border-b-0 hover:bg-muted/50 cursor-pointer"
                        onClick={() => handleTogglePage(page.id)}
                      >
                        <Checkbox
                          checked={selectedPages.has(page.id)}
                          onCheckedChange={() => handleTogglePage(page.id)}
                        />
                        <FileText className="h-4 w-4 text-muted-foreground" />
                        <span className="text-sm">{page.title}</span>
                      </div>
                    ))}
                  </div>
                </div>

                {/* Options */}
                <div className="flex items-center gap-2">
                  <Checkbox
                    id="purgeCache"
                    checked={purgeCache}
                    onCheckedChange={(checked) => setPurgeCache(checked as boolean)}
                  />
                  <Label htmlFor="purgeCache" className="text-sm font-normal cursor-pointer">
                    Clear CDN cache after publish
                  </Label>
                </div>

                {/* Actions */}
                <div className="flex items-center justify-end gap-2 pt-4">
                  <Button variant="outline" onClick={handleClose}>
                    Cancel
                  </Button>
                  <Button
                    onClick={handlePublish}
                    disabled={selectedPages.size === 0}
                  >
                    <Rocket className="h-4 w-4 mr-2" />
                    Publish ({selectedPages.size})
                  </Button>
                </div>
              </div>
            </motion.div>
          )}

          {step === 'publishing' && (
            <motion.div
              key="publishing"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
              className="py-8 text-center"
            >
              <motion.div
                animate={{ rotate: 360 }}
                transition={{ duration: 2, repeat: Infinity, ease: 'linear' }}
                className="h-16 w-16 rounded-full bg-primary/10 flex items-center justify-center mx-auto mb-4"
              >
                <Loader2 className="h-8 w-8 text-primary" />
              </motion.div>
              <h3 className="text-lg font-semibold mb-2">Publishing...</h3>
              <p className="text-sm text-muted-foreground mb-4">
                Please wait while your changes are being published.
              </p>
              <Progress value={progress} className="w-full max-w-xs mx-auto" />
            </motion.div>
          )}

          {step === 'success' && (
            <motion.div
              key="success"
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0 }}
              className="py-8 text-center"
            >
              <motion.div
                initial={{ scale: 0 }}
                animate={{ scale: 1 }}
                transition={{ delay: 0.2, type: 'spring' }}
                className="h-16 w-16 rounded-full bg-green-100 dark:bg-green-900/30 flex items-center justify-center mx-auto mb-4"
              >
                <CheckCircle2 className="h-8 w-8 text-green-600" />
              </motion.div>
              <h3 className="text-lg font-semibold mb-2">Published Successfully!</h3>
              <p className="text-sm text-muted-foreground mb-6">
                Your {selectedPages.size} {selectedPages.size === 1 ? 'change has' : 'changes have'} been published.
              </p>
              <Button onClick={handleClose}>Done</Button>
            </motion.div>
          )}

          {step === 'error' && (
            <motion.div
              key="error"
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0 }}
              className="py-8 text-center"
            >
              <motion.div
                initial={{ scale: 0 }}
                animate={{ scale: 1 }}
                transition={{ delay: 0.2, type: 'spring' }}
                className="h-16 w-16 rounded-full bg-red-100 dark:bg-red-900/30 flex items-center justify-center mx-auto mb-4"
              >
                <XCircle className="h-8 w-8 text-red-600" />
              </motion.div>
              <h3 className="text-lg font-semibold mb-2">Publishing Failed</h3>
              <p className="text-sm text-muted-foreground mb-2">
                Something went wrong while publishing your changes.
              </p>
              {error && (
                <p className="text-sm text-red-600 mb-6">{error}</p>
              )}
              <div className="flex items-center justify-center gap-2">
                <Button variant="outline" onClick={handleClose}>
                  Cancel
                </Button>
                <Button onClick={handleRetry}>
                  <RefreshCcw className="h-4 w-4 mr-2" />
                  Try Again
                </Button>
              </div>
            </motion.div>
          )}
        </AnimatePresence>
      </DialogContent>
    </Dialog>
  );
}
