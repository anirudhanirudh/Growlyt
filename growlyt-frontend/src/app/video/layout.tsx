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
  PlusCircle,
  Video,
  User,
  BarChart3,
  Settings,
} from 'lucide-react';

const videoNavigation = [
  {
    name: 'Overview',
    href: '/video',
    icon: LayoutDashboard,
    exact: true,
  },
  {
    name: 'Create',
    href: '/video/create',
    icon: PlusCircle,
  },
  {
    name: 'Short-Form',
    href: '/video/shorts',
    icon: Video,
  },
  {
    name: 'Avatars',
    href: '/video/avatars',
    icon: User,
  },
  {
    name: 'Analytics',
    href: '/video/analytics',
    icon: BarChart3,
  },
  {
    name: 'Settings',
    href: '/video/settings',
    icon: Settings,
  },
];

function VideoNavigation({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();

  // Check for full-screen pages (editor)
  const isEditorPage = pathname.includes('/video/editor/');

  // Full-screen layout for editor
  if (isEditorPage) {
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
            {videoNavigation.map((item) => {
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

export default function VideoLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <AuthGuard>
      <BusinessProfileProvider>
        <AppShell>
          <VideoNavigation>{children}</VideoNavigation>
        </AppShell>
      </BusinessProfileProvider>
    </AuthGuard>
  );
}
