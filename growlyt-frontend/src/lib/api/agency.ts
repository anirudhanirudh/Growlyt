import { api, apiClient } from './client';
import type { PagedResponse } from '@/types/api';

/**
 * Agency types
 */
export interface AgencyDashboard {
  agency: {
    id: string;
    name: string;
    slug: string;
    maxClients: number;
    currentClients: number;
    isVerified: boolean;
  };
  summary: {
    totalClients: number;
    activeClients: number;
    pausedClients: number;
    churnedClients: number;
    totalSeats: number;
    usedSeats: number;
  };
  metrics: {
    totalTraffic: number;
    totalLeads: number;
    totalKeywords: number;
    avgHealthScore: number;
  };
  billing: {
    currentMonth: BillingPeriod;
    lastMonth: BillingPeriod;
  };
  clients: ClientSummary[];
  alerts: AlertItem[];
}

export interface BillingPeriod {
  wholesaleAmount: number;
  retailAmount: number;
  marginAmount: number;
  marginPercent: number;
}

export interface ClientSummary {
  id: string;
  name: string;
  status: 'active' | 'paused' | 'churned';
  plan: string;
  traffic: number;
  leads: number;
  healthScore: number;
  lastActivity: string | null;
}

export interface AlertItem {
  type: 'info' | 'warning' | 'error';
  clientId?: string;
  clientName?: string;
  message: string;
  createdAt: string;
}

