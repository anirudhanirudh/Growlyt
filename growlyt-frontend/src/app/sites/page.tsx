'use client';

import { UnifiedSitesDashboard } from '@/components/sites';

/**
 * Unified Sites Dashboard Page
 *
 * This page replaces the separate /websites and /external-sites pages,
 * providing a unified view of all sites (both Growlyt-hosted and external).
 *
 * Per FE-347: Single /sites route with filter tabs for "All Sites",
 * "Growlyt Hosted", and "External".
 */
export default function SitesPage() {
  return <UnifiedSitesDashboard />;
}
