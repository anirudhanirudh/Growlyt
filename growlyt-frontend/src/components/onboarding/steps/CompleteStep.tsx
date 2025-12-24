'use client';

import { motion } from 'framer-motion';
import {
  PartyPopper,
  Rocket,
  ArrowRight,
  CheckCircle2,
  Sparkles,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import type { BusinessProfile } from '@/types/onboarding';
import confetti from 'canvas-confetti';
import { useEffect } from 'react';

interface CompleteStepProps {
  profile: BusinessProfile | null | undefined;
  onDashboard: () => void;
}

const completedItems = [
  'Business profile created',
  'Target personas defined',
  'Marketing audit completed',
  'ROI projections calculated',
  'Goals configured',
];

export function CompleteStep({ profile, onDashboard }: CompleteStepProps) {
  // Trigger confetti on mount
  useEffect(() => {
    const duration = 3 * 1000;
    const animationEnd = Date.now() + duration;
    const defaults = { startVelocity: 30, spread: 360, ticks: 60, zIndex: 0 };

    function randomInRange(min: number, max: number) {
      return Math.random() * (max - min) + min;
    }

    const interval: NodeJS.Timeout = setInterval(function () {
      const timeLeft = animationEnd - Date.now();

      if (timeLeft <= 0) {
        return clearInterval(interval);
      }

      const particleCount = 50 * (timeLeft / duration);

      // Since particles fall down, start a bit higher than random
      confetti({
        ...defaults,
        particleCount,
        origin: { x: randomInRange(0.1, 0.3), y: Math.random() - 0.2 },
      });
      confetti({
        ...defaults,
        particleCount,
        origin: { x: randomInRange(0.7, 0.9), y: Math.random() - 0.2 },
      });
    }, 250);

    return () => clearInterval(interval);
  }, []);

  return (
    <div className="max-w-2xl mx-auto text-center py-8">
      {/* Success illustration */}
      <motion.div
        className="w-32 h-32 mx-auto mb-8 relative"
        initial={{ scale: 0 }}
        animate={{ scale: 1 }}
        transition={{ type: 'spring', stiffness: 200, damping: 20 }}
      >
        <motion.div
          className="absolute inset-0 bg-gradient-to-br from-primary/30 to-primary/5 rounded-full"
          animate={{
            scale: [1, 1.1, 1],
          }}
          transition={{ repeat: Infinity, duration: 2 }}
        />
        <div className="absolute inset-0 flex items-center justify-center">
          <PartyPopper className="w-16 h-16 text-primary" />
        </div>
      </motion.div>

      {/* Heading */}
      <motion.h1
        className="text-3xl md:text-4xl font-bold mb-4"
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
      >
        You&apos;re All Set!
      </motion.h1>

      <motion.p
        className="text-lg text-muted-foreground mb-8"
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.3 }}
      >
        {profile?.businessName || 'Your business'} is ready to grow with Growlyt.
      </motion.p>

      {/* Completed items */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.4 }}
      >
        <Card className="p-6 mb-8 inline-block text-left">
          <h3 className="text-sm font-medium text-muted-foreground mb-4 text-center">
            What we&apos;ve set up for you:
          </h3>
          <ul className="space-y-3">
            {completedItems.map((item, index) => (
              <motion.li
                key={item}
                className="flex items-center gap-3"
                initial={{ opacity: 0, x: -20 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ delay: 0.5 + index * 0.1 }}
              >
                <CheckCircle2 className="w-5 h-5 text-green-500 shrink-0" />
                <span>{item}</span>
              </motion.li>
            ))}
          </ul>
        </Card>
      </motion.div>

      {/* What's next */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.9 }}
        className="mb-8"
      >
        <Card className="p-6 bg-gradient-to-br from-primary/5 to-primary/10">
          <Sparkles className="w-8 h-8 text-primary mx-auto mb-4" />
          <h3 className="font-semibold mb-2">What happens next?</h3>
          <p className="text-sm text-muted-foreground">
            Your dashboard is ready with personalized recommendations,
            content ideas, and growth opportunities based on everything
            you&apos;ve told us.
          </p>
        </Card>
      </motion.div>

      {/* CTA */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 1 }}
      >
        <Button size="lg" onClick={onDashboard} className="group">
          <Rocket className="w-4 h-4 mr-2" />
          Go to Dashboard
          <ArrowRight className="w-4 h-4 ml-2 group-hover:translate-x-1 transition-transform" />
        </Button>
      </motion.div>

      {/* Social proof */}
      <motion.p
        className="text-sm text-muted-foreground mt-8"
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        transition={{ delay: 1.2 }}
      >
        Join 10,000+ businesses growing with Growlyt
      </motion.p>
    </div>
  );
}
