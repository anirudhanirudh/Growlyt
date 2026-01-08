import { create } from 'zustand';
import { persist } from 'zustand/middleware';

interface UIState {
  // Sidebar state
  sidebarCollapsed: boolean;
  sidebarOpen: boolean; // for mobile

  // Theme
  theme: 'light' | 'dark' | 'system';

  // Command palette
  commandPaletteOpen: boolean;

  // Notification center
  notificationCenterOpen: boolean;

  // Actions
  toggleSidebar: () => void;
  setSidebarCollapsed: (collapsed: boolean) => void;
  setSidebarOpen: (open: boolean) => void;
  setTheme: (theme: 'light' | 'dark' | 'system') => void;
  setCommandPaletteOpen: (open: boolean) => void;
  toggleCommandPalette: () => void;
  setNotificationCenterOpen: (open: boolean) => void;
  toggleNotificationCenter: () => void;
}

export const useUIStore = create<UIState>()(
  persist(
    (set) => ({
      // Initial state
      sidebarCollapsed: false,
      sidebarOpen: false,
      theme: 'system',
      commandPaletteOpen: false,
      notificationCenterOpen: false,

      // Actions
      toggleSidebar: () =>
        set((state) => ({ sidebarCollapsed: !state.sidebarCollapsed })),

      setSidebarCollapsed: (collapsed) =>
        set({ sidebarCollapsed: collapsed }),

      setSidebarOpen: (open) =>
        set({ sidebarOpen: open }),

      setTheme: (theme) =>
        set({ theme }),

      setCommandPaletteOpen: (open) =>
        set({ commandPaletteOpen: open }),

      toggleCommandPalette: () =>
        set((state) => ({ commandPaletteOpen: !state.commandPaletteOpen })),

      setNotificationCenterOpen: (open) =>
        set({ notificationCenterOpen: open }),

      toggleNotificationCenter: () =>
        set((state) => ({ notificationCenterOpen: !state.notificationCenterOpen })),
    }),
    {
      name: 'growlyt-ui-storage',
      partialize: (state) => ({
        sidebarCollapsed: state.sidebarCollapsed,
        theme: state.theme,
      }),
      // Skip hydration during SSR to avoid hydration mismatch
      skipHydration: true,
    }
  )
);
