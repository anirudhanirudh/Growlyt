'use client';

import { useParams, usePathname } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { cn } from '@/lib/utils';
import {
  LayoutDashboard,
  AlertCircle,
  Activity,
  FileSearch,
  Link2,
} from 'lucide-react';
import { SeedDataProvider } from '@/contexts/SeedDataContext';
import { SeedDataBanner } from '@/components/common/SeedDataBanner';

const seoNavigation = [
  {
    name: 'Overview',
    href: '',
    icon: LayoutDashboard,
    description: 'SEO health dashboard',
    exact: true,
  },
  {
    name: 'Issues',
    href: '/issues',
    icon: AlertCircle,
    description: 'SEO issues & fixes',
  },
  {
    name: 'Vitals',
    href: '/vitals',
    icon: Activity,
    description: 'Core Web Vitals',
  },
  {
    name: 'Indexing',
    href: '/indexing',
    icon: FileSearch,
    description: 'Page indexation status',
  },
  {
    name: 'Integrations',
    href: '/integrations',
    icon: Link2,
    description: 'GSC & GA4 connections',
  },
];

export default function SeoLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const params = useParams();
  const pathname = usePathname();
  const websiteId = params.websiteId as string;
  const basePath = `/websites/${websiteId}/seo`;

  return (
    <SeedDataProvider>
      <div className="min-h-full bg-background">
        {/* SEO Sub-Navigation */}
        <motion.nav
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          className="border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60"
        >
          <div className="px-4">
            <div className="flex items-center gap-1 h-12 overflow-x-auto">
              {seoNavigation.map((item) => {
                const fullHref = basePath + item.href;
                const isActive = item.exact
                  ? pathname === fullHref
                  : pathname === fullHref || pathname.startsWith(`${fullHref}/`);

                return (
                  <Link
                    key={item.name}
                    href={fullHref}
                    className={cn(
                      'flex items-center gap-2 px-3 py-1.5 rounded-md text-sm font-medium transition-colors whitespace-nowrap',
                      isActive
                        ? 'bg-primary/10 text-primary'
                        : 'text-muted-foreground hover:text-foreground hover:bg-muted'
                    )}
                  >
                    <item.icon className="h-4 w-4" />
                    {item.name}
                  </Link>
                );
              })}
            </div>
          </div>
        </motion.nav>

        {/* Seed Data Banner */}
        <div className="px-4 pt-4">
          <SeedDataBanner />
        </div>

        {/* Main Content */}
        <main className="px-4 py-6">
          {children}
        </main>
      </div>
    </SeedDataProvider>
  );
}
