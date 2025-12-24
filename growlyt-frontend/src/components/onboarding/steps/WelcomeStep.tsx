'use client';

import { motion } from 'framer-motion';
import { ArrowRight, Sparkles, Target, BarChart3, Rocket } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { useAuthStore } from '@/stores/authStore';

interface WelcomeStepProps {
  onContinue: () => void;
}

const features = [
  {
    icon: Sparkles,
    title: 'Understand your business',
    description: 'AI analyzes your business to create a comprehensive profile',
  },
  {
    icon: Target,
    title: 'Create target audience profiles',
    description: 'Identify and define your ideal customer personas',
  },
  {
    icon: BarChart3,
    title: 'Audit your current marketing',
    description: 'Get instant insights on your website and marketing',
  },
  {
    icon: Rocket,
    title: 'Show your growth potential',
    description: 'See projected ROI and savings with Growlyt',
  },
];

export function WelcomeStep({ onContinue }: WelcomeStepProps) {
  const user = useAuthStore((state) => state.user);
  const firstName = user?.firstName || 'there';

  return (
    <div className="text-center max-w-2xl mx-auto">
      {/* Welcome illustration */}
      <motion.div
        className="w-32 h-32 mx-auto mb-8 bg-gradient-to-br from-primary/20 to-primary/5 rounded-full flex items-center justify-center"
        initial={{ scale: 0, rotate: -180 }}
        animate={{ scale: 1, rotate: 0 }}
        transition={{ type: 'spring', stiffness: 200, damping: 20 }}
      >
        <motion.div
          initial={{ scale: 0 }}
          animate={{ scale: 1 }}
          transition={{ delay: 0.2 }}
        >
          <Rocket className="w-16 h-16 text-primary" />
        </motion.div>
      </motion.div>

      {/* Greeting */}
      <motion.h1
        className="text-3xl md:text-4xl font-bold mb-4"
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        Welcome to Growlyt, {firstName}!
      </motion.h1>

      <motion.p
        className="text-lg text-muted-foreground mb-8"
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
      >
        Let&apos;s set up your marketing engine in just a few minutes.
        <br />
        We&apos;ll ask a few questions about your business and then generate
        everything you need to start growing.
      </motion.p>

      {/* Features */}
      <motion.div
        className="grid gap-4 mb-8"
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        transition={{ delay: 0.3 }}
      >
        <h2 className="text-sm font-medium text-muted-foreground uppercase tracking-wider">
          What we&apos;ll do together
        </h2>
        <div className="grid sm:grid-cols-2 gap-3">
          {features.map((feature, index) => (
            <motion.div
              key={feature.title}
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.3 + index * 0.1 }}
            >
              <Card className="p-4 text-left hover:shadow-md transition-shadow">
                <div className="flex items-start gap-3">
                  <div className="w-10 h-10 rounded-lg bg-primary/10 flex items-center justify-center shrink-0">
                    <feature.icon className="w-5 h-5 text-primary" />
                  </div>
                  <div>
                    <h3 className="font-medium text-sm">{feature.title}</h3>
                    <p className="text-xs text-muted-foreground mt-1">
                      {feature.description}
                    </p>
                  </div>
                </div>
              </Card>
            </motion.div>
          ))}
        </div>
      </motion.div>

      {/* Time estimate */}
      <motion.p
        className="text-sm text-muted-foreground mb-8"
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        transition={{ delay: 0.7 }}
      >
        This typically takes about{' '}
        <span className="font-medium text-foreground">5-10 minutes</span>.
      </motion.p>

      {/* CTA Button */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.8 }}
      >
        <Button size="lg" onClick={onContinue} className="group">
          Let&apos;s Get Started
          <ArrowRight className="w-4 h-4 ml-2 group-hover:translate-x-1 transition-transform" />
        </Button>
      </motion.div>
    </div>
  );
}
