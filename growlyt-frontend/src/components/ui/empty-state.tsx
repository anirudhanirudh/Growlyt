'use client';

import * as React from 'react';
import { cva, type VariantProps } from 'class-variance-authority';
import { cn } from '@/lib/utils';
import { Button } from '@/components/ui/button';

const emptyStateVariants = cva(
  'flex flex-col items-center justify-center text-center',
  {
    variants: {
      size: {
        sm: 'py-8 px-4',
        md: 'py-12 px-6',
        lg: 'py-16 px-8',
      },
    },
    defaultVariants: {
      size: 'md',
    },
  }
);

interface EmptyStateAction {
  label: string;
  onClick?: () => void;
  href?: string;
  variant?: 'default' | 'secondary' | 'outline' | 'ghost';
}

interface EmptyStateProps extends VariantProps<typeof emptyStateVariants> {
  icon: React.ElementType;
  title: string;
  description?: string;
  action?: EmptyStateAction;
  secondaryAction?: EmptyStateAction;
  className?: string;
  iconClassName?: string;
}

export function EmptyState({
  icon: Icon,
  title,
  description,
  action,
  secondaryAction,
  size,
  className,
  iconClassName,
}: EmptyStateProps) {
  const ActionButton = ({ actionProps, isPrimary = false }: { actionProps: EmptyStateAction; isPrimary?: boolean }) => {
    const buttonVariant = actionProps.variant || (isPrimary ? 'default' : 'outline');

    if (actionProps.href) {
      return (
        <Button variant={buttonVariant} asChild>
          <a href={actionProps.href}>{actionProps.label}</a>
        </Button>
      );
    }

    return (
      <Button variant={buttonVariant} onClick={actionProps.onClick}>
        {actionProps.label}
      </Button>
    );
  };

  return (
    <div className={cn(emptyStateVariants({ size }), className)}>
      <div className={cn(
        'p-4 bg-muted/50 rounded-full mb-4',
        iconClassName
      )}>
        <Icon className="h-8 w-8 text-muted-foreground" />
      </div>
      <h3 className="text-lg font-semibold mb-1">{title}</h3>
      {description && (
        <p className="text-sm text-muted-foreground max-w-sm mb-4">
          {description}
        </p>
      )}
      {(action || secondaryAction) && (
        <div className="flex items-center gap-3 mt-2">
          {action && <ActionButton actionProps={action} isPrimary />}
          {secondaryAction && <ActionButton actionProps={secondaryAction} />}
        </div>
      )}
    </div>
  );
}

// Pre-configured empty states for common scenarios
interface PresetEmptyStateProps {
  onAction?: () => void;
  actionLabel?: string;
  className?: string;
}

export function NoDataEmptyState({ onAction, actionLabel = 'Add Data', className }: PresetEmptyStateProps) {
  return (
    <EmptyState
      icon={({ className: iconClass }) => (
        <svg
          xmlns="http://www.w3.org/2000/svg"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
          className={iconClass}
        >
          <rect x="3" y="3" width="18" height="18" rx="2" ry="2" />
          <line x1="3" y1="9" x2="21" y2="9" />
          <line x1="9" y1="21" x2="9" y2="9" />
        </svg>
      )}
      title="No data available"
      description="There's no data to display yet. Start by adding some data."
      action={onAction ? { label: actionLabel, onClick: onAction } : undefined}
      className={className}
    />
  );
}

export function NoResultsEmptyState({ onAction, actionLabel = 'Clear filters', className }: PresetEmptyStateProps) {
  return (
    <EmptyState
      icon={({ className: iconClass }) => (
        <svg
          xmlns="http://www.w3.org/2000/svg"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
          className={iconClass}
        >
          <circle cx="11" cy="11" r="8" />
          <line x1="21" y1="21" x2="16.65" y2="16.65" />
          <line x1="8" y1="11" x2="14" y2="11" />
        </svg>
      )}
      title="No results found"
      description="We couldn't find any results matching your criteria. Try adjusting your filters."
      action={onAction ? { label: actionLabel, onClick: onAction, variant: 'outline' } : undefined}
      className={className}
    />
  );
}

export function ErrorEmptyState({ onAction, actionLabel = 'Try again', className }: PresetEmptyStateProps) {
  return (
    <EmptyState
      icon={({ className: iconClass }) => (
        <svg
          xmlns="http://www.w3.org/2000/svg"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
          className={iconClass}
        >
          <circle cx="12" cy="12" r="10" />
          <line x1="12" y1="8" x2="12" y2="12" />
          <line x1="12" y1="16" x2="12.01" y2="16" />
        </svg>
      )}
      title="Something went wrong"
      description="We encountered an error while loading this data. Please try again."
      action={onAction ? { label: actionLabel, onClick: onAction } : undefined}
      iconClassName="bg-red-100 dark:bg-red-900/30"
      className={className}
    />
  );
}

export default EmptyState;
