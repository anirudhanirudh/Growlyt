import { describe, it, expect, beforeEach } from 'vitest';
import { useAuthStore } from '@/stores/authStore';
import type { User, Organization } from '@/types/models';
import type { OrganizationMembership } from '@/stores/authStore';

// Helper to create a mock user with all required fields
const createMockUser = (overrides?: Partial<User>): User => ({
  id: '123',
  email: 'test@example.com',
  firstName: 'Test',
  lastName: 'User',
  fullName: 'Test User',
  status: 'ACTIVE',
  emailVerified: true,
  roles: ['USER'],
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

// Helper to create a mock organization with all required fields
const createMockOrganization = (overrides?: Partial<Organization>): Organization => ({
  id: 'org-1',
  name: 'Test Org',
  slug: 'test-org',
  subscriptionTier: 'STARTER',
  subscriptionStatus: 'ACTIVE',
  membersCount: 1,
  sitesCount: 0,
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

// Helper to create a mock membership
const createMockMembership = (
  role: 'OWNER' | 'ADMIN' | 'EDITOR' | 'VIEWER',
  permissions: string[]
): OrganizationMembership => ({
  organization: createMockOrganization(),
  role,
  permissions,
});

describe('AuthStore', () => {
  beforeEach(() => {
    // Reset the store before each test
    useAuthStore.setState({
      user: null,
      organization: null,
      organizations: [],
      accessToken: null,
      refreshToken: null,
      isAuthenticated: false,
      isLoading: true,
    });
    window.localStorage.clear();
  });

  it('should initialize with default state', () => {
    const state = useAuthStore.getState();
    expect(state.user).toBeNull();
    expect(state.organization).toBeNull();
    expect(state.isAuthenticated).toBe(false);
  });

  it('should login and update state', () => {
    const mockUser = createMockUser();
    const mockOrg = createMockOrganization();

    useAuthStore.getState().login(
      mockUser,
      mockOrg,
      'access-token',
      'refresh-token'
    );

    const state = useAuthStore.getState();
    expect(state.user).toEqual(mockUser);
    expect(state.organization).toEqual(mockOrg);
    expect(state.accessToken).toBe('access-token');
    expect(state.refreshToken).toBe('refresh-token');
    expect(state.isAuthenticated).toBe(true);
  });

  it('should logout and clear state', () => {
    // First login
    const mockUser = createMockUser();

    useAuthStore.getState().login(
      mockUser,
      null,
      'access-token',
      'refresh-token'
    );

    // Then logout
    useAuthStore.getState().logout();

    const state = useAuthStore.getState();
    expect(state.user).toBeNull();
    expect(state.accessToken).toBeNull();
    expect(state.isAuthenticated).toBe(false);
  });

  it('should check hasPermission correctly', () => {
    const mockMembership = createMockMembership('EDITOR', ['read:content', 'write:content']);

    useAuthStore.setState({
      membership: mockMembership,
      isAuthenticated: true,
    });

    const state = useAuthStore.getState();
    expect(state.hasPermission('read:content')).toBe(true);
    expect(state.hasPermission('write:content')).toBe(true);
    expect(state.hasPermission('delete:content')).toBe(false);
  });

  it('should check hasRole correctly', () => {
    const mockMembership = createMockMembership('ADMIN', ['*']);

    useAuthStore.setState({
      membership: mockMembership,
      isAuthenticated: true,
    });

    const state = useAuthStore.getState();
    expect(state.hasRole('ADMIN')).toBe(true);
    expect(state.hasRole('OWNER')).toBe(false);
  });

  it('should return true for all permissions when role is OWNER', () => {
    const mockMembership = createMockMembership('OWNER', ['*']);

    useAuthStore.setState({
      membership: mockMembership,
      isAuthenticated: true,
    });

    const state = useAuthStore.getState();
    expect(state.hasPermission('any:permission')).toBe(true);
    expect(state.hasPermission('another:random:permission')).toBe(true);
  });

  it('should update tokens', () => {
    useAuthStore.getState().setTokens('new-access', 'new-refresh');

    const state = useAuthStore.getState();
    expect(state.accessToken).toBe('new-access');
    expect(state.refreshToken).toBe('new-refresh');
  });
});
