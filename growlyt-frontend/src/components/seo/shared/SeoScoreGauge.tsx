'use client';

import { cn } from '@/lib/utils';
import { motion } from 'framer-motion';
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from '@/components/ui/tooltip';

interface SeoScoreGaugeProps {
  score: number | null;
  size?: 'sm' | 'md' | 'lg' | 'xl';
  showLabel?: boolean;
  label?: string;
  change?: number | null;
  animate?: boolean;
  className?: string;
}

function getScoreInfo(score: number | null) {
  if (score === null) {
    return { label: 'No data', color: 'text-gray-400', strokeColor: 'stroke-gray-300', bgColor: 'bg-gray-100' };
  }
  if (score >= 90) {
    return { label: 'Excellent', color: 'text-emerald-600', strokeColor: 'stroke-emerald-500', bgColor: 'bg-emerald-50' };
  }
  if (score >= 70) {
    return { label: 'Good', color: 'text-blue-600', strokeColor: 'stroke-blue-500', bgColor: 'bg-blue-50' };
  }
  if (score >= 50) {
    return { label: 'Needs Work', color: 'text-amber-600', strokeColor: 'stroke-amber-500', bgColor: 'bg-amber-50' };
  }
  return { label: 'Poor', color: 'text-red-600', strokeColor: 'stroke-red-500', bgColor: 'bg-red-50' };
}

export function SeoScoreGauge({
  score,
  size = 'md',
  showLabel = false,
  label,
  change,
  animate = true,
  className,
}: SeoScoreGaugeProps) {
  const info = getScoreInfo(score);
  const displayScore = score ?? 0;

  const sizeConfig = {
    sm: { containerSize: 48, strokeWidth: 4, fontSize: 'text-sm', labelSize: 'text-xs' },
    md: { containerSize: 72, strokeWidth: 5, fontSize: 'text-lg', labelSize: 'text-sm' },
    lg: { containerSize: 96, strokeWidth: 6, fontSize: 'text-2xl', labelSize: 'text-base' },
    xl: { containerSize: 140, strokeWidth: 8, fontSize: 'text-4xl', labelSize: 'text-lg' },
  };

  const config = sizeConfig[size];
  const radius = (config.containerSize - config.strokeWidth) / 2;
  const circumference = 2 * Math.PI * radius;
  const offset = circumference - (displayScore / 100) * circumference;

  return (
    <TooltipProvider>
      <Tooltip>
        <TooltipTrigger asChild>
          <div className={cn('flex flex-col items-center gap-2', className)}>
            <div
              className="relative"
              style={{ width: config.containerSize, height: config.containerSize }}
            >
              <svg
                className="transform -rotate-90"
                width={config.containerSize}
                height={config.containerSize}
              >
                <circle
                  className="stroke-gray-200"
                  strokeWidth={config.strokeWidth}
                  fill="transparent"
                  r={radius}
                  cx={config.containerSize / 2}
                  cy={config.containerSize / 2}
                />
                <motion.circle
                  className={cn('transition-colors duration-300', info.strokeColor)}
                  strokeWidth={config.strokeWidth}
                  strokeLinecap="round"
                  fill="transparent"
                  r={radius}
                  cx={config.containerSize / 2}
                  cy={config.containerSize / 2}
                  initial={animate ? { strokeDashoffset: circumference } : { strokeDashoffset: offset }}
                  animate={{ strokeDashoffset: offset }}
                  transition={{ duration: 1, ease: 'easeOut' }}
                  style={{ strokeDasharray: circumference }}
                />
              </svg>
              <div className="absolute inset-0 flex flex-col items-center justify-center">
                <motion.span
                  className={cn('font-bold tabular-nums', info.color, config.fontSize)}
                  initial={animate ? { opacity: 0, scale: 0.5 } : { opacity: 1, scale: 1 }}
                  animate={{ opacity: 1, scale: 1 }}
                  transition={{ duration: 0.5, delay: 0.3 }}
                >
                  {score !== null ? score : '-'}
                </motion.span>
                {change !== null && change !== undefined && (
                  <span
                    className={cn(
                      'text-xs font-medium',
                      change > 0 ? 'text-emerald-600' : change < 0 ? 'text-red-600' : 'text-gray-500'
                    )}
                  >
                    {change > 0 ? '+' : ''}{change}
                  </span>
                )}
              </div>
            </div>
            {(showLabel || label) && (
              <div className="text-center">
                <span className={cn('font-medium', info.color, config.labelSize)}>
                  {label || info.label}
                </span>
              </div>
            )}
          </div>
        </TooltipTrigger>
        <TooltipContent>
          <p>
            {label ? `${label}: ` : 'SEO Score: '}
            {score !== null ? `${score}/100 (${info.label})` : 'No data available'}
          </p>
        </TooltipContent>
      </Tooltip>
    </TooltipProvider>
  );
}
