'use client';

import { usePathname } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { cn } from '@/lib/utils';
import {
  Search,
  Target,
  Wand2,
  FileText,
  Calendar,
  Archive,
  RefreshCw,
  TrendingUp,
} from 'lucide-react';

const contentNavigation = [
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

export default function ContentLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const pathname = usePathname();

  // Check if we're on the article editor page
  const isEditorPage = pathname.includes('/articles/') && pathname.includes('/edit');

  // Full-screen layout for editor
  if (isEditorPage) {
    return <div className="h-screen overflow-hidden">{children}</div>;
  }

  return (
    <div className="min-h-screen bg-background">
      {/* Content Navigation */}
      <motion.nav
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60 sticky top-0 z-40"
      >
        <div className="container mx-auto px-4">
          <div className="flex items-center gap-1 h-14 overflow-x-auto">
            {contentNavigation.map((item) => {
              const isActive = pathname === item.href || pathname.startsWith(`${item.href}/`);

              return (
                <Link
                  key={item.name}
                  href={item.href}
                  className={cn(
                    'flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-medium transition-colors whitespace-nowrap',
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

      {/* Main Content */}
      <main className="container mx-auto px-4 py-6">
        {children}
      </main>
    </div>
  );
}
