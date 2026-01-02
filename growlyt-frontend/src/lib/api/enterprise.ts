import { api } from './client';

// ==================== Types ====================

export interface TeamMember {
  id: string;
  email: string;
  name: string;
  firstName: string;
  lastName: string;
  avatarUrl?: string;
  role: string;
  customRole?: {
    id: string;
    name: string;
    description?: string;
  };
  status: string;
  lastActive?: string;
  mfaEnabled: boolean;
  ssoConnected: boolean;
  joinedAt: string;
  permissions: string[];
}

export interface TeamInvitation {
  id: string;
  email: string;
  role: string;
  roleName: string;
  invitedBy: string;
  invitedByName: string;
  invitedAt: string;
  expiresAt: string;
  status: string;
  message?: string;
}

export interface TeamMembersResponse {
  items: TeamMember[];
  pendingInvitations: TeamInvitation[];
  summary: {
    totalMembers: number;
    activeMembers: number;
    pendingInvitations: number;
    seatLimit: number;
    seatsUsed: number;
  };
}

export interface InviteMemberRequest {
  email: string;
  roleId?: string;
  customRoleId?: string;
  sendInvitationEmail?: boolean;
  message?: string;
}

export interface UpdateMemberRequest {
  roleId?: string;
  customRoleId?: string;
}

export interface CustomRole {
  id: string;
  name: string;
  description?: string;
  baseRole?: string;
  permissions: string[];
  permissionMap: Record<string, boolean>;
  permissionCount: number;
  memberCount?: number;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
  createdByName?: string;
}

export interface CustomRoleRequest {
  name: string;
  description?: string;
  baseRole?: string;
  permissions: Record<string, boolean>;
}

export interface PermissionCategory {
  id: string;
  category: string;
  displayName: string;
  description?: string;
  permissions: {
    code: string;
    displayName: string;
    description?: string;
    isSensitive: boolean;
  }[];
}

export interface SsoConfig {
  id?: string;
  provider: string;
  isEnabled: boolean;
  isEnforced: boolean;
  status: string;
  metadataUrl?: string;
  entityId?: string;
  ssoUrl?: string;
  sloUrl?: string;
  hasCertificate: boolean;
  spMetadataUrl: string;
  spEntityId: string;
  acsUrl: string;
  autoProvisionUsers: boolean;
  defaultRoleId?: string;
  defaultRoleName?: string;
  allowedDomains: string[];
  attributeMapping: Record<string, string>;
  createdAt?: string;
  updatedAt?: string;
  message?: string;
}

export interface SsoConfigRequest {
  provider: string;
  isEnabled?: boolean;
  isEnforced?: boolean;
  metadataUrl?: string;
  entityId?: string;
  ssoUrl?: string;
  sloUrl?: string;
  certificate?: string;
  autoProvisionUsers?: boolean;
  defaultRoleId?: string;
  allowedDomains?: string[];
  attributeMapping?: Record<string, string>;
}

export interface SecuritySettings {
  mfaRequired: boolean;
  mfaMethods: string[];
  passwordMinLength: number;
  passwordRequireUppercase: boolean;
  passwordRequireLowercase: boolean;
  passwordRequireNumber: boolean;
  passwordRequireSpecial: boolean;
  passwordExpiryDays?: number;
  passwordRequirements: string[];
  sessionTimeoutMinutes: number;
  maxConcurrentSessions: number;
  ipWhitelistEnabled: boolean;
  ipWhitelist: string[];
  apiIpWhitelistEnabled: boolean;
  apiIpWhitelist: string[];
  loginAttemptLimit: number;
  loginLockoutMinutes: number;
  requireEmailVerification: boolean;
  allowedAuthMethods: string[];
  updatedAt?: string;
  warnings?: string[];
  message?: string;
}

export interface SecuritySettingsRequest {
  mfaRequired?: boolean;
  mfaMethods?: string[];
  passwordMinLength?: number;
  passwordRequireUppercase?: boolean;
  passwordRequireLowercase?: boolean;
  passwordRequireNumber?: boolean;
  passwordRequireSpecial?: boolean;
  passwordExpiryDays?: number;
  sessionTimeoutMinutes?: number;
  maxConcurrentSessions?: number;
  ipWhitelistEnabled?: boolean;
  ipWhitelist?: string[];
  loginAttemptLimit?: number;
  loginLockoutMinutes?: number;
}

export interface Session {
  id: string;
  sessionId: string;
  deviceType: string;
  browser: string;
  os: string;
  ipAddress: string;
  location?: Record<string, unknown>;
  authMethod: string;
  isCurrent: boolean;
  startedAt: string;
  durationMinutes: number;
}

export interface AuditLogEntry {
  id: string;
  user?: {
    id: string;
    email: string;
    name: string;
    avatarUrl?: string;
  };
  action: string;
  resourceType: string;
  resourceId?: string;
  resourceName?: string;
  changes?: Record<string, unknown>;
  ipAddress?: string;
  userAgent?: string;
  success: boolean;
  failureReason?: string;
  timestamp: string;
}

export interface AuditLogFilters {
  userId?: string;
  action?: string;
  actions?: string[];
  resourceType?: string;
  resourceTypes?: string[];
  success?: boolean;
  startDate?: string;
  endDate?: string;
  query?: string;
}

