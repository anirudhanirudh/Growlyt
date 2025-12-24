/**
 * Auto-save hook for page editor with conflict detection
 */
import * as React from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { websiteApi } from '@/lib/api/website';
import type { UpdatePageRequest } from '@/lib/api/website';
import type { WebsitePage } from '@/types/models';
import { toast } from 'sonner';
import { websiteKeys } from './useWebsites';

const AUTO_SAVE_INTERVAL = 30000; // 30 seconds
const DEBOUNCE_DELAY = 1000; // 1 second debounce

export type SaveStatus = 'idle' | 'saving' | 'saved' | 'error' | 'conflict';

interface UseAutoSaveOptions {
  /** Auto-save interval in milliseconds (default: 30000) */
  interval?: number;
  /** Debounce delay in milliseconds (default: 1000) */
  debounceDelay?: number;
  /** Callback when save succeeds */
  onSave?: (page: WebsitePage) => void;
  /** Callback when conflict detected */
  onConflict?: (serverVersion: number, localVersion: number) => void;
  /** Whether auto-save is enabled */
  enabled?: boolean;
}

interface UseAutoSaveReturn {
  /** Current save status */
  status: SaveStatus;
  /** Last saved timestamp */
  lastSavedAt: Date | null;
  /** Whether there are unsaved changes */
  hasUnsavedChanges: boolean;
  /** Mark content as changed */
  markChanged: () => void;
  /** Reset change tracking */
  resetChanges: () => void;
  /** Manually trigger save */
  save: () => Promise<void>;
  /** Force save (ignore conflicts) */
  forceSave: () => Promise<void>;
  /** Whether currently saving */
  isSaving: boolean;
  /** Last error message */
  error: string | null;
  /** Server version for conflict detection */
  serverVersion: number | null;
}

export function useAutoSave(
  websiteId: string,
  pageId: string,
  getContent: () => UpdatePageRequest,
  options: UseAutoSaveOptions = {}
): UseAutoSaveReturn {
  const {
    interval = AUTO_SAVE_INTERVAL,
    debounceDelay = DEBOUNCE_DELAY,
    onSave,
    onConflict,
    enabled = true,
  } = options;

  const queryClient = useQueryClient();

  // State
  const [status, setStatus] = React.useState<SaveStatus>('idle');
  const [lastSavedAt, setLastSavedAt] = React.useState<Date | null>(null);
  const [hasUnsavedChanges, setHasUnsavedChanges] = React.useState(false);
  const [error, setError] = React.useState<string | null>(null);
  const [serverVersion, setServerVersion] = React.useState<number | null>(null);

  // Refs for debouncing and intervals
  const debounceTimerRef = React.useRef<NodeJS.Timeout | null>(null);
  const autoSaveTimerRef = React.useRef<NodeJS.Timeout | null>(null);
  const localVersionRef = React.useRef<number>(0);

  // Save mutation
  const saveMutation = useMutation({
    mutationFn: async (data: UpdatePageRequest & { force?: boolean }) => {
      const response = await websiteApi.updatePage(websiteId, pageId, data);
      return response;
    },
    onSuccess: (page) => {
      setStatus('saved');
      setLastSavedAt(new Date());
      setHasUnsavedChanges(false);
      setError(null);
      setServerVersion(page.version);
      localVersionRef.current = page.version;

      // Invalidate queries
      queryClient.invalidateQueries({ queryKey: websiteKeys.page(websiteId, pageId) });

      onSave?.(page);

      // Reset to idle after a moment
      setTimeout(() => {
        setStatus((prev) => (prev === 'saved' ? 'idle' : prev));
      }, 2000);
    },
    onError: (err: Error & { response?: { status?: number; data?: { version?: number } } }) => {
      // Check for conflict error (409)
      if (err.response?.status === 409) {
        const newServerVersion = err.response?.data?.version;
        if (newServerVersion) {
          setStatus('conflict');
          setServerVersion(newServerVersion);
          onConflict?.(newServerVersion, localVersionRef.current);
          toast.error('Conflict detected: The page was modified by someone else.');
        }
      } else {
        setStatus('error');
        setError(err.message || 'Failed to save changes');
        toast.error('Failed to save changes');
      }
    },
  });

  // Mark content as changed
  const markChanged = React.useCallback(() => {
    setHasUnsavedChanges(true);
    setStatus('idle');
  }, []);

  // Reset changes tracking
  const resetChanges = React.useCallback(() => {
    setHasUnsavedChanges(false);
    setStatus('idle');
    setError(null);
  }, []);

  // Save function
  const save = React.useCallback(async () => {
    if (!hasUnsavedChanges) return;

    setStatus('saving');
    const content = getContent();

    try {
      await saveMutation.mutateAsync(content);
    } catch {
      // Error handled by mutation
    }
  }, [hasUnsavedChanges, getContent, saveMutation]);

  // Force save (ignore conflicts)
  const forceSave = React.useCallback(async () => {
    setStatus('saving');
    const content = getContent();

    try {
      await saveMutation.mutateAsync({ ...content, force: true });
    } catch {
      // Error handled by mutation
    }
  }, [getContent, saveMutation]);

  // Debounced save trigger
  const debouncedSave = React.useCallback(() => {
    if (debounceTimerRef.current) {
      clearTimeout(debounceTimerRef.current);
    }

    debounceTimerRef.current = setTimeout(() => {
      if (hasUnsavedChanges && enabled) {
        save();
      }
    }, debounceDelay);
  }, [hasUnsavedChanges, enabled, save, debounceDelay]);

  // Auto-save interval
  React.useEffect(() => {
    if (!enabled || !hasUnsavedChanges) {
      return;
    }

    autoSaveTimerRef.current = setInterval(() => {
      if (hasUnsavedChanges && status !== 'saving') {
        save();
      }
    }, interval);

    return () => {
      if (autoSaveTimerRef.current) {
        clearInterval(autoSaveTimerRef.current);
      }
    };
  }, [enabled, hasUnsavedChanges, interval, save, status]);

  // Cleanup on unmount
  React.useEffect(() => {
    return () => {
      if (debounceTimerRef.current) {
        clearTimeout(debounceTimerRef.current);
      }
      if (autoSaveTimerRef.current) {
        clearInterval(autoSaveTimerRef.current);
      }
    };
  }, []);

  // Warn before leaving with unsaved changes
  React.useEffect(() => {
    const handleBeforeUnload = (e: BeforeUnloadEvent) => {
      if (hasUnsavedChanges) {
        e.preventDefault();
        e.returnValue = '';
      }
    };

    window.addEventListener('beforeunload', handleBeforeUnload);
    return () => window.removeEventListener('beforeunload', handleBeforeUnload);
  }, [hasUnsavedChanges]);

  return {
    status,
    lastSavedAt,
    hasUnsavedChanges,
    markChanged,
    resetChanges,
    save,
    forceSave,
    isSaving: saveMutation.isPending,
    error,
    serverVersion,
  };
}

