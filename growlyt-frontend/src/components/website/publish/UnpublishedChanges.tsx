'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import { AlertTriangle, FileText, Eye, Rocket } from 'lucide-react';
import { Button } from '@/components/ui/button';
import type { PageListItem } from '@/types/models';
import { cn } from '@/lib/utils';

interface UnpublishedChangesProps {
  pages: PageListItem[];
  onPreview: () => void;
  onPublish: () => void;
  isPublishing?: boolean;
  className?: string;
}

export function UnpublishedChanges({
  pages,
  onPreview,
  onPublish,
  isPublishing = false,
  className,
}: UnpublishedChangesProps) {
  if (pages.length === 0) {
    return (
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className={cn(
          'p-4 rounded-lg border bg-green-50 dark:bg-green-900/20 border-green-200 dark:border-green-800',
          className
        )}
      >
        <div className="flex items-center gap-2 text-green-700 dark:text-green-300">
          <FileText className="h-5 w-5" />
          <span className="font-medium">All changes are published</span>
        </div>
        <p className="text-sm text-green-600 dark:text-green-400 mt-1">
          Your website is up to date with all the latest changes.
        </p>
      </motion.div>
    );
  }

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      className={cn(
        'p-4 rounded-lg border bg-yellow-50 dark:bg-yellow-900/20 border-yellow-200 dark:border-yellow-800',
        className
      )}
    >
      <div className="flex items-start gap-3">
        <div className="h-10 w-10 rounded-full bg-yellow-100 dark:bg-yellow-800 flex items-center justify-center flex-shrink-0">
          <AlertTriangle className="h-5 w-5 text-yellow-600 dark:text-yellow-400" />
        </div>

        <div className="flex-1 min-w-0">
          <div className="flex items-center gap-2 mb-1">
            <span className="font-semibold text-yellow-800 dark:text-yellow-200">
              {pages.length} Unpublished {pages.length === 1 ? 'Change' : 'Changes'}
            </span>
          </div>

          <ul className="space-y-1 mt-3">
            {pages.slice(0, 5).map((page) => (
              <li
                key={page.id}
                className="flex items-center gap-2 text-sm text-yellow-700 dark:text-yellow-300"
              >
                <FileText className="h-4 w-4" />
                <span className="font-medium">{page.title}</span>
                <span className="text-yellow-600 dark:text-yellow-400">
                  - {getChangeDescription(page)}
                </span>
              </li>
            ))}
            {pages.length > 5 && (
              <li className="text-sm text-yellow-600 dark:text-yellow-400">
                and {pages.length - 5} more...
              </li>
            )}
          </ul>

          <div className="flex items-center gap-2 mt-4">
            <Button
              variant="outline"
              size="sm"
              onClick={onPreview}
              className="border-yellow-300 dark:border-yellow-700 hover:bg-yellow-100 dark:hover:bg-yellow-800"
            >
              <Eye className="h-4 w-4 mr-2" />
              Preview Changes
            </Button>
            <Button
              size="sm"
              onClick={onPublish}
              disabled={isPublishing}
              className="bg-yellow-600 hover:bg-yellow-700 text-white"
            >
              <Rocket className="h-4 w-4 mr-2" />
              Publish Now
            </Button>
          </div>
        </div>
      </div>
    </motion.div>
  );
}

function getChangeDescription(page: PageListItem): string {
  if (!page.publishedVersion) {
    return 'New page';
  }
  if (page.version > (page.publishedVersion || 0)) {
    return 'Modified';
  }
  return 'Updated';
}
