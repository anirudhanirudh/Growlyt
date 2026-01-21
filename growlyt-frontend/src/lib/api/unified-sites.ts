/**
 * Unified Sites API Client
 *
 * API client for the unified sites experience that combines both
 * Growlyt-hosted websites and external websites.
 */
import api from './client';
import type {
  UnifiedSite,
  SiteSelectorData,
  ExternalSite,
  CreateExternalSiteRequest,
  CmsConnection,
  CmsDetectionResponse,
  ConnectWordPressCmsRequest,
  ConnectOAuthCmsRequest,
  OAuthInitiateResponse,
  CmsConnectionStatusResponse,
  CmsVerificationResponse,
  ExternalSeoAudit,
  ExternalSeoIssue,
  ExtendedSocialAccount,
  InfluencerProfile,
  HashtagResearch,
  TrendingTopic,
  ContentIdea,
  EmbedForm,
  EmbedFormField,
  EmbedFormStyling,
  EmbedFormSettings,
  EmbedCodeResponse,
  ExternalLead,
  HostingType,
} from '@/types/unified-sites';
import type { PagedResponse } from '@/types/api';

// ============================================
// API Endpoints
// ============================================

export const UNIFIED_SITES_ENDPOINTS = {
  // Unified Sites (BE-356)
  SITES: {
    BASE: (orgId: string) => `/organizations/${orgId}/sites`,
    BY_ID: (orgId: string, siteId: string) => `/organizations/${orgId}/sites/${siteId}`,
    SELECTOR: (orgId: string) => `/organizations/${orgId}/sites/selector`,
    SUMMARY: (orgId: string) => `/organizations/${orgId}/sites/summary`,
  },

  // External Sites (BE-341)
  EXTERNAL_SITES: {
    BASE: (orgId: string) => `/organizations/${orgId}/external-sites`,
    BY_ID: (orgId: string, siteId: string) => `/organizations/${orgId}/external-sites/${siteId}`,
    DETECT_CMS: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/detect-cms`,
  },

  // CMS Connection (BE-342, BE-343)
  CMS_CONNECTION: {
    BY_SITE: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/cms-connection`,
    CONNECT_APP_PASSWORD: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/cms-connection/connect/application-password`,
    CONNECT_API_KEY: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/cms-connection/connect/api-key`,
    DISCONNECT: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/cms-connection/disconnect`,
    VERIFY: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/cms-connection/verify`,
    OAUTH_INITIATE: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/cms-connection/oauth/initiate`,
    OAUTH_CALLBACK: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/cms-connection/oauth/callback`,
  },

  // External SEO Audit (BE-344)
  EXTERNAL_SEO: {
    AUDITS: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/seo/audits`,
    AUDIT_BY_ID: (orgId: string, siteId: string, auditId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/seo/audits/${auditId}`,
    LATEST_AUDIT: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/seo/audits/latest`,
    START_AUDIT: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/seo/audits/start`,
    CANCEL_AUDIT: (orgId: string, siteId: string, auditId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/seo/audits/${auditId}/cancel`,
    ISSUES: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/seo/issues`,
    ISSUE_BY_ID: (orgId: string, siteId: string, issueId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/seo/issues/${issueId}`,
    HEALTH_HISTORY: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/seo/health-history`,
  },

  // Extended Social (BE-345)
  EXTENDED_SOCIAL: {
    ACCOUNTS: (orgId: string) => `/organizations/${orgId}/social/extended/accounts`,
    ACCOUNT_BY_ID: (orgId: string, accountId: string) =>
      `/organizations/${orgId}/social/extended/accounts/${accountId}`,
    CONNECT: (orgId: string, platform: string) =>
      `/organizations/${orgId}/social/extended/${platform}/connect`,
    DISCONNECT: (orgId: string, accountId: string) =>
      `/organizations/${orgId}/social/extended/accounts/${accountId}/disconnect`,
    OAUTH_CALLBACK: (orgId: string, platform: string) =>
      `/organizations/${orgId}/social/extended/${platform}/callback`,
    VERIFY: (orgId: string, accountId: string) =>
      `/organizations/${orgId}/social/extended/accounts/${accountId}/verify`,
  },

  // Influencer Toolkit (BE-346)
  INFLUENCER: {
    PROFILE: (orgId: string) => `/organizations/${orgId}/influencer/profile`,
    HASHTAGS: (orgId: string) => `/organizations/${orgId}/influencer/hashtags`,
    TRENDING: (orgId: string) => `/organizations/${orgId}/influencer/trending`,
    IDEAS: (orgId: string) => `/organizations/${orgId}/influencer/ideas`,
    IDEAS_GENERATE: (orgId: string) => `/organizations/${orgId}/influencer/ideas/generate`,
    ANALYTICS: (orgId: string) => `/organizations/${orgId}/influencer/analytics`,
    GROWTH_RECOMMENDATIONS: (orgId: string) =>
      `/organizations/${orgId}/influencer/recommendations`,
  },

  // Embed Forms (BE-347)
  EMBED_FORMS: {
    BASE: (orgId: string) => `/organizations/${orgId}/embed-forms`,
    BY_ID: (orgId: string, formId: string) => `/organizations/${orgId}/embed-forms/${formId}`,
    EMBED_CODE: (orgId: string, formId: string) =>
      `/organizations/${orgId}/embed-forms/${formId}/embed-code`,
    SUBMISSIONS: (orgId: string, formId: string) =>
      `/organizations/${orgId}/embed-forms/${formId}/submissions`,
  },

  // External Leads
  EXTERNAL_LEADS: {
    BASE: (orgId: string, siteId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/leads`,
    BY_ID: (orgId: string, siteId: string, leadId: string) =>
      `/organizations/${orgId}/external-sites/${siteId}/leads/${leadId}`,
  },
};

// ============================================
// Unified Sites API (BE-356)
// ============================================

export const unifiedSitesApi = {
  /**
   * Get all sites (both Growlyt and External)
   */
  list: (
    orgId: string,
    params?: {
      hostingType?: HostingType | 'ALL';
      search?: string;
      page?: number;
      size?: number;
    }
  ) =>
    api.get<PagedResponse<UnifiedSite>>(UNIFIED_SITES_ENDPOINTS.SITES.BASE(orgId), { params }),

  /**
   * Get a single site by ID (works for both types)
   */
  get: (orgId: string, siteId: string) =>
    api.get<UnifiedSite>(UNIFIED_SITES_ENDPOINTS.SITES.BY_ID(orgId, siteId)),

  /**
   * Get site selector dropdown data
   */
  getSelectorData: (orgId: string) =>
    api.get<SiteSelectorData>(UNIFIED_SITES_ENDPOINTS.SITES.SELECTOR(orgId)),

  /**
   * Get site counts by type
   */
  getSummary: (orgId: string) =>
    api.get<{
      totalSites: number;
      growlytSites: number;
      externalSites: number;
      activeSites: number;
      needsAttention: number;
      avgSeoScore: number;
      totalIssues: number;
      totalCriticalIssues: number;
    }>(UNIFIED_SITES_ENDPOINTS.SITES.SUMMARY(orgId)),
};

// ============================================
// External Sites API (BE-341)
// ============================================

export const externalSitesApi = {
  /**
   * List external sites
   */
  list: (orgId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<ExternalSite>>(UNIFIED_SITES_ENDPOINTS.EXTERNAL_SITES.BASE(orgId), {
      params,
    }),

  /**
   * Get external site by ID
   */
  get: (orgId: string, siteId: string) =>
    api.get<ExternalSite>(UNIFIED_SITES_ENDPOINTS.EXTERNAL_SITES.BY_ID(orgId, siteId)),

  /**
   * Create external site
   */
  create: (orgId: string, data: CreateExternalSiteRequest) =>
    api.post<ExternalSite>(UNIFIED_SITES_ENDPOINTS.EXTERNAL_SITES.BASE(orgId), data),

  /**
   * Update external site
   */
  update: (orgId: string, siteId: string, data: Partial<CreateExternalSiteRequest>) =>
    api.put<ExternalSite>(UNIFIED_SITES_ENDPOINTS.EXTERNAL_SITES.BY_ID(orgId, siteId), data),

  /**
   * Delete external site
   */
  delete: (orgId: string, siteId: string) =>
    api.delete<void>(UNIFIED_SITES_ENDPOINTS.EXTERNAL_SITES.BY_ID(orgId, siteId)),

  /**
   * Detect CMS for external site
   */
  detectCms: (orgId: string, siteId: string) =>
    api.post<CmsDetectionResponse>(
      UNIFIED_SITES_ENDPOINTS.EXTERNAL_SITES.DETECT_CMS(orgId, siteId)
    ),
};

// ============================================
// CMS Connection API (BE-342, BE-343)
// ============================================

export const cmsConnectionApi = {
  /**
   * Get CMS connection for site
   */
  get: (orgId: string, siteId: string) =>
    api.get<CmsConnectionStatusResponse>(
      UNIFIED_SITES_ENDPOINTS.CMS_CONNECTION.BY_SITE(orgId, siteId)
    ),

  /**
   * Connect CMS with Application Password (WordPress)
   */
  connectWithCredentials: (orgId: string, siteId: string, data: ConnectWordPressCmsRequest) =>
    api.post<CmsConnection>(
      UNIFIED_SITES_ENDPOINTS.CMS_CONNECTION.CONNECT_APP_PASSWORD(orgId, siteId),
      data
    ),

  /**
   * Connect CMS with API Key (Ghost, Shopify, etc.)
   */
  connectWithApiKey: (
    orgId: string,
    siteId: string,
    data: { cmsType: string; apiKey: string; apiEndpoint?: string }
  ) =>
    api.post<CmsConnection>(
      UNIFIED_SITES_ENDPOINTS.CMS_CONNECTION.CONNECT_API_KEY(orgId, siteId),
      data
    ),

  /**
   * Initiate OAuth connection
   */
  initiateOAuth: (orgId: string, siteId: string, data: ConnectOAuthCmsRequest) =>
    api.post<OAuthInitiateResponse>(
      UNIFIED_SITES_ENDPOINTS.CMS_CONNECTION.OAUTH_INITIATE(orgId, siteId),
      data
    ),

  /**
   * Complete OAuth callback
   */
  completeOAuth: (orgId: string, siteId: string, params: { code: string; state: string }) =>
    api.post<CmsConnection>(
      UNIFIED_SITES_ENDPOINTS.CMS_CONNECTION.OAUTH_CALLBACK(orgId, siteId),
      params
    ),

  /**
   * Disconnect CMS
   */
  disconnect: (orgId: string, siteId: string) =>
    api.post<void>(UNIFIED_SITES_ENDPOINTS.CMS_CONNECTION.DISCONNECT(orgId, siteId)),

  /**
   * Verify CMS connection
   */
  verify: (orgId: string, siteId: string) =>
    api.post<CmsVerificationResponse>(
      UNIFIED_SITES_ENDPOINTS.CMS_CONNECTION.VERIFY(orgId, siteId)
    ),
};

// ============================================
// External SEO API (BE-344)
// ============================================

export const externalSeoApi = {
  /**
   * List SEO audits for external site
   */
  listAudits: (orgId: string, siteId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<ExternalSeoAudit>>(
      UNIFIED_SITES_ENDPOINTS.EXTERNAL_SEO.AUDITS(orgId, siteId),
      { params }
    ),

  /**
   * Get audit by ID
   */
  getAudit: (orgId: string, siteId: string, auditId: string) =>
    api.get<ExternalSeoAudit>(
      UNIFIED_SITES_ENDPOINTS.EXTERNAL_SEO.AUDIT_BY_ID(orgId, siteId, auditId)
    ),

  /**
   * Get latest audit
   */
  getLatestAudit: (orgId: string, siteId: string) =>
    api.get<ExternalSeoAudit>(UNIFIED_SITES_ENDPOINTS.EXTERNAL_SEO.LATEST_AUDIT(orgId, siteId)),

  /**
   * Start new audit
   */
  startAudit: (
    orgId: string,
    siteId: string,
    options?: { auditType?: 'FULL' | 'QUICK'; maxPages?: number }
  ) => {
    const payload: Record<string, unknown> = {
      externalSiteId: siteId,
      auditType: options?.auditType || 'FULL',
    };
    if (options?.maxPages) {
      payload.options = { maxPages: options.maxPages };
    }
    return api.post<ExternalSeoAudit>(
      UNIFIED_SITES_ENDPOINTS.EXTERNAL_SEO.START_AUDIT(orgId, siteId),
      payload
    );
  },

  /**
   * Cancel an in-progress audit
   */
  cancelAudit: (orgId: string, siteId: string, auditId: string) =>
    api.post<ExternalSeoAudit>(
      UNIFIED_SITES_ENDPOINTS.EXTERNAL_SEO.CANCEL_AUDIT(orgId, siteId, auditId)
    ),

  /**
   * List SEO issues
   */
  listIssues: (
    orgId: string,
    siteId: string,
    params?: { severity?: string; status?: string; page?: number; size?: number }
  ) =>
    api.get<PagedResponse<ExternalSeoIssue>>(
      UNIFIED_SITES_ENDPOINTS.EXTERNAL_SEO.ISSUES(orgId, siteId),
      { params }
    ),

  /**
   * Update issue status
   */
  updateIssue: (
    orgId: string,
    siteId: string,
    issueId: string,
    data: { status: string; notes?: string }
  ) =>
    api.patch<ExternalSeoIssue>(
      UNIFIED_SITES_ENDPOINTS.EXTERNAL_SEO.ISSUE_BY_ID(orgId, siteId, issueId),
      data
    ),

  /**
   * Get health score history
   */
  getHealthHistory: (orgId: string, siteId: string, params?: { days?: number }) =>
    api.get<{ date: string; score: number }[]>(
      UNIFIED_SITES_ENDPOINTS.EXTERNAL_SEO.HEALTH_HISTORY(orgId, siteId),
      { params }
    ),
};

// ============================================
// Extended Social API (BE-345)
// ============================================

export const extendedSocialApi = {
  /**
   * List extended social accounts
   */
  listAccounts: (orgId: string) =>
    api.get<ExtendedSocialAccount[]>(UNIFIED_SITES_ENDPOINTS.EXTENDED_SOCIAL.ACCOUNTS(orgId)),

  /**
   * Get account by ID
   */
  getAccount: (orgId: string, accountId: string) =>
    api.get<ExtendedSocialAccount>(
      UNIFIED_SITES_ENDPOINTS.EXTENDED_SOCIAL.ACCOUNT_BY_ID(orgId, accountId)
    ),

  /**
   * Initiate OAuth connection
   */
  connect: (orgId: string, platform: 'youtube' | 'tiktok' | 'pinterest' | 'threads') =>
    api.post<{ authorizationUrl: string; state: string }>(
      UNIFIED_SITES_ENDPOINTS.EXTENDED_SOCIAL.CONNECT(orgId, platform)
    ),

  /**
   * Complete OAuth callback
   */
  completeOAuth: (
    orgId: string,
    platform: string,
    params: { code: string; state: string }
  ) =>
    api.post<ExtendedSocialAccount>(
      UNIFIED_SITES_ENDPOINTS.EXTENDED_SOCIAL.OAUTH_CALLBACK(orgId, platform),
      params
    ),

  /**
   * Disconnect account
   */
  disconnect: (orgId: string, accountId: string) =>
    api.post<void>(UNIFIED_SITES_ENDPOINTS.EXTENDED_SOCIAL.DISCONNECT(orgId, accountId)),

  /**
   * Verify account
   */
  verify: (orgId: string, accountId: string) =>
    api.post<ExtendedSocialAccount>(
      UNIFIED_SITES_ENDPOINTS.EXTENDED_SOCIAL.VERIFY(orgId, accountId)
    ),
};

// ============================================
// Influencer Toolkit API (BE-346)
// ============================================

export const influencerApi = {
  /**
   * Get or create influencer profile
   */
  getProfile: (orgId: string) =>
    api.get<InfluencerProfile>(UNIFIED_SITES_ENDPOINTS.INFLUENCER.PROFILE(orgId)),

  /**
   * Update influencer profile
   */
  updateProfile: (orgId: string, data: Partial<InfluencerProfile>) =>
    api.put<InfluencerProfile>(UNIFIED_SITES_ENDPOINTS.INFLUENCER.PROFILE(orgId), data),

  /**
   * Research hashtags
   */
  researchHashtags: (orgId: string, params: { hashtags: string[]; platform: string }) =>
    api.post<HashtagResearch[]>(UNIFIED_SITES_ENDPOINTS.INFLUENCER.HASHTAGS(orgId), params),

  /**
   * Get saved hashtags
   */
  getSavedHashtags: (orgId: string, params?: { platform?: string }) =>
    api.get<HashtagResearch[]>(UNIFIED_SITES_ENDPOINTS.INFLUENCER.HASHTAGS(orgId), { params }),

  /**
   * Get trending topics
   */
  getTrendingTopics: (
    orgId: string,
    params?: { platform?: string; region?: string; niche?: string }
  ) =>
    api.get<TrendingTopic[]>(UNIFIED_SITES_ENDPOINTS.INFLUENCER.TRENDING(orgId), { params }),

  /**
   * Get content ideas
   */
  getContentIdeas: (orgId: string, params?: { status?: string; page?: number; size?: number }) =>
    api.get<PagedResponse<ContentIdea>>(UNIFIED_SITES_ENDPOINTS.INFLUENCER.IDEAS(orgId), {
      params,
    }),

  /**
   * Generate content ideas
   */
  generateIdeas: (
    orgId: string,
    params?: { count?: number; basedOnTrending?: boolean; platform?: string }
  ) =>
    api.post<ContentIdea[]>(UNIFIED_SITES_ENDPOINTS.INFLUENCER.IDEAS_GENERATE(orgId), params),

  /**
   * Save/update content idea
   */
  updateIdea: (orgId: string, ideaId: string, data: Partial<ContentIdea>) =>
    api.patch<ContentIdea>(`${UNIFIED_SITES_ENDPOINTS.INFLUENCER.IDEAS(orgId)}/${ideaId}`, data),

  /**
   * Get growth analytics
   */
  getAnalytics: (orgId: string, params?: { platform?: string; period?: string }) =>
    api.get<Record<string, unknown>>(UNIFIED_SITES_ENDPOINTS.INFLUENCER.ANALYTICS(orgId), {
      params,
    }),

  /**
   * Get growth recommendations
   */
  getRecommendations: (orgId: string) =>
    api.get<{ recommendations: string[]; priority: string }[]>(
      UNIFIED_SITES_ENDPOINTS.INFLUENCER.GROWTH_RECOMMENDATIONS(orgId)
    ),
};

// ============================================
// Embed Forms API (BE-347)
// ============================================

export interface CreateEmbedFormRequest {
  name: string;
  formType: 'LEAD_CAPTURE' | 'NEWSLETTER' | 'CONTACT' | 'SURVEY';
  externalSiteId?: string;
  fields: EmbedFormField[];
  styling?: Partial<EmbedFormStyling>;
  settings?: Partial<EmbedFormSettings>;
  allowedDomains?: string[];
  webhookUrl?: string;
  emailNotification?: boolean;
  notificationEmails?: string[];
}

export const embedFormsApi = {
  /**
   * List embed forms
   */
  list: (orgId: string, params?: { externalSiteId?: string; page?: number; size?: number }) =>
    api.get<PagedResponse<EmbedForm>>(UNIFIED_SITES_ENDPOINTS.EMBED_FORMS.BASE(orgId), {
      params,
    }),

  /**
   * Get form by ID
   */
  get: (orgId: string, formId: string) =>
    api.get<EmbedForm>(UNIFIED_SITES_ENDPOINTS.EMBED_FORMS.BY_ID(orgId, formId)),

  /**
   * Create embed form
   */
  create: (orgId: string, data: CreateEmbedFormRequest) =>
    api.post<EmbedForm>(UNIFIED_SITES_ENDPOINTS.EMBED_FORMS.BASE(orgId), data),

  /**
   * Update embed form
   */
  update: (orgId: string, formId: string, data: Partial<CreateEmbedFormRequest>) =>
    api.put<EmbedForm>(UNIFIED_SITES_ENDPOINTS.EMBED_FORMS.BY_ID(orgId, formId), data),

  /**
   * Delete embed form
   */
  delete: (orgId: string, formId: string) =>
    api.delete<void>(UNIFIED_SITES_ENDPOINTS.EMBED_FORMS.BY_ID(orgId, formId)),

  /**
   * Get embed code
   */
  getEmbedCode: (orgId: string, formId: string) =>
    api.get<EmbedCodeResponse>(UNIFIED_SITES_ENDPOINTS.EMBED_FORMS.EMBED_CODE(orgId, formId)),

  /**
   * List form submissions
   */
  getSubmissions: (
    orgId: string,
    formId: string,
    params?: { page?: number; size?: number }
  ) =>
    api.get<PagedResponse<ExternalLead>>(
      UNIFIED_SITES_ENDPOINTS.EMBED_FORMS.SUBMISSIONS(orgId, formId),
      { params }
    ),
};

// ============================================
// External Leads API
// ============================================

export const externalLeadsApi = {
  /**
   * List leads for external site
   */
  list: (
    orgId: string,
    siteId: string,
    params?: { status?: string; page?: number; size?: number }
  ) =>
    api.get<PagedResponse<ExternalLead>>(
      UNIFIED_SITES_ENDPOINTS.EXTERNAL_LEADS.BASE(orgId, siteId),
      { params }
    ),

  /**
   * Get lead by ID
   */
  get: (orgId: string, siteId: string, leadId: string) =>
    api.get<ExternalLead>(
      UNIFIED_SITES_ENDPOINTS.EXTERNAL_LEADS.BY_ID(orgId, siteId, leadId)
    ),

  /**
   * Update lead
   */
  update: (orgId: string, siteId: string, leadId: string, data: Partial<ExternalLead>) =>
    api.patch<ExternalLead>(
      UNIFIED_SITES_ENDPOINTS.EXTERNAL_LEADS.BY_ID(orgId, siteId, leadId),
      data
    ),
};

export default {
  unifiedSites: unifiedSitesApi,
  externalSites: externalSitesApi,
  cmsConnection: cmsConnectionApi,
  externalSeo: externalSeoApi,
  extendedSocial: extendedSocialApi,
  influencer: influencerApi,
  embedForms: embedFormsApi,
  externalLeads: externalLeadsApi,
};
