'use client';

import { useEffect, useState, useCallback } from 'react';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import { UserCog, X, Clock, AlertTriangle, Building2 } from 'lucide-react';
import { toast } from 'sonner';

import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import { agencyApi, ImpersonationResponse } from '@/lib/api/agency';
import { cn } from '@/lib/utils';

interface ImpersonationBannerProps {
  className?: string;
}

export function ImpersonationBanner({ className }: ImpersonationBannerProps) {
  const router = useRouter();
  const [session, setSession] = useState<ImpersonationResponse | null>(null);
  const [timeRemaining, setTimeRemaining] = useState<string>('');
  const [isExiting, setIsExiting] = useState(false);
  const [showExitDialog, setShowExitDialog] = useState(false);
  const [isExpiringSoon, setIsExpiringSoon] = useState(false);

  // Check for impersonation session on mount
  useEffect(() => {
    const checkImpersonation = async () => {
      const storedSession = sessionStorage.getItem('impersonation_session');
      if (storedSession) {
        try {
          const parsedSession = JSON.parse(storedSession) as ImpersonationResponse;

          // Verify session is still valid
          const status = await agencyApi.getImpersonationStatus();
          if (status.active) {
            setSession(parsedSession);
          } else {
            // Session expired, clean up
            sessionStorage.removeItem('impersonation_token');
            sessionStorage.removeItem('impersonation_session');
          }
        } catch (error) {
          // Session invalid or expired
          sessionStorage.removeItem('impersonation_token');
          sessionStorage.removeItem('impersonation_session');
        }
      }
    };

    checkImpersonation();
  }, []);

  // Update time remaining
  useEffect(() => {
    if (!session) return;

    const updateTimeRemaining = () => {
      const expiresAt = new Date(session.expiresAt);
      const now = new Date();
      const diff = expiresAt.getTime() - now.getTime();

      if (diff <= 0) {
        // Session expired
        handleSessionExpired();
        return;
      }

      const hours = Math.floor(diff / (1000 * 60 * 60));
      const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
      const seconds = Math.floor((diff % (1000 * 60)) / 1000);

      if (hours > 0) {
        setTimeRemaining(`${hours}h ${minutes}m`);
      } else if (minutes > 0) {
        setTimeRemaining(`${minutes}m ${seconds}s`);
      } else {
        setTimeRemaining(`${seconds}s`);
      }

      // Warn when less than 15 minutes remaining
      setIsExpiringSoon(diff < 15 * 60 * 1000);

      // Show warning toast at 5 minutes
      if (diff <= 5 * 60 * 1000 && diff > 5 * 60 * 1000 - 1000) {
        toast.warning('Impersonation session expiring soon', {
          description: 'Your session will end in 5 minutes.',
        });
      }
    };

    updateTimeRemaining();
    const interval = setInterval(updateTimeRemaining, 1000);

    return () => clearInterval(interval);
  }, [session]);

  const handleSessionExpired = useCallback(() => {
    sessionStorage.removeItem('impersonation_token');
    sessionStorage.removeItem('impersonation_session');
    setSession(null);
    toast.info('Impersonation session expired', {
      description: 'You have been returned to your agency view.',
    });
    router.push('/agency');
  }, [router]);

  const handleExitImpersonation = async () => {
    try {
      setIsExiting(true);
      await agencyApi.exitImpersonation();

      // Clean up
      sessionStorage.removeItem('impersonation_token');
      sessionStorage.removeItem('impersonation_session');
      setSession(null);
      setShowExitDialog(false);

      toast.success('Exited impersonation mode', {
        description: 'You are now viewing as your agency.',
      });

      router.push('/agency');
    } catch (error) {
      toast.error('Failed to exit impersonation');
      console.error('Error exiting impersonation:', error);
    } finally {
      setIsExiting(false);
    }
  };

  if (!session) {
    return null;
  }

  return (
    <>
      <AnimatePresence>
        <motion.div
          initial={{ y: -100, opacity: 0 }}
          animate={{ y: 0, opacity: 1 }}
          exit={{ y: -100, opacity: 0 }}
          className={cn(
            'fixed top-0 left-0 right-0 z-[100] bg-gradient-to-r from-amber-500 to-orange-500 text-white shadow-lg',
            className
          )}
        >
          <div className="container mx-auto px-4 py-2">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-3">
                <div className="flex items-center gap-2">
                  <UserCog className="h-5 w-5" />
                  <span className="font-medium">Viewing as Client</span>
                </div>
                <div className="hidden sm:flex items-center gap-2 px-3 py-1 bg-white/20 rounded-full">
                  <Building2 className="h-4 w-4" />
                  <span className="font-semibold">{session.clientName}</span>
                </div>
              </div>

              <div className="flex items-center gap-4">
                <div className={cn(
                  'flex items-center gap-2 text-sm',
                  isExpiringSoon && 'animate-pulse'
                )}>
                  <Clock className="h-4 w-4" />
                  <span className="hidden sm:inline">Session expires in</span>
                  <Badge
                    variant="secondary"
                    className={cn(
                      'bg-white/20 hover:bg-white/30 text-white border-0',
                      isExpiringSoon && 'bg-red-600/50'
                    )}
                  >
                    {timeRemaining}
                  </Badge>
                </div>

                <Button
                  variant="secondary"
                  size="sm"
                  onClick={() => setShowExitDialog(true)}
                  className="bg-white text-orange-600 hover:bg-white/90"
                >
                  <X className="h-4 w-4 mr-1" />
                  <span className="hidden sm:inline">Exit</span>
                </Button>
              </div>
            </div>
          </div>
        </motion.div>
      </AnimatePresence>

      {/* Spacer to prevent content from being hidden behind banner */}
      <div className="h-12" />

      {/* Exit Confirmation Dialog */}
      <AlertDialog open={showExitDialog} onOpenChange={setShowExitDialog}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Exit Impersonation Mode</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to stop viewing as <strong>{session.clientName}</strong>?
              You will be returned to your agency dashboard.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Continue Viewing</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleExitImpersonation}
              disabled={isExiting}
            >
              {isExiting ? 'Exiting...' : 'Exit Impersonation'}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  );
}

// Hook to check if currently impersonating
export function useImpersonation() {
  const [isImpersonating, setIsImpersonating] = useState(false);
  const [session, setSession] = useState<ImpersonationResponse | null>(null);

  useEffect(() => {
    const storedSession = sessionStorage.getItem('impersonation_session');
    if (storedSession) {
      try {
        const parsedSession = JSON.parse(storedSession) as ImpersonationResponse;
        const expiresAt = new Date(parsedSession.expiresAt);
        if (expiresAt > new Date()) {
          setIsImpersonating(true);
          setSession(parsedSession);
        } else {
          // Expired, clean up
          sessionStorage.removeItem('impersonation_token');
          sessionStorage.removeItem('impersonation_session');
        }
      } catch {
        // Invalid session data
        sessionStorage.removeItem('impersonation_token');
        sessionStorage.removeItem('impersonation_session');
      }
    }
  }, []);

  return { isImpersonating, session };
}

// Get impersonation token for API calls
export function getImpersonationToken(): string | null {
  if (typeof window === 'undefined') return null;
  return sessionStorage.getItem('impersonation_token');
}

export default ImpersonationBanner;
