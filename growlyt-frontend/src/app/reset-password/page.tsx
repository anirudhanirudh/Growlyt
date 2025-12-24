'use client';

import { Suspense, useState, useEffect } from 'react';
import Link from 'next/link';
import { useRouter, useSearchParams } from 'next/navigation';
import { motion } from 'framer-motion';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Lock, Eye, EyeOff, ArrowRight, CheckCircle, XCircle, Loader2 } from 'lucide-react';
import { toast } from 'sonner';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { authApi } from '@/lib/api/auth';
import { resetPasswordSchema, getPasswordStrength, type ResetPasswordFormData } from '@/lib/validations/auth';
import type { ApiError } from '@/types/api';

type PageState = 'loading' | 'valid' | 'invalid' | 'success';

function ResetPasswordContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const token = searchParams.get('token');
  const [pageState, setPageState] = useState<PageState>('loading');
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [isLoading, setIsLoading] = useState(false);

  const {
    register,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm<ResetPasswordFormData>({
    resolver: zodResolver(resetPasswordSchema),
    defaultValues: {
      password: '',
      confirmPassword: '',
    },
    mode: 'onChange',
  });

  const password = watch('password');
  const passwordStrength = getPasswordStrength(password || '');

  // Validate token on mount
  useEffect(() => {
    if (!token) {
      setPageState('invalid');
      return;
    }
    // Token exists, assume valid until proven otherwise
    setPageState('valid');
  }, [token]);

  const onSubmit = async (data: ResetPasswordFormData) => {
    if (!token) return;

    setIsLoading(true);

    try {
      await authApi.resetPassword({
        token,
        password: data.password,
      });
      setPageState('success');
      toast.success('Password reset successfully!', {
        description: 'You can now sign in with your new password.',
      });
    } catch (error) {
      const apiError = error as ApiError;

      if (apiError.code === 'TOKEN_EXPIRED' || apiError.code === 'TOKEN_INVALID') {
        setPageState('invalid');
        toast.error('Invalid or expired link', {
          description: 'Please request a new password reset.',
        });
      } else {
        toast.error('Password reset failed', {
          description: apiError.message || 'Please try again.',
        });
      }
    } finally {
      setIsLoading(false);
    }
  };

  const handleGoToLogin = () => {
    router.push('/login');
  };

  return (
    <div className="min-h-screen flex items-center justify-center px-4 py-12 bg-muted/30">
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.5 }}
        className="w-full max-w-md"
      >
        {/* Logo */}
        <div className="mb-8 text-center">
          <Link href="/" className="inline-flex items-center gap-2">
            <div className="h-10 w-10 rounded-lg bg-primary flex items-center justify-center">
              <span className="text-primary-foreground font-bold text-xl">G</span>
            </div>
            <span className="text-2xl font-bold">Growlyt</span>
          </Link>
        </div>

        <Card className="border-0 shadow-lg">
          {pageState === 'loading' && (
            <CardContent className="py-16 text-center">
              <motion.div
                initial={{ scale: 0 }}
                animate={{ scale: 1 }}
                transition={{ type: 'spring', stiffness: 200 }}
                className="mx-auto mb-4 h-16 w-16 rounded-full bg-primary/10 flex items-center justify-center"
              >
                <Loader2 className="h-8 w-8 text-primary animate-spin" />
              </motion.div>
              <CardTitle className="text-xl mb-2">Validating link...</CardTitle>
              <CardDescription>Please wait while we validate your reset link.</CardDescription>
            </CardContent>
          )}

          {pageState === 'valid' && (
            <>
              <CardHeader className="text-center pb-2">
                <CardTitle className="text-2xl">Set new password</CardTitle>
                <CardDescription className="mt-2">
                  Enter your new password below. Make sure it&apos;s strong and secure.
                </CardDescription>
              </CardHeader>

              <CardContent>
                <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
                  {/* New Password */}
                  <div className="space-y-2">
                    <Label htmlFor="password" required>
                      New password
                    </Label>
                    <Input
                      id="password"
                      type={showPassword ? 'text' : 'password'}
                      placeholder="Enter your new password"
                      autoComplete="new-password"
                      autoFocus
                      leftIcon={<Lock className="h-4 w-4" />}
                      rightIcon={
                        <button
                          type="button"
                          onClick={() => setShowPassword(!showPassword)}
                          className="focus:outline-none"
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
                      {...register('password')}
                    />
                    {errors.password && (
                      <p className="text-xs text-destructive">{errors.password.message}</p>
                    )}

                    {/* Password strength meter */}
                    {password && (
                      <div className="space-y-1">
                        <div className="flex items-center gap-2">
                          <div className="h-1.5 flex-1 rounded-full bg-muted overflow-hidden">
                            <motion.div
                              initial={{ width: 0 }}
                              animate={{ width: `${passwordStrength.score}%` }}
                              className={`h-full ${passwordStrength.color}`}
                            />
                          </div>
                          <span className="text-xs text-muted-foreground">
                            {passwordStrength.label}
                          </span>
                        </div>
                      </div>
                    )}
                  </div>

                  {/* Confirm Password */}
                  <div className="space-y-2">
                    <Label htmlFor="confirmPassword" required>
                      Confirm password
                    </Label>
                    <Input
                      id="confirmPassword"
                      type={showConfirmPassword ? 'text' : 'password'}
                      placeholder="Confirm your new password"
                      autoComplete="new-password"
                      leftIcon={<Lock className="h-4 w-4" />}
                      rightIcon={
                        <button
                          type="button"
                          onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                          className="focus:outline-none"
                          tabIndex={-1}
                        >
                          {showConfirmPassword ? (
                            <EyeOff className="h-4 w-4" />
                          ) : (
                            <Eye className="h-4 w-4" />
                          )}
                        </button>
                      }
                      error={!!errors.confirmPassword}
                      {...register('confirmPassword')}
                    />
                    {errors.confirmPassword && (
                      <p className="text-xs text-destructive">{errors.confirmPassword.message}</p>
                    )}
                  </div>

                  <Button type="submit" className="w-full" size="lg" loading={isLoading}>
                    {!isLoading && <ArrowRight className="mr-2 h-4 w-4" />}
                    Reset Password
                  </Button>
                </form>
              </CardContent>
            </>
          )}

          {pageState === 'invalid' && (
            <>
              <CardHeader className="text-center pb-2">
                <motion.div
                  initial={{ scale: 0 }}
                  animate={{ scale: 1 }}
                  transition={{ type: 'spring', stiffness: 200 }}
                  className="mx-auto mb-4 h-16 w-16 rounded-full bg-destructive/10 flex items-center justify-center"
                >
                  <XCircle className="h-8 w-8 text-destructive" />
                </motion.div>
                <CardTitle className="text-2xl">Invalid or Expired Link</CardTitle>
                <CardDescription className="mt-2">
                  This password reset link is invalid or has expired. Please request a new one.
                </CardDescription>
              </CardHeader>

              <CardContent className="space-y-4">
                <Button asChild className="w-full">
                  <Link href="/forgot-password">Request New Reset Link</Link>
                </Button>

                <div className="text-center text-sm text-muted-foreground">
                  <p>
                    Remember your password?{' '}
                    <Link href="/login" className="text-primary hover:underline font-medium">
                      Sign in
                    </Link>
                  </p>
                </div>
              </CardContent>
            </>
          )}

          {pageState === 'success' && (
            <>
              <CardHeader className="text-center pb-2">
                <motion.div
                  initial={{ scale: 0 }}
                  animate={{ scale: 1 }}
                  transition={{ type: 'spring', stiffness: 200 }}
                  className="mx-auto mb-4 h-16 w-16 rounded-full bg-green-100 dark:bg-green-900/30 flex items-center justify-center"
                >
                  <CheckCircle className="h-8 w-8 text-green-600 dark:text-green-400" />
                </motion.div>
                <CardTitle className="text-2xl">Password Reset Complete</CardTitle>
                <CardDescription className="mt-2">
                  Your password has been successfully reset. You can now sign in with your new password.
                </CardDescription>
              </CardHeader>

              <CardContent>
                <Button onClick={handleGoToLogin} className="w-full" size="lg">
                  <ArrowRight className="mr-2 h-4 w-4" />
                  Go to Sign In
                </Button>
              </CardContent>
            </>
          )}
        </Card>
      </motion.div>
    </div>
  );
}

function ResetPasswordLoading() {
  return (
    <div className="min-h-screen flex items-center justify-center">
      <Loader2 className="h-8 w-8 animate-spin text-primary" />
    </div>
  );
}

export default function ResetPasswordPage() {
  return (
    <Suspense fallback={<ResetPasswordLoading />}>
      <ResetPasswordContent />
    </Suspense>
  );
}
