'use client';

import { Suspense, useState, useEffect } from 'react';
import Link from 'next/link';
import { useSearchParams } from 'next/navigation';
import { motion } from 'framer-motion';
import { Mail, RefreshCw, ExternalLink, Loader2 } from 'lucide-react';
import { toast } from 'sonner';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { authApi } from '@/lib/api/auth';
import type { ApiError } from '@/types/api';

function VerificationPendingContent() {
  const searchParams = useSearchParams();
  const email = searchParams.get('email') || '';
  const [isResending, setIsResending] = useState(false);
  const [cooldown, setCooldown] = useState(0);

  // Handle cooldown timer
  useEffect(() => {
    if (cooldown > 0) {
      const timer = setInterval(() => {
        setCooldown((prev) => prev - 1);
      }, 1000);
      return () => clearInterval(timer);
    }
  }, [cooldown]);

  const handleResend = async () => {
    if (cooldown > 0 || !email) return;

    setIsResending(true);
    try {
      await authApi.resendVerification({ email });
      toast.success('Verification email sent!', {
        description: 'Please check your inbox and spam folder.',
      });
      setCooldown(60); // 60 second cooldown
    } catch (error) {
      const apiError = error as ApiError;
      toast.error('Failed to resend email', {
        description: apiError.message || 'Please try again later.',
      });
    } finally {
      setIsResending(false);
    }
  };

  const openEmailApp = () => {
    // Common email provider detection
    const emailDomain = email.split('@')[1]?.toLowerCase();
    let emailUrl = 'mailto:';

    if (emailDomain?.includes('gmail')) {
      emailUrl = 'https://mail.google.com';
    } else if (emailDomain?.includes('outlook') || emailDomain?.includes('hotmail') || emailDomain?.includes('live')) {
      emailUrl = 'https://outlook.live.com';
    } else if (emailDomain?.includes('yahoo')) {
      emailUrl = 'https://mail.yahoo.com';
    }

    window.open(emailUrl, '_blank');
  };

  return (
    <div className="min-h-screen flex items-center justify-center px-4 py-12 bg-muted/30">
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.5 }}
        className="w-full max-w-md"
      >
        <Card className="border-0 shadow-lg">
          <CardHeader className="text-center pb-2">
            <motion.div
              initial={{ scale: 0 }}
              animate={{ scale: 1 }}
              transition={{ delay: 0.2, type: 'spring', stiffness: 200 }}
              className="mx-auto mb-4 h-16 w-16 rounded-full bg-primary/10 flex items-center justify-center"
            >
              <Mail className="h-8 w-8 text-primary" />
            </motion.div>
            <CardTitle className="text-2xl">Check your email</CardTitle>
            <CardDescription className="mt-2">
              We&apos;ve sent a verification link to
            </CardDescription>
            <p className="font-medium text-foreground mt-1">{email || 'your email address'}</p>
          </CardHeader>

          <CardContent className="space-y-6">
            <div className="text-center text-sm text-muted-foreground">
              <p>
                Click the link in the email to verify your account and get started.
                If you don&apos;t see it, check your spam folder.
              </p>
            </div>

            <div className="space-y-3">
              <Button
                variant="outline"
                className="w-full"
                onClick={handleResend}
                disabled={isResending || cooldown > 0}
              >
                {isResending ? (
                  <>
                    <RefreshCw className="mr-2 h-4 w-4 animate-spin" />
                    Sending...
                  </>
                ) : cooldown > 0 ? (
                  `Resend in ${cooldown}s`
                ) : (
                  <>
                    <RefreshCw className="mr-2 h-4 w-4" />
                    Resend verification email
                  </>
                )}
              </Button>

              <Button
                variant="default"
                className="w-full"
                onClick={openEmailApp}
              >
                <ExternalLink className="mr-2 h-4 w-4" />
                Open email app
              </Button>
            </div>

            <div className="text-center text-sm text-muted-foreground">
              <p>
                Wrong email?{' '}
                <Link href="/register" className="text-primary hover:underline">
                  Go back and try again
                </Link>
              </p>
            </div>

            <div className="border-t pt-4">
              <p className="text-center text-sm text-muted-foreground">
                Already verified?{' '}
                <Link href="/login" className="text-primary hover:underline font-medium">
                  Sign in
                </Link>
              </p>
            </div>
          </CardContent>
        </Card>
      </motion.div>
    </div>
  );
}

function VerificationPendingLoading() {
  return (
    <div className="min-h-screen flex items-center justify-center">
      <Loader2 className="h-8 w-8 animate-spin text-primary" />
    </div>
  );
}

export default function VerificationPendingPage() {
  return (
    <Suspense fallback={<VerificationPendingLoading />}>
      <VerificationPendingContent />
    </Suspense>
  );
}
