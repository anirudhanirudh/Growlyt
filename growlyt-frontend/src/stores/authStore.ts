import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';
import type { User, Organization } from '@/types/models';

export type OrganizationRole = 'OWNER' | 'ADMIN' | 'EDITOR' | 'VIEWER';

export interface OrganizationMembership {
  organization: Organization;
  role: OrganizationRole;
  permissions: string[];
}

interface AuthState {
  // State
  user: User | null;
  organization: Organization | null;
  organizations: Organization[];
  membership: OrganizationMembership | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  isInitialized: boolean;

  // Actions
  setUser: (user: User | null) => void;
  setOrganization: (organization: Organization | null) => void;
  setOrganizations: (organizations: Organization[]) => void;
  setMembership: (membership: OrganizationMembership | null) => void;
  setTokens: (accessToken: string, refreshToken: string) => void;
  clearTokens: () => void;
  setLoading: (loading: boolean) => void;
  setInitialized: (initialized: boolean) => void;
  login: (user: User, organization: Organization | null, accessToken: string, refreshToken: string) => void;
  logout: () => void;
  updateUser: (updates: Partial<User>) => void;
  updateOrganization: (updates: Partial<Organization>) => void;
  switchOrganization: (organization: Organization, accessToken?: string) => void;
  refreshAuth: (accessToken: string, refreshToken: string) => void;
  hasPermission: (permission: string) => boolean;
  hasRole: (role: OrganizationRole | OrganizationRole[]) => boolean;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set, get) => ({
      // Initial state
      user: null,
      organization: null,
      organizations: [],
      membership: null,
      accessToken: null,
      refreshToken: null,
      isAuthenticated: false,
      isLoading: true,
      isInitialized: false,

      // Actions
      setUser: (user) =>
        set({ user, isAuthenticated: !!user }),

      setOrganization: (organization) =>
        set({ organization }),

      setOrganizations: (organizations) =>
        set({ organizations }),

      setMembership: (membership) =>
        set({ membership }),

      setTokens: (accessToken, refreshToken) =>
        set({ accessToken, refreshToken }),

      clearTokens: () =>
        set({ accessToken: null, refreshToken: null }),

      setLoading: (isLoading) =>
        set({ isLoading }),

      setInitialized: (isInitialized) =>
        set({ isInitialized, isLoading: false }),

      login: (user, organization, accessToken, refreshToken) =>
        set({
          user,
          organization,
          accessToken,
          refreshToken,
          isAuthenticated: true,
          isLoading: false,
          isInitialized: true,
        }),

      logout: () => {
        // Clear localStorage
        if (typeof window !== 'undefined') {
          localStorage.removeItem('growlyt-auth-storage');
        }
        set({
          user: null,
          organization: null,
          organizations: [],
          membership: null,
          accessToken: null,
          refreshToken: null,
          isAuthenticated: false,
          isLoading: false,
          isInitialized: true,
        });
      },

      updateUser: (updates) =>
        set((state) => ({
          user: state.user ? { ...state.user, ...updates } : null,
        })),

      updateOrganization: (updates) =>
        set((state) => ({
          organization: state.organization
            ? { ...state.organization, ...updates }
            : null,
        })),

      switchOrganization: (organization, accessToken) =>
        set((state) => ({
          organization,
          accessToken: accessToken || state.accessToken,
        })),

      refreshAuth: (accessToken, refreshToken) =>
        set({ accessToken, refreshToken }),

      hasPermission: (permission) => {
        const { membership } = get();
        if (!membership) return false;
        // Owner has all permissions
        if (membership.role === 'OWNER') return true;
        // Check wildcard permission
        if (membership.permissions.includes('*')) return true;
        // Check specific permission
        return membership.permissions.includes(permission);
      },

      hasRole: (role) => {
        const { membership } = get();
        if (!membership) return false;
        const roles = Array.isArray(role) ? role : [role];
        return roles.includes(membership.role);
      },
    }),
    {
      name: 'growlyt-auth-storage',
      storage: createJSONStorage(() => localStorage),
      partialize: (state) => ({
        accessToken: state.accessToken,
        refreshToken: state.refreshToken,
        user: state.user,
        organization: state.organization,
      }),
      onRehydrateStorage: () => (state, error) => {
        // Mark as initialized after rehydration
        if (state && !error) {
          // Use setTimeout to ensure state updates happen after rehydration completes
          setTimeout(() => {
            const currentState = useAuthStore.getState();
            useAuthStore.setState({
              isInitialized: true,
              isLoading: false,
              isAuthenticated: !!currentState.accessToken,
            });
          }, 0);
        } else {
          // If rehydration fails, still mark as initialized
          useAuthStore.setState({
            isInitialized: true,
            isLoading: false,
          });
        }
      },
    }
  )
);

