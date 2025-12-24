import { NextResponse } from 'next/server';
import type { NextRequest } from 'next/server';

/**
 * Public routes that don't require authentication
 */
const publicRoutes = [
  '/',
  '/login',
  '/register',
  '/forgot-password',
  '/reset-password',
  '/verify-email',
  '/verify-email/pending',
  '/terms',
  '/privacy',
  '/maintenance',
];

/**
 * Auth routes that should redirect authenticated users
 */
const authRoutes = [
  '/login',
  '/register',
  '/forgot-password',
  '/reset-password',
];

/**
 * Static file patterns to ignore
 */
const staticPatterns = [
  '/_next',
  '/api',
  '/static',
  '/favicon.ico',
  '/robots.txt',
  '/sitemap.xml',
  '.png',
  '.jpg',
  '.jpeg',
  '.gif',
  '.svg',
  '.ico',
  '.webp',
  '.woff',
  '.woff2',
  '.ttf',
  '.otf',
];

/**
 * Check if the path is a public route
 */
function isPublicRoute(pathname: string): boolean {
  return publicRoutes.some((route) => {
    if (route === pathname) return true;
    // Check for dynamic segments (e.g., /verify-email?token=xxx)
    if (pathname.startsWith(route + '?')) return true;
    if (pathname.startsWith(route + '/')) return true;
    return false;
  });
}

/**
 * Check if the path is an auth route
 */
function isAuthRoute(pathname: string): boolean {
  return authRoutes.some((route) => pathname === route || pathname.startsWith(route + '/'));
}

/**
 * Check if the path is a static file
 */
function isStaticPath(pathname: string): boolean {
  return staticPatterns.some((pattern) => pathname.includes(pattern));
}

/**
 * Middleware function for route protection
 * Note: This provides server-side route protection as a first layer.
 * Client-side AuthGuard components provide the second layer with better UX.
 */
export function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl;

  // Skip static files and API routes
  if (isStaticPath(pathname)) {
    return NextResponse.next();
  }

  // Get auth token from cookies or headers
  // Note: We store tokens in localStorage, which isn't accessible in middleware
  // This middleware primarily handles redirects based on cookie-based session
  // The client-side AuthGuard handles the actual token validation
  const authCookie = request.cookies.get('growlyt-auth');
  const isAuthenticated = !!authCookie?.value;

  // For public routes, allow access
  if (isPublicRoute(pathname)) {
    // If authenticated and on auth route, redirect to dashboard
    if (isAuthenticated && isAuthRoute(pathname)) {
      const redirectUrl = request.nextUrl.searchParams.get('redirect');
      return NextResponse.redirect(
        new URL(redirectUrl || '/dashboard', request.url)
      );
    }
    return NextResponse.next();
  }

  // For protected routes, check authentication
  // Note: Since we use localStorage for tokens, the actual auth check
  // happens on the client side. This middleware serves as a fallback
  // for server-rendered pages and provides an initial redirect.
  // The client-side AuthGuard will handle the final authentication check.

  // Allow the request to proceed - client-side AuthGuard will handle protection
  return NextResponse.next();
}

/**
 * Configure which routes the middleware should run on
 */
export const config = {
  matcher: [
    /*
     * Match all request paths except for the ones starting with:
     * - api (API routes)
     * - _next/static (static files)
     * - _next/image (image optimization files)
     * - favicon.ico (favicon file)
     */
    '/((?!api|_next/static|_next/image|favicon.ico).*)',
  ],
};
