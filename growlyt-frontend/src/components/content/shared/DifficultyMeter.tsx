'use client';

import { cn } from '@/lib/utils';
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from '@/components/ui/tooltip';

interface DifficultyMeterProps {
  value: number | null | undefined;
  size?: 'sm' | 'default' | 'lg';
  showLabel?: boolean;
}

function getDifficultyInfo(value: number) {
  if (value <= 30) {
    return { label: 'Easy', color: 'text-emerald-600', bgColor: 'bg-emerald-500' };
  }
  if (value <= 50) {
    return { label: 'Medium', color: 'text-amber-600', bgColor: 'bg-amber-500' };
  }
  if (value <= 70) {
    return { label: 'Hard', color: 'text-orange-600', bgColor: 'bg-orange-500' };
  }
  return { label: 'Very Hard', color: 'text-red-600', bgColor: 'bg-red-500' };
}

export function DifficultyMeter({ value, size = 'default', showLabel = false }: DifficultyMeterProps) {
  const safeValue = value ?? 0;
  const info = getDifficultyInfo(safeValue);

  const sizeConfig = {
    sm: { bar: 'h-1 w-12', text: 'text-xs' },
    default: { bar: 'h-1.5 w-16', text: 'text-sm' },
    lg: { bar: 'h-2 w-20', text: 'text-base' },
  };

  const config = sizeConfig[size];

  return (
    <TooltipProvider>
      <Tooltip>
        <TooltipTrigger asChild>
          <div className="flex items-center gap-2">
            <div className={cn('rounded-full bg-gray-200 overflow-hidden', config.bar)}>
              <div
                className={cn('h-full rounded-full transition-all', info.bgColor)}
                style={{ width: `${safeValue}%` }}
              />
            </div>
            <span className={cn('font-medium tabular-nums', info.color, config.text)}>
              {safeValue}
            </span>
            {showLabel && (
              <span className={cn('text-muted-foreground', config.text)}>
                {info.label}
              </span>
            )}
          </div>
        </TooltipTrigger>
        <TooltipContent>
          <p>Keyword Difficulty: {safeValue}/100 ({info.label})</p>
        </TooltipContent>
      </Tooltip>
    </TooltipProvider>
  );
}