// Selectors
export const selectIsAuthenticated = (state: AuthState) => state.isAuthenticated;
export const selectUser = (state: AuthState) => state.user;
export const selectOrganization = (state: AuthState) => state.organization;
export const selectOrganizations = (state: AuthState) => state.organizations;
export const selectAccessToken = (state: AuthState) => state.accessToken;
export const selectMembership = (state: AuthState) => state.membership;
export const selectIsInitialized = (state: AuthState) => state.isInitialized;
export const selectIsLoading = (state: AuthState) => state.isLoading;

// Permission helpers
export const PERMISSIONS = {
  // Content
  CONTENT_CREATE: 'content:create',
  CONTENT_EDIT: 'content:edit',
  CONTENT_DELETE: 'content:delete',
  CONTENT_PUBLISH: 'content:publish',

  // Sites
  SITES_CREATE: 'sites:create',
  SITES_EDIT: 'sites:edit',
  SITES_DELETE: 'sites:delete',

  // Leads
  LEADS_VIEW: 'leads:view',
  LEADS_EXPORT: 'leads:export',
  LEADS_DELETE: 'leads:delete',

  // Team
  TEAM_INVITE: 'team:invite',
  TEAM_MANAGE: 'team:manage',
  TEAM_REMOVE: 'team:remove',

  // Billing
  BILLING_VIEW: 'billing:view',
  BILLING_MANAGE: 'billing:manage',

  // Settings
  SETTINGS_VIEW: 'settings:view',
  SETTINGS_EDIT: 'settings:edit',

  // Analytics
  ANALYTICS_VIEW: 'analytics:view',
  ANALYTICS_EXPORT: 'analytics:export',
} as const;

// Role to permissions mapping
export const ROLE_PERMISSIONS: Record<OrganizationRole, string[]> = {
  OWNER: ['*'],
  ADMIN: [
    PERMISSIONS.CONTENT_CREATE,
    PERMISSIONS.CONTENT_EDIT,
    PERMISSIONS.CONTENT_DELETE,
    PERMISSIONS.CONTENT_PUBLISH,
    PERMISSIONS.SITES_CREATE,
    PERMISSIONS.SITES_EDIT,
    PERMISSIONS.SITES_DELETE,
    PERMISSIONS.LEADS_VIEW,
    PERMISSIONS.LEADS_EXPORT,
    PERMISSIONS.LEADS_DELETE,
    PERMISSIONS.TEAM_INVITE,
    PERMISSIONS.TEAM_MANAGE,
    PERMISSIONS.TEAM_REMOVE,
    PERMISSIONS.BILLING_VIEW,
    PERMISSIONS.BILLING_MANAGE,
    PERMISSIONS.SETTINGS_VIEW,
    PERMISSIONS.SETTINGS_EDIT,
    PERMISSIONS.ANALYTICS_VIEW,
    PERMISSIONS.ANALYTICS_EXPORT,
  ],
  EDITOR: [
    PERMISSIONS.CONTENT_CREATE,
    PERMISSIONS.CONTENT_EDIT,
    PERMISSIONS.CONTENT_PUBLISH,
    PERMISSIONS.SITES_EDIT,
    PERMISSIONS.LEADS_VIEW,
    PERMISSIONS.SETTINGS_VIEW,
    PERMISSIONS.ANALYTICS_VIEW,
  ],
  VIEWER: [
    PERMISSIONS.LEADS_VIEW,
    PERMISSIONS.SETTINGS_VIEW,
    PERMISSIONS.ANALYTICS_VIEW,
  ],
};
