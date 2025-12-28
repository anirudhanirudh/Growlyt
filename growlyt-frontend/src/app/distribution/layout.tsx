'use client';

import { usePathname } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { cn } from '@/lib/utils';
import { AppShell } from '@/components/layouts/app-shell';
import { AuthGuard } from '@/components/auth';
import { BusinessProfileProvider } from '@/contexts/BusinessProfileContext';
import {
  LayoutDashboard,
  Users,
  Share2,
  Calendar,
  Repeat2,
  Mail,
  ExternalLink,
  TrendingUp,
} from 'lucide-react';

const distributionNavigation = [
  {
    name: 'Overview',
    href: '/distribution',
    icon: LayoutDashboard,
    exact: true,
  },
  {
    name: 'Accounts',
    href: '/distribution/accounts',
    icon: Users,
  },
  {
    name: 'Compose',
    href: '/distribution/compose',
    icon: Share2,
  },
  {
    name: 'Calendar',
    href: '/distribution/calendar',
    icon: Calendar,
  },
  {
    name: 'Repurpose',
    href: '/distribution/repurpose',
    icon: Repeat2,
  },
  {
    name: 'Newsletters',
    href: '/distribution/newsletters',
    icon: Mail,
  },
  {
    name: 'Syndication',
    href: '/distribution/syndication',
    icon: ExternalLink,
  },
  {
    name: 'Analytics',
    href: '/distribution/analytics',
    icon: TrendingUp,
  },
];

function DistributionNavigation({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();

  // Check if we're on a full-screen page (e.g., newsletter builder)
  const isFullScreenPage = pathname.includes('/newsletters/') &&
    (pathname.includes('/new') || pathname.includes('/edit'));

  // Full-screen layout for builder pages
  if (isFullScreenPage) {
    return <div className="h-screen overflow-hidden">{children}</div>;
  }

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
            {distributionNavigation.map((item) => {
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
      <main className="px-6 py-8 mt-2">
        {children}
      </main>
    </div>
  );
}

export default function DistributionLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <AuthGuard>
      <BusinessProfileProvider>
        <AppShell>
          <DistributionNavigation>{children}</DistributionNavigation>
        </AppShell>
      </BusinessProfileProvider>
    </AuthGuard>
  );
}
