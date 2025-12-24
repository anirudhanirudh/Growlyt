'use client';

import { useRouter } from 'next/navigation';
import { useEffect } from 'react';
import { OnboardingWizard } from '@/components/onboarding';
import { useAuthStore } from '@/stores/authStore';

export default function OnboardingPage() {
  const router = useRouter();
  const { isAuthenticated, isInitialized } = useAuthStore();

  // Redirect to login if not authenticated
  useEffect(() => {
    if (isInitialized && !isAuthenticated) {
      router.replace('/login');
    }
  }, [isAuthenticated, isInitialized, router]);

  // Handle onboarding complete
  const handleComplete = () => {
    router.push('/dashboard');
  };

  // Handle skip
  const handleSkip = () => {
    router.push('/dashboard');
  };

  // Show nothing while checking auth
  if (!isInitialized || !isAuthenticated) {
    return null;
  }

  return <OnboardingWizard onComplete={handleComplete} onSkip={handleSkip} />;
}
