'use client';

import * as React from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { cva, type VariantProps } from 'class-variance-authority';
import { cn } from '@/lib/utils';

const moduleNavVariants = cva(
  'flex gap-1',
  {
    variants: {
      variant: {
        tabs: 'border-b',
        pills: 'bg-muted p-1 rounded-lg',
        underline: '',
      },
    },
    defaultVariants: {
      variant: 'tabs',
    },
  }
);

const navItemVariants = cva(
  'flex items-center gap-2 px-4 py-2 text-sm font-medium transition-colors',
  {
    variants: {
      variant: {
        tabs: 'border-b-2 border-transparent -mb-px hover:text-foreground hover:border-border data-[active=true]:border-primary data-[active=true]:text-foreground',
        pills: 'rounded-md hover:bg-background/50 data-[active=true]:bg-background data-[active=true]:shadow-sm',
        underline: 'border-b-2 border-transparent hover:text-foreground data-[active=true]:border-primary data-[active=true]:text-foreground',
      },
      state: {
        active: '',
        inactive: 'text-muted-foreground',
      },
    },
    defaultVariants: {
      variant: 'tabs',
      state: 'inactive',
    },
  }
);

interface ModuleNavItem {
  label: string;
  href: string;
  icon?: React.ElementType;
  badge?: string | number;
}

interface ModuleNavProps extends VariantProps<typeof moduleNavVariants> {
  items: ModuleNavItem[];
  className?: string;
}

export function ModuleNav({ items, variant, className }: ModuleNavProps) {
  const pathname = usePathname();

  return (
    <nav className={cn(moduleNavVariants({ variant }), className)}>
      {items.map((item) => {
        const isActive = pathname === item.href ||
          (item.href !== items[0].href && pathname.startsWith(item.href));
        const Icon = item.icon;

        return (
          <Link
            key={item.href}
            href={item.href}
            data-active={isActive}
            className={cn(
              navItemVariants({
                variant,
                state: isActive ? 'active' : 'inactive',
              })
            )}
          >
            {Icon && <Icon className="h-4 w-4" />}
            {item.label}
            {item.badge !== undefined && (
              <span className="ml-1.5 px-1.5 py-0.5 text-xs rounded-full bg-primary/10 text-primary font-medium">
                {item.badge}
              </span>
            )}
          </Link>
        );
      })}
    </nav>
  );
}

// Pre-configured module navigations
export const analyticsNavItems: ModuleNavItem[] = [
  { label: 'Dashboard', href: '/analytics' },
  { label: 'Reports', href: '/analytics/reports' },
  { label: 'Goals', href: '/analytics/goals' },
  { label: 'Traffic', href: '/analytics/traffic' },
  { label: 'Revenue', href: '/analytics/revenue' },
  { label: 'Transparency', href: '/analytics/transparency' },
  { label: 'Benchmarks', href: '/analytics/benchmarks' },
];

export const settingsNavItems: ModuleNavItem[] = [
  { label: 'Profile', href: '/settings/profile' },
  { label: 'Organization', href: '/settings/organization' },
  { label: 'Team', href: '/settings/team' },
  { label: 'Billing', href: '/settings/billing' },
  { label: 'Security', href: '/settings/security' },
  { label: 'ROI', href: '/settings/roi' },
  { label: 'Autopilot', href: '/settings/autopilot' },
];

export const integrationsNavItems: ModuleNavItem[] = [
  { label: 'Catalog', href: '/integrations' },
  { label: 'API Keys', href: '/integrations/api-keys' },
  { label: 'Webhooks', href: '/integrations/webhooks' },
  { label: 'Data', href: '/integrations/data' },
];

export const seoNavItems: ModuleNavItem[] = [
  { label: 'Overview', href: '/seo' },
  { label: 'Keywords', href: '/seo/keywords' },
  { label: 'Audits', href: '/seo/audits' },
  { label: 'Backlinks', href: '/seo/backlinks' },
];

export const contentNavItems: ModuleNavItem[] = [
  { label: 'Overview', href: '/content' },
  { label: 'Keywords', href: '/content/keywords' },
  { label: 'Strategy', href: '/content/strategy' },
  { label: 'Create', href: '/content/create' },
  { label: 'Library', href: '/content/library' },
  { label: 'Calendar', href: '/content/calendar' },
  { label: 'Refresh', href: '/content/refresh' },
  { label: 'Steal', href: '/content/steal' },
];

export const toolsNavItems: ModuleNavItem[] = [
  { label: 'SEO Audit', href: '/tools/seo-audit' },
  { label: 'Content Grader', href: '/tools/content-grader' },
  { label: 'Headline Analyzer', href: '/tools/headline-analyzer' },
  { label: 'Keyword Checker', href: '/tools/keyword-checker' },
];

export default ModuleNav;
