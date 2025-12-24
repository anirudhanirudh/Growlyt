'use client';

import { motion } from 'framer-motion';
import { Clock, Bell, ExternalLink } from 'lucide-react';
import { Button } from '@/components/ui/button';

export default function MaintenancePage() {
  // This would typically come from an API or environment variable
  const estimatedCompletion = '2:00 PM EST';

  return (
    <div className="flex min-h-screen items-center justify-center px-4 bg-gradient-to-b from-background to-muted/30">
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.5 }}
        className="text-center max-w-md"
      >
        {/* Illustration */}
        <motion.div
          initial={{ scale: 0.8 }}
          animate={{ scale: 1 }}
          transition={{ duration: 0.5, delay: 0.2 }}
          className="mb-8"
        >
          <div className="relative mx-auto w-48 h-48">
            <svg
              viewBox="0 0 200 200"
              fill="none"
              className="w-full h-full"
              xmlns="http://www.w3.org/2000/svg"
            >
              {/* Background circle */}
              <circle cx="100" cy="100" r="90" className="fill-warning/10" />

              {/* Gear 1 (large) */}
              <motion.g
                animate={{ rotate: 360 }}
                transition={{ duration: 8, repeat: Infinity, ease: 'linear' }}
                style={{ transformOrigin: '100px 100px' }}
              >
                <circle cx="100" cy="100" r="35" className="fill-warning/30" />
                {[0, 45, 90, 135, 180, 225, 270, 315].map((angle) => (
                  <rect
                    key={angle}
                    x="95"
                    y="60"
                    width="10"
                    height="15"
                    rx="2"
                    className="fill-warning"
                    transform={`rotate(${angle}, 100, 100)`}
                  />
                ))}
                <circle cx="100" cy="100" r="12" className="fill-background" />
              </motion.g>

              {/* Gear 2 (small) */}
              <motion.g
                animate={{ rotate: -360 }}
                transition={{ duration: 6, repeat: Infinity, ease: 'linear' }}
                style={{ transformOrigin: '150px 75px' }}
              >
                <circle cx="150" cy="75" r="22" className="fill-primary/30" />
                {[0, 60, 120, 180, 240, 300].map((angle) => (
                  <rect
                    key={angle}
                    x="147"
                    y="50"
                    width="6"
                    height="10"
                    rx="1"
                    className="fill-primary"
                    transform={`rotate(${angle}, 150, 75)`}
                  />
                ))}
                <circle cx="150" cy="75" r="8" className="fill-background" />
              </motion.g>

              {/* Wrench */}
              <path
                d="M 55 140 L 70 125 L 85 140 L 70 155 Z"
                className="fill-muted-foreground/50"
              />
              <rect
                x="40"
                y="145"
                width="25"
                height="8"
                rx="2"
                className="fill-muted-foreground/50"
                transform="rotate(-45, 52, 149)"
              />
            </svg>
          </div>
        </motion.div>

        {/* Text content */}
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ duration: 0.5, delay: 0.3 }}
        >
          <h1 className="text-3xl font-bold tracking-tight mb-2">
            We'll be back shortly
          </h1>
          <p className="text-muted-foreground mb-6">
            Growlyt is undergoing scheduled maintenance to improve your experience.
            We apologize for any inconvenience.
          </p>

          {/* Estimated completion */}
          <div className="flex items-center justify-center gap-2 mb-8 text-sm">
            <Clock className="h-4 w-4 text-warning" />
            <span className="text-muted-foreground">
              Expected completion:{' '}
              <span className="font-medium text-foreground">
                {estimatedCompletion}
              </span>
            </span>
          </div>
        </motion.div>

        {/* Actions */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.4 }}
          className="flex flex-col sm:flex-row gap-3 justify-center"
        >
          <Button asChild>
            <a href="https://status.growlyt.com" target="_blank" rel="noopener noreferrer">
              <ExternalLink className="mr-2 h-4 w-4" />
              Check Status
            </a>
          </Button>
          <Button variant="outline">
            <Bell className="mr-2 h-4 w-4" />
            Notify Me
          </Button>
        </motion.div>

        {/* Additional info */}
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ duration: 0.5, delay: 0.5 }}
          className="mt-8 pt-8 border-t"
        >
          <p className="text-sm text-muted-foreground">
            Follow us on{' '}
            <a
              href="https://twitter.com/growlyt"
              target="_blank"
              rel="noopener noreferrer"
              className="text-primary hover:underline"
            >
              Twitter
            </a>{' '}
            for real-time updates.
          </p>
        </motion.div>
      </motion.div>
    </div>
  );
}
