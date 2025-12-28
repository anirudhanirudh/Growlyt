/**
 * CRO Engine API client - MOD-09
 * API functions for A/B testing, heatmaps, sessions, personalization, and form analytics
 */
import api from './client';
import type { PagedResponse } from '@/types/api';
import type {
  Experiment,
  CreateExperimentRequest,
  UpdateExperimentRequest,
  ExperimentResult,
  ExperimentStatus,
  TrackExperimentEventRequest,
  VariantAssignmentResponse,
  HeatmapResponse,
  HeatmapType,
  DeviceType,
  TrackHeatmapEventRequest,
  SessionRecordingResponse,
  SessionRecordingFilters,
  SessionEvent,
  PersonalizationRule,
  PersonalizationSegment,
  CreatePersonalizationRuleRequest,
  FormAnalyticsResponse,
  TrackFormEventRequest,
  CroRecommendationResponse,
  RecommendationStatus,
  RecommendationStats,
  CroDashboard,
} from '@/types/cro';

// ============================================
// API Endpoints
// ============================================

const CRO_ENDPOINTS = {
  // Experiments
  EXPERIMENTS: (orgId: string) => `/organizations/${orgId}/cro/experiments`,
  EXPERIMENT: (orgId: string, experimentId: string) => `/organizations/${orgId}/cro/experiments/${experimentId}`,
  EXPERIMENT_START: (orgId: string, experimentId: string) => `/organizations/${orgId}/cro/experiments/${experimentId}/start`,
  EXPERIMENT_STOP: (orgId: string, experimentId: string) => `/organizations/${orgId}/cro/experiments/${experimentId}/stop`,
  EXPERIMENT_PAUSE: (orgId: string, experimentId: string) => `/organizations/${orgId}/cro/experiments/${experimentId}/pause`,
  EXPERIMENT_RESUME: (orgId: string, experimentId: string) => `/organizations/${orgId}/cro/experiments/${experimentId}/resume`,
  EXPERIMENT_WINNER: (orgId: string, experimentId: string, variantId: string) => `/organizations/${orgId}/cro/experiments/${experimentId}/winner/${variantId}`,
  EXPERIMENT_RESULTS: (orgId: string, experimentId: string) => `/organizations/${orgId}/cro/experiments/${experimentId}/results`,
  EXPERIMENT_VARIANTS: (orgId: string, experimentId: string) => `/organizations/${orgId}/cro/experiments/${experimentId}/variants`,
  EXPERIMENT_VARIANT: (orgId: string, experimentId: string, variantId: string) => `/organizations/${orgId}/cro/experiments/${experimentId}/variants/${variantId}`,

  // Experiment Events (Tracking)
  TRACK_EVENT: (orgId: string) => `/organizations/${orgId}/cro/track/event`,
  TRACK_EVENTS_BATCH: (orgId: string) => `/organizations/${orgId}/cro/track/events`,
  GET_ASSIGNMENT: (orgId: string, websiteId: string) => `/organizations/${orgId}/cro/websites/${websiteId}/assignment`,

  // Heatmaps
  HEATMAPS: (orgId: string, websiteId: string) => `/organizations/${orgId}/cro/websites/${websiteId}/heatmaps`,
  HEATMAP_TRACK: (orgId: string) => `/organizations/${orgId}/cro/track/heatmap`,
  HEATMAP_TRACK_BATCH: (orgId: string) => `/organizations/${orgId}/cro/track/heatmaps`,
  HEATMAP_PAGES: (orgId: string, websiteId: string) => `/organizations/${orgId}/cro/websites/${websiteId}/heatmaps/pages`,

  // Session Recordings
  SESSIONS: (orgId: string, websiteId: string) => `/organizations/${orgId}/cro/websites/${websiteId}/sessions`,
  SESSION: (orgId: string, sessionId: string) => `/organizations/${orgId}/cro/sessions/${sessionId}`,
  SESSION_EVENTS: (orgId: string, sessionId: string) => `/organizations/${orgId}/cro/sessions/${sessionId}/events`,
  SESSION_STAR: (orgId: string, sessionId: string) => `/organizations/${orgId}/cro/sessions/${sessionId}/star`,
  SESSION_TAGS: (orgId: string, sessionId: string) => `/organizations/${orgId}/cro/sessions/${sessionId}/tags`,

  // Personalization
  PERSONALIZATION_RULES: (orgId: string) => `/organizations/${orgId}/cro/personalization/rules`,
  PERSONALIZATION_RULE: (orgId: string, ruleId: string) => `/organizations/${orgId}/cro/personalization/rules/${ruleId}`,
  PERSONALIZATION_RULE_TOGGLE: (orgId: string, ruleId: string) => `/organizations/${orgId}/cro/personalization/rules/${ruleId}/toggle`,
  PERSONALIZATION_REORDER: (orgId: string) => `/organizations/${orgId}/cro/personalization/rules/reorder`,
  PERSONALIZATION_EVALUATE: (orgId: string, websiteId: string) => `/organizations/${orgId}/cro/websites/${websiteId}/personalization/evaluate`,
  PERSONALIZATION_SEGMENTS: (orgId: string) => `/organizations/${orgId}/cro/personalization/segments`,

  // Form Analytics
  FORMS: (orgId: string, websiteId: string) => `/organizations/${orgId}/cro/websites/${websiteId}/forms`,
  FORM_ANALYTICS: (orgId: string, websiteId: string, formId: string) => `/organizations/${orgId}/cro/websites/${websiteId}/forms/${formId}`,
  FORM_TRACK: (orgId: string) => `/organizations/${orgId}/cro/track/form`,
  FORM_TRACK_BATCH: (orgId: string) => `/organizations/${orgId}/cro/track/forms`,
  AVAILABLE_FORMS: (orgId: string, websiteId: string) => `/organizations/${orgId}/cro/websites/${websiteId}/forms/list`,

  // Recommendations
  RECOMMENDATIONS: (orgId: string, websiteId: string) => `/organizations/${orgId}/cro/websites/${websiteId}/recommendations`,
  RECOMMENDATION: (orgId: string, recommendationId: string) => `/organizations/${orgId}/cro/recommendations/${recommendationId}`,
  RECOMMENDATION_TEST: (orgId: string, recommendationId: string) => `/organizations/${orgId}/cro/recommendations/${recommendationId}/test`,
  RECOMMENDATION_IMPLEMENT: (orgId: string, recommendationId: string) => `/organizations/${orgId}/cro/recommendations/${recommendationId}/implement`,
  RECOMMENDATION_DISMISS: (orgId: string, recommendationId: string) => `/organizations/${orgId}/cro/recommendations/${recommendationId}/dismiss`,
  RECOMMENDATIONS_GENERATE: (orgId: string, websiteId: string) => `/organizations/${orgId}/cro/websites/${websiteId}/recommendations/generate`,
  RECOMMENDATIONS_STATS: (orgId: string, websiteId: string) => `/organizations/${orgId}/cro/websites/${websiteId}/recommendations/stats`,

  // Dashboard
  DASHBOARD: (orgId: string, websiteId: string) => `/organizations/${orgId}/cro/websites/${websiteId}/dashboard`,
};

