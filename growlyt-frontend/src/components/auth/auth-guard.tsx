'use client';

import { useEffect, useState } from 'react';
import { useRouter, usePathname } from 'next/navigation';
import { motion } from 'framer-motion';
import { Loader2, ShieldAlert, Lock } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { useAuthStore, type OrganizationRole } from '@/stores/authStore';

interface AuthGuardProps {
  children: React.ReactNode;
  requiredPermissions?: string[];
  requiredRoles?: OrganizationRole[];
  fallback?: React.ReactNode;
  redirectTo?: string;
}

/**
 * AuthGuard - Protects routes that require authentication
 * Redirects unauthenticated users to login with a redirect parameter
 */
export function AuthGuard({
  children,
  requiredPermissions,
  requiredRoles,
  fallback,
  redirectTo = '/login',
}: AuthGuardProps) {
  const router = useRouter();
  const pathname = usePathname();
  const [mounted, setMounted] = useState(false);
  const {
    isAuthenticated,
    isLoading,
    isInitialized,
    hasPermission,
    hasRole,
  } = useAuthStore();

  // Mark as mounted after initial render to avoid hydration mismatch
  useEffect(() => {
    setMounted(true);
  }, []);

  useEffect(() => {
    // Wait for mount and initialization
    if (!mounted || !isInitialized) return;

    // Redirect if not authenticated
    if (!isAuthenticated) {
      const redirectUrl = `${redirectTo}?redirect=${encodeURIComponent(pathname)}`;
      router.push(redirectUrl);
    }
  }, [mounted, isAuthenticated, isInitialized, pathname, redirectTo, router]);

  // Always show children during SSR and initial client render to avoid hydration mismatch
  // The children (AppShell) will handle its own loading skeleton
  if (!mounted) {
    return <>{children}</>;
  }

  // Show loading state while initializing (only after mount)
  if (!isInitialized || isLoading) {
    return fallback || <PageLoader />;
  }

  // Not authenticated - will be redirected
  if (!isAuthenticated) {
    return fallback || <PageLoader />;
  }

  // Check required roles
  if (requiredRoles && requiredRoles.length > 0) {
    if (!hasRole(requiredRoles)) {
      return <AccessDenied message="You don't have the required role to access this page." />;
    }
  }

  // Check required permissions
  if (requiredPermissions && requiredPermissions.length > 0) {
    const hasAllPermissions = requiredPermissions.every((p) => hasPermission(p));
    if (!hasAllPermissions) {
      return <AccessDenied message="You don't have permission to access this page." />;
    }
  }

  return <>{children}</>;
}

interface GuestGuardProps {
  children: React.ReactNode;
  redirectTo?: string;
}

/**
 * GuestGuard - Protects routes that should only be accessible to unauthenticated users
 * Redirects authenticated users away from auth pages
 */
export function GuestGuard({
  children,
  redirectTo = '/dashboard',
}: GuestGuardProps) {
  const router = useRouter();
  const { isAuthenticated, isLoading, isInitialized } = useAuthStore();

  useEffect(() => {
    // Wait for initialization
    if (!isInitialized) return;

    // Redirect if authenticated
    if (isAuthenticated) {
      router.push(redirectTo);
    }
  }, [isAuthenticated, isInitialized, redirectTo, router]);

  // Show loading state while initializing
  if (!isInitialized || isLoading) {
    return <PageLoader />;
  }

  // Authenticated - will be redirected
  if (isAuthenticated) {
    return <PageLoader />;
  }

  return <>{children}</>;
}

interface RoleGuardProps {
  children: React.ReactNode;
  roles: OrganizationRole | OrganizationRole[];
  fallback?: React.ReactNode;
}

/**
 * RoleGuard - Shows content only if user has one of the required roles
 * Use within authenticated pages for role-based UI elements
 */
export function RoleGuard({ children, roles, fallback }: RoleGuardProps) {
  const { hasRole, isAuthenticated } = useAuthStore();

  if (!isAuthenticated) {
    return fallback || null;
  }

  if (!hasRole(roles)) {
    return fallback || null;
  }

  return <>{children}</>;
}

interface PermissionGuardProps {
  children: React.ReactNode;
  permissions: string | string[];
  fallback?: React.ReactNode;
  requireAll?: boolean;
}

/**
 * PermissionGuard - Shows content only if user has required permissions
 * Use within authenticated pages for permission-based UI elements
 */
export function PermissionGuard({
  children,
  permissions,
  fallback,
  requireAll = true,
}: PermissionGuardProps) {
  const { hasPermission, isAuthenticated } = useAuthStore();

  if (!isAuthenticated) {
    return fallback || null;
  }

  const permissionsList = Array.isArray(permissions) ? permissions : [permissions];

  const hasRequiredPermissions = requireAll
    ? permissionsList.every((p) => hasPermission(p))
    : permissionsList.some((p) => hasPermission(p));

  if (!hasRequiredPermissions) {
    return fallback || null;
  }

  return <>{children}</>;
}

/**
 * Page loader component shown during auth state loading
 */
export function PageLoader() {
  return (
    <div className="flex min-h-screen items-center justify-center">
      <motion.div
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        className="text-center"
      >
        <Loader2 className="h-8 w-8 animate-spin text-primary mx-auto mb-4" />
        <p className="text-sm text-muted-foreground">Loading...</p>
      </motion.div>
    </div>
  );
}

/**
 * Access denied component shown when user lacks required permissions
 */
export function AccessDenied({ message }: { message?: string }) {
  const router = useRouter();

  return (
    <div className="flex min-h-screen items-center justify-center p-4">
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        className="w-full max-w-md"
      >
        <Card className="text-center">
          <CardHeader>
            <div className="mx-auto mb-4 h-16 w-16 rounded-full bg-destructive/10 flex items-center justify-center">
              <ShieldAlert className="h-8 w-8 text-destructive" />
            </div>
            <CardTitle className="text-2xl">Access Denied</CardTitle>
            <CardDescription>
              {message || "You don't have permission to access this page."}
            </CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <p className="text-sm text-muted-foreground">
              If you believe this is an error, please contact your administrator
              or try logging in with a different account.
            </p>
            <div className="flex gap-3 justify-center">
              <Button variant="outline" onClick={() => router.back()}>
                Go Back
              </Button>
              <Button onClick={() => router.push('/dashboard')}>
                Go to Dashboard
              </Button>
            </div>
          </CardContent>
        </Card>
      </motion.div>
    </div>
  );
}

/**
 * Authentication required component shown on public pages
 * when a feature requires authentication
 */
export function AuthRequired({
  title = 'Sign in required',
  description = 'You need to sign in to access this feature.',
}: {
  title?: string;
  description?: string;
}) {
  const router = useRouter();
  const pathname = usePathname();

  const handleSignIn = () => {
    router.push(`/login?redirect=${encodeURIComponent(pathname)}`);
  };

  return (
    <Card className="text-center max-w-md mx-auto">
      <CardHeader>
        <div className="mx-auto mb-4 h-12 w-12 rounded-full bg-muted flex items-center justify-center">
          <Lock className="h-6 w-6 text-muted-foreground" />
        </div>
        <CardTitle>{title}</CardTitle>
        <CardDescription>{description}</CardDescription>
      </CardHeader>
      <CardContent>
        <Button onClick={handleSignIn} className="w-full">
          Sign In
        </Button>
      </CardContent>
    </Card>
  );
}