/**
 * Hook for tracking save status with UI indicator
 */
interface SaveIndicatorProps {
  status: SaveStatus;
  lastSavedAt: Date | null;
  hasUnsavedChanges: boolean;
}

export function useSaveIndicator({
  status,
  lastSavedAt,
  hasUnsavedChanges,
}: SaveIndicatorProps) {
  const formatLastSaved = React.useCallback(() => {
    if (!lastSavedAt) return null;

    const now = new Date();
    const diff = now.getTime() - lastSavedAt.getTime();

    if (diff < 60000) {
      return 'Saved just now';
    } else if (diff < 3600000) {
      const minutes = Math.floor(diff / 60000);
      return `Saved ${minutes}m ago`;
    } else {
      return `Saved at ${lastSavedAt.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`;
    }
  }, [lastSavedAt]);

  const getMessage = React.useCallback(() => {
    switch (status) {
      case 'saving':
        return 'Saving...';
      case 'saved':
        return 'All changes saved';
      case 'error':
        return 'Failed to save';
      case 'conflict':
        return 'Conflict detected';
      default:
        if (hasUnsavedChanges) {
          return 'Unsaved changes';
        }
        return formatLastSaved();
    }
  }, [status, hasUnsavedChanges, formatLastSaved]);

  const getColor = React.useCallback(() => {
    switch (status) {
      case 'saving':
        return 'text-muted-foreground';
      case 'saved':
        return 'text-green-600 dark:text-green-400';
      case 'error':
        return 'text-destructive';
      case 'conflict':
        return 'text-yellow-600 dark:text-yellow-400';
      default:
        if (hasUnsavedChanges) {
          return 'text-yellow-600 dark:text-yellow-400';
        }
        return 'text-muted-foreground';
    }
  }, [status, hasUnsavedChanges]);

  return {
    message: getMessage(),
    color: getColor(),
    showIndicator: status !== 'idle' || hasUnsavedChanges || lastSavedAt !== null,
  };
}

export default useAutoSave;