// ============================================
// Experiment API
// ============================================

export const experimentApi = {
  // List experiments
  list: (
    orgId: string,
    params?: {
      websiteId?: string;
      status?: ExperimentStatus;
      page?: number;
      size?: number;
    }
  ) =>
    api.get<PagedResponse<Experiment>>(CRO_ENDPOINTS.EXPERIMENTS(orgId), { params }),

  // Get single experiment
  get: (orgId: string, experimentId: string) =>
    api.get<Experiment>(CRO_ENDPOINTS.EXPERIMENT(orgId, experimentId)),

  // Create experiment
  create: (orgId: string, data: CreateExperimentRequest) =>
    api.post<Experiment>(CRO_ENDPOINTS.EXPERIMENTS(orgId), data),

  // Update experiment
  update: (orgId: string, experimentId: string, data: UpdateExperimentRequest) =>
    api.put<Experiment>(CRO_ENDPOINTS.EXPERIMENT(orgId, experimentId), data),

  // Delete experiment
  delete: (orgId: string, experimentId: string) =>
    api.delete<void>(CRO_ENDPOINTS.EXPERIMENT(orgId, experimentId)),

  // Start experiment
  start: (orgId: string, experimentId: string) =>
    api.post<Experiment>(CRO_ENDPOINTS.EXPERIMENT_START(orgId, experimentId)),

  // Stop experiment
  stop: (orgId: string, experimentId: string) =>
    api.post<Experiment>(CRO_ENDPOINTS.EXPERIMENT_STOP(orgId, experimentId)),

  // Pause experiment
  pause: (orgId: string, experimentId: string) =>
    api.post<Experiment>(CRO_ENDPOINTS.EXPERIMENT_PAUSE(orgId, experimentId)),

  // Resume experiment
  resume: (orgId: string, experimentId: string) =>
    api.post<Experiment>(CRO_ENDPOINTS.EXPERIMENT_RESUME(orgId, experimentId)),

  // Declare winner
  declareWinner: (orgId: string, experimentId: string, variantId: string) =>
    api.post<Experiment>(CRO_ENDPOINTS.EXPERIMENT_WINNER(orgId, experimentId, variantId)),

  // Get results
  getResults: (orgId: string, experimentId: string) =>
    api.get<ExperimentResult[]>(CRO_ENDPOINTS.EXPERIMENT_RESULTS(orgId, experimentId)),

  // Add variant
  addVariant: (orgId: string, experimentId: string, data: { name: string; trafficAllocation: number; changes?: unknown }) =>
    api.post<Experiment>(CRO_ENDPOINTS.EXPERIMENT_VARIANTS(orgId, experimentId), data),

  // Update variant
  updateVariant: (orgId: string, experimentId: string, variantId: string, data: { name?: string; trafficAllocation?: number; changes?: unknown }) =>
    api.put<Experiment>(CRO_ENDPOINTS.EXPERIMENT_VARIANT(orgId, experimentId, variantId), data),

  // Delete variant
  deleteVariant: (orgId: string, experimentId: string, variantId: string) =>
    api.delete<void>(CRO_ENDPOINTS.EXPERIMENT_VARIANT(orgId, experimentId, variantId)),
};

