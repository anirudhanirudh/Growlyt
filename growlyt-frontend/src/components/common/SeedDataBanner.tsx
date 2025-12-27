/**
 * Seed Data Banner Component
 *
 * SAMPLE DATA INDICATOR
 * Displays a banner when viewing sample/seed data for UI visualization.
 * Clearly marks that the data shown is not real production data.
 */

'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { AlertTriangle, X, Database, Eye, EyeOff } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Switch } from '@/components/ui/switch';
import { cn } from '@/lib/utils';
import { useSeedDataContext } from '@/contexts/SeedDataContext';

interface SeedDataBannerProps {
  className?: string;
  compact?: boolean;
}

export function SeedDataBanner({ className, compact = false }: SeedDataBannerProps) {
  const { useSeedData, setUseSeedData, showBanner, dismissBanner, seedDataModules } =
    useSeedDataContext();

  if (!useSeedData || !showBanner) {
    return null;
  }

  if (compact) {
    return (
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        exit={{ opacity: 0, y: -10 }}
        className={cn(
          'flex items-center justify-between px-3 py-2 bg-amber-50 border border-amber-200 rounded-lg',
          className
        )}
      >
        <div className="flex items-center gap-2">
          <Database className="h-4 w-4 text-amber-600" />
          <span className="text-sm font-medium text-amber-800">Sample Data Mode</span>
          <Badge variant="outline" className="bg-amber-100 text-amber-700 border-amber-300 text-xs">
            PREVIEW
          </Badge>
        </div>
        <div className="flex items-center gap-2">
          <Switch
            checked={useSeedData}
            onCheckedChange={setUseSeedData}
            className="data-[state=checked]:bg-amber-500"
          />
          <Button
            variant="ghost"
            size="icon"
            className="h-6 w-6 text-amber-600 hover:text-amber-800 hover:bg-amber-100"
            onClick={dismissBanner}
          >
            <X className="h-4 w-4" />
          </Button>
        </div>
      </motion.div>
    );
  }

  return (
    <AnimatePresence>
      <motion.div
        initial={{ opacity: 0, y: -20 }}
        animate={{ opacity: 1, y: 0 }}
        exit={{ opacity: 0, y: -20 }}
        transition={{ type: 'spring', stiffness: 500, damping: 30 }}
        className={cn(
          'relative overflow-hidden rounded-lg border border-amber-300 bg-gradient-to-r from-amber-50 to-orange-50',
          className
        )}
      >
        {/* Decorative pattern */}
        <div className="absolute inset-0 opacity-5">
          <div
            className="absolute inset-0"
            style={{
              backgroundImage: `repeating-linear-gradient(
                45deg,
                transparent,
                transparent 10px,
                #f59e0b 10px,
                #f59e0b 11px
              )`,
            }}
          />
        </div>

        <div className="relative px-4 py-3">
          <div className="flex items-start gap-3">
            {/* Icon */}
            <div className="flex-shrink-0 mt-0.5">
              <div className="flex h-8 w-8 items-center justify-center rounded-full bg-amber-100">
                <AlertTriangle className="h-4 w-4 text-amber-600" />
              </div>
            </div>

            {/* Content */}
            <div className="flex-1 min-w-0">
              <div className="flex items-center gap-2 mb-1">
                <h4 className="text-sm font-semibold text-amber-900">
                  Sample Data Mode Active
                </h4>
                <Badge
                  variant="outline"
                  className="bg-amber-100 text-amber-700 border-amber-300 text-xs animate-pulse"
                >
                  PREVIEW
                </Badge>
              </div>
              <p className="text-sm text-amber-700 mb-2">
                You are viewing sample data for UI visualization and testing purposes.
                This data is not real and will be replaced with actual data from your backend.
              </p>

              {/* Active modules */}
              {seedDataModules.length > 0 && (
                <div className="flex flex-wrap items-center gap-1.5 mb-2">
                  <span className="text-xs text-amber-600">Active in:</span>
                  {seedDataModules.map((module) => (
                    <Badge
                      key={module}
                      variant="secondary"
                      className="bg-amber-100/80 text-amber-700 text-xs"
                    >
                      {module}
                    </Badge>
                  ))}
                </div>
              )}

              {/* Toggle */}
              <div className="flex items-center gap-3">
                <div className="flex items-center gap-2">
                  <Switch
                    id="seed-data-toggle"
                    checked={useSeedData}
                    onCheckedChange={setUseSeedData}
                    className="data-[state=checked]:bg-amber-500"
                  />
                  <label
                    htmlFor="seed-data-toggle"
                    className="text-sm text-amber-700 cursor-pointer"
                  >
                    {useSeedData ? (
                      <span className="flex items-center gap-1">
                        <Eye className="h-3.5 w-3.5" /> Show sample data
                      </span>
                    ) : (
                      <span className="flex items-center gap-1">
                        <EyeOff className="h-3.5 w-3.5" /> Use real data only
                      </span>
                    )}
                  </label>
                </div>
              </div>
            </div>

            {/* Dismiss button */}
            <Button
              variant="ghost"
              size="icon"
              className="flex-shrink-0 h-8 w-8 text-amber-600 hover:text-amber-800 hover:bg-amber-100"
              onClick={dismissBanner}
            >
              <X className="h-4 w-4" />
              <span className="sr-only">Dismiss</span>
            </Button>
          </div>
        </div>
      </motion.div>
    </AnimatePresence>
  );
}

/**
 * Inline sample data badge to mark individual data items
 */
export function SampleDataBadge({ className }: { className?: string }) {
  return (
    <Badge
      variant="outline"
      className={cn(
        'bg-amber-50 text-amber-600 border-amber-200 text-[10px] font-medium',
        className
      )}
    >
      SAMPLE
    </Badge>
  );
}

/**
 * Small indicator for card headers
 */
export function SampleDataIndicator({ className }: { className?: string }) {
  const { useSeedData } = useSeedDataContext();

  if (!useSeedData) return null;

  return (
    <div
      className={cn('flex items-center gap-1 text-amber-600', className)}
      title="This card shows sample data"
    >
      <Database className="h-3 w-3" />
      <span className="text-[10px] font-medium uppercase">Sample</span>
    </div>
  );
}

export default SeedDataBanner;
