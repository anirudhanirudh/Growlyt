'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Play,
  X,
  AlertTriangle,
  Shield,
  CheckCircle2,
  Loader2,
  Edit2,
} from 'lucide-react';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogDescription,
  DialogFooter,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Badge } from '@/components/ui/badge';
import { usePendingActions, useActionConfirmation } from '@/hooks/assistant';
import type { Action } from '@/types/assistant';

/**
 * Modal for confirming AI-initiated actions
 */
export function ActionConfirmationModal() {
  const { data: pendingActions, isLoading } = usePendingActions();
  const { confirmAction, cancelAction, isConfirming, isCancelling } = useActionConfirmation();
  const [editingParams, setEditingParams] = useState<Record<string, unknown>>({});
  const [showEditMode, setShowEditMode] = useState(false);

  const currentAction = pendingActions?.[0];
  const isOpen = !!currentAction;

  const handleConfirm = () => {
    if (!currentAction) return;
    confirmAction({
      actionId: currentAction.id,
      request: showEditMode ? { modifications: editingParams } : undefined,
    });
    setEditingParams({});
    setShowEditMode(false);
  };

  const handleCancel = () => {
    if (!currentAction) return;
    cancelAction(currentAction.id);
    setEditingParams({});
    setShowEditMode(false);
  };

  const getRiskIcon = (level: string) => {
    switch (level) {
      case 'high':
        return <AlertTriangle className="h-5 w-5 text-red-500" />;
      case 'medium':
        return <Shield className="h-5 w-5 text-yellow-500" />;
      default:
        return <CheckCircle2 className="h-5 w-5 text-green-500" />;
    }
  };

  const getRiskBadgeVariant = (level: string) => {
    switch (level) {
      case 'high':
        return 'destructive';
      case 'medium':
        return 'outline';
      default:
        return 'secondary';
    }
  };

  if (!currentAction) return null;

  return (
    <Dialog open={isOpen} onOpenChange={(open) => !open && handleCancel()}>
      <DialogContent className="sm:max-w-lg">
        <DialogHeader>
          <div className="flex items-center gap-3">
            {getRiskIcon(currentAction.riskLevel)}
            <div>
              <DialogTitle className="flex items-center gap-2">
                {currentAction.actionName}
                <Badge variant={getRiskBadgeVariant(currentAction.riskLevel) as any}>
                  {currentAction.riskLevel} risk
                </Badge>
              </DialogTitle>
              <DialogDescription className="mt-1">
                {currentAction.actionDescription}
              </DialogDescription>
            </div>
          </div>
        </DialogHeader>

        <div className="py-4">
          {/* Parameters Display/Edit */}
          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h4 className="text-sm font-medium">Action Parameters</h4>
              <Button
                variant="ghost"
                size="sm"
                onClick={() => {
                  setShowEditMode(!showEditMode);
                  if (!showEditMode) {
                    setEditingParams(currentAction.parameters);
                  }
                }}
              >
                <Edit2 className="h-4 w-4 mr-1" />
                {showEditMode ? 'Cancel Edit' : 'Modify'}
              </Button>
            </div>

            <div className="bg-muted rounded-lg p-4 space-y-3">
              {Object.entries(currentAction.parameters).map(([key, value]) => (
                <div key={key} className="flex flex-col gap-1">
                  <Label className="text-xs text-muted-foreground capitalize">
                    {key.replace(/_/g, ' ')}
                  </Label>
                  {showEditMode ? (
                    <Input
                      value={String(editingParams[key] ?? value)}
                      onChange={(e) =>
                        setEditingParams((prev) => ({
                          ...prev,
                          [key]: e.target.value,
                        }))
                      }
                      className="text-sm"
                    />
                  ) : (
                    <p className="text-sm font-medium">
                      {typeof value === 'object' ? JSON.stringify(value) : String(value)}
                    </p>
                  )}
                </div>
              ))}
            </div>

            {currentAction.riskLevel === 'high' && (
              <div className="flex items-start gap-2 p-3 bg-red-50 dark:bg-red-950/30 rounded-lg border border-red-200 dark:border-red-900">
                <AlertTriangle className="h-5 w-5 text-red-500 flex-shrink-0 mt-0.5" />
                <div className="text-sm">
                  <p className="font-medium text-red-700 dark:text-red-400">
                    High-risk action
                  </p>
                  <p className="text-red-600 dark:text-red-500 mt-1">
                    This action may have significant impact. Please review the parameters
                    carefully before confirming.
                  </p>
                </div>
              </div>
            )}
          </div>
        </div>

        <DialogFooter className="flex gap-2 sm:gap-0">
          <Button
            variant="outline"
            onClick={handleCancel}
            disabled={isCancelling || isConfirming}
          >
            {isCancelling ? (
              <Loader2 className="h-4 w-4 animate-spin mr-2" />
            ) : (
              <X className="h-4 w-4 mr-2" />
            )}
            Cancel
          </Button>
          <Button
            onClick={handleConfirm}
            disabled={isConfirming || isCancelling}
            variant={currentAction.riskLevel === 'high' ? 'destructive' : 'default'}
          >
            {isConfirming ? (
              <Loader2 className="h-4 w-4 animate-spin mr-2" />
            ) : (
              <Play className="h-4 w-4 mr-2" />
            )}
            Confirm & Execute
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
