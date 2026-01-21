import { api, apiClient } from './client';
import type { PagedResponse } from '@/types/api';

// ==================== Industry Types ====================

export interface IndustryVertical {
  id: string;
  code: string;
  name: string;
  description: string | null;
  icon: string | null;
  isActive: boolean;
  defaultTone: string | null;
  defaultContentLength: number | null;
  complianceRequirements: string[] | null;
  seedKeywords: string[] | null;
  organizationCount: number;
  templateCount: number;
  createdAt: string;
  updatedAt: string;
}

export interface IndustryTemplate {
  id: string;
  industryId: string;
  industryName: string;
  name: string;
  description: string | null;
  templateType: string;
  titleTemplate: string | null;
  outlineTemplate: Record<string, unknown> | null;
  contentTemplate: string | null;
  metaTitleTemplate: string | null;
  metaDescriptionTemplate: string | null;
  variables: string[] | null;
  targetKeywordPattern: string | null;
  suggestedWordCount: number | null;
  suggestedHeadings: number | null;
  usageCount: number;
  avgSeoScore: number | null;
  avgTrafficGenerated: number | null;
  isFeatured: boolean;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface IndustryKeyword {
  id: string;
  industryId: string;
  keyword: string;
  searchVolume: number | null;
  keywordDifficulty: number | null;
  cpc: number | null;
  intent: string | null;
  funnelStage: string | null;
  contentTypeSuggestion: string | null;
  seasonalTrend: Record<string, unknown> | null;
  isVerified: boolean;
  createdAt: string;
}

export interface UseTemplateRequest {
  websiteId: string;
  targetKeyword?: string;
  variableValues?: Record<string, string>;
  generateImmediately?: boolean;
}

// ==================== Content ROI Types ====================

export interface ContentRoi {
  id: string;
  articleId: string;
  articleTitle: string;
  articleSlug: string | null;
  creationCost: number | null;
  aiCost: number | null;
  timeSpentMinutes: number | null;
  estimatedHourlyRate: number | null;
  totalCost: number;
  totalPageviews: number;
  uniqueVisitors: number;
  avgTimeOnPage: number | null;
  bounceRate: number | null;
  scrollDepthAvg: number | null;
  socialShares: number;
  comments: number;
  backlinksEarned: number;
  leadsCaptured: number;
  leadsValue: number;
  customersConverted: number;
  revenueAttributed: number;
  roiPercentage: number;
  roiMultiplier: number;
  daysToFirstLead: number | null;
  daysToFirstConversion: number | null;
  trackingStartedAt: string | null;
  lastCalculatedAt: string | null;
}

export interface ContentRoiDashboard {
  summary: {
    totalInvestment: number;
    totalRevenue: number;
    overallRoi: number;
    avgRoiMultiplier: number;
    articlesTracked: number;
    leadsGenerated: number;
    conversions: number;
  };
  topPerformers: ContentRoi[];
  bottomPerformers: ContentRoi[];
  roiTrend: {
    period: string;
    investment: number;
    revenue: number;
    roi: number;
  }[];
  recentEvents: AttributionEvent[];
}

export interface AttributionEvent {
  id: string;
  contentRoiId: string;
  articleId: string;
  articleTitle: string;
  eventType: string;
  leadId: string | null;
  sessionId: string | null;
  attributionModel: string;
  attributionWeight: number;
  attributedValue: number;
  eventData: Record<string, unknown> | null;
  createdAt: string;
}

// ==================== Autopilot Types ====================

export interface AutopilotConfig {
  id: string;
  organizationId: string;
  isEnabled: boolean;
  name: string;
  targetArticlesPerMonth: number;
  contentTypes: string[];
  minWordCount: number;
  maxWordCount: number;
  tone: string;
  keywordSource: string;
  minSearchVolume: number;
  maxKeywordDifficulty: number;
  excludeKeywords: string[];
  minSeoScore: number;
  requireHumanReview: boolean;
  autoPublishThreshold: number;
  preferredPublishDays: string[];
  preferredPublishTime: string;
  timezone: string;
  notifyOnDraft: boolean;
  notifyOnPublish: boolean;
  notificationEmails: string[];
  slackWebhookUrl: string | null;
  monthlyBudgetTokens: number | null;
  monthlyBudgetDollars: number | null;
  articlesGenerated: number;
  articlesPublished: number;
  tokensUsed: number;
  articlesThisMonth: number;
  createdAt: string;
  updatedAt: string;
}

export interface UpdateAutopilotConfigRequest {
  isEnabled?: boolean;
  name?: string;
  targetArticlesPerMonth?: number;
  contentTypes?: string[];
  minWordCount?: number;
  maxWordCount?: number;
  tone?: string;
  keywordSource?: string;
  minSearchVolume?: number;
  maxKeywordDifficulty?: number;
  excludeKeywords?: string[];
  minSeoScore?: number;
  requireHumanReview?: boolean;
  autoPublishThreshold?: number;
  preferredPublishDays?: string[];
  preferredPublishTime?: string;
  timezone?: string;
  notifyOnDraft?: boolean;
  notifyOnPublish?: boolean;
  notificationEmails?: string[];
  slackWebhookUrl?: string;
  monthlyBudgetTokens?: number;
  monthlyBudgetDollars?: number;
}

export interface AutopilotRule {
  id: string;
  autopilotConfigId: string;
  name: string;
  description: string | null;
  conditionType: string;
  conditionConfig: Record<string, unknown>;
  actionType: string;
  actionConfig: Record<string, unknown>;
  priority: number;
  isEnabled: boolean;
  timesTriggered: number;
  lastTriggeredAt: string | null;
  createdAt: string;
}

export interface CreateAutopilotRuleRequest {
  name: string;
  description?: string;
  conditionType: string;
  conditionConfig: Record<string, unknown>;
  actionType: string;
  actionConfig: Record<string, unknown>;
  priority?: number;
  isEnabled?: boolean;
}

export interface AutopilotExecution {
  id: string;
  autopilotConfigId: string;
  organizationId: string;
  executionType: string;
  triggeredByRuleId: string | null;
  triggeredByRuleName: string | null;
  selectedKeyword: string | null;
  keywordSource: string | null;
  articleId: string | null;
  articleTitle: string | null;
  briefId: string | null;
  status: string;
  resultMessage: string | null;
  tokensUsed: number | null;
  executionTimeMs: number | null;
  seoScoreAchieved: number | null;
  qualityChecks: Record<string, unknown> | null;
  wasAutoPublished: boolean;
  startedAt: string | null;
  completedAt: string | null;
  createdAt: string;
}

// ==================== Content Steal Types ====================

export interface ContentStealAnalysis {
  jobId: string;
  sourceUrl: string;
  sourceTitle: string;
  wordCount: number;
  headingsCount: number;
  headings: string[];
  publishDate: string | null;
  estimatedSeoScore: number | null;
  estimatedPosition: number | null;
  estimatedTraffic: number | null;
  mainTopics: string[];
  missingTopics: string[];
  keywordsTargeted: string[];
  keywordsOpportunities: string[];
  suggestions: {
    type: string;
    title: string;
    description: string;
    impactScore: number;
  }[];
  suggestedWordCount: number;
  suggestedAdditionalSections: string[];
}

export interface ContentStealAnalyzeRequest {
  sourceUrl: string;
  targetKeyword?: string;
}

export interface ContentStealExecuteRequest {
  jobId: string;
  websiteId?: string;  // Optional - website to publish the generated content to
  improvementStrategy?: string;
  targetWordCount?: number;
  additionalSections?: string[];
  includeStatistics?: boolean;
  includeExamples?: boolean;
  updateYearReferences?: boolean;
  generateArticle?: boolean;
  generateBriefOnly?: boolean;
}

export interface ContentStealJob {
  id: string;
  organizationId: string;
  competitorId: string | null;
  competitorName: string | null;
  sourceUrl: string;
  sourceTitle: string | null;
  sourceKeyword: string | null;
  sourceWordCount: number | null;
  sourceHeadingsCount: number | null;
  sourcePublishDate: string | null;
  sourcePosition: number | null;
  sourceEstimatedTraffic: number | null;
  improvementStrategy: string | null;
  targetWordCount: number | null;
  additionalSections: string[] | null;
  includeStatistics: boolean | null;
  includeExamples: boolean | null;
  updateYearReferences: boolean | null;
  generatedArticleId: string | null;
  generatedArticleTitle: string | null;
  generatedBriefId: string | null;
  improvements: string[] | null;
  status: string;
  statusMessage: string | null;
  ourSeoScore: number | null;
  theirSeoScore: number | null;
  improvementScore: number | null;
  createdAt: string;
  completedAt: string | null;
}

// ==================== Agency Partner Types ====================

export interface AgencyPartner {
  id: string;
  companyName: string;
  contactName: string;
  email: string;
  phone: string | null;
  website: string | null;
  addressLine1: string | null;
  addressLine2: string | null;
  city: string | null;
  state: string | null;
  country: string | null;
  postalCode: string | null;
  tier: string;
  commissionType: string;
  commissionRate: number;
  whiteLabelEnabled: boolean;
  whiteLabelConfigId: string | null;
  maxClients: number;
  totalClients: number;
  totalRevenueGenerated: number;
  totalCommissionEarned: number;
  totalCommissionPaid: number;
  pendingCommission: number;
  status: string;
  approvedAt: string | null;
  approvedById: string | null;
  approvedByName: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface AgencyPartnerDashboard {
  partner: AgencyPartner;
  stats: {
    totalClients: number;
    activeClients: number;
    monthlyRecurringRevenue: number;
    pendingCommission: number;
    totalEarned: number;
    clientsAtCapacity: number;
    maxClients: number;
  };
  recentClients: AgencyPartnerClient[];
  recentCommissions: AgencyPartnerCommission[];
}

export interface AgencyPartnerClient {
  id: string;
  agencyPartnerId: string;
  organizationId: string;
  organizationName: string;
  organizationSlug: string | null;
  addedAt: string;
  addedById: string | null;
  addedByName: string | null;
  planOverride: string | null;
  monthlyRevenue: number;
  totalRevenue: number;
  commissionRateOverride: number | null;
  effectiveCommissionRate: number;
  status: string;
  churnedAt: string | null;
  churnReason: string | null;
  createdAt: string;
}

export interface CreateAgencyClientRequest {
  organizationName: string;
  planOverride?: string;
  monthlyRevenue?: number;
  commissionRateOverride?: number;
}

export interface UpdateAgencyClientRequest {
  planOverride?: string;
  monthlyRevenue?: number;
  commissionRateOverride?: number;
  status?: string;
  churnReason?: string;
}

export interface AgencyPartnerCommission {
  id: string;
  agencyPartnerId: string;
  periodStart: string;
  periodEnd: string;
  grossRevenue: number;
  commissionRate: number;
  commissionAmount: number;
  adjustments: number;
  netPayout: number;
  status: string;
  paidAt: string | null;
  paymentReference: string | null;
  paymentMethod: string | null;
  clientBreakdown: Record<string, unknown>[] | null;
  createdAt: string;
}

export interface AgencyPartnerApplicationRequest {
  companyName: string;
  contactName: string;
  email: string;
  phone?: string;
  website?: string;
  addressLine1?: string;
  addressLine2?: string;
  city?: string;
  state?: string;
  country?: string;
  postalCode?: string;
}

// ==================== White Label Types ====================

export interface WhiteLabelConfig {
  id: string;
  agencyPartnerId: string | null;
  organizationId: string | null;
  brandName: string | null;
  logoUrl: string | null;
  logoDarkUrl: string | null;
  faviconUrl: string | null;
  primaryColor: string | null;
  secondaryColor: string | null;
  accentColor: string | null;
  customDomain: string | null;
  domainVerified: boolean;
  sslProvisioned: boolean;
  domainVerification: DomainVerificationInfo | null;
  emailFromName: string | null;
  emailFromAddress: string | null;
  emailReplyTo: string | null;
  termsUrl: string | null;
  privacyUrl: string | null;
  supportEmail: string | null;
  hidePoweredBy: boolean;
  customLoginPage: boolean;
  customOnboarding: boolean;
  customCss: string | null;
  customJs: string | null;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface DomainVerificationInfo {
  recordType: string;
  recordName: string;
  recordValue: string;
  recordFound: boolean;
  instructions: string;
}

export interface UpdateWhiteLabelConfigRequest {
  brandName?: string;
  logoUrl?: string;
  logoDarkUrl?: string;
  faviconUrl?: string;
  primaryColor?: string;
  secondaryColor?: string;
  accentColor?: string;
  customDomain?: string;
  emailFromName?: string;
  emailFromAddress?: string;
  emailReplyTo?: string;
  termsUrl?: string;
  privacyUrl?: string;
  supportEmail?: string;
  hidePoweredBy?: boolean;
  customLoginPage?: boolean;
  customOnboarding?: boolean;
  customCss?: string;
  customJs?: string;
}

// ==================== Industry Benchmark Types ====================

export interface IndustryBenchmark {
  id: string | null;
  industryId: string | null;
  industryName: string;
  periodType: string;
  periodStart: string;
  periodEnd: string;
  avgArticleWordCount: number;
  avgArticlesPerMonth: number;
  avgSeoScore: number;
  avgTimeToRankDays: number;
  avgTrafficPerArticle: number;
  avgLeadsPerArticle: number;
  avgConversionRate: number;
  avgRoiMultiplier: number;
  topContentTypes: Record<string, unknown>[] | null;
  topKeywords: string[] | null;
  topWordCountRange: string | null;
  avgCompetitorContentVelocity: number;
  avgCompetitorDomainAuthority: number;
  organizationsSampled: number;
  articlesSampled: number;
  calculatedAt: string | null;
}

export interface BenchmarkComparison {
  organizationId: string;
  organizationName: string;
  industryId: string;
  industryName: string;
  metrics: {
    metricName: string;
    metricLabel: string;
    yourValue: number;
    industryAverage: number;
    percentile: number;
    trend: string;
    status: string;
  }[];
  recommendations: {
    type: string;
    title: string;
    description: string;
    priority: number;
    expectedImpact: string;
  }[];
  contentTypePerformance: {
    contentType: string;
    yourPerformance: number;
    industryAverage: number;
    articleCount: number;
  }[];
}

// ==================== Free Tools Types ====================

export interface SeoAuditRequest {
  url: string;
  email?: string;
}

export interface SeoAuditResponse {
  url: string;
  overallScore: number;
  grade: string;
  categories: {
    name: string;
    score: number;
    status: string;
    issueCount: number;
  }[];
  issues: {
    severity: string;
    category: string;
    title: string;
    description: string;
    howToFix: string;
  }[];
  recommendations: string[];
  technicalSeo: {
    hasHttps: boolean;
    hasSitemap: boolean;
    hasRobotsTxt: boolean;
    pageLoadTime: number;
    isMobileResponsive: boolean;
    brokenLinks: number;
  };
  contentAnalysis: {
    wordCount: number;
    headingCount: number;
    imageCount: number;
    imagesWithoutAlt: number;
    hasMetaDescription: boolean;
    hasMetaTitle: boolean;
    readabilityScore: number;
  };
}

export interface ContentGraderRequest {
  content: string;
  targetKeyword?: string;
  email?: string;
}

export interface ContentGraderResponse {
  overallScore: number;
  grade: string;
  wordCount: number;
  sentenceCount: number;
  paragraphCount: number;
  readability: {
    score: number;
    level: string;
    avgSentenceLength: number;
    avgWordLength: number;
    fleschKincaidGrade: number;
  };
  seo: {
    score: number;
    keywordDensity: number;
    headingCount: number;
    hasKeywordInFirstParagraph: boolean;
    hasKeywordInHeadings: boolean;
    internalLinkSuggestions: number;
  };
  engagement: {
    score: number;
    questionCount: number;
    bulletListCount: number;
    hasCallToAction: boolean;
    estimatedReadTime: number;
  };
  suggestions: {
    type: string;
    message: string;
    priority: string;
    impactScore: number;
  }[];
}

export interface HeadlineAnalyzerRequest {
  headline: string;
  email?: string;
}

export interface HeadlineAnalyzerResponse {
  headline: string;
  overallScore: number;
  grade: string;
  wordCount: number;
  characterCount: number;
  headlineType: string;
  emotion: {
    score: number;
    dominantEmotion: string;
    emotionalWordCount: number;
    emotionalWords: string[];
  };
  power: {
    score: number;
    powerWordCount: number;
    powerWords: string[];
    hasNumber: boolean;
    hasQuestion: boolean;
  };
  clarity: {
    score: number;
    isSpecific: boolean;
    hasActionWord: boolean;
    readabilityLevel: string;
  };
  suggestions: string[];
  alternativeHeadlines: string[];
}

export interface KeywordCheckerRequest {
  keyword: string;
  email?: string;
}

export interface KeywordCheckerResponse {
  keyword: string;
  difficultyScore: number;
  difficultyLevel: string;
  estimatedSearchVolume: number;
  estimatedCpc: number;
  competitionLevel: string;
  relatedKeywords: {
    keyword: string;
    estimatedVolume: number;
    difficulty: number;
    type: string;
  }[];
  contentSuggestions: string[];
  searchIntent: {
    primaryIntent: string;
    informationalScore: number;
    transactionalScore: number;
    navigationalScore: number;
    commercialScore: number;
  };
}

// ==================== API Functions ====================

export const differentiationApi = {
  // Industries
  listIndustries: async (): Promise<IndustryVertical[]> => {
    return api.get<IndustryVertical[]>('/industries');
  },

  getIndustry: async (id: string): Promise<IndustryVertical> => {
    return api.get<IndustryVertical>(`/industries/${id}`);
  },

  getIndustryByCode: async (code: string): Promise<IndustryVertical> => {
    return api.get<IndustryVertical>(`/industries/code/${code}`);
  },

  listTemplates: async (
    industryId: string,
    templateType?: string,
    search?: string
  ): Promise<IndustryTemplate[]> => {
    const params = new URLSearchParams();
    if (templateType) params.set('templateType', templateType);
    if (search) params.set('search', search);
    return api.get<IndustryTemplate[]>(`/industries/${industryId}/templates?${params.toString()}`);
  },

  getTemplate: async (industryId: string, templateId: string): Promise<IndustryTemplate> => {
    return api.get<IndustryTemplate>(`/industries/${industryId}/templates/${templateId}`);
  },

  useTemplate: async (
    industryId: string,
    templateId: string,
    data: UseTemplateRequest
  ): Promise<Record<string, unknown>> => {
    return api.post<Record<string, unknown>>(`/industries/${industryId}/templates/${templateId}/use`, data);
  },

  getIndustryKeywords: async (
    industryId: string,
    minVolume?: number,
    maxDifficulty?: number
  ): Promise<IndustryKeyword[]> => {
    const params = new URLSearchParams();
    if (minVolume) params.set('minVolume', String(minVolume));
    if (maxDifficulty) params.set('maxDifficulty', String(maxDifficulty));
    return api.get<IndustryKeyword[]>(`/industries/${industryId}/keywords?${params.toString()}`);
  },

  // Content ROI
  getRoiDashboard: async (organizationId: string): Promise<ContentRoiDashboard> => {
    return api.get<ContentRoiDashboard>(`/organizations/${organizationId}/roi/dashboard`);
  },

  getArticleRoi: async (organizationId: string, articleId: string): Promise<ContentRoi> => {
    return api.get<ContentRoi>(`/organizations/${organizationId}/roi/articles/${articleId}`);
  },

  getArticleEvents: async (
    organizationId: string,
    articleId: string,
    page = 0,
    size = 20
  ): Promise<PagedResponse<AttributionEvent>> => {
    const response = await apiClient.get<{ data: PagedResponse<AttributionEvent> }>(
      `/organizations/${organizationId}/roi/articles/${articleId}/events?page=${page}&size=${size}`
    );
    return response.data.data;
  },

  forceRecalculateRoi: async (organizationId: string): Promise<Record<string, unknown>> => {
    return api.post<Record<string, unknown>>(`/organizations/${organizationId}/roi/recalculate`);
  },

  // Autopilot
  getAutopilotConfig: async (organizationId: string): Promise<AutopilotConfig> => {
    return api.get<AutopilotConfig>(`/organizations/${organizationId}/autopilot/config`);
  },

  updateAutopilotConfig: async (
    organizationId: string,
    data: UpdateAutopilotConfigRequest
  ): Promise<AutopilotConfig> => {
    return api.put<AutopilotConfig>(`/organizations/${organizationId}/autopilot/config`, data);
  },

  getAutopilotRules: async (organizationId: string): Promise<AutopilotRule[]> => {
    return api.get<AutopilotRule[]>(`/organizations/${organizationId}/autopilot/rules`);
  },

  createAutopilotRule: async (
    organizationId: string,
    data: CreateAutopilotRuleRequest
  ): Promise<AutopilotRule> => {
    return api.post<AutopilotRule>(`/organizations/${organizationId}/autopilot/rules`, data);
  },

  deleteAutopilotRule: async (organizationId: string, ruleId: string): Promise<void> => {
    await api.delete(`/organizations/${organizationId}/autopilot/rules/${ruleId}`);
  },

  getAutopilotExecutions: async (
    organizationId: string,
    page = 0,
    size = 20
  ): Promise<PagedResponse<AutopilotExecution>> => {
    const response = await apiClient.get<{ data: PagedResponse<AutopilotExecution> }>(
      `/organizations/${organizationId}/autopilot/executions?page=${page}&size=${size}`
    );
    return response.data.data;
  },

  triggerAutopilot: async (organizationId: string): Promise<AutopilotExecution> => {
    return api.post<AutopilotExecution>(`/organizations/${organizationId}/autopilot/trigger`);
  },

  // Content Steal
  analyzeContent: async (
    organizationId: string,
    data: ContentStealAnalyzeRequest
  ): Promise<ContentStealAnalysis> => {
    return api.post<ContentStealAnalysis>(`/organizations/${organizationId}/content-steal/analyze`, data);
  },

  executeSteal: async (
    organizationId: string,
    data: ContentStealExecuteRequest
  ): Promise<ContentStealJob> => {
    return api.post<ContentStealJob>(`/organizations/${organizationId}/content-steal/execute`, data);
  },

  getContentStealJob: async (organizationId: string, jobId: string): Promise<ContentStealJob> => {
    return api.get<ContentStealJob>(`/organizations/${organizationId}/content-steal/jobs/${jobId}`);
  },

  listContentStealJobs: async (
    organizationId: string,
    page = 0,
    size = 20
  ): Promise<PagedResponse<ContentStealJob>> => {
    const response = await apiClient.get<{ data: PagedResponse<ContentStealJob> }>(
      `/organizations/${organizationId}/content-steal/jobs?page=${page}&size=${size}`
    );
    return response.data.data;
  },

  // Agency Partner
  submitAgencyApplication: async (data: AgencyPartnerApplicationRequest): Promise<AgencyPartner> => {
    return api.post<AgencyPartner>('/partner/apply', data);
  },

  getAgencyDashboard: async (): Promise<AgencyPartnerDashboard> => {
    return api.get<AgencyPartnerDashboard>('/partner/dashboard');
  },

  listAgencyClients: async (page = 0, size = 20): Promise<PagedResponse<AgencyPartnerClient>> => {
    const response = await apiClient.get<{ data: PagedResponse<AgencyPartnerClient> }>(
      `/partner/clients?page=${page}&size=${size}`
    );
    return response.data.data;
  },

  createAgencyClient: async (data: CreateAgencyClientRequest): Promise<AgencyPartnerClient> => {
    return api.post<AgencyPartnerClient>('/partner/clients', data);
  },

  updateAgencyClient: async (clientId: string, data: UpdateAgencyClientRequest): Promise<AgencyPartnerClient> => {
    return api.put<AgencyPartnerClient>(`/partner/clients/${clientId}`, data);
  },

  deleteAgencyClient: async (clientId: string): Promise<void> => {
    await api.delete(`/partner/clients/${clientId}`);
  },

  getAgencyCommissions: async (page = 0, size = 20): Promise<PagedResponse<AgencyPartnerCommission>> => {
    const response = await apiClient.get<{ data: PagedResponse<AgencyPartnerCommission> }>(
      `/partner/commissions?page=${page}&size=${size}`
    );
    return response.data.data;
  },

  // White Label
  getWhiteLabelConfig: async (): Promise<WhiteLabelConfig> => {
    return api.get<WhiteLabelConfig>('/partner/white-label');
  },

  updateWhiteLabelConfig: async (data: UpdateWhiteLabelConfigRequest): Promise<WhiteLabelConfig> => {
    return api.put<WhiteLabelConfig>('/partner/white-label', data);
  },

  verifyDomain: async (domain: string): Promise<DomainVerificationInfo> => {
    return api.post<DomainVerificationInfo>(`/partner/white-label/verify-domain?domain=${encodeURIComponent(domain)}`);
  },

  // Industry Benchmarks
  getBenchmarks: async (organizationId: string): Promise<IndustryBenchmark> => {
    return api.get<IndustryBenchmark>(`/organizations/${organizationId}/benchmarks`);
  },

  getBenchmarkComparison: async (organizationId: string): Promise<BenchmarkComparison> => {
    return api.get<BenchmarkComparison>(`/organizations/${organizationId}/benchmarks/comparison`);
  },

  // Free Tools (public endpoints)
  runSeoAudit: async (data: SeoAuditRequest): Promise<SeoAuditResponse> => {
    return api.post<SeoAuditResponse>('/tools/seo-audit', data);
  },

  gradeContent: async (data: ContentGraderRequest): Promise<ContentGraderResponse> => {
    return api.post<ContentGraderResponse>('/tools/content-grader', data);
  },

  analyzeHeadline: async (data: HeadlineAnalyzerRequest): Promise<HeadlineAnalyzerResponse> => {
    return api.post<HeadlineAnalyzerResponse>('/tools/headline-analyzer', data);
  },

  checkKeyword: async (data: KeywordCheckerRequest): Promise<KeywordCheckerResponse> => {
    return api.post<KeywordCheckerResponse>('/tools/keyword-checker', data);
  },
};

export default differentiationApi;