// ============================================
// Experiment Event API
// ============================================

export const experimentEventApi = {
  // Track single event
  track: (orgId: string, data: TrackExperimentEventRequest) =>
    api.post<void>(CRO_ENDPOINTS.TRACK_EVENT(orgId), data),

  // Track batch events
  trackBatch: (orgId: string, events: TrackExperimentEventRequest[]) =>
    api.post<void>(CRO_ENDPOINTS.TRACK_EVENTS_BATCH(orgId), events),

  // Get variant assignment for a visitor on a website
  getAssignment: (
    orgId: string,
    websiteId: string,
    visitorId: string
  ) =>
    api.get<VariantAssignmentResponse[]>(CRO_ENDPOINTS.GET_ASSIGNMENT(orgId, websiteId), {
      params: { visitorId }
    }),
};

// ============================================
// Heatmap API
// ============================================

export const heatmapApi = {
  // Get heatmap data
  get: (
    orgId: string,
    websiteId: string,
    params: {
      pageUrl: string;
      heatmapType: HeatmapType;
      deviceType?: DeviceType;
      startDate: string;
      endDate: string;
    }
  ) =>
    api.get<HeatmapResponse>(CRO_ENDPOINTS.HEATMAPS(orgId, websiteId), { params }),

  // Track heatmap event
  track: (orgId: string, data: TrackHeatmapEventRequest) =>
    api.post<void>(CRO_ENDPOINTS.HEATMAP_TRACK(orgId), data),

  // Track batch events
  trackBatch: (orgId: string, events: TrackHeatmapEventRequest[]) =>
    api.post<void>(CRO_ENDPOINTS.HEATMAP_TRACK_BATCH(orgId), events),

  // Get available pages with heatmap data
  getPages: (orgId: string, websiteId: string) =>
    api.get<string[]>(CRO_ENDPOINTS.HEATMAP_PAGES(orgId, websiteId)),
};

