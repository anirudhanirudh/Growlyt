'use client';

import * as React from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { motion } from 'framer-motion';
import { ChevronRight, Home } from 'lucide-react';
import { cn } from '@/lib/utils';

interface BreadcrumbItem {
  label: string;
  href?: string;
}

interface PageLayoutProps {
  title: string;
  description?: string;
  breadcrumbs?: BreadcrumbItem[];
  actions?: React.ReactNode;
  tabs?: React.ReactNode;
  children: React.ReactNode;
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
  video: 'Video Studio',
  avatars: 'Avatars',
  shorts: 'Short-Form',
  editor: 'Editor',
  create: 'Create',
  ads: 'Paid Ads',
  campaigns: 'Campaigns',
  creatives: 'Creatives',
  audiences: 'Audiences',
  optimizer: 'Budget Optimizer',
  new: 'New',
  // Sales Engine routes
  sales: 'AI Sales',
  'lead-intelligence': 'Lead Intelligence',
  'voice-agents': 'Voice Agents',
  'call-center': 'Call Center',
  'email-sequences': 'Email Sequences',
  'meeting-scheduler': 'Meetings',
  compliance: 'Compliance',
  scripts: 'Scripts',
  queue: 'Queue',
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

export function PageLayout({
  title,
  description,
  breadcrumbs: customBreadcrumbs,
  actions,
  tabs,
  children,
  className,
}: PageLayoutProps) {
  const pathname = usePathname();
  const breadcrumbs = customBreadcrumbs || generateBreadcrumbs(pathname);

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.2 }}
      className={cn('space-y-6', className)}
    >
      {/* Breadcrumbs */}
      {breadcrumbs.length > 0 && (
        <nav aria-label="Breadcrumb" className="flex items-center text-sm text-muted-foreground">
          <Link
            href="/dashboard"
            className="flex items-center hover:text-foreground transition-colors"
          >
            <Home className="h-4 w-4" />
          </Link>
          {breadcrumbs.map((item, index) => (
            <React.Fragment key={item.label}>
              <ChevronRight className="h-4 w-4 mx-2 flex-shrink-0" />
              {index === breadcrumbs.length - 1 || !item.href ? (
                <span className="text-foreground font-medium truncate">{item.label}</span>
              ) : (
                <Link
                  href={item.href}
                  className="hover:text-foreground transition-colors truncate"
                >
                  {item.label}
                </Link>
              )}
            </React.Fragment>
          ))}
        </nav>
      )}

      {/* Page Header */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div className="space-y-1">
          <h1 className="text-3xl font-bold tracking-tight">{title}</h1>
          {description && (
            <p className="text-muted-foreground">{description}</p>
          )}
        </div>
        {actions && (
          <div className="flex items-center gap-2 flex-shrink-0">
            {actions}
          </div>
        )}
      </div>

      {/* Tab Navigation - Sticky */}
      {tabs && (
        <div className="sticky top-0 z-10 -mx-6 px-6 py-2 bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60 border-b">
          {tabs}
        </div>
      )}

      {/* Page Content */}
      <div>{children}</div>
    </motion.div>
  );
}

export default PageLayout;
