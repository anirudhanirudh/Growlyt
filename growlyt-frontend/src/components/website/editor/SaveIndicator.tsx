'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Loader2,
  CheckCircle2,
  AlertCircle,
  AlertTriangle,
  Cloud,
  CloudOff,
} from 'lucide-react';
import {
  Tooltip,
  TooltipContent,
  TooltipTrigger,
} from '@/components/ui/tooltip';
import { Button } from '@/components/ui/button';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import { cn } from '@/lib/utils';
import type { SaveStatus } from '@/hooks/website/useAutoSave';

interface SaveIndicatorProps {
  status: SaveStatus;
  lastSavedAt: Date | null;
  hasUnsavedChanges: boolean;
  onSave?: () => void;
  onForceSave?: () => void;
  isSaving?: boolean;
  className?: string;
}

const statusConfig: Record<
  SaveStatus,
  { icon: React.ElementType; label: string; color: string; animate?: boolean }
> = {
  idle: { icon: Cloud, label: 'Synced', color: 'text-muted-foreground' },
  saving: { icon: Loader2, label: 'Saving...', color: 'text-primary', animate: true },
  saved: { icon: CheckCircle2, label: 'Saved', color: 'text-green-500' },
  error: { icon: AlertCircle, label: 'Save failed', color: 'text-destructive' },
  conflict: { icon: AlertTriangle, label: 'Conflict', color: 'text-yellow-500' },
};

export function SaveIndicator({
  status,
  lastSavedAt,
  hasUnsavedChanges,
  onSave,
  onForceSave,
  isSaving = false,
  className,
}: SaveIndicatorProps) {
  const [showConflictDialog, setShowConflictDialog] = React.useState(false);

  // Show conflict dialog when conflict detected
  React.useEffect(() => {
    if (status === 'conflict') {
      setShowConflictDialog(true);
    }
  }, [status]);

  const config = statusConfig[status];
  const Icon = config.icon;

  const formatLastSaved = () => {
    if (!lastSavedAt) return null;

    const now = new Date();
    const diff = now.getTime() - lastSavedAt.getTime();

    if (diff < 60000) {
      return 'just now';
    } else if (diff < 3600000) {
      const minutes = Math.floor(diff / 60000);
      return `${minutes}m ago`;
    } else {
      return lastSavedAt.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    }
  };

  const getDisplayStatus = () => {
    if (hasUnsavedChanges && status === 'idle') {
      return 'Unsaved changes';
    }
    if (status === 'saved' || status === 'idle') {
      const lastSaved = formatLastSaved();
      return lastSaved ? `Saved ${lastSaved}` : config.label;
    }
    return config.label;
  };

  const handleRetry = () => {
    onSave?.();
  };

  const handleForceOverwrite = () => {
    setShowConflictDialog(false);
    onForceSave?.();
  };

  const handleDiscardChanges = () => {
    setShowConflictDialog(false);
    // Reload page to get server version
    window.location.reload();
  };

  return (
    <>
      <Tooltip>
        <TooltipTrigger asChild>
          <div
            className={cn(
              'flex items-center gap-2 px-2 py-1 rounded text-sm',
              hasUnsavedChanges && status === 'idle' && 'text-yellow-600 dark:text-yellow-400',
              !hasUnsavedChanges && config.color,
              className
            )}
          >
            <AnimatePresence mode="wait">
              <motion.div
                key={status}
                initial={{ opacity: 0, scale: 0.8 }}
                animate={{ opacity: 1, scale: 1 }}
                exit={{ opacity: 0, scale: 0.8 }}
                transition={{ duration: 0.15 }}
              >
                <Icon
                  className={cn(
                    'h-4 w-4',
                    config.animate && 'animate-spin',
                    hasUnsavedChanges && status === 'idle' && 'text-yellow-500'
                  )}
                />
              </motion.div>
            </AnimatePresence>
            <span className="hidden sm:inline">{getDisplayStatus()}</span>

            {/* Retry button for errors */}
            {status === 'error' && onSave && (
              <Button
                variant="ghost"
                size="sm"
                className="h-6 px-2 text-xs"
                onClick={handleRetry}
                disabled={isSaving}
              >
                Retry
              </Button>
            )}
          </div>
        </TooltipTrigger>
        <TooltipContent>
          <div className="text-center">
            <p className="font-medium">{getDisplayStatus()}</p>
            {lastSavedAt && (
              <p className="text-xs text-muted-foreground">
                Last saved: {lastSavedAt.toLocaleString()}
              </p>
            )}
            {hasUnsavedChanges && (
              <p className="text-xs text-yellow-500 mt-1">
                Changes will be auto-saved in 30 seconds
              </p>
            )}
          </div>
        </TooltipContent>
      </Tooltip>

      {/* Conflict Resolution Dialog */}
      <AlertDialog open={showConflictDialog} onOpenChange={setShowConflictDialog}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle className="flex items-center gap-2">
              <AlertTriangle className="h-5 w-5 text-yellow-500" />
              Edit Conflict Detected
            </AlertDialogTitle>
            <AlertDialogDescription>
              This page has been modified by someone else since you started editing.
              You can either:
              <ul className="list-disc ml-5 mt-2 space-y-1">
                <li>
                  <strong>Overwrite</strong> - Replace their changes with yours
                </li>
                <li>
                  <strong>Discard</strong> - Reload the page and lose your changes
                </li>
              </ul>
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel onClick={handleDiscardChanges}>
              Discard My Changes
            </AlertDialogCancel>
            <AlertDialogAction onClick={handleForceOverwrite}>
              Overwrite Their Changes
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  );
}

/**
 * Compact inline save status for toolbar
 */
interface SaveStatusDotProps {
  status: SaveStatus;
  hasUnsavedChanges: boolean;
  className?: string;
}

export function SaveStatusDot({ status, hasUnsavedChanges, className }: SaveStatusDotProps) {
  const getColor = () => {
    if (status === 'saving') return 'bg-primary animate-pulse';
    if (status === 'saved') return 'bg-green-500';
    if (status === 'error') return 'bg-destructive';
    if (status === 'conflict') return 'bg-yellow-500';
    if (hasUnsavedChanges) return 'bg-yellow-500 animate-pulse';
    return 'bg-muted-foreground/50';
  };

  return (
    <motion.div
      initial={{ scale: 0 }}
      animate={{ scale: 1 }}
      className={cn('h-2 w-2 rounded-full', getColor(), className)}
    />
  );
}
