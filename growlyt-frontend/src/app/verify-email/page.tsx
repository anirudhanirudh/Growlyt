'use client';

import { Suspense, useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter, useSearchParams } from 'next/navigation';
import { motion } from 'framer-motion';
import { CheckCircle, XCircle, Loader2, ArrowRight } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { authApi } from '@/lib/api/auth';
import type { ApiError } from '@/types/api';

type VerificationState = 'loading' | 'success' | 'error' | 'expired';

function VerifyEmailContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const token = searchParams.get('token');
  const [state, setState] = useState<VerificationState>('loading');
  const [errorMessage, setErrorMessage] = useState<string>('');
  const [countdown, setCountdown] = useState(5);

  useEffect(() => {
    if (!token) {
      setState('error');
      setErrorMessage('No verification token provided.');
      return;
    }

    const verifyEmail = async () => {
      try {
        await authApi.verifyEmail({ token });
        setState('success');
      } catch (error) {
        const apiError = error as ApiError;

        if (apiError.code === 'TOKEN_EXPIRED') {
          setState('expired');
          setErrorMessage('This verification link has expired. Please request a new one.');
        } else if (apiError.code === 'TOKEN_INVALID') {
          setState('error');
          setErrorMessage('This verification link is invalid. Please request a new one.');
        } else if (apiError.code === 'ALREADY_VERIFIED') {
          setState('success');
        } else {
          setState('error');
          setErrorMessage(apiError.message || 'Verification failed. Please try again.');
        }
      }
    };

    verifyEmail();
  }, [token]);

  // Auto-redirect countdown on success
  useEffect(() => {
    if (state === 'success' && countdown > 0) {
      const timer = setInterval(() => {
        setCountdown((prev) => prev - 1);
      }, 1000);
      return () => clearInterval(timer);
    } else if (state === 'success' && countdown === 0) {
      router.push('/login?verified=true');
    }
  }, [state, countdown, router]);

  return (
    <div className="min-h-screen flex items-center justify-center px-4 py-12 bg-muted/30">
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.5 }}
        className="w-full max-w-md"
      >
        <Card className="border-0 shadow-lg">
          {state === 'loading' && (
            <CardContent className="py-16 text-center">
              <motion.div
                initial={{ scale: 0 }}
                animate={{ scale: 1 }}
                transition={{ type: 'spring', stiffness: 200 }}
                className="mx-auto mb-4 h-16 w-16 rounded-full bg-primary/10 flex items-center justify-center"
              >
                <Loader2 className="h-8 w-8 text-primary animate-spin" />
              </motion.div>
              <CardTitle className="text-xl mb-2">Verifying your email...</CardTitle>
              <CardDescription>Please wait while we verify your email address.</CardDescription>
            </CardContent>
          )}

          {state === 'success' && (
            <>
              <CardHeader className="text-center pb-2">
                <motion.div
                  initial={{ scale: 0 }}
                  animate={{ scale: 1 }}
                  transition={{ delay: 0.2, type: 'spring', stiffness: 200 }}
                  className="mx-auto mb-4 h-16 w-16 rounded-full bg-green-100 dark:bg-green-900/30 flex items-center justify-center"
                >
                  <CheckCircle className="h-8 w-8 text-green-600 dark:text-green-400" />
                </motion.div>
                <CardTitle className="text-2xl">Email verified!</CardTitle>
                <CardDescription className="mt-2">
                  Your account has been verified successfully.
                  You can now access all features.
                </CardDescription>
              </CardHeader>

              <CardContent className="space-y-4">
                <Button asChild className="w-full" size="lg">
                  <Link href="/login">
                    Go to Login
                    <ArrowRight className="ml-2 h-4 w-4" />
                  </Link>
                </Button>

                <p className="text-center text-sm text-muted-foreground">
                  Redirecting in {countdown} seconds...
                </p>
              </CardContent>
            </>
          )}

          {(state === 'error' || state === 'expired') && (
            <>
              <CardHeader className="text-center pb-2">
                <motion.div
                  initial={{ scale: 0 }}
                  animate={{ scale: 1 }}
                  transition={{ delay: 0.2, type: 'spring', stiffness: 200 }}
                  className="mx-auto mb-4 h-16 w-16 rounded-full bg-destructive/10 flex items-center justify-center"
                >
                  <XCircle className="h-8 w-8 text-destructive" />
                </motion.div>
                <CardTitle className="text-2xl">
                  {state === 'expired' ? 'Link Expired' : 'Verification Failed'}
                </CardTitle>
                <CardDescription className="mt-2">{errorMessage}</CardDescription>
              </CardHeader>

              <CardContent className="space-y-4">
                <Button asChild variant="outline" className="w-full">
                  <Link href="/register">
                    Request New Verification
                  </Link>
                </Button>

                <div className="text-center text-sm text-muted-foreground">
                  <p>
                    Already verified?{' '}
                    <Link href="/login" className="text-primary hover:underline font-medium">
                      Sign in
                    </Link>
                  </p>
                </div>
              </CardContent>
            </>
          )}
        </Card>
      </motion.div>
    </div>
  );
}

function VerifyEmailLoading() {
  return (
    <div className="min-h-screen flex items-center justify-center">
      <Loader2 className="h-8 w-8 animate-spin text-primary" />
    </div>
  );
}

export default function VerifyEmailPage() {
  return (
    <Suspense fallback={<VerifyEmailLoading />}>
      <VerifyEmailContent />
    </Suspense>
  );
}
