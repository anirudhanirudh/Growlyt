'use client';

import { cn } from '@/lib/utils';
import { Check, Circle } from 'lucide-react';
import { motion } from 'framer-motion';
import type { OnboardingStepStatus } from '@/types/onboarding';

interface OnboardingProgressProps {
  steps: OnboardingStepStatus[];
  currentStepNumber: number;
  completionPercentage: number;
  onStepClick?: (step: OnboardingStepStatus) => void;
}

export function OnboardingProgress({
  steps,
  currentStepNumber,
  completionPercentage,
  onStepClick,
}: OnboardingProgressProps) {
  // Filter out COMPLETE step for display (it's the final screen, not a step indicator)
  const displaySteps = steps.filter((s) => s.step !== 'COMPLETE');

  return (
    <div className="w-full">
      {/* Progress bar */}
      <div className="relative mb-8">
        <div className="flex items-center justify-between text-sm text-muted-foreground mb-2">
          <span>Step {currentStepNumber} of {displaySteps.length}</span>
          <span>{completionPercentage}% complete</span>
        </div>
        <div className="h-2 bg-muted rounded-full overflow-hidden">
          <motion.div
            className="h-full bg-primary rounded-full"
            initial={{ width: 0 }}
            animate={{ width: `${completionPercentage}%` }}
            transition={{ duration: 0.5, ease: 'easeOut' }}
          />
        </div>
      </div>

      {/* Step indicators - horizontal on desktop, vertical on mobile */}
      <div className="hidden md:flex items-center justify-between relative">
        {/* Background line */}
        <div className="absolute top-4 left-0 right-0 h-0.5 bg-muted" />

        {displaySteps.map((step, index) => (
          <StepIndicator
            key={step.step}
            step={step}
            index={index}
            onClick={() => step.canNavigate && onStepClick?.(step)}
          />
        ))}
      </div>

      {/* Mobile: Vertical step list */}
      <div className="md:hidden space-y-3">
        {displaySteps.map((step, index) => (
          <MobileStepItem
            key={step.step}
            step={step}
            index={index}
            onClick={() => step.canNavigate && onStepClick?.(step)}
          />
        ))}
      </div>
    </div>
  );
}

interface StepIndicatorProps {
  step: OnboardingStepStatus;
  index: number;
  onClick: () => void;
}

function StepIndicator({ step, index, onClick }: StepIndicatorProps) {
  const isCompleted = step.status === 'completed';
  const isCurrent = step.status === 'current';
  const isSkipped = step.status === 'skipped';
  const isPending = step.status === 'pending';

  return (
    <div
      className={cn(
        'relative flex flex-col items-center z-10',
        step.canNavigate && 'cursor-pointer'
      )}
      onClick={onClick}
    >
      {/* Circle indicator */}
      <motion.div
        className={cn(
          'w-8 h-8 rounded-full flex items-center justify-center border-2 transition-colors',
          isCompleted && 'bg-primary border-primary text-primary-foreground',
          isCurrent && 'bg-background border-primary text-primary',
          isSkipped && 'bg-muted border-muted-foreground text-muted-foreground',
          isPending && 'bg-background border-muted text-muted-foreground',
          step.canNavigate && !isPending && 'hover:scale-110'
        )}
        initial={false}
        animate={isCurrent ? { scale: [1, 1.1, 1] } : { scale: 1 }}
        transition={{ duration: 0.3 }}
      >
        {isCompleted ? (
          <Check className="w-4 h-4" />
        ) : isSkipped ? (
          <span className="text-xs">-</span>
        ) : (
          <span className="text-xs font-medium">{index + 1}</span>
        )}
      </motion.div>

      {/* Step name */}
      <span
        className={cn(
          'mt-2 text-xs text-center max-w-[80px] line-clamp-2',
          isCurrent && 'text-primary font-medium',
          isCompleted && 'text-foreground',
          isSkipped && 'text-muted-foreground line-through',
          isPending && 'text-muted-foreground'
        )}
      >
        {step.name}
      </span>

      {/* Optional badge */}
      {step.optional && (
        <span className="mt-1 text-[10px] text-muted-foreground">(optional)</span>
      )}
    </div>
  );
}

interface MobileStepItemProps {
  step: OnboardingStepStatus;
  index: number;
  onClick: () => void;
}

function MobileStepItem({ step, index, onClick }: MobileStepItemProps) {
  const isCompleted = step.status === 'completed';
  const isCurrent = step.status === 'current';
  const isSkipped = step.status === 'skipped';
  const isPending = step.status === 'pending';

  return (
    <motion.div
      className={cn(
        'flex items-center gap-3 p-3 rounded-lg transition-colors',
        isCurrent && 'bg-primary/10 border border-primary',
        (isCompleted || isSkipped) && step.canNavigate && 'hover:bg-muted cursor-pointer',
        isPending && 'opacity-50'
      )}
      onClick={onClick}
      initial={false}
      animate={isCurrent ? { x: [0, 4, 0] } : { x: 0 }}
      transition={{ duration: 0.3 }}
    >
      {/* Icon */}
      <div
        className={cn(
          'w-8 h-8 rounded-full flex items-center justify-center shrink-0',
          isCompleted && 'bg-primary text-primary-foreground',
          isCurrent && 'bg-primary text-primary-foreground',
          isSkipped && 'bg-muted text-muted-foreground',
          isPending && 'bg-muted text-muted-foreground'
        )}
      >
        {isCompleted ? (
          <Check className="w-4 h-4" />
        ) : (
          <span className="text-sm font-medium">{index + 1}</span>
        )}
      </div>

      {/* Content */}
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2">
          <span
            className={cn(
              'text-sm font-medium truncate',
              isSkipped && 'line-through text-muted-foreground'
            )}
          >
            {step.name}
          </span>
          {step.optional && (
            <span className="text-xs text-muted-foreground shrink-0">(optional)</span>
          )}
        </div>
        <p className="text-xs text-muted-foreground truncate">{step.description}</p>
      </div>

      {/* Status indicator */}
      {isCurrent && (
        <motion.div
          className="w-2 h-2 rounded-full bg-primary"
          animate={{ scale: [1, 1.2, 1] }}
          transition={{ repeat: Infinity, duration: 1.5 }}
        />
      )}
    </motion.div>
  );
}
