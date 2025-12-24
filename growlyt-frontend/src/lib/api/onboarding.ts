import { api } from './client';
import { ENDPOINTS } from './endpoints';
import type {
  BusinessProfile,
  BusinessProfileRequest,
  CalculateRoiRequest,
  GeneratePersonasRequest,
  GenerateProfileRequest,
  GenerationTask,
  Industry,
  MarketingAudit,
  OnboardingProgress,
  OnboardingStepType,
  RoiProjection,
  StartAuditRequest,
  TargetPersona,
  TargetPersonaRequest,
  UpdateProgressRequest,
} from '@/types/onboarding';

// ============================================================================
// Onboarding Progress APIs
// ============================================================================

/**
 * Get current onboarding progress
 */
export async function getOnboardingProgress(): Promise<OnboardingProgress> {
  return api.get<OnboardingProgress>(ENDPOINTS.ONBOARDING.PROGRESS);
}

/**
 * Update onboarding progress
 */
export async function updateOnboardingProgress(
  request: UpdateProgressRequest
): Promise<OnboardingProgress> {
  return api.post<OnboardingProgress>(ENDPOINTS.ONBOARDING.PROGRESS, request);
}

/**
 * Complete a specific step
 */
export async function completeStep(
  step: OnboardingStepType,
  stepData?: Record<string, unknown>
): Promise<OnboardingProgress> {
  return api.post<OnboardingProgress>(ENDPOINTS.ONBOARDING.STEP_COMPLETE(step), stepData || {});
}

/**
 * Skip a step (only optional steps)
 */
export async function skipStep(step: OnboardingStepType): Promise<OnboardingProgress> {
  return api.post<OnboardingProgress>(ENDPOINTS.ONBOARDING.STEP_SKIP(step), {});
}

/**
 * Go to a specific step
 */
export async function goToStep(step: OnboardingStepType): Promise<OnboardingProgress> {
  return api.post<OnboardingProgress>(ENDPOINTS.ONBOARDING.STEP_GOTO(step), {});
}

/**
 * Complete onboarding
 */
export async function completeOnboarding(): Promise<OnboardingProgress> {
  return api.post<OnboardingProgress>(ENDPOINTS.ONBOARDING.COMPLETE, {});
}

/**
 * Check if onboarding is complete
 */
export async function getOnboardingStatus(): Promise<{ complete: boolean }> {
  return api.get<{ complete: boolean }>(ENDPOINTS.ONBOARDING.STATUS);
}

// ============================================================================
// Business Profile APIs
// ============================================================================

/**
 * Get business profile for current organization
 */
export async function getBusinessProfile(): Promise<BusinessProfile> {
  return api.get<BusinessProfile>(ENDPOINTS.BUSINESS_PROFILE.BASE);
}

/**
 * Create business profile
 */
export async function createBusinessProfile(
  request: BusinessProfileRequest
): Promise<BusinessProfile> {
  return api.post<BusinessProfile>(ENDPOINTS.BUSINESS_PROFILE.BASE, request);
}

/**
 * Update business profile
 */
export async function updateBusinessProfile(
  request: BusinessProfileRequest
): Promise<BusinessProfile> {
  return api.put<BusinessProfile>(ENDPOINTS.BUSINESS_PROFILE.BASE, request);
}

/**
 * Generate business profile with AI
 */
export async function generateBusinessProfile(
  request: GenerateProfileRequest
): Promise<GenerationTask> {
  return api.post<GenerationTask>(ENDPOINTS.BUSINESS_PROFILE.GENERATE, request);
}

/**
 * Get AI generation task status
 */
export async function getGenerationTaskStatus(taskId: string): Promise<GenerationTask> {
  return api.get<GenerationTask>(ENDPOINTS.BUSINESS_PROFILE.GENERATE_STATUS(taskId));
}

// ============================================================================
// Target Persona APIs
// ============================================================================

/**
 * Get all personas
 */
export async function getPersonas(): Promise<TargetPersona[]> {
  return api.get<TargetPersona[]>(ENDPOINTS.PERSONAS.BASE);
}

/**
 * Get persona by ID
 */
export async function getPersona(id: string): Promise<TargetPersona> {
  return api.get<TargetPersona>(ENDPOINTS.PERSONAS.BY_ID(id));
}

/**
 * Create persona
 */
export async function createPersona(request: TargetPersonaRequest): Promise<TargetPersona> {
  return api.post<TargetPersona>(ENDPOINTS.PERSONAS.BASE, request);
}

/**
 * Update persona
 */
export async function updatePersona(
  id: string,
  request: TargetPersonaRequest
): Promise<TargetPersona> {
  return api.put<TargetPersona>(ENDPOINTS.PERSONAS.BY_ID(id), request);
}

/**
 * Delete persona
 */
export async function deletePersona(id: string): Promise<void> {
  return api.delete<void>(ENDPOINTS.PERSONAS.BY_ID(id));
}

/**
 * Generate personas with AI
 */
export async function generatePersonas(
  request: GeneratePersonasRequest
): Promise<GenerationTask> {
  return api.post<GenerationTask>(ENDPOINTS.PERSONAS.GENERATE, request);
}

// ============================================================================
// Marketing Audit APIs
// ============================================================================

/**
 * Start a new audit
 */
export async function startAudit(request: StartAuditRequest): Promise<MarketingAudit> {
  return api.post<MarketingAudit>(ENDPOINTS.AUDITS.BASE, request);
}

/**
 * Get audit by ID
 */
export async function getAudit(id: string): Promise<MarketingAudit> {
  return api.get<MarketingAudit>(ENDPOINTS.AUDITS.BY_ID(id));
}

/**
 * Get all audits
 */
export async function getAudits(): Promise<MarketingAudit[]> {
  return api.get<MarketingAudit[]>(ENDPOINTS.AUDITS.BASE);
}

/**
 * Get audit recommendations
 */
export async function getAuditRecommendations(
  id: string
): Promise<MarketingAudit['recommendations']> {
  return api.get<MarketingAudit['recommendations']>(ENDPOINTS.AUDITS.RECOMMENDATIONS(id));
}

// ============================================================================
// ROI Calculator APIs
// ============================================================================

/**
 * Calculate ROI projection
 */
export async function calculateRoi(request: CalculateRoiRequest): Promise<RoiProjection> {
  return api.post<RoiProjection>(ENDPOINTS.ROI.CALCULATE, request);
}

/**
 * Get latest ROI projection
 */
export async function getLatestRoiProjection(): Promise<RoiProjection> {
  return api.get<RoiProjection>(ENDPOINTS.ROI.LATEST);
}

/**
 * Get industry benchmarks
 */
export async function getIndustryBenchmarks(
  industryId: string
): Promise<RoiProjection['industryBenchmarks']> {
  return api.get<RoiProjection['industryBenchmarks']>(ENDPOINTS.ROI.BENCHMARKS(industryId));
}

// ============================================================================
// Industry APIs
// ============================================================================

/**
 * Get all industries
 */
export async function getIndustries(): Promise<Industry[]> {
  return api.get<Industry[]>(ENDPOINTS.INDUSTRIES.BASE);
}

/**
 * Get industry by ID
 */
export async function getIndustry(id: string): Promise<Industry> {
  return api.get<Industry>(ENDPOINTS.INDUSTRIES.BY_ID(id));
}