// ============================================
// Session Recording API
// ============================================

export const sessionRecordingApi = {
  // List recordings
  list: (
    orgId: string,
    websiteId: string,
    params?: SessionRecordingFilters & { page?: number; size?: number }
  ) =>
    api.get<PagedResponse<SessionRecordingResponse>>(
      CRO_ENDPOINTS.SESSIONS(orgId, websiteId),
      { params }
    ),

  // Get single recording
  get: (orgId: string, sessionId: string) =>
    api.get<SessionRecordingResponse>(CRO_ENDPOINTS.SESSION(orgId, sessionId)),

  // Get recording events
  getEvents: (orgId: string, sessionId: string) =>
    api.get<SessionEvent[]>(CRO_ENDPOINTS.SESSION_EVENTS(orgId, sessionId)),

  // Toggle star
  toggleStar: (orgId: string, sessionId: string) =>
    api.post<SessionRecordingResponse>(CRO_ENDPOINTS.SESSION_STAR(orgId, sessionId)),

  // Add tag
  addTag: (orgId: string, sessionId: string, tag: string) =>
    api.post<SessionRecordingResponse>(CRO_ENDPOINTS.SESSION_TAGS(orgId, sessionId), null, {
      params: { tag }
    }),

  // Remove tag
  removeTag: (orgId: string, sessionId: string, tag: string) =>
    api.delete<SessionRecordingResponse>(CRO_ENDPOINTS.SESSION_TAGS(orgId, sessionId), {
      params: { tag }
    }),

  // Delete recording
  delete: (orgId: string, sessionId: string) =>
    api.delete<void>(CRO_ENDPOINTS.SESSION(orgId, sessionId)),
};

// ============================================
// Personalization API
// ============================================

