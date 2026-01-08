'use client';

import { forwardRef, useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Lightbulb,
  AlertTriangle,
  TrendingUp,
  Bell,
  X,
  ChevronRight,
  ChevronLeft,
  Loader2,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { cn } from '@/lib/utils';
import { useSuggestions, useAlerts, useSuggestionActions } from '@/hooks/assistant';
import { useAssistantStore } from '@/stores/assistantStore';
import type { Suggestion } from '@/types/assistant';

/**
 * Panel showing AI-generated suggestions and alerts
 */
export function SuggestionsPanel() {
  const [mounted, setMounted] = useState(false);
  const { data: suggestions, isLoading: isLoadingSuggestions } = useSuggestions();
  const { data: alerts, isLoading: isLoadingAlerts } = useAlerts();
  const { actOnSuggestion, dismissSuggestion, isActing, isDismissing } = useSuggestionActions();
  const { isSuggestionsPanelOpen, toggleSuggestionsPanel } = useAssistantStore();

  // Prevent hydration mismatch by only rendering after mount
  useEffect(() => {
    setMounted(true);
  }, []);

  const allItems = [
    ...(alerts || []),
    ...(suggestions || []),
  ].slice(0, 5);

  const isLoading = isLoadingSuggestions || isLoadingAlerts;

  // Don't render until mounted to avoid hydration mismatch
  if (!mounted) {
    return null;
  }

  return (
    <>
      {/* Toggle button when closed */}
      {!isSuggestionsPanelOpen && (
        <button
          onClick={toggleSuggestionsPanel}
          className="fixed right-0 top-1/2 -translate-y-1/2 z-20 bg-primary text-primary-foreground rounded-l-lg p-2 shadow-lg hover:bg-primary/90 transition-colors"
        >
          <div className="flex items-center gap-1">
            <ChevronLeft className="h-4 w-4" />
            <Lightbulb className="h-4 w-4" />
            {allItems.length > 0 && (
              <Badge variant="secondary" className="text-xs">
                {allItems.length}
              </Badge>
            )}
          </div>
        </button>
      )}

      {/* Panel */}
      <AnimatePresence>
        {isSuggestionsPanelOpen && (
          <motion.aside
            initial={{ width: 0, opacity: 0 }}
            animate={{ width: 320, opacity: 1 }}
            exit={{ width: 0, opacity: 0 }}
            transition={{ duration: 0.2 }}
            className="border-l bg-muted/30 flex flex-col overflow-hidden"
          >
            <div className="p-4 border-b flex items-center justify-between">
              <div className="flex items-center gap-2">
                <Lightbulb className="h-5 w-5 text-primary" />
                <h2 className="font-semibold">AI Insights</h2>
                {allItems.length > 0 && (
                  <Badge variant="secondary">{allItems.length}</Badge>
                )}
              </div>
              <Button variant="ghost" size="icon" onClick={toggleSuggestionsPanel}>
                <ChevronRight className="h-4 w-4" />
              </Button>
            </div>

            <div className="flex-1 overflow-auto p-4 space-y-3">
              {isLoading ? (
                <div className="space-y-3">
                  {[...Array(3)].map((_, i) => (
                    <Skeleton key={i} className="h-32 w-full" />
                  ))}
                </div>
              ) : allItems.length === 0 ? (
                <div className="text-center py-8">
                  <Lightbulb className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                  <p className="text-sm text-muted-foreground">
                    No suggestions at the moment.
                    <br />
                    Check back later!
                  </p>
                </div>
              ) : (
                <AnimatePresence mode="popLayout">
                  {allItems.map((item) => (
                    <SuggestionCard
                      key={item.id}
                      suggestion={item}
                      onAct={() => actOnSuggestion(item.id)}
                      onDismiss={() => dismissSuggestion(item.id)}
                      isActing={isActing}
                      isDismissing={isDismissing}
                    />
                  ))}
                </AnimatePresence>
              )}
            </div>
          </motion.aside>
        )}
      </AnimatePresence>
    </>
  );
}

interface SuggestionCardProps {
  suggestion: Suggestion;
  onAct: () => void;
  onDismiss: () => void;
  isActing: boolean;
  isDismissing: boolean;
}

/**
 * Individual suggestion card - wrapped with forwardRef for AnimatePresence compatibility
 */
const SuggestionCard = forwardRef<HTMLDivElement, SuggestionCardProps>(
  ({ suggestion, onAct, onDismiss, isActing, isDismissing }, ref) => {
    const getTypeIcon = (type: string) => {
      switch (type) {
        case 'alert':
          return <AlertTriangle className="h-4 w-4 text-red-500" />;
        case 'recommendation':
          return <TrendingUp className="h-4 w-4 text-blue-500" />;
        case 'reminder':
          return <Bell className="h-4 w-4 text-yellow-500" />;
        default:
          return <Lightbulb className="h-4 w-4 text-green-500" />;
      }
    };

    const getCategoryColor = (category: string) => {
      switch (category) {
        case 'seo':
          return 'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-200';
        case 'content':
          return 'bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200';
        case 'leads':
          return 'bg-purple-100 text-purple-800 dark:bg-purple-900 dark:text-purple-200';
        case 'traffic':
          return 'bg-orange-100 text-orange-800 dark:bg-orange-900 dark:text-orange-200';
        case 'competitor':
          return 'bg-red-100 text-red-800 dark:bg-red-900 dark:text-red-200';
        default:
          return 'bg-gray-100 text-gray-800 dark:bg-gray-800 dark:text-gray-200';
      }
    };

    const getPriorityIndicator = (priority: number) => {
      if (priority >= 75) return 'border-l-red-500';
      if (priority >= 50) return 'border-l-yellow-500';
      return 'border-l-green-500';
    };

    return (
      <motion.div
        ref={ref}
        layout
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        exit={{ opacity: 0, x: 100 }}
        className={cn(
          'bg-background rounded-lg border-l-4 shadow-sm',
          getPriorityIndicator(suggestion.priority)
        )}
      >
        <div className="p-3 space-y-2">
          <div className="flex items-start justify-between gap-2">
            <div className="flex items-center gap-2">
              {getTypeIcon(suggestion.type)}
              <span
                className={cn(
                  'text-xs px-2 py-0.5 rounded-full capitalize',
                  getCategoryColor(suggestion.category)
                )}
              >
                {suggestion.category}
              </span>
            </div>
            <button
              onClick={onDismiss}
              disabled={isDismissing}
              className="text-muted-foreground hover:text-foreground transition-colors"
            >
              {isDismissing ? (
                <Loader2 className="h-4 w-4 animate-spin" />
              ) : (
                <X className="h-4 w-4" />
              )}
            </button>
          </div>

          <h3 className="font-medium text-sm">{suggestion.title}</h3>
          <p className="text-xs text-muted-foreground line-clamp-2">
            {suggestion.content}
          </p>

          {suggestion.suggestedActions && suggestion.suggestedActions.length > 0 && (
            <div className="flex flex-wrap gap-1 pt-1">
              {suggestion.suggestedActions.slice(0, 2).map((action, index) => (
                <Button
                  key={index}
                  variant="secondary"
                  size="sm"
                  className="h-7 text-xs"
                  onClick={onAct}
                  disabled={isActing}
                >
                  {isActing ? (
                    <Loader2 className="h-3 w-3 animate-spin mr-1" />
                  ) : null}
                  {action.label}
                </Button>
              ))}
            </div>
          )}
        </div>
      </motion.div>
    );
  }
);

SuggestionCard.displayName = 'SuggestionCard';
