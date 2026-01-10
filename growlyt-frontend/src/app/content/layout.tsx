'use client';

import * as React from 'react';
import { usePathname } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { cn } from '@/lib/utils';
import { AppShell } from '@/components/layouts/app-shell';
import { AuthGuard } from '@/components/auth';
import { BusinessProfileProvider } from '@/contexts/BusinessProfileContext';
import {
  Search,
  Target,
  Wand2,
  FileText,
  Calendar,
  RefreshCw,
  LayoutDashboard,
  Copy,
} from 'lucide-react';

const contentNavigation = [
  {
    name: 'Overview',
    href: '/content',
    icon: LayoutDashboard,
    exact: true,
  },
  {
    name: 'Keywords',
    href: '/content/keywords',
    icon: Search,
  },
  {
    name: 'Strategy',
    href: '/content/strategy',
    icon: Target,
  },
  {
    name: 'Create',
    href: '/content/create',
    icon: Wand2,
  },
  {
    name: 'Library',
    href: '/content/library',
    icon: FileText,
  },
  {
    name: 'Calendar',
    href: '/content/calendar',
    icon: Calendar,
  },
  {
    name: 'Refresh',
    href: '/content/refresh',
    icon: RefreshCw,
  },
  {
    name: 'Steal',
    href: '/content/steal',
    icon: Copy,
  },
];

function ContentNavigation({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();

  // Check if we're on the article editor page or new article page
  const isEditorPage = pathname.includes('/articles/') && pathname.includes('/edit');
  const isNewArticlePage = pathname === '/content/articles/new';

  // Full-screen layout for editor
  if (isEditorPage) {
    return <div className="h-screen overflow-hidden">{children}</div>;
  }

  return (
    <div className="min-h-full bg-background">
      {/* Tab Navigation Only */}
      {!isNewArticlePage && (
        <motion.nav
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          className="border-b bg-background sticky top-16 z-30"
        >
          <div className="px-6">
            <div className="flex items-center gap-1 overflow-x-auto">
              {contentNavigation.map((item) => {
                const isActive = item.exact
                  ? pathname === item.href
                  : pathname === item.href || pathname.startsWith(`${item.href}/`);

                return (
                  <Link
                    key={item.name}
                    href={item.href}
                    className={cn(
                      'flex items-center gap-2 px-4 py-3 text-sm font-medium transition-colors whitespace-nowrap border-b-2',
                      isActive
                        ? 'border-primary text-primary'
                        : 'border-transparent text-muted-foreground hover:text-foreground hover:border-muted-foreground/30'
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
      )}

      {/* Main Content */}
      <main className="px-6 py-8 mt-2">
        {children}
      </main>
    </div>
  );
}

export default function ContentLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <AuthGuard>
      <BusinessProfileProvider>
        <AppShell>
          <ContentNavigation>{children}</ContentNavigation>
        </AppShell>
      </BusinessProfileProvider>
    </AuthGuard>
  );
}
