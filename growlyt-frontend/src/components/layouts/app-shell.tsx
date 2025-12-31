'use client';

import * as React from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Home,
  Globe,
  FileText,
  Search,
  Users,
  BarChart3,
  Settings,
  HelpCircle,
  ChevronLeft,
  ChevronRight,
  Bell,
  Menu,
  X,
  Sun,
  Moon,
  Laptop,
  LogOut,
  User,
  Building,
  CreditCard,
  Target,
  Zap,
  MapPin,
  Share2,
  Bot,
  Plug2,
} from 'lucide-react';
import { useTheme } from 'next-themes';
import { cn } from '@/lib/utils';
import { Button } from '@/components/ui/button';
import { UserAvatar } from '@/components/ui/avatar';
import { useUIStore } from '@/stores/uiStore';
import { useAuthStore } from '@/stores/authStore';

interface NavItem {
  title: string;
  href: string;
  icon: React.ElementType;
  badge?: number;
}

interface NavGroup {
  title?: string;
  items: NavItem[];
}

const navigation: NavGroup[] = [
  {
    items: [
      { title: 'Dashboard', href: '/dashboard', icon: Home },
      { title: 'Websites', href: '/websites', icon: Globe },
      { title: 'Content', href: '/content', icon: FileText },
      { title: 'SEO', href: '/seo', icon: Search },
      { title: 'CRO Engine', href: '/cro', icon: Zap },
      { title: 'Local SEO', href: '/local-seo', icon: MapPin },
      { title: 'Distribution', href: '/distribution', icon: Share2 },
      { title: 'Leads', href: '/leads', icon: Users },
      { title: 'Competitors', href: '/competitors', icon: Target },
      { title: 'Analytics', href: '/analytics', icon: BarChart3 },
      { title: 'AI Assistant', href: '/assistant', icon: Bot },
      { title: 'Integrations', href: '/integrations', icon: Plug2 },
    ],
  },
  {
    title: 'Support',
    items: [
      { title: 'Settings', href: '/settings', icon: Settings },
      { title: 'Help & Support', href: '/help', icon: HelpCircle },
    ],
  },
];

interface AppShellProps {
  children: React.ReactNode;
}

