'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import {
  Globe,
  Sparkles,
  Building2,
  Newspaper,
  ArrowRight,
  Wand2,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { cn } from '@/lib/utils';

interface EmptyWebsiteStateProps {
  onGenerateCompany?: () => void;
  onGenerateBlog?: () => void;
  canCreateMore?: boolean;
  websiteLimit?: number;
  currentCount?: number;
  className?: string;
}

export function EmptyWebsiteState({
  onGenerateCompany,
  onGenerateBlog,
  canCreateMore = true,
  websiteLimit,
  currentCount = 0,
  className,
}: EmptyWebsiteStateProps) {
  return (
    <div className={cn('flex flex-col items-center justify-center py-12', className)}>
      <motion.div
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        transition={{ duration: 0.4 }}
        className="text-center mb-8"
      >
        <div className="relative mx-auto mb-6">
          <div className="h-24 w-24 rounded-full bg-gradient-to-br from-primary/10 to-primary/5 flex items-center justify-center">
            <Globe className="h-12 w-12 text-primary/50" />
          </div>
          <motion.div
            initial={{ scale: 0 }}
            animate={{ scale: 1 }}
            transition={{ delay: 0.2, type: 'spring', stiffness: 200 }}
            className="absolute -top-1 -right-1 h-8 w-8 rounded-full bg-primary flex items-center justify-center"
          >
            <Sparkles className="h-4 w-4 text-primary-foreground" />
          </motion.div>
        </div>
        <h2 className="text-2xl font-bold mb-2">Create Your First Website</h2>
        <p className="text-muted-foreground max-w-md mx-auto">
          Generate a professional website in minutes using AI. Choose from a company site
          for conversions or a blog for SEO and traffic.
        </p>
      </motion.div>

      {canCreateMore ? (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1, duration: 0.3 }}
          className="grid gap-4 md:grid-cols-2 w-full max-w-2xl"
        >
          <Card className="relative overflow-hidden cursor-pointer group hover:shadow-lg transition-all border-2 hover:border-primary/50">
            <div className="absolute top-0 right-0 w-32 h-32 bg-gradient-to-bl from-blue-500/10 to-transparent" />
            <CardHeader className="pb-3">
              <div className="h-12 w-12 rounded-lg bg-blue-100 dark:bg-blue-900/30 flex items-center justify-center mb-2">
                <Building2 className="h-6 w-6 text-blue-600 dark:text-blue-400" />
              </div>
              <CardTitle className="text-lg">Company Website</CardTitle>
              <CardDescription>
                Optimized for conversions with service pages, testimonials, and lead capture forms.
              </CardDescription>
            </CardHeader>
            <CardContent>
              <ul className="text-sm text-muted-foreground space-y-1 mb-4">
                <li className="flex items-center gap-2">
                  <div className="h-1.5 w-1.5 rounded-full bg-blue-500" />
                  Homepage with hero section
                </li>
                <li className="flex items-center gap-2">
                  <div className="h-1.5 w-1.5 rounded-full bg-blue-500" />
                  Services & About pages
                </li>
                <li className="flex items-center gap-2">
                  <div className="h-1.5 w-1.5 rounded-full bg-blue-500" />
                  Contact form & CTA sections
                </li>
              </ul>
              <Button className="w-full gap-2" onClick={onGenerateCompany}>
                <Wand2 className="h-4 w-4" />
                Generate Company Site
                <ArrowRight className="h-4 w-4 ml-auto" />
              </Button>
            </CardContent>
          </Card>

          <Card className="relative overflow-hidden cursor-pointer group hover:shadow-lg transition-all border-2 hover:border-primary/50">
            <div className="absolute top-0 right-0 w-32 h-32 bg-gradient-to-bl from-purple-500/10 to-transparent" />
            <CardHeader className="pb-3">
              <div className="h-12 w-12 rounded-lg bg-purple-100 dark:bg-purple-900/30 flex items-center justify-center mb-2">
                <Newspaper className="h-6 w-6 text-purple-600 dark:text-purple-400" />
              </div>
              <CardTitle className="text-lg">Blog Website</CardTitle>
              <CardDescription>
                Optimized for SEO with topic clusters, author pages, and content organization.
              </CardDescription>
            </CardHeader>
            <CardContent>
              <ul className="text-sm text-muted-foreground space-y-1 mb-4">
                <li className="flex items-center gap-2">
                  <div className="h-1.5 w-1.5 rounded-full bg-purple-500" />
                  Blog homepage & category pages
                </li>
                <li className="flex items-center gap-2">
                  <div className="h-1.5 w-1.5 rounded-full bg-purple-500" />
                  SEO-optimized post layout
                </li>
                <li className="flex items-center gap-2">
                  <div className="h-1.5 w-1.5 rounded-full bg-purple-500" />
                  5 initial articles generated
                </li>
              </ul>
              <Button variant="outline" className="w-full gap-2" onClick={onGenerateBlog}>
                <Wand2 className="h-4 w-4" />
                Generate Blog Site
                <ArrowRight className="h-4 w-4 ml-auto" />
              </Button>
            </CardContent>
          </Card>
        </motion.div>
      ) : (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1, duration: 0.3 }}
          className="text-center max-w-md"
        >
          <Card className="border-dashed">
            <CardContent className="pt-6">
              <p className="text-muted-foreground mb-4">
                You've reached your website limit ({currentCount}/{websiteLimit}).
                Upgrade your plan to create more websites.
              </p>
              <Button variant="outline">
                View Upgrade Options
                <ArrowRight className="h-4 w-4 ml-2" />
              </Button>
            </CardContent>
          </Card>
        </motion.div>
      )}
    </div>
  );
}
