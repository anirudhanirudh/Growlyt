'use client';

import { useEffect, useMemo } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { ArrowLeft, ArrowRight, X, Loader2 } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { OnboardingProgress } from './OnboardingProgress';
import { WelcomeStep } from './steps/WelcomeStep';
import { BusinessInfoStep } from './steps/BusinessInfoStep';
import { BusinessProfileStep } from './steps/BusinessProfileStep';
import { PersonasStep } from './steps/PersonasStep';
import { AuditStep } from './steps/AuditStep';
import { RoiStep } from './steps/RoiStep';
import { GoalsStep } from './steps/GoalsStep';
import { CompleteStep } from './steps/CompleteStep';
import { useOnboardingProgress, useBusinessProfile, useIndustries } from '@/hooks/onboarding/useOnboarding';
import { useOnboardingStore } from '@/stores/onboardingStore';
import type { OnboardingStepType, OnboardingStepStatus } from '@/types/onboarding';
import { cn } from '@/lib/utils';

interface OnboardingWizardProps {
  onComplete?: () => void;
  onSkip?: () => void;
}

export function OnboardingWizard({ onComplete, onSkip }: OnboardingWizardProps) {
  const {
    progress,
    isLoading,
    error,
    completeStep,
    isCompletingStep,
    skipStep,
    isSkipping,
    goToStep,
    isNavigating,
    completeOnboarding,
    isCompletingOnboarding,
  } = useOnboardingProgress();

  const { profile, isLoading: isProfileLoading } = useBusinessProfile();
  const { industries, isLoading: isIndustriesLoading } = useIndustries();

  const { canGoNext, setCanGoNext } = useOnboardingStore();

  const currentStep = progress?.currentStep || 'WELCOME';
  const steps = progress?.steps || [];
  const currentStepNumber = progress?.currentStepNumber || 1;
  const completionPercentage = progress?.completionPercentage || 0;

  // Get current step info
  const currentStepInfo = useMemo(() => {
    return steps.find((s) => s.step === currentStep);
  }, [steps, currentStep]);

  // Handle step navigation
  const handleGoToStep = (step: OnboardingStepStatus) => {
    if (step.canNavigate && step.step !== currentStep) {
      goToStep(step.step);
    }
  };

  // Handle next step
  const handleNext = () => {
    if (currentStep === 'COMPLETE') {
      completeOnboarding();
      onComplete?.();
    } else {
      completeStep({ step: currentStep as OnboardingStepType });
    }
  };

  // Handle skip
  const handleSkip = () => {
    if (currentStepInfo?.optional) {
      skipStep(currentStep as OnboardingStepType);
    }
  };

  // Handle back
  const handleBack = () => {
    const currentIndex = steps.findIndex((s) => s.step === currentStep);
    if (currentIndex > 0) {
      goToStep(steps[currentIndex - 1].step);
    }
  };

  // Handle skip all
  const handleSkipAll = () => {
    onSkip?.();
  };

  // Render step content
  const renderStepContent = () => {
    switch (currentStep) {
      case 'WELCOME':
        return <WelcomeStep onContinue={handleNext} />;

      case 'BUSINESS_INFO':
        return (
          <BusinessInfoStep
            profile={profile}
            industries={industries}
            onValidChange={setCanGoNext}
          />
        );

      case 'BUSINESS_PROFILE':
        return (
          <BusinessProfileStep
            profile={profile}
            industries={industries}
            onValidChange={setCanGoNext}
          />
        );

      case 'PERSONAS':
        return <PersonasStep onValidChange={setCanGoNext} />;

      case 'AUDIT':
        return <AuditStep profile={profile} onValidChange={setCanGoNext} />;

      case 'ROI':
        return <RoiStep profile={profile} onValidChange={setCanGoNext} />;

      case 'GOALS':
        return <GoalsStep profile={profile} onValidChange={setCanGoNext} />;

      case 'COMPLETE':
        return <CompleteStep profile={profile} onDashboard={handleNext} />;

      default:
        return <div>Unknown step</div>;
    }
  };

  // Loading state
  if (isLoading || isProfileLoading || isIndustriesLoading) {
    return <OnboardingWizardSkeleton />;
  }

  // Error state
  if (error) {
    return (
      <div className="min-h-screen flex items-center justify-center p-4">
        <Card className="p-8 max-w-md text-center">
          <h2 className="text-xl font-semibold text-destructive mb-4">
            Something went wrong
          </h2>
          <p className="text-muted-foreground mb-6">
            We couldn&apos;t load the onboarding wizard. Please try again.
          </p>
          <Button onClick={() => window.location.reload()}>Retry</Button>
        </Card>
      </div>
    );
  }

  const isProcessing = isCompletingStep || isSkipping || isNavigating || isCompletingOnboarding;
  const showBackButton = currentStepNumber > 1 && currentStep !== 'COMPLETE';
  const showSkipButton = currentStepInfo?.optional && currentStep !== 'COMPLETE';
  const showNextButton = currentStep !== 'WELCOME' && currentStep !== 'COMPLETE';

  return (
    <div className="min-h-screen bg-gradient-to-b from-background to-muted/30">
      {/* Header */}
      <header className="sticky top-0 z-50 bg-background/80 backdrop-blur-sm border-b">
        <div className="container mx-auto px-4 py-4 flex items-center justify-between">
          {/* Logo */}
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 bg-primary rounded-lg flex items-center justify-center">
              <span className="text-primary-foreground font-bold text-lg">G</span>
            </div>
            <span className="text-xl font-semibold">Growlyt</span>
          </div>

          {/* Skip for now */}
          {currentStep !== 'COMPLETE' && (
            <Button
              variant="ghost"
              size="sm"
              onClick={handleSkipAll}
              className="text-muted-foreground hover:text-foreground"
            >
              Skip for now
              <X className="w-4 h-4 ml-1" />
            </Button>
          )}
        </div>
      </header>

      {/* Main content */}
      <main className="container mx-auto px-4 py-8 max-w-4xl">
        {/* Progress */}
        {currentStep !== 'COMPLETE' && (
          <div className="mb-8">
            <OnboardingProgress
              steps={steps}
              currentStepNumber={currentStepNumber}
              completionPercentage={completionPercentage}
              onStepClick={handleGoToStep}
            />
          </div>
        )}

        {/* Step content */}
        <AnimatePresence mode="wait">
          <motion.div
            key={currentStep}
            initial={{ opacity: 0, x: 20 }}
            animate={{ opacity: 1, x: 0 }}
            exit={{ opacity: 0, x: -20 }}
            transition={{ duration: 0.3 }}
          >
            {renderStepContent()}
          </motion.div>
        </AnimatePresence>

        {/* Navigation buttons */}
        {currentStep !== 'WELCOME' && currentStep !== 'COMPLETE' && (
          <div className="mt-8 flex items-center justify-between">
            <div>
              {showBackButton && (
                <Button
                  variant="ghost"
                  onClick={handleBack}
                  disabled={isProcessing}
                >
                  <ArrowLeft className="w-4 h-4 mr-2" />
                  Back
                </Button>
              )}
            </div>

            <div className="flex items-center gap-3">
              {showSkipButton && (
                <Button
                  variant="outline"
                  onClick={handleSkip}
                  disabled={isProcessing}
                >
                  {isSkipping ? (
                    <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                  ) : null}
                  Skip this step
                </Button>
              )}

              {showNextButton && (
                <Button
                  onClick={handleNext}
                  disabled={!canGoNext || isProcessing}
                >
                  {isCompletingStep ? (
                    <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                  ) : null}
                  Continue
                  <ArrowRight className="w-4 h-4 ml-2" />
                </Button>
              )}
            </div>
          </div>
        )}
      </main>
    </div>
  );
}

