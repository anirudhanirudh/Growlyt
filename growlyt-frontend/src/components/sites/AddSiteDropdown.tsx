'use client';

import * as React from 'react';
import { useRouter } from 'next/navigation';
import { Plus, Globe, ExternalLink, ChevronDown } from 'lucide-react';
import { Button } from '@/components/ui/button';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { cn } from '@/lib/utils';

interface AddSiteDropdownProps {
  onAddGrowlytSite?: () => void;
  onAddExternalSite?: () => void;
  className?: string;
  variant?: 'default' | 'outline' | 'secondary';
  size?: 'default' | 'sm' | 'lg';
}

export function AddSiteDropdown({
  onAddGrowlytSite,
  onAddExternalSite,
  className,
  variant = 'default',
  size = 'default',
}: AddSiteDropdownProps) {
  const router = useRouter();

  const handleAddGrowlytSite = () => {
    if (onAddGrowlytSite) {
      onAddGrowlytSite();
    } else {
      // Default navigation to website generation
      router.push('/websites/generate');
    }
  };

  const handleAddExternalSite = () => {
    if (onAddExternalSite) {
      onAddExternalSite();
    }
    // If no handler provided, parent component should pass one
  };

  return (
    <DropdownMenu>
      <DropdownMenuTrigger asChild>
        <Button variant={variant} size={size} className={cn('gap-2', className)}>
          <Plus className="h-4 w-4" />
          Add Site
          <ChevronDown className="h-4 w-4 opacity-50" />
        </Button>
      </DropdownMenuTrigger>
      <DropdownMenuContent align="end" className="w-56">
        <DropdownMenuItem onClick={handleAddGrowlytSite} className="gap-3 py-3">
          <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-primary/10">
            <Globe className="h-5 w-5 text-primary" />
          </div>
          <div className="flex flex-col gap-0.5">
            <span className="font-medium">Add Growlyt Site</span>
            <span className="text-xs text-muted-foreground">
              Create a new AI-powered website
            </span>
          </div>
        </DropdownMenuItem>
        <DropdownMenuSeparator />
        <DropdownMenuItem onClick={handleAddExternalSite} className="gap-3 py-3">
          <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
            <ExternalLink className="h-5 w-5 text-blue-600 dark:text-blue-400" />
          </div>
          <div className="flex flex-col gap-0.5">
            <span className="font-medium">Add External Site</span>
            <span className="text-xs text-muted-foreground">
              Connect WordPress, Wix, Shopify...
            </span>
          </div>
        </DropdownMenuItem>
      </DropdownMenuContent>
    </DropdownMenu>
  );
}

/**
 * Compact version for toolbars
 */
export function AddSiteButton({
  onClick,
  className,
}: {
  onClick?: () => void;
  className?: string;
}) {
  return (
    <Button onClick={onClick} className={cn('gap-2', className)}>
      <Plus className="h-4 w-4" />
      Add Site
    </Button>
  );
}

export default AddSiteDropdown;
