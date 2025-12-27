/**
 * Seed Data Context - For Development/Testing Visualization
 *
 * SAMPLE DATA MANAGEMENT
 * This context manages the display of seed/sample data for UI visualization.
 * All seed data will be clearly marked and can be toggled off when real data is available.
 */

'use client';

import * as React from 'react';

interface SeedDataContextType {
  /** Whether seed data mode is enabled */
  useSeedData: boolean;
  /** Toggle seed data mode on/off */
  setUseSeedData: (value: boolean) => void;
  /** Whether to show the seed data banner */
  showBanner: boolean;
  /** Dismiss the banner (still uses seed data but hides banner) */
  dismissBanner: () => void;
  /** List of modules currently using seed data */
  seedDataModules: string[];
  /** Add a module to the seed data list */
  addSeedDataModule: (module: string) => void;
  /** Remove a module from the seed data list */
  removeSeedDataModule: (module: string) => void;
  /** Clear all seed data modules */
  clearSeedDataModules: () => void;
}

const SeedDataContext = React.createContext<SeedDataContextType | undefined>(undefined);

const SEED_DATA_STORAGE_KEY = 'growlyt_use_seed_data';
const SEED_BANNER_DISMISSED_KEY = 'growlyt_seed_banner_dismissed';

export function SeedDataProvider({ children }: { children: React.ReactNode }) {
  const [useSeedData, setUseSeedDataState] = React.useState<boolean>(true);
  const [showBanner, setShowBanner] = React.useState<boolean>(true);
  const [seedDataModules, setSeedDataModules] = React.useState<string[]>([]);

  // Load from localStorage on mount
  React.useEffect(() => {
    if (typeof window !== 'undefined') {
      const stored = localStorage.getItem(SEED_DATA_STORAGE_KEY);
      const bannerDismissed = localStorage.getItem(SEED_BANNER_DISMISSED_KEY);

      if (stored !== null) {
        setUseSeedDataState(stored === 'true');
      }
      if (bannerDismissed === 'true') {
        setShowBanner(false);
      }
    }
  }, []);

  const setUseSeedData = React.useCallback((value: boolean) => {
    setUseSeedDataState(value);
    if (typeof window !== 'undefined') {
      localStorage.setItem(SEED_DATA_STORAGE_KEY, String(value));
    }
    // Reset banner visibility when re-enabling seed data
    if (value) {
      setShowBanner(true);
      if (typeof window !== 'undefined') {
        localStorage.removeItem(SEED_BANNER_DISMISSED_KEY);
      }
    }
  }, []);

  const dismissBanner = React.useCallback(() => {
    setShowBanner(false);
    if (typeof window !== 'undefined') {
      localStorage.setItem(SEED_BANNER_DISMISSED_KEY, 'true');
    }
  }, []);

  const addSeedDataModule = React.useCallback((module: string) => {
    setSeedDataModules((prev) => {
      if (prev.includes(module)) return prev;
      return [...prev, module];
    });
  }, []);

  const removeSeedDataModule = React.useCallback((module: string) => {
    setSeedDataModules((prev) => prev.filter((m) => m !== module));
  }, []);

  const clearSeedDataModules = React.useCallback(() => {
    setSeedDataModules([]);
  }, []);

  const value = React.useMemo(
    () => ({
      useSeedData,
      setUseSeedData,
      showBanner,
      dismissBanner,
      seedDataModules,
      addSeedDataModule,
      removeSeedDataModule,
      clearSeedDataModules,
    }),
    [
      useSeedData,
      setUseSeedData,
      showBanner,
      dismissBanner,
      seedDataModules,
      addSeedDataModule,
      removeSeedDataModule,
      clearSeedDataModules,
    ]
  );

  return <SeedDataContext.Provider value={value}>{children}</SeedDataContext.Provider>;
}

export function useSeedDataContext() {
  const context = React.useContext(SeedDataContext);
  if (context === undefined) {
    throw new Error('useSeedDataContext must be used within a SeedDataProvider');
  }
  return context;
}

/**
 * Hook to check if seed data should be used for a specific module
 * and automatically register the module when using seed data
 */
export function useModuleSeedData(moduleName: string) {
  const { useSeedData, addSeedDataModule, removeSeedDataModule } = useSeedDataContext();

  React.useEffect(() => {
    if (useSeedData) {
      addSeedDataModule(moduleName);
    }
    return () => {
      removeSeedDataModule(moduleName);
    };
  }, [useSeedData, moduleName, addSeedDataModule, removeSeedDataModule]);

  return useSeedData;
}

export default SeedDataContext;
