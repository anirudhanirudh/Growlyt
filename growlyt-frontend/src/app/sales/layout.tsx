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
  Headphones,
  Phone,
  Mail,
  Calendar,
  Shield,
} from 'lucide-react';

const salesNavigation = [
  {
    name: 'Overview',
    href: '/sales',
    icon: LayoutDashboard,
    exact: true,
  },
  {
    name: 'Lead Intelligence',
    href: '/sales/lead-intelligence',
    icon: Users,
  },
  {
    name: 'Voice Agents',
    href: '/sales/voice-agents',
    icon: Headphones,
  },
  {
    name: 'Call Center',
    href: '/sales/call-center',
    icon: Phone,
  },
  {
    name: 'Email Sequences',
    href: '/sales/email-sequences',
    icon: Mail,
  },
  {
    name: 'Meetings',
    href: '/sales/meeting-scheduler',
    icon: Calendar,
  },
  {
    name: 'Compliance',
    href: '/sales/compliance',
    icon: Shield,
  },
];

function SalesNavigation({ children }: { children: React.ReactNode }) {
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
            {salesNavigation.map((item) => {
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

export default function SalesLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <AuthGuard>
      <BusinessProfileProvider>
        <AppShell>
          <SalesNavigation>{children}</SalesNavigation>
        </AppShell>
      </BusinessProfileProvider>
    </AuthGuard>
  );
}