function OnboardingWizardSkeleton() {
  return (
    <div className="min-h-screen bg-gradient-to-b from-background to-muted/30">
      {/* Header skeleton */}
      <header className="sticky top-0 z-50 bg-background/80 backdrop-blur-sm border-b">
        <div className="container mx-auto px-4 py-4 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Skeleton className="w-8 h-8 rounded-lg" />
            <Skeleton className="w-24 h-6" />
          </div>
          <Skeleton className="w-24 h-8" />
        </div>
      </header>

      {/* Main content skeleton */}
      <main className="container mx-auto px-4 py-8 max-w-4xl">
        {/* Progress skeleton */}
        <div className="mb-8">
          <div className="flex items-center justify-between mb-2">
            <Skeleton className="w-24 h-4" />
            <Skeleton className="w-20 h-4" />
          </div>
          <Skeleton className="w-full h-2 rounded-full" />

          <div className="hidden md:flex items-center justify-between mt-8">
            {[1, 2, 3, 4, 5, 6, 7].map((i) => (
              <div key={i} className="flex flex-col items-center">
                <Skeleton className="w-8 h-8 rounded-full" />
                <Skeleton className="w-16 h-3 mt-2" />
              </div>
            ))}
          </div>
        </div>

        {/* Content skeleton */}
        <Card className="p-8">
          <Skeleton className="w-1/2 h-8 mb-4" />
          <Skeleton className="w-full h-4 mb-2" />
          <Skeleton className="w-3/4 h-4 mb-6" />
          <Skeleton className="w-full h-48" />
        </Card>

        {/* Buttons skeleton */}
        <div className="mt-8 flex items-center justify-between">
          <Skeleton className="w-20 h-10" />
          <div className="flex gap-3">
            <Skeleton className="w-28 h-10" />
            <Skeleton className="w-28 h-10" />
          </div>
        </div>
      </main>
    </div>
  );
}
