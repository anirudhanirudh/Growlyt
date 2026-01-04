'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { User, Building, Users, CreditCard, Shield, ScrollText, FileCheck, TrendingUp, Zap } from 'lucide-react';
import { cn } from '@/lib/utils';
import { AppShell } from '@/components/layouts/app-shell';
import { AuthGuard } from '@/components/auth';

const settingsNavItems = [
  {
    title: 'Profile',
    href: '/settings/profile',
    icon: User,
    description: 'Manage your personal information',
  },
  {
    title: 'Organization',
    href: '/settings/organization',
    icon: Building,
    description: 'Organization settings and preferences',
  },
  {
    title: 'Team',
    href: '/settings/team',
    icon: Users,
    description: 'Manage team members and permissions',
  },
  {
    title: 'Security',
    href: '/settings/security',
    icon: Shield,
    description: 'Security settings and SSO configuration',
  },
  {
    title: 'Audit Log',
    href: '/settings/audit-log',
    icon: ScrollText,
    description: 'Activity logs and compliance tracking',
  },
  {
    title: 'Compliance',
    href: '/settings/compliance',
    icon: FileCheck,
    description: 'GDPR and data privacy management',
  },
  {
    title: 'Billing',
    href: '/settings/billing',
    icon: CreditCard,
    description: 'Subscription, usage, and invoices',
  },
  {
    title: 'ROI Dashboard',
    href: '/settings/roi',
    icon: TrendingUp,
    description: 'Track return on investment',
  },
  {
    title: 'Autopilot',
    href: '/settings/autopilot',
    icon: Zap,
    description: 'Automated content and SEO settings',
  },
];

export default function SettingsLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const pathname = usePathname();

  return (
    <AuthGuard>
      <AppShell>
      <div className="flex flex-col gap-8">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Settings</h1>
          <p className="text-muted-foreground mt-1">
            Manage your account and organization settings
          </p>
        </div>

        <div className="flex flex-col gap-8 lg:flex-row">
          {/* Sidebar navigation */}
          <nav className="w-full lg:w-64 shrink-0">
            <ul className="space-y-1">
              {settingsNavItems.map((item) => {
                const isActive = pathname === item.href || pathname.startsWith(`${item.href}/`);
                const Icon = item.icon;

                return (
                  <li key={item.href}>
                    <Link
                      href={item.href}
                      className={cn(
                        'flex items-center gap-3 rounded-lg px-3 py-2 text-sm transition-colors',
                        isActive
                          ? 'bg-primary text-primary-foreground'
                          : 'text-muted-foreground hover:bg-accent hover:text-accent-foreground'
                      )}
                    >
                      <Icon className="h-4 w-4" />
                      {item.title}
                    </Link>
                  </li>
                );
              })}
            </ul>
          </nav>

          {/* Main content */}
          <div className="flex-1 min-w-0">{children}</div>
        </div>
      </div>
      </AppShell>
    </AuthGuard>
  );
}
