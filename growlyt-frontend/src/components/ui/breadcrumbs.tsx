'use client';

import * as React from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { ChevronRight, Home } from 'lucide-react';
import { cn } from '@/lib/utils';

interface BreadcrumbItem {
  label: string;
  href?: string;
}

interface BreadcrumbsProps {
  items?: BreadcrumbItem[];
  showHome?: boolean;
  className?: string;
}

// Route label mapping for auto-generated breadcrumbs
const routeLabels: Record<string, string> = {
  dashboard: 'Dashboard',
  websites: 'Websites',
  content: 'Content',
  seo: 'SEO',
  cro: 'CRO Engine',
  'local-seo': 'Local SEO',
  distribution: 'Distribution',
  leads: 'Leads',
  competitors: 'Competitors',
  analytics: 'Analytics',
  assistant: 'AI Assistant',
  integrations: 'Integrations',
  settings: 'Settings',
  help: 'Help & Support',
  builder: 'Builder',
  reports: 'Reports',
  goals: 'Goals',
  traffic: 'Traffic',
  revenue: 'Revenue',
  transparency: 'Transparency',
  profile: 'Profile',
  organization: 'Organization',
  team: 'Team',
  billing: 'Billing',
  security: 'Security',
  'api-keys': 'API Keys',
  webhooks: 'Webhooks',
  data: 'Data',
  keywords: 'Keywords',
  audits: 'Audits',
  backlinks: 'Backlinks',
  history: 'History',
  new: 'New',
  edit: 'Edit',
};

function generateBreadcrumbs(pathname: string): BreadcrumbItem[] {
  const segments = pathname.split('/').filter(Boolean);
  const breadcrumbs: BreadcrumbItem[] = [];

  let currentPath = '';
  for (const segment of segments) {
    // Skip UUID segments
    if (segment.match(/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i)) {
      continue;
    }

    currentPath += `/${segment}`;
    const label = routeLabels[segment] || segment.charAt(0).toUpperCase() + segment.slice(1);
    breadcrumbs.push({
      label,
      href: currentPath,
    });
  }

  return breadcrumbs;
}

export function Breadcrumbs({ items, showHome = true, className }: BreadcrumbsProps) {
  const pathname = usePathname();
  const breadcrumbs = items || generateBreadcrumbs(pathname);

  if (breadcrumbs.length === 0) {
    return null;
  }

  return (
    <nav
      aria-label="Breadcrumb"
      className={cn('flex items-center text-sm text-muted-foreground', className)}
    >
      {showHome && (
        <>
          <Link
            href="/dashboard"
            className="flex items-center hover:text-foreground transition-colors"
            aria-label="Home"
          >
            <Home className="h-4 w-4" />
          </Link>
          <ChevronRight className="h-4 w-4 mx-2 flex-shrink-0" aria-hidden="true" />
        </>
      )}
      <ol className="flex items-center gap-2">
        {breadcrumbs.map((item, index) => (
          <li key={item.label} className="flex items-center">
            {index > 0 && (
              <ChevronRight className="h-4 w-4 mx-2 flex-shrink-0" aria-hidden="true" />
            )}
            {index === breadcrumbs.length - 1 || !item.href ? (
              <span
                className="text-foreground font-medium truncate max-w-[200px]"
                aria-current="page"
              >
                {item.label}
              </span>
            ) : (
              <Link
                href={item.href}
                className="hover:text-foreground transition-colors truncate max-w-[150px]"
              >
                {item.label}
              </Link>
            )}
          </li>
        ))}
      </ol>
    </nav>
  );
}

export default Breadcrumbs;