export const personalizationApi = {
  // List rules
  listRules: (orgId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<PersonalizationRule>>(CRO_ENDPOINTS.PERSONALIZATION_RULES(orgId), {
      params,
    }),

  // Get single rule
  getRule: (orgId: string, ruleId: string) =>
    api.get<PersonalizationRule>(CRO_ENDPOINTS.PERSONALIZATION_RULE(orgId, ruleId)),

  // Create rule
  createRule: (orgId: string, data: CreatePersonalizationRuleRequest) =>
    api.post<PersonalizationRule>(CRO_ENDPOINTS.PERSONALIZATION_RULES(orgId), data),

  // Update rule
  updateRule: (orgId: string, ruleId: string, data: CreatePersonalizationRuleRequest) =>
    api.put<PersonalizationRule>(CRO_ENDPOINTS.PERSONALIZATION_RULE(orgId, ruleId), data),

  // Delete rule
  deleteRule: (orgId: string, ruleId: string) =>
    api.delete<void>(CRO_ENDPOINTS.PERSONALIZATION_RULE(orgId, ruleId)),

  // Toggle rule
  toggleRule: (orgId: string, ruleId: string) =>
    api.post<PersonalizationRule>(CRO_ENDPOINTS.PERSONALIZATION_RULE_TOGGLE(orgId, ruleId)),

  // Reorder rules
  reorderRules: (orgId: string, ruleIds: string[]) =>
    api.post<PersonalizationRule[]>(CRO_ENDPOINTS.PERSONALIZATION_REORDER(orgId), ruleIds),

  // Evaluate rules for a visitor on a page
  evaluate: (orgId: string, websiteId: string, pageUrl: string, visitorContext: Record<string, unknown>) =>
    api.post<Array<Record<string, unknown>>>(
      CRO_ENDPOINTS.PERSONALIZATION_EVALUATE(orgId, websiteId),
      visitorContext,
      { params: { pageUrl } }
    ),

  // List segments
  listSegments: (orgId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<PersonalizationSegment>>(CRO_ENDPOINTS.PERSONALIZATION_SEGMENTS(orgId), {
      params,
    }),
};

// ============================================
// Form Analytics API
// ============================================

export const formAnalyticsApi = {
  // Get form analytics for all forms on a website
  list: (
    orgId: string,
    websiteId: string,
    params: { startDate: string; endDate: string }
  ) =>
    api.get<FormAnalyticsResponse[]>(CRO_ENDPOINTS.FORMS(orgId, websiteId), { params }),

  // Get specific form analytics
  get: (
    orgId: string,
    websiteId: string,
    formId: string,
    params: { startDate: string; endDate: string }
  ) =>
    api.get<FormAnalyticsResponse>(CRO_ENDPOINTS.FORM_ANALYTICS(orgId, websiteId, formId), {
      params,
    }),

  // Track form event
  track: (orgId: string, data: TrackFormEventRequest) =>
    api.post<void>(CRO_ENDPOINTS.FORM_TRACK(orgId), data),

  // Track batch events
  trackBatch: (orgId: string, events: TrackFormEventRequest[]) =>
    api.post<void>(CRO_ENDPOINTS.FORM_TRACK_BATCH(orgId), events),

  // Get available forms
  getAvailable: (orgId: string, websiteId: string) =>
    api.get<string[]>(CRO_ENDPOINTS.AVAILABLE_FORMS(orgId, websiteId)),
};

// ============================================
// Recommendations API
// ============================================

export const recommendationsApi = {
  // List recommendations
  list: (
    orgId: string,
    websiteId: string,
    params?: { status?: RecommendationStatus; page?: number; size?: number }
  ) =>
    api.get<PagedResponse<CroRecommendationResponse>>(
      CRO_ENDPOINTS.RECOMMENDATIONS(orgId, websiteId),
      { params }
    ),

  // Get single recommendation
  get: (orgId: string, recommendationId: string) =>
    api.get<CroRecommendationResponse>(CRO_ENDPOINTS.RECOMMENDATION(orgId, recommendationId)),

  // Start testing recommendation
  startTesting: (orgId: string, recommendationId: string, experimentId: string) =>
    api.post<CroRecommendationResponse>(
      CRO_ENDPOINTS.RECOMMENDATION_TEST(orgId, recommendationId),
      null,
      { params: { experimentId } }
    ),

  // Mark as implemented
  markImplemented: (orgId: string, recommendationId: string) =>
    api.post<CroRecommendationResponse>(
      CRO_ENDPOINTS.RECOMMENDATION_IMPLEMENT(orgId, recommendationId)
    ),

  // Dismiss recommendation
  dismiss: (orgId: string, recommendationId: string, reason: string) =>
    api.post<CroRecommendationResponse>(
      CRO_ENDPOINTS.RECOMMENDATION_DISMISS(orgId, recommendationId),
      null,
      { params: { reason } }
    ),

  // Generate recommendations
  generate: (orgId: string, websiteId: string) =>
    api.post<CroRecommendationResponse[]>(CRO_ENDPOINTS.RECOMMENDATIONS_GENERATE(orgId, websiteId)),

  // Get recommendation stats
  getStats: (orgId: string, websiteId: string) =>
    api.get<RecommendationStats>(CRO_ENDPOINTS.RECOMMENDATIONS_STATS(orgId, websiteId)),

  // Get top recommendations
  getTop: (orgId: string, websiteId: string, limit?: number) =>
    api.get<CroRecommendationResponse[]>(CRO_ENDPOINTS.RECOMMENDATIONS(orgId, websiteId), {
      params: { limit: limit || 5, status: 'PENDING' },
    }),
};

// ============================================
// Dashboard API
// ============================================

export const croDashboardApi = {
  // Get dashboard data
  get: (orgId: string, websiteId: string) =>
    api.get<CroDashboard>(CRO_ENDPOINTS.DASHBOARD(orgId, websiteId)),
};

// ============================================
// Export all
// ============================================

export default {
  experiments: experimentApi,
  events: experimentEventApi,
  heatmaps: heatmapApi,
  sessions: sessionRecordingApi,
  personalization: personalizationApi,
  forms: formAnalyticsApi,
  recommendations: recommendationsApi,
  dashboard: croDashboardApi,
};
