'use client';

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
  Home,
  LayoutDashboard,
} from 'lucide-react';

const contentNavigation = [
  {
    name: 'Overview',
    href: '/content',
    icon: LayoutDashboard,
    description: 'Content dashboard',
    exact: true,
  },
  {
    name: 'Keywords',
    href: '/content/keywords',
    icon: Search,
    description: 'Research & track keywords',
  },
  {
    name: 'Strategy',
    href: '/content/strategy',
    icon: Target,
    description: 'Content briefs & planning',
  },
  {
    name: 'Create',
    href: '/content/create',
    icon: Wand2,
    description: 'AI article generation',
  },
  {
    name: 'Library',
    href: '/content/library',
    icon: FileText,
    description: 'All articles',
  },
  {
    name: 'Calendar',
    href: '/content/calendar',
    icon: Calendar,
    description: 'Publishing schedule',
  },
  {
    name: 'Refresh',
    href: '/content/refresh',
    icon: RefreshCw,
    description: 'Content updates queue',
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
      {/* Content Sub-Navigation */}
      {!isNewArticlePage && (
        <motion.nav
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          className="border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60 sticky top-16 z-30"
        >
          <div className="px-4">
            <div className="flex items-center gap-1 h-12 overflow-x-auto">
              {contentNavigation.map((item) => {
                const isActive = item.exact
                  ? pathname === item.href
                  : pathname === item.href || pathname.startsWith(`${item.href}/`);

                return (
                  <Link
                    key={item.name}
                    href={item.href}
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
      )}

      {/* Main Content */}
      <main className="px-4 py-6">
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