export interface GdprDashboard {
  summary: {
    totalRequests: number;
    pendingRequests: number;
    overdueRequests: number;
    completedThisMonth: number;
    averageResponseTimeDays: number;
  };
  recentRequests: GdprRequest[];
  cookieSettings: {
    enabled: boolean;
    consentMessage: string;
    cookieCategories: string[];
    requireExplicitConsent: boolean;
    privacyPolicyUrl: string;
  };
  dataRetention: {
    auditLogRetentionDays: number;
    sessionLogRetentionDays: number;
    leadDataRetentionDays: number;
    nextCleanupAt?: string;
  };
  complianceStatus: {
    gdprCompliant: boolean;
    ccpaCompliant: boolean;
    warnings: string[];
    recommendations: string[];
    lastAuditAt?: string;
  };
}

export interface GdprRequest {
  id: string;
  requestType: string;
  subjectEmail: string;
  subjectName?: string;
  status: string;
  requestedAt: string;
  dueDate: string;
  completedAt?: string;
  completedByName?: string;
  resultFileUrl?: string;
  notes?: string;
  daysRemaining: number;
  isOverdue: boolean;
}

export interface GdprExportRequest {
  subjectEmail: string;
  subjectName?: string;
  includeAllData?: boolean;
  notes?: string;
}

export interface GdprDeleteRequest {
  subjectEmail: string;
  subjectName?: string;
  scope?: string;
  reason?: string;
  confirmation?: string;
  notes?: string;
}

// ==================== API Functions ====================

// Team Management
export const teamApi = {
  getMembers: () => api.get<TeamMembersResponse>('/team/members'),
  getMember: (id: string) => api.get<TeamMember>(`/team/members/${id}`),
  inviteMember: (data: InviteMemberRequest) => api.post<TeamInvitation>('/team/members', data),
  updateMember: (id: string, data: UpdateMemberRequest) => api.put<TeamMember>(`/team/members/${id}`, data),
  removeMember: (id: string) => api.delete(`/team/members/${id}`),
  resendInvitation: (id: string) => api.post<TeamInvitation>(`/team/invitations/${id}/resend`),
  revokeInvitation: (id: string) => api.post(`/team/invitations/${id}/revoke`),
};

// Custom Roles
export const rolesApi = {
  getRoles: () => api.get<CustomRole[]>('/team/roles'),
  getRole: (id: string) => api.get<CustomRole>(`/team/roles/${id}`),
  createRole: (data: CustomRoleRequest) => api.post<CustomRole>('/team/roles', data),
  updateRole: (id: string, data: CustomRoleRequest) => api.put<CustomRole>(`/team/roles/${id}`, data),
  deleteRole: (id: string) => api.delete(`/team/roles/${id}`),
  getPermissions: () => api.get<PermissionCategory[]>('/team/roles/permissions'),
};

// SSO Configuration
export const ssoApi = {
  getConfig: () => api.get<SsoConfig>('/security/sso'),
  updateConfig: (data: SsoConfigRequest) => api.put<SsoConfig>('/security/sso', data),
  testConfig: () => api.post<{ success: boolean; testUrl?: string; errors?: string[] }>('/security/sso/test'),
};

// Security Settings
export const securityApi = {
  getSettings: () => api.get<SecuritySettings>('/security/settings'),
  updateSettings: (data: SecuritySettingsRequest) => api.put<SecuritySettings>('/security/settings', data),
  getSessions: (params?: { page?: number; size?: number }) =>
    api.get<{ content: Session[]; totalElements: number }>('/security/sessions', { params }),
  getUserSessions: (userId: string) => api.get<Session[]>(`/security/sessions/user/${userId}`),
  terminateSession: (sessionId: string) => api.post(`/security/sessions/${sessionId}/terminate`),
  terminateAllSessions: (userId: string, currentSessionId?: string) =>
    api.post<{ terminatedCount: number }>('/security/sessions/terminate-all', null, {
      params: { userId, currentSessionId },
    }),
};

// Audit Log
export const auditApi = {
  getLogs: (filters?: AuditLogFilters, params?: { page?: number; size?: number }) =>
    api.get<{ content: AuditLogEntry[]; totalElements: number; totalPages: number }>('/audit-log', {
      params: { ...filters, ...params },
    }),
  getFilters: () => api.get<{ actions: string[]; resourceTypes: string[] }>('/audit-log/filters'),
  exportLogs: (data: { startDate: string; endDate: string; format?: string; filters?: AuditLogFilters }) =>
    api.post<{ success: boolean; data: unknown[]; totalRecords: number }>('/audit-log/export', data),
  updateRetention: (retentionDays: number) =>
    api.put<{ success: boolean; retentionDays: number }>('/audit-log/retention', { retentionDays }),
};

// GDPR Compliance
export const gdprApi = {
  getDashboard: () => api.get<GdprDashboard>('/compliance/gdpr'),
  getRequests: (status?: string, params?: { page?: number; size?: number }) =>
    api.get<{ content: GdprRequest[]; totalElements: number }>('/compliance/gdpr/requests', {
      params: { status, ...params },
    }),
  createExportRequest: (data: GdprExportRequest) => api.post<GdprRequest>('/compliance/gdpr/export', data),
  createDeleteRequest: (data: GdprDeleteRequest) => api.post<GdprRequest>('/compliance/gdpr/delete', data),
  updateRequest: (id: string, status: string, notes?: string) =>
    api.put<GdprRequest>(`/compliance/gdpr/requests/${id}`, null, { params: { status, notes } }),
};