export interface AgencyClient {
  id: string;
  organizationId: string;
  name: string;
  slug: string | null;
  status: 'active' | 'paused' | 'churned';
  plan: string;
  monthlyFee: number;
  seatsAllocated: number;
  seatsUsed: number;
  onboardedAt: string;
  lastActivityAt: string | null;
  tags: string[];
  notes: string | null;
  metrics: {
    traffic: number;
    leads: number;
    keywords: number;
    healthScore: number;
  };
  portalUrl: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CreateClientRequest {
  name: string;
  slug?: string;
  plan: 'starter' | 'professional' | 'enterprise';
  monthlyFee: number;
  seatsAllocated?: number;
  notes?: string;
  tags?: string[];
  adminUser: {
    email: string;
    name?: string;
  };
  sendWelcomeEmail?: boolean;
}

export interface UpdateClientRequest {
  name?: string;
  slug?: string;
  plan?: string;
  status?: string;
  monthlyFee?: number;
  seatsAllocated?: number;
  notes?: string;
  tags?: string[];
}

export interface ImpersonationResponse {
  sessionId: string;
  impersonationToken: string;
  clientId: string;
  clientName: string;
  organizationId: string;
  plan: string;
  expiresIn: number;
  expiresAt: string;
}

export interface ImpersonationStatus {
  active: boolean;
  sessionId?: string;
  clientId?: string;
  clientName?: string;
  organizationId?: string;
  expiresAt?: string;
  remainingMinutes?: number;
  actionsPerformed?: number;
}

export interface WhiteLabelSettings {
  id: string;
  agencyId: string;
  companyName: string | null;
  logoUrl: string | null;
  logoDarkUrl: string | null;
  faviconUrl: string | null;
  primaryColor: string | null;
  secondaryColor: string | null;
  accentColor: string | null;
  fontFamily: string | null;
  customCss: string | null;
  customDomain: string | null;
  domainVerified: boolean;
  sslStatus: string | null;
  supportEmail: string | null;
  supportUrl: string | null;
  fromEmailName: string | null;
  fromEmailAddress: string | null;
  emailFooterText: string | null;
  privacyPolicyUrl: string | null;
  termsUrl: string | null;
  hidePoweredBy: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface UpdateWhiteLabelRequest {
  companyName?: string;
  logoUrl?: string;
  logoDarkUrl?: string;
  faviconUrl?: string;
  primaryColor?: string;
  secondaryColor?: string;
  accentColor?: string;
  fontFamily?: string;
  customCss?: string;
  customDomain?: string;
  fromEmailName?: string;
  fromEmailAddress?: string;
  emailFooterText?: string;
  supportEmail?: string;
  supportUrl?: string;
  privacyPolicyUrl?: string;
  termsUrl?: string;
  hidePoweredBy?: boolean;
}

export interface VerifyDomainRequest {
  domain: string;
}

export interface DomainVerificationResponse {
  domainType: string;
  domain: string;
  verified: boolean;
  verifiedAt: string | null;
  verificationMethod: string;
  requiredRecords: {
    type: string;
    name: string;
    value: string;
    found: boolean;
  }[];
  ssl: {
    status: string;
    certificateId: string | null;
    issuedAt: string | null;
    expiresAt: string | null;
  } | null;
  checkCount: number;
  lastCheckAt: string;
}

export interface AgencyTemplate {
  id: string;
  agencyId: string;
  type: string;
  name: string;
  description: string | null;
  industry: string | null;
  templateData: Record<string, unknown>;
  isPublic: boolean;
  usageCount: number;
  version: number;
  createdBy: {
    id: string;
    name: string;
    email: string;
  } | null;
  createdAt: string;
  updatedAt: string;
}

export interface CreateTemplateRequest {
  type: string;
  name: string;
  description?: string;
  industry?: string;
  templateData: Record<string, unknown>;
  isPublic?: boolean;
}

export interface ApplyTemplateRequest {
  clientIds: string[];
  customizations?: Record<string, unknown>;
  overwriteExisting?: boolean;
}

export interface TemplateApplicationResult {
  clientId: string;
  clientName: string | null;
  success: boolean;
  message: string;
}

export interface BulkActionRequest {
  actionType: string;
  clientIds: string[];
  parameters?: Record<string, unknown>;
}

export interface BulkActionResponse {
  id: string;
  actionType: string;
  status: 'pending' | 'processing' | 'completed' | 'failed' | 'cancelled';
  progressCurrent: number;
  progressTotal: number;
  progressPercentage: number;
  results: {
    clientId: string;
    clientName: string | null;
    success: boolean;
    message: string;
    timestamp: string;
  }[];
  errorMessage: string | null;
  startedAt: string | null;
  completedAt: string | null;
  createdAt: string;
}

export interface BillingOverview {
  currentMonth: {
    projectedWholesale: number;
    projectedRetail: number;
    projectedMargin: number;
    activeClients: number;
  };
  yearToDate: {
    totalWholesale: number;
    totalRetail: number;
    totalMargin: number;
  };
  monthlyHistory: {
    month: string;
    wholesale: number;
    retail: number;
    margin: number;
    status: string;
  }[];
  wholesaleDiscount: number;
}

export interface ClientBillingSummary {
  clientId: string;
  clientName: string;
  plan: string;
  seats: number;
  wholesalePrice: number;
  retailPrice: number;
}

export interface AgencyBilling {
  id: string;
  billingMonth: string;
  wholesaleAmount: number;
  retailAmount: number;
  marginAmount: number;
  marginPercent: number;
  status: 'pending' | 'paid' | 'overdue' | 'failed';
  dueDate: string | null;
  paidAt: string | null;
  stripeInvoiceId: string | null;
  clientBreakdown?: {
    clientId: string;
    clientName: string;
    plan: string;
    wholesalePrice: number;
    retailPrice: number;
    margin: number;
  }[];
  notes: string | null;
  createdAt: string;
}

/**
 * Agency API service
 */
export const agencyApi = {
  // Dashboard
  getDashboard: async (): Promise<AgencyDashboard> => {
    return api.get<AgencyDashboard>('/agency/dashboard');
  },

  // Clients
  getClients: async (
    page = 0,
    size = 20,
    status?: string,
    search?: string
  ): Promise<PagedResponse<AgencyClient>> => {
    const params = new URLSearchParams();
    params.set('page', String(page));
    params.set('size', String(size));
    if (status) params.set('status', status);
    if (search) params.set('search', search);
    const response = await apiClient.get<{ data: PagedResponse<AgencyClient> }>(
      `/agency/clients?${params.toString()}`
    );
    return response.data.data;
  },

  getClient: async (id: string): Promise<AgencyClient> => {
    return api.get<AgencyClient>(`/agency/clients/${id}`);
  },

  createClient: async (data: CreateClientRequest): Promise<AgencyClient> => {
    return api.post<AgencyClient>('/agency/clients', data);
  },

  updateClient: async (id: string, data: UpdateClientRequest): Promise<AgencyClient> => {
    return api.put<AgencyClient>(`/agency/clients/${id}`, data);
  },

  deleteClient: async (id: string): Promise<void> => {
    await api.delete(`/agency/clients/${id}`);
  },

  // Impersonation
  startImpersonation: async (clientId: string): Promise<ImpersonationResponse> => {
    return api.post<ImpersonationResponse>(`/agency/clients/${clientId}/impersonate`);
  },

  exitImpersonation: async (): Promise<void> => {
    await api.post('/agency/impersonation/exit');
  },

  getImpersonationStatus: async (): Promise<ImpersonationStatus> => {
    return api.get<ImpersonationStatus>('/agency/impersonation/status');
  },

  // White-Label
  getWhiteLabelSettings: async (): Promise<WhiteLabelSettings> => {
    return api.get<WhiteLabelSettings>('/agency/white-label');
  },

  updateWhiteLabelSettings: async (data: UpdateWhiteLabelRequest): Promise<WhiteLabelSettings> => {
    return api.put<WhiteLabelSettings>('/agency/white-label', data);
  },

  verifyDomain: async (data: VerifyDomainRequest): Promise<DomainVerificationResponse> => {
    return api.post<DomainVerificationResponse>('/agency/white-label/verify-domain', data);
  },

  // Templates
  getTemplates: async (
    page = 0,
    size = 20,
    type?: string,
    search?: string
  ): Promise<PagedResponse<AgencyTemplate>> => {
    const params = new URLSearchParams();
    params.set('page', String(page));
    params.set('size', String(size));
    if (type) params.set('type', type);
    if (search) params.set('search', search);
    const response = await apiClient.get<{ data: PagedResponse<AgencyTemplate> }>(
      `/agency/templates?${params.toString()}`
    );
    return response.data.data;
  },

  getTemplate: async (id: string): Promise<AgencyTemplate> => {
    return api.get<AgencyTemplate>(`/agency/templates/${id}`);
  },

  createTemplate: async (data: CreateTemplateRequest): Promise<AgencyTemplate> => {
    return api.post<AgencyTemplate>('/agency/templates', data);
  },

  updateTemplate: async (id: string, data: CreateTemplateRequest): Promise<AgencyTemplate> => {
    return api.put<AgencyTemplate>(`/agency/templates/${id}`, data);
  },

  deleteTemplate: async (id: string): Promise<void> => {
    await api.delete(`/agency/templates/${id}`);
  },

  applyTemplate: async (
    templateId: string,
    data: ApplyTemplateRequest
  ): Promise<TemplateApplicationResult[]> => {
    return api.post<TemplateApplicationResult[]>(`/agency/templates/${templateId}/apply`, data);
  },

  // Bulk Actions
  createBulkAction: async (data: BulkActionRequest): Promise<BulkActionResponse> => {
    return api.post<BulkActionResponse>('/agency/bulk-action', data);
  },

  getBulkAction: async (id: string): Promise<BulkActionResponse> => {
    return api.get<BulkActionResponse>(`/agency/bulk-action/${id}`);
  },

  getBulkActions: async (
    page = 0,
    size = 20,
    actionType?: string
  ): Promise<PagedResponse<BulkActionResponse>> => {
    const params = new URLSearchParams();
    params.set('page', String(page));
    params.set('size', String(size));
    if (actionType) params.set('actionType', actionType);
    const response = await apiClient.get<{ data: PagedResponse<BulkActionResponse> }>(
      `/agency/bulk-action?${params.toString()}`
    );
    return response.data.data;
  },

  cancelBulkAction: async (id: string): Promise<void> => {
    await api.delete(`/agency/bulk-action/${id}`);
  },

  // Billing
  getBillingOverview: async (): Promise<BillingOverview> => {
    return api.get<BillingOverview>('/agency/billing');
  },

  getBilling: async (month: string): Promise<AgencyBilling> => {
    return api.get<AgencyBilling>(`/agency/billing/${month}`);
  },

  getBillingHistory: async (page = 0, size = 12): Promise<PagedResponse<AgencyBilling>> => {
    const response = await apiClient.get<{ data: PagedResponse<AgencyBilling> }>(
      `/agency/billing/history?page=${page}&size=${size}`
    );
    return response.data.data;
  },

  updateClientBilling: async (
    clientId: string,
    data: { monthlyFee?: number; plan?: string }
  ): Promise<AgencyClient> => {
    return api.put<AgencyClient>(`/agency/billing/clients/${clientId}`, data);
  },
};

export default agencyApi;
