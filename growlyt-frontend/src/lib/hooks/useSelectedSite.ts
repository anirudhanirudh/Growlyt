/**
 * useSelectedSite Hook
 *
 * Hook for managing the currently selected site across all feature pages.
 * Persists selection in URL query params and syncs with site selector component.
 */
'use client';

import { useCallback, useEffect, useMemo } from 'react';
import { useRouter, useSearchParams, usePathname } from 'next/navigation';
import { useUnifiedSite, useSiteSelectorData } from './useUnifiedSites';
import type { UnifiedSite } from '@/types/unified-sites';

interface UseSelectedSiteOptions {
  /**
   * Whether to show "All Sites" option
   */
  showAllSitesOption?: boolean;
  /**
   * Default to first site if none selected
   */
  defaultToFirst?: boolean;
  /**
   * Query param name for site ID
   */
  queryParam?: string;
}

interface UseSelectedSiteReturn {
  /**
   * Currently selected site ID (null means "All Sites")
   */
  selectedSiteId: string | null;
  /**
   * Currently selected site data
   */
  selectedSite: UnifiedSite | null | undefined;
  /**
   * Loading state for site data
   */
  isLoading: boolean;
  /**
   * Whether "All Sites" is selected
   */
  isAllSites: boolean;
  /**
   * Change selected site
   */
  setSelectedSite: (siteId: string | null) => void;
  /**
   * All available sites for selector
   */
  sites: UnifiedSite[];
  /**
   * Growlyt sites for grouped selector
   */
  growlytSites: UnifiedSite[];
  /**
   * External sites for grouped selector
   */
  externalSites: UnifiedSite[];
  /**
   * Total site count
   */
  totalCount: number;
}

export function useSelectedSite(
  options: UseSelectedSiteOptions = {}
): UseSelectedSiteReturn {
  const {
    showAllSitesOption = true,
    defaultToFirst = false,
    queryParam = 'siteId',
  } = options;

  const router = useRouter();
  const pathname = usePathname();
  const searchParams = useSearchParams();

  // Get site ID from URL
  const urlSiteId = searchParams.get(queryParam);

  // Fetch site selector data
  const {
    data: selectorData,
    isLoading: isLoadingSelectorData,
  } = useSiteSelectorData();

  // Fetch selected site details if we have an ID
  const {
    data: selectedSiteData,
    isLoading: isLoadingSite,
  } = useUnifiedSite(urlSiteId);

  // Calculate selected site ID
  const selectedSiteId = useMemo(() => {
    // If URL has site ID, use it
    if (urlSiteId) {
      return urlSiteId;
    }
    // If defaultToFirst and we have sites, use first one
    if (defaultToFirst && selectorData?.sites?.length) {
      return selectorData.sites[0].id;
    }
    // Otherwise null (All Sites)
    return null;
  }, [urlSiteId, defaultToFirst, selectorData?.sites]);

  // Get the actual selected site object
  const selectedSite = useMemo(() => {
    if (!selectedSiteId) return null;
    if (selectedSiteData) return selectedSiteData;
    // Fallback to finding in selector data while full data loads
    return selectorData?.sites?.find((s) => s.id === selectedSiteId) || null;
  }, [selectedSiteId, selectedSiteData, selectorData?.sites]);

  // Handle site selection change
  const setSelectedSite = useCallback(
    (siteId: string | null) => {
      const params = new URLSearchParams(searchParams.toString());

      if (siteId) {
        params.set(queryParam, siteId);
      } else {
        params.delete(queryParam);
      }

      const newUrl = params.toString()
        ? `${pathname}?${params.toString()}`
        : pathname;

      router.push(newUrl, { scroll: false });
    },
    [router, pathname, searchParams, queryParam]
  );

  // Auto-select first site if defaultToFirst is true and nothing selected
  useEffect(() => {
    if (
      defaultToFirst &&
      !urlSiteId &&
      selectorData?.sites?.length &&
      !showAllSitesOption
    ) {
      setSelectedSite(selectorData.sites[0].id);
    }
  }, [
    defaultToFirst,
    urlSiteId,
    selectorData?.sites,
    showAllSitesOption,
    setSelectedSite,
  ]);

  return {
    selectedSiteId,
    selectedSite,
    isLoading: isLoadingSelectorData || (!!selectedSiteId && isLoadingSite),
    isAllSites: !selectedSiteId && showAllSitesOption,
    setSelectedSite,
    sites: selectorData?.sites || [],
    growlytSites: selectorData?.growlytSites || [],
    externalSites: selectorData?.externalSites || [],
    totalCount: selectorData?.totalCount || 0,
  };
}

/**
 * Helper hook to get site context for API calls
 * Returns the proper parameters based on selected site type
 */
export function useSiteContext(siteId: string | null) {
  const { data: site, isLoading } = useUnifiedSite(siteId);

  return useMemo(
    () => ({
      siteId,
      isExternal: site?.hostingType === 'EXTERNAL',
      isGrowlyt: site?.hostingType === 'GROWLYT',
      site,
      isLoading,
      // Helper to get the right site ID parameter for API calls
      getWebsiteId: () => (site?.hostingType === 'GROWLYT' ? siteId : null),
      getExternalSiteId: () => (site?.hostingType === 'EXTERNAL' ? siteId : null),
    }),
    [siteId, site, isLoading]
  );
}

export default useSelectedSite;