export function AppShell({ children }: AppShellProps) {
  const pathname = usePathname();
  const { theme, setTheme } = useTheme();
  const { sidebarCollapsed, sidebarOpen, toggleSidebar, setSidebarOpen } = useUIStore();
  const { user, logout } = useAuthStore();

  const [mounted, setMounted] = React.useState(false);

  React.useEffect(() => {
    setMounted(true);
  }, []);

  const themeOptions = [
    { value: 'light', label: 'Light', icon: Sun },
    { value: 'dark', label: 'Dark', icon: Moon },
    { value: 'system', label: 'System', icon: Laptop },
  ];

  return (
    <div className="flex min-h-screen">
      {/* Mobile sidebar backdrop */}
      <AnimatePresence>
        {sidebarOpen && (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            className="fixed inset-0 z-40 bg-black/50 lg:hidden"
            onClick={() => setSidebarOpen(false)}
          />
        )}
      </AnimatePresence>

      {/* Sidebar - fixed position, doesn't scroll with content */}
      <aside
        className={cn(
          'fixed inset-y-0 left-0 z-50 flex flex-col border-r bg-sidebar transition-all duration-300',
          sidebarCollapsed ? 'w-16' : 'w-64',
          sidebarOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'
        )}
      >
        {/* Logo */}
        <div className="flex h-16 items-center border-b px-4">
          <Link href="/dashboard" className="flex items-center gap-2">
            <div className="h-8 w-8 rounded-lg bg-primary flex items-center justify-center flex-shrink-0">
              <span className="text-primary-foreground font-bold">G</span>
            </div>
            {!sidebarCollapsed && (
              <motion.span
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0 }}
                className="text-xl font-bold"
              >
                Growlyt
              </motion.span>
            )}
          </Link>

          {/* Mobile close button */}
          <Button
            variant="ghost"
            size="icon-sm"
            className="ml-auto lg:hidden"
            onClick={() => setSidebarOpen(false)}
          >
            <X className="h-4 w-4" />
          </Button>
        </div>

        {/* Navigation */}
        <nav className="flex-1 overflow-y-auto p-2">
          {navigation.map((group, groupIndex) => (
            <div key={groupIndex} className="mb-4">
              {group.title && !sidebarCollapsed && (
                <p className="mb-2 px-3 text-xs font-semibold uppercase text-sidebar-foreground/50">
                  {group.title}
                </p>
              )}
              <ul className="space-y-1">
                {group.items.map((item) => {
                  const isActive = pathname === item.href || pathname.startsWith(`${item.href}/`);
                  const Icon = item.icon;

                  return (
                    <li key={item.href}>
                      <Link
                        href={item.href}
                        className={cn(
                          'flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium transition-colors',
                          isActive
                            ? 'bg-sidebar-accent text-sidebar-accent-foreground'
                            : 'text-sidebar-foreground hover:bg-sidebar-accent/50 hover:text-sidebar-accent-foreground',
                          sidebarCollapsed && 'justify-center'
                        )}
                      >
                        <Icon className="h-5 w-5 flex-shrink-0" />
                        {!sidebarCollapsed && (
                          <>
                            <span className="flex-1">{item.title}</span>
                            {item.badge && (
                              <span className="flex h-5 min-w-[20px] items-center justify-center rounded-full bg-primary px-1.5 text-xs text-primary-foreground">
                                {item.badge}
                              </span>
                            )}
                          </>
                        )}
                      </Link>
                    </li>
                  );
                })}
              </ul>
            </div>
          ))}
        </nav>

        {/* Collapse toggle */}
        <div className="hidden border-t p-2 lg:block">
          <Button
            variant="ghost"
            size="sm"
            className={cn('w-full', sidebarCollapsed && 'justify-center px-2')}
            onClick={toggleSidebar}
          >
            {sidebarCollapsed ? (
              <ChevronRight className="h-4 w-4" />
            ) : (
              <>
                <ChevronLeft className="h-4 w-4 mr-2" />
                Collapse
              </>
            )}
          </Button>
        </div>
      </aside>

      {/* Main content - offset by sidebar width */}
      <div className={cn(
        'flex flex-1 flex-col transition-all duration-300',
        sidebarCollapsed ? 'lg:ml-16' : 'lg:ml-64'
      )}>
        {/* Header */}
        <header className="sticky top-0 z-30 flex h-16 items-center border-b bg-background/95 backdrop-blur px-4 lg:px-6">
          {/* Mobile menu button */}
          <Button
            variant="ghost"
            size="icon"
            className="lg:hidden"
            onClick={() => setSidebarOpen(true)}
          >
            <Menu className="h-5 w-5" />
          </Button>

          {/* Search (placeholder) */}
          <div className="flex-1 px-4 lg:px-0">
            <div className="relative max-w-md">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
              <input
                type="text"
                placeholder="Search... (Cmd+K)"
                className="h-9 w-full rounded-md border bg-muted/50 pl-9 pr-4 text-sm outline-none focus:bg-background focus:ring-2 focus:ring-ring"
              />
            </div>
          </div>

          {/* Right actions */}
          <div className="flex items-center gap-2">
            {/* Theme toggle - always render container to avoid hydration mismatch */}
            <div className="relative">
              <Button
                variant="ghost"
                size="icon"
                onClick={() => {
                  const currentIndex = themeOptions.findIndex((t) => t.value === theme);
                  const nextIndex = (currentIndex + 1) % themeOptions.length;
                  setTheme(themeOptions[nextIndex].value);
                }}
                suppressHydrationWarning
              >
                {mounted ? (
                  theme === 'dark' ? (
                    <Moon className="h-5 w-5" />
                  ) : theme === 'light' ? (
                    <Sun className="h-5 w-5" />
                  ) : (
                    <Laptop className="h-5 w-5" />
                  )
                ) : (
                  <Sun className="h-5 w-5" />
                )}
              </Button>
            </div>

            {/* Notifications */}
            <Button variant="ghost" size="icon" className="relative">
              <Bell className="h-5 w-5" />
              <span className="absolute right-1 top-1 h-2 w-2 rounded-full bg-destructive" />
            </Button>

            {/* User menu */}
            <div className="relative group">
              <Button variant="ghost" className="gap-2">
                <UserAvatar
                  size="sm"
                  user={{
                    name: user?.fullName || 'User',
                    avatarUrl: user?.avatarUrl,
                  }}
                />
                <span className="hidden md:inline-block text-sm font-medium">
                  {user?.firstName || 'User'}
                </span>
              </Button>

              {/* Dropdown */}
              <div className="absolute right-0 top-full mt-1 hidden w-56 rounded-md border bg-popover p-1 shadow-lg group-hover:block">
                <div className="px-3 py-2 border-b">
                  <p className="text-sm font-medium">{user?.fullName || 'User'}</p>
                  <p className="text-xs text-muted-foreground">{user?.email || 'user@example.com'}</p>
                </div>
                <div className="py-1">
                  <Link
                    href="/settings/profile"
                    className="flex items-center gap-2 rounded-sm px-3 py-2 text-sm hover:bg-accent"
                  >
                    <User className="h-4 w-4" />
                    Profile
                  </Link>
                  <Link
                    href="/settings/organization"
                    className="flex items-center gap-2 rounded-sm px-3 py-2 text-sm hover:bg-accent"
                  >
                    <Building className="h-4 w-4" />
                    Organization
                  </Link>
                  <Link
                    href="/settings/billing"
                    className="flex items-center gap-2 rounded-sm px-3 py-2 text-sm hover:bg-accent"
                  >
                    <CreditCard className="h-4 w-4" />
                    Billing
                  </Link>
                </div>
                <div className="border-t py-1">
                  <button
                    onClick={logout}
                    className="flex w-full items-center gap-2 rounded-sm px-3 py-2 text-sm text-destructive hover:bg-accent"
                  >
                    <LogOut className="h-4 w-4" />
                    Log out
                  </button>
                </div>
              </div>
            </div>
          </div>
        </header>

        {/* Page content */}
        <main className="flex-1 overflow-y-auto">
          <div className="container py-6">{children}</div>
        </main>
      </div>
    </div>
  );
}
