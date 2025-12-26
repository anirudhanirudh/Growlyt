'use client';

import { Suspense, useState, useEffect } from 'react';
import Link from 'next/link';
import { useRouter, useSearchParams } from 'next/navigation';
import { motion } from 'framer-motion';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Eye, EyeOff, Mail, Lock, ArrowRight, AlertCircle, Loader2 } from 'lucide-react';
import { toast } from 'sonner';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Checkbox } from '@/components/ui/checkbox';
import { useAuthStore } from '@/stores/authStore';
import { authApi } from '@/lib/api/auth';
import type { ApiError } from '@/types/api';

const loginSchema = z.object({
  email: z.string().min(1, 'Email is required').email('Please enter a valid email address'),
  password: z.string().min(1, 'Password is required').min(8, 'Password must be at least 8 characters'),
  rememberMe: z.boolean().optional(),
});

type LoginForm = z.infer<typeof loginSchema>;

function LoginPageContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const [showPassword, setShowPassword] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [apiError, setApiError] = useState<string | null>(null);
  const { login, isAuthenticated, isLoading: authLoading } = useAuthStore();
  const redirectUrl = searchParams.get('redirect') || '/dashboard';

  // Redirect if already authenticated
  useEffect(() => {
    if (!authLoading && isAuthenticated) {
      router.push(redirectUrl);
    }
  }, [isAuthenticated, authLoading, router, redirectUrl]);

  const {
    register,
    handleSubmit,
    setValue,
    watch,
    formState: { errors },
  } = useForm<LoginForm>({
    resolver: zodResolver(loginSchema),
    defaultValues: {
      email: '',
      password: '',
      rememberMe: false,
    },
  });

  const rememberMe = watch('rememberMe');

  const onSubmit = async (data: LoginForm) => {
    setIsLoading(true);
    setApiError(null);

    try {
      const response = await authApi.login({
        email: data.email,
        password: data.password,
        rememberMe: data.rememberMe,
      });

      console.log('Login response:', response);
      console.log('Organization from response:', response.organization);

      // Update auth store with login response
      login(
        response.user,
        response.organization,
        response.accessToken,
        response.refreshToken
      );

      toast.success('Welcome back!', {
        description: 'You have successfully logged in.',
      });

      router.push(redirectUrl);
    } catch (error) {
      const apiError = error as ApiError;

      // Handle specific error codes
      if (apiError.code === 'UNAUTHORIZED' || apiError.code === 'INVALID_CREDENTIALS') {
        setApiError('Invalid email or password. Please try again.');
      } else if (apiError.code === 'ACCOUNT_LOCKED') {
        setApiError('Your account has been locked due to too many failed attempts. Please try again later or reset your password.');
      } else if (apiError.code === 'EMAIL_NOT_VERIFIED') {
        setApiError('Please verify your email address before logging in.');
        toast.error('Email not verified', {
          description: 'Check your inbox for the verification email.',
          action: {
            label: 'Resend',
            onClick: () => router.push(`/verify-email?email=${encodeURIComponent(data.email)}`),
          },
        });
      } else if (apiError.code === 'ACCOUNT_SUSPENDED') {
        setApiError('Your account has been suspended. Please contact support.');
      } else {
        setApiError(apiError.message || 'An unexpected error occurred. Please try again.');
      }

      toast.error('Login failed', {
        description: 'Please check your credentials and try again.',
      });
    } finally {
      setIsLoading(false);
    }
  };

  // Analytics event for page view
  useEffect(() => {
    // Track login page view
    if (typeof window !== 'undefined' && window.gtag) {
      window.gtag('event', 'login_page_viewed');
    }
  }, []);

  return (
    <div className="flex min-h-screen">
      {/* Left side - Form */}
      <div className="flex flex-1 flex-col justify-center px-4 py-12 sm:px-6 lg:flex-none lg:px-20 xl:px-24">
        <div className="mx-auto w-full max-w-sm lg:w-96">
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5 }}
          >
            {/* Logo */}
            <div className="mb-8">
              <Link href="/" className="flex items-center gap-2">
                <div className="h-10 w-10 rounded-lg bg-primary flex items-center justify-center">
                  <span className="text-primary-foreground font-bold text-xl">G</span>
                </div>
                <span className="text-2xl font-bold">Growlyt</span>
              </Link>
            </div>

            <Card className="border-0 shadow-none">
              <CardHeader className="p-0 mb-6">
                <CardTitle className="text-2xl">Welcome back</CardTitle>
                <CardDescription>
                  Sign in to your account to continue
                </CardDescription>
              </CardHeader>

              <CardContent className="p-0">
                {/* Global error message */}
                {apiError && (
                  <motion.div
                    initial={{ opacity: 0, height: 0 }}
                    animate={{ opacity: 1, height: 'auto' }}
                    exit={{ opacity: 0, height: 0 }}
                    className="mb-4 rounded-lg bg-destructive/10 border border-destructive/20 p-3"
                  >
                    <div className="flex items-start gap-2">
                      <AlertCircle className="h-4 w-4 text-destructive mt-0.5 flex-shrink-0" />
                      <p className="text-sm text-destructive">{apiError}</p>
                    </div>
                  </motion.div>
                )}

                <form onSubmit={handleSubmit(onSubmit)} className="space-y-5">
                  {/* Email */}
                  <div className="space-y-2">
                    <Label htmlFor="email" required>
                      Email address
                    </Label>
                    <Input
                      id="email"
                      type="email"
                      placeholder="you@company.com"
                      autoComplete="email"
                      autoFocus
                      leftIcon={<Mail className="h-4 w-4" />}
                      error={!!errors.email}
                      aria-describedby={errors.email ? 'email-error' : undefined}
                      {...register('email')}
                    />
                    {errors.email && (
                      <p id="email-error" className="text-sm text-destructive" role="alert">
                        {errors.email.message}
                      </p>
                    )}
                  </div>

                  {/* Password */}
                  <div className="space-y-2">
                    <div className="flex items-center justify-between">
                      <Label htmlFor="password" required>
                        Password
                      </Label>
                      <Link
                        href="/forgot-password"
                        className="text-sm text-primary hover:underline focus:outline-none focus:ring-2 focus:ring-primary focus:ring-offset-2 rounded"
                        tabIndex={0}
                      >
                        Forgot password?
                      </Link>
                    </div>
                    <Input
                      id="password"
                      type={showPassword ? 'text' : 'password'}
                      placeholder="Enter your password"
                      autoComplete="current-password"
                      leftIcon={<Lock className="h-4 w-4" />}
                      rightIcon={
                        <button
                          type="button"
                          onClick={() => setShowPassword(!showPassword)}
                          className="focus:outline-none focus:ring-2 focus:ring-primary focus:ring-offset-2 rounded p-0.5"
                          aria-label={showPassword ? 'Hide password' : 'Show password'}
                          tabIndex={-1}
                        >
                          {showPassword ? (
                            <EyeOff className="h-4 w-4" />
                          ) : (
                            <Eye className="h-4 w-4" />
                          )}
                        </button>
                      }
                      error={!!errors.password}
                      aria-describedby={errors.password ? 'password-error' : undefined}
                      {...register('password')}
                    />
                    {errors.password && (
                      <p id="password-error" className="text-sm text-destructive" role="alert">
                        {errors.password.message}
                      </p>
                    )}
                  </div>

                  {/* Remember me */}
                  <div className="flex items-center space-x-2">
                    <Checkbox
                      id="rememberMe"
                      checked={rememberMe}
                      onCheckedChange={(checked) => setValue('rememberMe', checked === true)}
                      aria-describedby="remember-me-description"
                    />
                    <div className="grid gap-0.5 leading-none">
                      <Label
                        htmlFor="rememberMe"
                        className="text-sm font-normal cursor-pointer"
                      >
                        Remember me for 30 days
                      </Label>
                    </div>
                  </div>

                  {/* Submit */}
                  <Button
                    type="submit"
                    className="w-full"
                    size="lg"
                    loading={isLoading}
                    disabled={isLoading}
                  >
                    {!isLoading && <ArrowRight className="mr-2 h-4 w-4" />}
                    Sign in
                  </Button>

                  {/* Divider */}
                  <div className="relative">
                    <div className="absolute inset-0 flex items-center">
                      <div className="w-full border-t" />
                    </div>
                    <div className="relative flex justify-center text-xs uppercase">
                      <span className="bg-background px-2 text-muted-foreground">
                        Or continue with
                      </span>
                    </div>
                  </div>

                  {/* Social login buttons - Disabled for Phase 1 */}
                  <div className="grid grid-cols-2 gap-4">
                    <Button
                      variant="outline"
                      type="button"
                      disabled
                      className="opacity-50 cursor-not-allowed"
                      title="Coming soon"
                    >
                      <svg className="mr-2 h-4 w-4" viewBox="0 0 24 24" aria-hidden="true">
                        <path
                          fill="currentColor"
                          d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"
                        />
                        <path
                          fill="currentColor"
                          d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"
                        />
                        <path
                          fill="currentColor"
                          d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"
                        />
                        <path
                          fill="currentColor"
                          d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"
                        />
                      </svg>
                      Google
                    </Button>
                    <Button
                      variant="outline"
                      type="button"
                      disabled
                      className="opacity-50 cursor-not-allowed"
                      title="Coming soon"
                    >
                      <svg className="mr-2 h-4 w-4" fill="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                        <path d="M21.6 5.5c-.3.1-.6.2-1 .3.4-.2.7-.6.8-1-.4.2-.8.4-1.2.5-.4-.4-.9-.7-1.5-.7-1.1 0-2 .9-2 2.1 0 .2 0 .3.1.5-1.7-.1-3.2-.9-4.2-2.1-.2.3-.3.7-.3 1.1 0 .7.4 1.4 1 1.8-.3 0-.7-.1-1-.3v.1c0 1 .7 1.8 1.7 2-.2.1-.4.1-.6.1-.1 0-.3 0-.4-.1.3.9 1.1 1.6 2.1 1.6-.8.6-1.7 1-2.8 1-.2 0-.4 0-.5-.1 1 .6 2.2 1 3.4 1 4.1 0 6.3-3.4 6.3-6.3v-.3c.4-.3.8-.7 1.1-1.2z" />
                      </svg>
                      Microsoft
                    </Button>
                  </div>
                </form>

                {/* Sign up link */}
                <p className="mt-8 text-center text-sm text-muted-foreground">
                  Don&apos;t have an account?{' '}
                  <Link
                    href="/register"
                    className="font-medium text-primary hover:underline focus:outline-none focus:ring-2 focus:ring-primary focus:ring-offset-2 rounded"
                  >
                    Sign up for free
                  </Link>
                </p>
              </CardContent>
            </Card>
          </motion.div>
        </div>
      </div>

      {/* Right side - Hero */}
      <div className="relative hidden w-0 flex-1 lg:block">
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ duration: 0.8 }}
          className="absolute inset-0 bg-gradient-to-br from-primary via-primary/90 to-primary/80"
        >
          <div className="absolute inset-0 bg-[url('/grid-pattern.svg')] opacity-10" />
          <div className="absolute inset-0 flex items-center justify-center p-12">
            <motion.div
              initial={{ opacity: 0, scale: 0.95, y: 20 }}
              animate={{ opacity: 1, scale: 1, y: 0 }}
              transition={{ duration: 0.6, delay: 0.2 }}
              className="max-w-lg text-white"
            >
              <h2 className="text-4xl font-bold mb-6 leading-tight">
                Your AI-Powered Marketing Department
              </h2>
              <p className="text-lg text-white/80 mb-8 leading-relaxed">
                Content creation, SEO optimization, lead generation, and analytics
                - all powered by AI and automated for your business growth.
              </p>

              {/* Feature highlights */}
              <div className="space-y-4 mb-8">
                {[
                  'Generate high-converting content in minutes',
                  'Optimize your SEO automatically',
                  'Track leads and measure ROI',
                ].map((feature, index) => (
                  <motion.div
                    key={feature}
                    initial={{ opacity: 0, x: -20 }}
                    animate={{ opacity: 1, x: 0 }}
                    transition={{ duration: 0.4, delay: 0.4 + index * 0.1 }}
                    className="flex items-center gap-3"
                  >
                    <div className="h-2 w-2 rounded-full bg-white/80" />
                    <span className="text-white/90">{feature}</span>
                  </motion.div>
                ))}
              </div>

              {/* Social proof */}
              <motion.div
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.4, delay: 0.7 }}
                className="flex items-center gap-4"
              >
                <div className="flex -space-x-3">
                  {['bg-blue-400', 'bg-green-400', 'bg-yellow-400', 'bg-purple-400'].map((bg, i) => (
                    <div
                      key={i}
                      className={`h-10 w-10 rounded-full border-2 border-white ${bg} flex items-center justify-center text-sm font-medium text-white shadow-lg`}
                    >
                      {String.fromCharCode(65 + i)}
                    </div>
                  ))}
                  <div className="h-10 w-10 rounded-full border-2 border-white bg-white/20 flex items-center justify-center text-sm font-medium backdrop-blur-sm">
                    +
                  </div>
                </div>
                <p className="text-sm text-white/80">
                  Join 10,000+ marketers already using Growlyt
                </p>
              </motion.div>
            </motion.div>
          </div>
        </motion.div>
      </div>
    </div>
  );
}

function LoginLoading() {
  return (
    <div className="flex min-h-screen items-center justify-center">
      <Loader2 className="h-8 w-8 animate-spin text-primary" />
    </div>
  );
}

export default function LoginPage() {
  return (
    <Suspense fallback={<LoginLoading />}>
      <LoginPageContent />
    </Suspense>
  );
}

// Declare gtag for TypeScript
declare global {
  interface Window {
    gtag?: (command: string, event: string, params?: Record<string, unknown>) => void;
  }
}
