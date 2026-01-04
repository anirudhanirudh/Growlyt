'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { Search, FileText, Type, Hash, LayoutDashboard } from 'lucide-react';
import { cn } from '@/lib/utils';
import { AppShell } from '@/components/layouts/app-shell';
import { AuthGuard } from '@/components/auth';
import { motion } from 'framer-motion';

const toolsNavigation = [
  {
    name: 'Overview',
    href: '/tools',
    icon: LayoutDashboard,
    exact: true,
  },
  {
    name: 'SEO Audit',
    href: '/tools/seo-audit',
    icon: Search,
  },
  {
    name: 'Content Grader',
    href: '/tools/content-grader',
    icon: FileText,
  },
  {
    name: 'Headline Analyzer',
    href: '/tools/headline-analyzer',
    icon: Type,
  },
  {
    name: 'Keyword Checker',
    href: '/tools/keyword-checker',
    icon: Hash,
  },
];

function ToolsNavigation({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();

  return (
    <div className="min-h-full bg-background">
      {/* Tab Navigation */}
      <motion.nav
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="border-b bg-background sticky top-16 z-30"
      >
        <div className="px-6">
          <div className="flex items-center gap-1 overflow-x-auto">
            {toolsNavigation.map((item) => {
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

      {/* Main Content */}
      <main className="px-6 py-8">
        {children}
      </main>
    </div>
  );
}

export default function ToolsLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <AuthGuard>
      <AppShell>
        <ToolsNavigation>{children}</ToolsNavigation>
      </AppShell>
    </AuthGuard>
  );
}
