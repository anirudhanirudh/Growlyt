import { api, apiClient } from './client';
import type { Organization } from '@/types/models';
import type { PagedResponse } from '@/types/api';

/**
 * Organization member types
 */
export interface OrganizationMember {
  id: string;
  userId: string;
  email: string;
  firstName: string;
  lastName: string;
  fullName: string;
  avatarUrl?: string;
  role: 'OWNER' | 'ADMIN' | 'EDITOR' | 'VIEWER';
  status: 'ACTIVE' | 'INVITED' | 'SUSPENDED';
  joinedAt: string;
  invitedAt?: string;
}

export interface UpdateOrganizationRequest {
  name?: string;
  website?: string;
  industry?: string;
  companySize?: string;
  timezone?: string;
}

export interface InviteMemberRequest {
  email: string;
  role: 'ADMIN' | 'EDITOR' | 'VIEWER';
}

export interface UpdateMemberRoleRequest {
  role: 'ADMIN' | 'EDITOR' | 'VIEWER';
}

/**
 * Organization API service
 */
export const organizationApi = {
  /**
   * Get user's organizations
   */
  getOrganizations: async (): Promise<Organization[]> => {
    return api.get<Organization[]>('/organizations');
  },

  /**
   * Get organization by ID
   */
  getOrganization: async (id: string): Promise<Organization> => {
    return api.get<Organization>(`/organizations/${id}`);
  },

  /**
   * Update organization
   */
  updateOrganization: async (id: string, data: UpdateOrganizationRequest): Promise<Organization> => {
    return api.put<Organization>(`/organizations/${id}`, data);
  },

  /**
   * Delete organization
   */
  deleteOrganization: async (id: string): Promise<void> => {
    await api.delete(`/organizations/${id}`);
  },

  /**
   * Upload organization logo
   */
  uploadLogo: async (id: string, file: File): Promise<{ logoUrl: string }> => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post<{ logoUrl: string }>(`/organizations/${id}/logo`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  },

  /**
   * Remove organization logo
   */
  removeLogo: async (id: string): Promise<void> => {
    await api.delete(`/organizations/${id}/logo`);
  },

  /**
   * Get organization members
   */
  getMembers: async (orgId: string, page = 0, size = 20): Promise<PagedResponse<OrganizationMember>> => {
    const response = await apiClient.get<{ data: PagedResponse<OrganizationMember> }>(
      `/organizations/${orgId}/members`,
      { params: { page, size } }
    );
    return response.data.data;
  },

  /**
   * Invite member to organization
   */
  inviteMember: async (orgId: string, data: InviteMemberRequest): Promise<OrganizationMember> => {
    return api.post<OrganizationMember>(`/organizations/${orgId}/members`, data);
  },

  /**
   * Update member role
   */
  updateMemberRole: async (orgId: string, userId: string, data: UpdateMemberRoleRequest): Promise<OrganizationMember> => {
    return api.put<OrganizationMember>(`/organizations/${orgId}/members/${userId}`, data);
  },

  /**
   * Remove member from organization
   */
  removeMember: async (orgId: string, userId: string): Promise<void> => {
    await api.delete(`/organizations/${orgId}/members/${userId}`);
  },

  /**
   * Resend invitation
   */
  resendInvitation: async (orgId: string, email: string): Promise<void> => {
    await api.post(`/organizations/${orgId}/invitations/resend`, { email });
  },

  /**
   * Cancel invitation
   */
  cancelInvitation: async (orgId: string, email: string): Promise<void> => {
    await api.delete(`/organizations/${orgId}/invitations`, {
      data: { email },
    });
  },

  /**
   * Switch active organization
   */
  switchOrganization: async (orgId: string): Promise<{ organization: Organization; accessToken: string }> => {
    return api.post<{ organization: Organization; accessToken: string }>(`/organizations/${orgId}/switch`);
  },
};

export default organizationApi;
