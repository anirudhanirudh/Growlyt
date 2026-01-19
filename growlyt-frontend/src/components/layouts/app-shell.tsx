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
  Building2,
  CreditCard,
  Target,
  Zap,
  MapPin,
  Share2,
  Bot,
  Plug2,
  Wrench,
  Video,
  Megaphone,
  Headphones,
} from 'lucide-react';
import { useTheme } from 'next-themes';
import { cn } from '@/lib/utils';
import { Button } from '@/components/ui/button';
import { UserAvatar } from '@/components/ui/avatar';
import { Popover, PopoverContent, PopoverTrigger } from '@/components/ui/popover';
import { useUIStore } from '@/stores/uiStore';
import { useAuthStore } from '@/stores/authStore';
import { ImpersonationBanner, useImpersonation } from '@/components/agency/impersonation-banner';

// Mock notifications data
interface Notification {
  id: string;
  title: string;
  message: string;
  type: 'info' | 'success' | 'warning' | 'error';
  read: boolean;
  createdAt: string;
}

const mockNotifications: Notification[] = [
  {
    id: '1',
    title: 'New article published',
    message: 'Your article "10 SEO Tips" has been successfully published.',
    type: 'success',
    read: false,
    createdAt: '2024-12-31T10:30:00Z',
  },
  {
    id: '2',
    title: 'Keyword ranking improved',
    message: '"Best marketing tools" moved from #8 to #3.',
    type: 'info',
    read: false,
    createdAt: '2024-12-31T09:15:00Z',
  },
  {
    id: '3',
    title: 'New lead captured',
    message: 'John Doe submitted a contact form on your website.',
    type: 'info',
    read: true,
    createdAt: '2024-12-30T16:45:00Z',
  },
  {
    id: '4',
    title: 'Content refresh needed',
    message: '3 articles are due for content refresh.',
    type: 'warning',
    read: true,
    createdAt: '2024-12-30T14:20:00Z',
  },
];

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
      { title: 'Sites', href: '/sites', icon: Globe },
      { title: 'Content', href: '/content', icon: FileText },
      { title: 'Video Studio', href: '/video', icon: Video },
      { title: 'AI Sales', href: '/sales', icon: Headphones },
      { title: 'Paid Ads', href: '/ads', icon: Megaphone },
      { title: 'SEO', href: '/seo', icon: Search },
      { title: 'CRO Engine', href: '/cro', icon: Zap },
      { title: 'Local SEO', href: '/local-seo', icon: MapPin },
      { title: 'Distribution', href: '/distribution', icon: Share2 },
      { title: 'Leads', href: '/leads', icon: Users },
      { title: 'Competitors', href: '/competitors', icon: Target },
      { title: 'Analytics', href: '/analytics', icon: BarChart3 },
      { title: 'AI Assistant', href: '/assistant', icon: Bot },
      { title: 'Integrations', href: '/integrations', icon: Plug2 },
      { title: 'Free Tools', href: '/tools', icon: Wrench },
    ],
  },
  {
    title: 'Agency',
    items: [
      { title: 'Agency Portal', href: '/agency', icon: Building2 },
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
  const { isImpersonating, session: impersonationSession } = useImpersonation();

  const [mounted, setMounted] = React.useState(false);
  const [notifications, setNotifications] = React.useState<Notification[]>(mockNotifications);
  const [notificationsOpen, setNotificationsOpen] = React.useState(false);

  const unreadCount = notifications.filter((n) => !n.read).length;

  // First effect: mark as mounted
  React.useEffect(() => {
    setMounted(true);
  }, []);

  // Second effect: rehydrate Zustand AFTER mounted state is set
  // This ensures the first client render matches server render
  React.useEffect(() => {
    if (mounted) {
      // Delay rehydration to next frame to ensure hydration is complete
      requestAnimationFrame(() => {
        useUIStore.persist.rehydrate();
      });
    }
  }, [mounted]);

  const markAllAsRead = () => {
    setNotifications((prev) => prev.map((n) => ({ ...n, read: true })));
  };

  const markAsRead = (id: string) => {
    setNotifications((prev) =>
      prev.map((n) => (n.id === id ? { ...n, read: true } : n))
    );
  };

  const formatNotificationTime = (dateString: string) => {
    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now.getTime() - date.getTime();
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMs / 3600000);
    const diffDays = Math.floor(diffMs / 86400000);

    if (diffMins < 1) return 'Just now';
    if (diffMins < 60) return `${diffMins}m ago`;
    if (diffHours < 24) return `${diffHours}h ago`;
    return `${diffDays}d ago`;
  };

  const getNotificationIcon = (type: Notification['type']) => {
    switch (type) {
      case 'success':
        return 'bg-emerald-100 text-emerald-600';
      case 'warning':
        return 'bg-amber-100 text-amber-600';
      case 'error':
        return 'bg-red-100 text-red-600';
      default:
        return 'bg-blue-100 text-blue-600';
    }
  };

  const themeOptions = [
    { value: 'light', label: 'Light', icon: Sun },
    { value: 'dark', label: 'Dark', icon: Moon },
    { value: 'system', label: 'System', icon: Laptop },
  ];

  // Use default values until mounted to avoid hydration mismatch with persisted state
  const effectiveSidebarCollapsed = mounted ? sidebarCollapsed : false;
  const effectiveSidebarOpen = mounted ? sidebarOpen : false;

  // Server-side and initial client render: return a minimal shell to avoid hydration mismatch
  // This ensures both server and client render exactly the same initial HTML
  if (!mounted) {
    return (
      <div className="flex min-h-screen">
        {/* Sidebar placeholder */}
        <aside className="fixed inset-y-0 left-0 z-50 flex flex-col border-r bg-sidebar transition-all duration-300 w-64 -translate-x-full lg:translate-x-0">
          <div className="flex h-16 items-center border-b px-4">
            <div className="flex items-center gap-2">
              <div className="h-8 w-8 rounded-lg bg-primary flex items-center justify-center flex-shrink-0">
                <span className="text-primary-foreground font-bold">G</span>
              </div>
              <span className="text-xl font-bold">Growlyt</span>
            </div>
          </div>
          <nav className="flex-1 overflow-y-auto p-2" />
        </aside>
        {/* Main content placeholder */}
        <div className="flex flex-1 flex-col transition-all duration-300 lg:ml-64">
          <header className="sticky top-0 z-30 flex h-16 items-center border-b bg-background/95 backdrop-blur px-4 lg:px-6">
            <div className="flex-1" />
          </header>
          <main className="flex-1 overflow-y-auto">
            <div className="container py-6">{children}</div>
          </main>
        </div>
      </div>
    );
  }

  return (
    <div className="flex min-h-screen">
      {/* Impersonation Banner */}
      {isImpersonating && <ImpersonationBanner />}

      {/* Mobile sidebar backdrop */}
      <AnimatePresence>
        {effectiveSidebarOpen && (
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
          effectiveSidebarCollapsed ? 'w-16' : 'w-64',
          effectiveSidebarOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'
        )}
      >
        {/* Logo */}
        <div className="flex h-16 items-center border-b px-4">
          <Link href="/dashboard" className="flex items-center gap-2">
            <div className="h-8 w-8 rounded-lg bg-primary flex items-center justify-center flex-shrink-0">
              <span className="text-primary-foreground font-bold">G</span>
            </div>
            <span
              className={cn(
                'text-xl font-bold transition-opacity duration-200',
                effectiveSidebarCollapsed ? 'opacity-0 w-0 overflow-hidden' : 'opacity-100'
              )}
            >
              Growlyt
            </span>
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
              {group.title && !effectiveSidebarCollapsed && (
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
                          effectiveSidebarCollapsed && 'justify-center'
                        )}
                      >
                        <Icon className="h-5 w-5 flex-shrink-0" />
                        {!effectiveSidebarCollapsed && (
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
            className={cn('w-full', effectiveSidebarCollapsed && 'justify-center px-2')}
            onClick={toggleSidebar}
          >
            {effectiveSidebarCollapsed ? (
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
      <div
        className={cn(
          'flex flex-1 flex-col transition-all duration-300',
          effectiveSidebarCollapsed ? 'lg:ml-16' : 'lg:ml-64'
        )}
      >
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
            <Popover open={notificationsOpen} onOpenChange={setNotificationsOpen}>
              <PopoverTrigger asChild>
                <Button variant="ghost" size="icon" className="relative">
                  <Bell className="h-5 w-5" />
                  {unreadCount > 0 && (
                    <span className="absolute right-1 top-1 flex h-4 min-w-[16px] items-center justify-center rounded-full bg-destructive px-1 text-[10px] font-medium text-destructive-foreground">
                      {unreadCount > 9 ? '9+' : unreadCount}
                    </span>
                  )}
                </Button>
              </PopoverTrigger>
              <PopoverContent align="end" className="w-80 p-0">
                {/* Header */}
                <div className="flex items-center justify-between border-b px-4 py-3">
                  <h3 className="font-semibold">Notifications</h3>
                  {unreadCount > 0 && (
                    <Button
                      variant="ghost"
                      size="sm"
                      className="h-auto p-0 text-xs text-muted-foreground hover:text-foreground"
                      onClick={markAllAsRead}
                    >
                      Mark all as read
                    </Button>
                  )}
                </div>

                {/* Notifications List */}
                <div className="max-h-80 overflow-y-auto">
                  {notifications.length > 0 ? (
                    <div className="divide-y">
                      {notifications.map((notification) => (
                        <div
                          key={notification.id}
                          className={cn(
                            'flex gap-3 px-4 py-3 hover:bg-muted/50 cursor-pointer transition-colors',
                            !notification.read && 'bg-muted/30'
                          )}
                          onClick={() => markAsRead(notification.id)}
                        >
                          <div
                            className={cn(
                              'flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-full',
                              getNotificationIcon(notification.type)
                            )}
                          >
                            <Bell className="h-4 w-4" />
                          </div>
                          <div className="flex-1 min-w-0">
                            <div className="flex items-start justify-between gap-2">
                              <p className={cn('text-sm font-medium', !notification.read && 'text-foreground')}>
                                {notification.title}
                              </p>
                              {!notification.read && (
                                <span className="h-2 w-2 flex-shrink-0 rounded-full bg-primary mt-1.5" />
                              )}
                            </div>
                            <p className="text-xs text-muted-foreground line-clamp-2 mt-0.5">
                              {notification.message}
                            </p>
                            <p className="text-xs text-muted-foreground mt-1">
                              {formatNotificationTime(notification.createdAt)}
                            </p>
                          </div>
                        </div>
                      ))}
                    </div>
                  ) : (
                    <div className="flex flex-col items-center justify-center py-8 text-center">
                      <div className="flex h-12 w-12 items-center justify-center rounded-full bg-muted mb-3">
                        <Bell className="h-6 w-6 text-muted-foreground" />
                      </div>
                      <p className="text-sm font-medium">No notifications</p>
                      <p className="text-xs text-muted-foreground mt-1">
                        You're all caught up!
                      </p>
                    </div>
                  )}
                </div>

                {/* Footer */}
                {notifications.length > 0 && (
                  <div className="border-t px-4 py-3">
                    <Button
                      variant="ghost"
                      size="sm"
                      className="w-full justify-center text-sm"
                      onClick={() => {
                        setNotificationsOpen(false);
                        // Navigate to notifications page if exists
                      }}
                    >
                      View all notifications
                    </Button>
                  </div>
                )}
              </PopoverContent>
            </Popover>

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
