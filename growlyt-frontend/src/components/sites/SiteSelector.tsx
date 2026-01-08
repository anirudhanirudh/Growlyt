'use client';

import * as React from 'react';
import { Check, ChevronsUpDown, Globe, ExternalLink } from 'lucide-react';
import { cn } from '@/lib/utils';
import { Button } from '@/components/ui/button';
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
  CommandSeparator,
} from '@/components/ui/command';
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from '@/components/ui/popover';
import { Skeleton } from '@/components/ui/skeleton';
import { HostingTypeBadge } from './HostingTypeBadge';
import { useSiteSelectorData } from '@/lib/hooks/useUnifiedSites';
import type { UnifiedSite } from '@/types/unified-sites';

interface SiteSelectorProps {
  selectedSiteId?: string | null;
  onSiteChange: (siteId: string | null) => void;
  showAllSitesOption?: boolean;
  placeholder?: string;
  className?: string;
  size?: 'default' | 'sm' | 'lg';
  disabled?: boolean;
}

export function SiteSelector({
  selectedSiteId,
  onSiteChange,
  showAllSitesOption = true,
  placeholder = 'Select site...',
  className,
  size = 'default',
  disabled = false,
}: SiteSelectorProps) {
  const [open, setOpen] = React.useState(false);
  const { data: selectorData, isLoading } = useSiteSelectorData();

  // Find selected site
  const selectedSite = React.useMemo(() => {
    if (!selectedSiteId) return null;
    return selectorData?.sites?.find((s) => s.id === selectedSiteId) || null;
  }, [selectedSiteId, selectorData?.sites]);

  // Handle selection
  const handleSelect = (siteId: string | null) => {
    onSiteChange(siteId);
    setOpen(false);
  };

  if (isLoading) {
    return (
      <Skeleton
        className={cn(
          'h-10',
          size === 'sm' && 'h-8',
          size === 'lg' && 'h-12',
          className
        )}
        style={{ width: 200 }}
      />
    );
  }

  const sizeClasses = {
    default: 'h-10 px-3',
    sm: 'h-8 px-2 text-sm',
    lg: 'h-12 px-4',
  };

  return (
    <Popover open={open} onOpenChange={setOpen}>
      <PopoverTrigger asChild>
        <Button
          variant="outline"
          role="combobox"
          aria-expanded={open}
          aria-label="Select site"
          disabled={disabled}
          className={cn(
            'w-[250px] justify-between font-normal',
            sizeClasses[size],
            className
          )}
        >
          {selectedSite ? (
            <div className="flex items-center gap-2 min-w-0">
              <HostingTypeBadge
                type={selectedSite.hostingType}
                platform={selectedSite.platformType}
                size="sm"
              />
              <span className="truncate">{selectedSite.name}</span>
            </div>
          ) : (
            <span className="text-muted-foreground">
              {showAllSitesOption && !selectedSiteId
                ? `All Sites (${selectorData?.totalCount || 0})`
                : placeholder}
            </span>
          )}
          <ChevronsUpDown className="ml-2 h-4 w-4 shrink-0 opacity-50" />
        </Button>
      </PopoverTrigger>
      <PopoverContent className="w-[280px] p-0" align="start">
        <Command>
          <CommandInput placeholder="Search sites..." className="h-9" />
          <CommandList>
            <CommandEmpty>No sites found.</CommandEmpty>

            {/* All Sites Option */}
            {showAllSitesOption && (
              <>
                <CommandGroup>
                  <CommandItem
                    value="all-sites"
                    onSelect={() => handleSelect(null)}
                    className="gap-2"
                  >
                    <div className="flex h-5 w-5 items-center justify-center rounded-md bg-primary/10">
                      <Globe className="h-3 w-3 text-primary" />
                    </div>
                    <span className="flex-1">All Sites</span>
                    <span className="text-xs text-muted-foreground">
                      ({selectorData?.totalCount || 0})
                    </span>
                    {!selectedSiteId && (
                      <Check className="h-4 w-4 text-primary" />
                    )}
                  </CommandItem>
                </CommandGroup>
                <CommandSeparator />
              </>
            )}

            {/* Growlyt Sites */}
            {selectorData?.growlytSites && selectorData.growlytSites.length > 0 && (
              <CommandGroup heading="Growlyt Hosted">
                {selectorData.growlytSites.map((site) => (
                  <CommandItem
                    key={site.id}
                    value={`growlyt-${site.name}-${site.id}`}
                    onSelect={() => handleSelect(site.id)}
                    className="gap-2"
                  >
                    <HostingTypeBadge
                      type="GROWLYT"
                      size="sm"
                    />
                    <span className="flex-1 truncate">{site.name}</span>
                    {selectedSiteId === site.id && (
                      <Check className="h-4 w-4 text-primary" />
                    )}
                  </CommandItem>
                ))}
              </CommandGroup>
            )}

            {/* External Sites */}
            {selectorData?.externalSites && selectorData.externalSites.length > 0 && (
              <>
                {selectorData.growlytSites && selectorData.growlytSites.length > 0 && (
                  <CommandSeparator />
                )}
                <CommandGroup heading="External">
                  {selectorData.externalSites.map((site) => (
                    <CommandItem
                      key={site.id}
                      value={`external-${site.name}-${site.id}`}
                      onSelect={() => handleSelect(site.id)}
                      className="gap-2"
                    >
                      <HostingTypeBadge
                        type="EXTERNAL"
                        platform={site.platformType}
                        size="sm"
                      />
                      <span className="flex-1 truncate">{site.name}</span>
                      {selectedSiteId === site.id && (
                        <Check className="h-4 w-4 text-primary" />
                      )}
                    </CommandItem>
                  ))}
                </CommandGroup>
              </>
            )}
          </CommandList>
        </Command>
      </PopoverContent>
    </Popover>
  );
}

/**
 * Inline site selector for page headers
 */
export function InlineSiteSelector({
  selectedSiteId,
  onSiteChange,
  showAllSitesOption = true,
  className,
}: {
  selectedSiteId?: string | null;
  onSiteChange: (siteId: string | null) => void;
  showAllSitesOption?: boolean;
  className?: string;
}) {
  return (
    <div className={cn('flex items-center gap-2', className)}>
      <span className="text-sm font-medium text-muted-foreground">Site:</span>
      <SiteSelector
        selectedSiteId={selectedSiteId}
        onSiteChange={onSiteChange}
        showAllSitesOption={showAllSitesOption}
        size="sm"
      />
    </div>
  );
}

export default SiteSelector;
