'use client';

import { useSortable } from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';
import { motion } from 'framer-motion';
import { Card } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import {
  GripVertical,
  Trash2,
  ChevronDown,
  Mail,
  Clock,
  GitBranch,
  Zap,
  Settings,
} from 'lucide-react';
import { cn } from '@/lib/utils';
import type { NurtureStep, StepType } from '@/types/lead';

const stepTypeConfig: Record<StepType, { icon: typeof Mail; label: string; color: string }> = {
  EMAIL: { icon: Mail, label: 'Send Email', color: 'bg-blue-500' },
  WAIT: { icon: Clock, label: 'Wait', color: 'bg-amber-500' },
  CONDITION: { icon: GitBranch, label: 'Condition', color: 'bg-purple-500' },
  ACTION: { icon: Zap, label: 'Action', color: 'bg-green-500' },
};

interface StepNodeProps {
  step: NurtureStep;
  stepNumber: number;
  isExpanded: boolean;
  onToggleExpand: () => void;
  onEdit: () => void;
  onRemove: () => void;
}

export function StepNode({
  step,
  stepNumber,
  isExpanded,
  onToggleExpand,
  onEdit,
  onRemove,
}: StepNodeProps) {
  const {
    attributes,
    listeners,
    setNodeRef,
    transform,
    transition,
    isDragging,
  } = useSortable({ id: step.id });

  const style = {
    transform: CSS.Transform.toString(transform),
    transition,
  };

  const config = stepTypeConfig[step.stepType];
  const Icon = config.icon;

  const getStepSummary = () => {
    switch (step.stepType) {
      case 'EMAIL':
        return step.emailSubject || 'No subject set';
      case 'WAIT':
        const parts: string[] = [];
        if (step.delayDays > 0) parts.push(`${step.delayDays} day${step.delayDays !== 1 ? 's' : ''}`);
        if (step.delayHours > 0) parts.push(`${step.delayHours} hour${step.delayHours !== 1 ? 's' : ''}`);
        if (step.delayMinutes > 0) parts.push(`${step.delayMinutes} min`);
        return parts.length > 0 ? `Wait ${parts.join(' ')}` : 'Wait time not set';
      case 'CONDITION':
        return step.conditionType?.replace(/_/g, ' ').toLowerCase() || 'No condition set';
      case 'ACTION':
        return step.actionType?.replace(/_/g, ' ').toLowerCase() || 'No action set';
      default:
        return 'Step not configured';
    }
  };

  return (
    <div className="relative">
      {/* Connection Line */}
      {stepNumber > 1 && (
        <div className="absolute left-6 -top-4 w-0.5 h-4 bg-border" />
      )}

      <div
        ref={setNodeRef}
        style={style}
        className={cn(
          'transition-opacity',
          isDragging && 'opacity-50'
        )}
      >
        <motion.div
          initial={{ opacity: 0, scale: 0.95 }}
          animate={{ opacity: 1, scale: 1 }}
          exit={{ opacity: 0, scale: 0.95 }}
        >
          <Card className={cn(
            'border-2 transition-all overflow-hidden',
            isDragging && 'border-primary shadow-lg',
            !step.isActive && 'opacity-60'
          )}>
            <div className="p-4">
              <div className="flex items-start gap-3">
                {/* Drag Handle */}
                <button
                  {...attributes}
                  {...listeners}
                  className="cursor-grab p-1 hover:bg-muted rounded mt-1 touch-none"
                >
                  <GripVertical className="h-4 w-4 text-muted-foreground" />
                </button>

                {/* Step Number & Icon */}
                <div className="flex flex-col items-center gap-1">
                  <div className={cn(
                    'h-10 w-10 rounded-full flex items-center justify-center text-white',
                    config.color
                  )}>
                    <Icon className="h-5 w-5" />
                  </div>
                  <span className="text-xs font-medium text-muted-foreground">
                    Step {stepNumber}
                  </span>
                </div>

                {/* Step Info */}
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2 mb-1">
                    <p className="font-medium">{step.name || config.label}</p>
                    <Badge variant="outline" className="text-xs">
                      {config.label}
                    </Badge>
                  </div>
                  <p className="text-sm text-muted-foreground line-clamp-1">
                    {getStepSummary()}
                  </p>
                </div>

                {/* Actions */}
                <div className="flex items-center gap-1">
                  <Button
                    variant="ghost"
                    size="icon-sm"
                    onClick={onEdit}
                  >
                    <Settings className="h-4 w-4" />
                  </Button>
                  <Button
                    variant="ghost"
                    size="icon-sm"
                    onClick={onRemove}
                    className="text-muted-foreground hover:text-destructive"
                  >
                    <Trash2 className="h-4 w-4" />
                  </Button>
                </div>
              </div>

              {/* Delay Indicator */}
              {step.stepType !== 'WAIT' && step.totalDelayHours > 0 && (
                <div className="mt-3 pt-3 border-t">
                  <div className="flex items-center gap-2 text-xs text-muted-foreground">
                    <Clock className="h-3 w-3" />
                    <span>After {step.totalDelayHours} hours from previous step</span>
                  </div>
                </div>
              )}
            </div>
          </Card>
        </motion.div>
      </div>

      {/* Connection Line to Next */}
      <div className="flex justify-center">
        <div className="w-0.5 h-4 bg-border" />
      </div>
    </div>
  );
}

// Add Step Button Component
interface AddStepButtonProps {
  onClick: () => void;
}

export function AddStepButton({ onClick }: AddStepButtonProps) {
  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      className="flex justify-center"
    >
      <Button
        variant="outline"
        size="sm"
        onClick={onClick}
        className="border-dashed gap-2"
      >
        <span className="h-5 w-5 rounded-full bg-primary/10 flex items-center justify-center text-primary text-xs">
          +
        </span>
        Add Step
      </Button>
    </motion.div>
  );
}
