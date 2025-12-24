'use client';

import Link from 'next/link';
import { motion } from 'framer-motion';
import { Home, ArrowLeft, Search } from 'lucide-react';
import { Button } from '@/components/ui/button';

export default function NotFound() {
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
              <circle cx="100" cy="100" r="90" className="fill-muted" />

              {/* 404 text */}
              <text
                x="100"
                y="85"
                textAnchor="middle"
                className="fill-primary text-4xl font-bold"
                style={{ fontSize: '48px', fontFamily: 'system-ui' }}
              >
                404
              </text>

              {/* Confused face */}
              <circle cx="70" cy="120" r="8" className="fill-muted-foreground" />
              <circle cx="130" cy="120" r="8" className="fill-muted-foreground" />
              <path
                d="M 80 145 Q 100 135 120 145"
                stroke="currentColor"
                strokeWidth="4"
                strokeLinecap="round"
                fill="none"
                className="stroke-muted-foreground"
              />

              {/* Question marks */}
              <text
                x="160"
                y="60"
                className="fill-primary/50 text-2xl"
                style={{ fontSize: '24px' }}
              >
                ?
              </text>
              <text
                x="40"
                y="70"
                className="fill-primary/30 text-xl"
                style={{ fontSize: '18px' }}
              >
                ?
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
            Page Not Found
          </h1>
          <p className="text-muted-foreground mb-8">
            The page you're looking for doesn't exist or has been moved.
            Let's get you back on track.
          </p>
        </motion.div>

        {/* Actions */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.4 }}
          className="flex flex-col sm:flex-row gap-3 justify-center"
        >
          <Button asChild>
            <Link href="/dashboard">
              <Home className="mr-2 h-4 w-4" />
              Go to Dashboard
            </Link>
          </Button>
          <Button variant="outline" onClick={() => window.history.back()}>
            <ArrowLeft className="mr-2 h-4 w-4" />
            Go Back
          </Button>
        </motion.div>

        {/* Search suggestion */}
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ duration: 0.5, delay: 0.5 }}
          className="mt-8 pt-8 border-t"
        >
          <p className="text-sm text-muted-foreground mb-4">
            Try searching for what you need
          </p>
          <div className="flex items-center justify-center gap-2">
            <Search className="h-4 w-4 text-muted-foreground" />
            <span className="text-sm text-muted-foreground">
              Press{' '}
              <kbd className="pointer-events-none inline-flex h-5 select-none items-center gap-1 rounded border bg-muted px-1.5 font-mono text-[10px] font-medium text-muted-foreground">
                <span className="text-xs">Cmd</span>K
              </kbd>{' '}
              to search
            </span>
          </div>
        </motion.div>
      </motion.div>
    </div>
  );
}
