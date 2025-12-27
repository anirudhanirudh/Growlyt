'use client';

import { usePathname } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { cn } from '@/lib/utils';
import { AppShell } from '@/components/layouts/app-shell';
import { AuthGuard } from '@/components/auth';
import { BusinessProfileProvider } from '@/contexts/BusinessProfileContext';
import {
  Users,
  FormInput,
  Workflow,
  Mail,
  LayoutDashboard,
  Settings,
} from 'lucide-react';

const leadsNavigation = [
  {
    name: 'Overview',
    href: '/leads',
    icon: LayoutDashboard,
    exact: true,
  },
  {
    name: 'All Leads',
    href: '/leads/all',
    icon: Users,
  },
  {
    name: 'Forms',
    href: '/leads/forms',
    icon: FormInput,
  },
  {
    name: 'Sequences',
    href: '/leads/sequences',
    icon: Workflow,
  },
  {
    name: 'Templates',
    href: '/leads/templates',
    icon: Mail,
  },
  {
    name: 'Scoring',
    href: '/leads/scoring',
    icon: Settings,
  },
];

function LeadsNavigation({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();

  // Check if we're on a detail page (e.g., /leads/[leadId])
  const isDetailPage = pathname.match(/^\/leads\/[a-f0-9-]{36}$/);
  const isFormBuilderPage = pathname.includes('/forms/') && (pathname.includes('/edit') || pathname.includes('/new'));
  const isSequenceBuilderPage = pathname.includes('/sequences/') && (pathname.includes('/edit') || pathname.includes('/new'));
  const isTemplateEditorPage = pathname.includes('/templates/') && (pathname.includes('/edit') || pathname.includes('/new'));

  // Full-screen layout for builders
  if (isFormBuilderPage || isSequenceBuilderPage || isTemplateEditorPage) {
    return <div className="h-screen overflow-hidden">{children}</div>;
  }

  return (
    <div className="min-h-full bg-background">
      {/* Tab Navigation */}
      {!isDetailPage && (
        <motion.nav
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          className="border-b bg-background sticky top-16 z-30"
        >
          <div className="px-6">
            <div className="flex items-center gap-1 overflow-x-auto">
              {leadsNavigation.map((item) => {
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

export default function LeadsLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <AuthGuard>
      <BusinessProfileProvider>
        <AppShell>
          <LeadsNavigation>{children}</LeadsNavigation>
        </AppShell>
      </BusinessProfileProvider>
    </AuthGuard>
  );
}
