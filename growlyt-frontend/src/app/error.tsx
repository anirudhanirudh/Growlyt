'use client';

import { useEffect } from 'react';
import { motion } from 'framer-motion';
import { RefreshCw, Home, MessageSquare } from 'lucide-react';
import { Button } from '@/components/ui/button';

interface ErrorProps {
  error: Error & { digest?: string };
  reset: () => void;
}

export default function Error({ error, reset }: ErrorProps) {
  useEffect(() => {
    // Log the error to an error reporting service
    console.error('Application error:', error);
  }, [error]);

  return (
    <div className="flex min-h-screen items-center justify-center px-4">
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
              <circle cx="100" cy="100" r="90" className="fill-destructive/10" />

              {/* Error symbol */}
              <circle
                cx="100"
                cy="100"
                r="50"
                className="stroke-destructive"
                strokeWidth="6"
                fill="none"
              />
              <line
                x1="80"
                y1="80"
                x2="120"
                y2="120"
                className="stroke-destructive"
                strokeWidth="6"
                strokeLinecap="round"
              />
              <line
                x1="120"
                y1="80"
                x2="80"
                y2="120"
                className="stroke-destructive"
                strokeWidth="6"
                strokeLinecap="round"
              />

              {/* Exclamation marks */}
              <text
                x="160"
                y="55"
                className="fill-destructive/50 text-xl"
                style={{ fontSize: '20px' }}
              >
                !
              </text>
              <text
                x="35"
                y="65"
                className="fill-destructive/30 text-lg"
                style={{ fontSize: '16px' }}
              >
                !
              </text>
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
            Something went wrong
          </h1>
          <p className="text-muted-foreground mb-4">
            We're working on fixing this. Please try again in a few moments.
          </p>

          {/* Error ID for support */}
          {error.digest && (
            <p className="text-xs text-muted-foreground mb-6 font-mono bg-muted px-3 py-1.5 rounded inline-block">
              Error ID: {error.digest}
            </p>
          )}
        </motion.div>

        {/* Actions */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.4 }}
          className="flex flex-col sm:flex-row gap-3 justify-center"
        >
          <Button onClick={reset}>
            <RefreshCw className="mr-2 h-4 w-4" />
            Try Again
          </Button>
          <Button variant="outline" asChild>
            <a href="/dashboard">
              <Home className="mr-2 h-4 w-4" />
              Go to Dashboard
            </a>
          </Button>
        </motion.div>

        {/* Support link */}
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ duration: 0.5, delay: 0.5 }}
          className="mt-8 pt-8 border-t"
        >
          <p className="text-sm text-muted-foreground mb-3">
            Need help? Our support team is here for you.
          </p>
          <Button variant="ghost" size="sm" asChild>
            <a href="mailto:support@growlyt.com">
              <MessageSquare className="mr-2 h-4 w-4" />
              Contact Support
            </a>
          </Button>
        </motion.div>
      </motion.div>
    </div>
  );
}
