'use client';

import { cn } from '@/lib/utils';
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from '@/components/ui/tooltip';

interface SEOScoreRingProps {
  score: number;
  size?: 'sm' | 'default' | 'lg';
  showLabel?: boolean;
}

function getScoreInfo(score: number) {
  if (score >= 80) {
    return { label: 'Excellent', color: 'text-emerald-600', strokeColor: 'stroke-emerald-500' };
  }
  if (score >= 60) {
    return { label: 'Good', color: 'text-blue-600', strokeColor: 'stroke-blue-500' };
  }
  if (score >= 40) {
    return { label: 'Needs Work', color: 'text-amber-600', strokeColor: 'stroke-amber-500' };
  }
  return { label: 'Poor', color: 'text-red-600', strokeColor: 'stroke-red-500' };
}

export function SEOScoreRing({ score, size = 'default', showLabel = false }: SEOScoreRingProps) {
  // Ensure score is a valid number between 0-100
  const safeScore = typeof score === 'number' && !isNaN(score) ? Math.max(0, Math.min(100, score)) : 0;
  const info = getScoreInfo(safeScore);

  const sizeConfig = {
    sm: { containerSize: 32, strokeWidth: 3, fontSize: 'text-xs' },
    default: { containerSize: 48, strokeWidth: 4, fontSize: 'text-sm' },
    lg: { containerSize: 64, strokeWidth: 5, fontSize: 'text-base' },
  };

  const config = sizeConfig[size];
  const radius = (config.containerSize - config.strokeWidth) / 2;
  const circumference = 2 * Math.PI * radius;
  const offset = circumference - (safeScore / 100) * circumference;

  return (
    <TooltipProvider>
      <Tooltip>
        <TooltipTrigger asChild>
          <div className="flex items-center gap-2">
            <div
              className="relative"
              style={{ width: config.containerSize, height: config.containerSize }}
            >
              <svg className="transform -rotate-90" width={config.containerSize} height={config.containerSize}>
                <circle
                  className="stroke-gray-200"
                  strokeWidth={config.strokeWidth}
                  fill="transparent"
                  r={radius}
                  cx={config.containerSize / 2}
                  cy={config.containerSize / 2}
                />
                <circle
                  className={cn('transition-all duration-500', info.strokeColor)}
                  strokeWidth={config.strokeWidth}
                  strokeLinecap="round"
                  fill="transparent"
                  r={radius}
                  cx={config.containerSize / 2}
                  cy={config.containerSize / 2}
                  style={{
                    strokeDasharray: circumference,
                    strokeDashoffset: offset,
                  }}
                />
              </svg>
              <div className="absolute inset-0 flex items-center justify-center">
                <span className={cn('font-bold tabular-nums', info.color, config.fontSize)}>
                  {safeScore}
                </span>
              </div>
            </div>
            {showLabel && (
              <span className={cn('font-medium', info.color, config.fontSize)}>
                {info.label}
              </span>
            )}
          </div>
        </TooltipTrigger>
        <TooltipContent>
          <p>SEO Score: {safeScore}/100 ({info.label})</p>
        </TooltipContent>
      </Tooltip>
    </TooltipProvider>
  );
}
