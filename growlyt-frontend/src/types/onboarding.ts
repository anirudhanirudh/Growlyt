/**
 * Onboarding step types
 */
export type OnboardingStepType =
  | 'WELCOME'
  | 'BUSINESS_INFO'
  | 'BUSINESS_PROFILE'
  | 'PERSONAS'
  | 'AUDIT'
  | 'ROI'
  | 'GOALS'
  | 'COMPLETE';

/**
 * Business model enum
 */
export type BusinessModel = 'B2B' | 'B2C' | 'B2B2C' | 'D2C' | 'MARKETPLACE' | 'HYBRID';

/**
 * Company stage enum
 */
export type CompanyStage = 'IDEA' | 'STARTUP' | 'GROWTH' | 'ESTABLISHED' | 'ENTERPRISE';

/**
 * Profile status enum
 */
export type ProfileStatus = 'DRAFT' | 'ACTIVE' | 'ARCHIVED';

/**
 * Profile source type enum
 */
export type ProfileSourceType = 'MANUAL' | 'URL_ANALYSIS' | 'DOCUMENT' | 'AI_GENERATED';

/**
 * Audit type enum
 */
export type AuditType = 'FULL' | 'SEO_ONLY' | 'CONTENT_ONLY' | 'TECHNICAL_ONLY';

/**
 * Audit status enum
 */
export type AuditStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED';

/**
 * Industry model
 */
export interface Industry {
  id: string;
  name: string;
  slug: string;
  icon?: string;
  parentId?: string;
  children?: Industry[];
}

/**
 * Brand voice configuration
 */
export interface BrandVoice {
  tone?: string;
  personality?: string;
  adjectives?: string[];
  avoidWords?: string[];
}

/**
 * Brand colors configuration
 */
export interface BrandColors {
  primary?: string;
  secondary?: string;
  accent?: string;
}

/**
 * Product/Service definition
 */
export interface ProductService {
  name: string;
  description?: string;
  priceRange?: string;
}

/**
 * Social profiles
 */
export interface SocialProfiles {
  linkedin?: string;
  twitter?: string;
  facebook?: string;
  instagram?: string;
  youtube?: string;
  tiktok?: string;
}

/**
 * Business Profile model
 */
export interface BusinessProfile {
  id: string;
  organizationId: string;

  // Basic Information
  businessName: string;
  businessDescription?: string;
  tagline?: string;
  foundingYear?: number;

  // Classification
  industry?: Industry;
  niche?: string;
  businessModel?: BusinessModel;
  companyStage?: CompanyStage;

  // Location
  headquartersCountry?: string;
  headquartersCity?: string;
  serviceAreas?: string[];
  isLocalBusiness?: boolean;

  // Contact & Social
  websiteUrl?: string;
  email?: string;
  phone?: string;
  socialProfiles?: SocialProfiles;

  // Products & Services
  productsServices?: ProductService[];

  // Value Proposition
  valueProposition?: string;
  uniqueSellingPoints?: string[];
  keyDifferentiators?: string[];

  // Brand Voice
  brandVoice?: BrandVoice;
  brandColors?: BrandColors;

  // Business Metrics
  annualRevenueRange?: string;
  employeeCountRange?: string;
  monthlyTrafficEstimate?: number;
  currentLeadVolume?: number;
  averageCustomerValue?: number;

  // AI Generated Fields
  aiGeneratedAt?: string;
  aiConfidenceScore?: number;

  // Source
  sourceType?: ProfileSourceType;
  sourceUrl?: string;
  sourceDocuments?: string[];

  // Status
  status: ProfileStatus;
  onboardingCompleted: boolean;
  onboardingStep?: number;

  // Personas (embedded for convenience)
  personas?: TargetPersona[];

  createdAt: string;
  updatedAt: string;
}

/**
 * Target Persona model
 */
export interface TargetPersona {
  id: string;
  businessProfileId: string;

  // Identity
  name: string;
  roleTitle?: string;

  // Demographics
  ageRange?: string;
  gender?: string;
  incomeRange?: string;
  educationLevel?: string;
  locationType?: string;

  // Professional (B2B)
  companySize?: string;
  industry?: string;
  decisionMakingRole?: string;

  // Psychographics
  goals?: string[];
  painPoints?: string[];
  motivations?: string[];
  objections?: string[];

  // Behavior
  informationSources?: string[];
  preferredContentTypes?: string[];
  buyingJourneyStage?: string;
  purchaseTriggers?: string[];

  // Keywords & Topics
  searchTerms?: string[];
  topicsOfInterest?: string[];

  // AI Generated
  aiGenerated: boolean;

  priority: number;
  isActive: boolean;

  createdAt: string;
  updatedAt: string;
}

/**
 * Audit recommendation
 */
export interface AuditRecommendation {
  priority: number;
  category: string;
  issue: string;
  recommendation: string;
  impact: 'HIGH' | 'MEDIUM' | 'LOW';
  effort?: 'HIGH' | 'MEDIUM' | 'LOW';
}

/**
 * Audit scores
 */
export interface AuditScores {
  seo?: number;
  content?: number;
  technical?: number;
  mobile?: number;
  performance?: number;
  ux?: number;
  conversion?: number;
  social?: number;
  localSeo?: number;
}

/**
 * Marketing Audit model
 */
export interface MarketingAudit {
  id: string;
  organizationId: string;
  businessProfileId?: string;

  // Audit Target
  auditUrl: string;
  auditType: AuditType;

  // Overall Score
  overallScore?: number;

  // Category Scores
  scores?: AuditScores;

  // Detailed Results (JSONB)
  seoResults?: Record<string, unknown>;
  contentResults?: Record<string, unknown>;
  technicalResults?: Record<string, unknown>;
  mobileResults?: Record<string, unknown>;
  performanceResults?: Record<string, unknown>;
  uxResults?: Record<string, unknown>;
  conversionResults?: Record<string, unknown>;
  socialResults?: Record<string, unknown>;
  localSeoResults?: Record<string, unknown>;

  // Recommendations
  recommendations?: AuditRecommendation[];
  quickWins?: string[];
  longTermImprovements?: string[];

  // Competitor Data
  competitorsAnalyzed?: string[];
  benchmarkComparison?: Record<string, unknown>;

  // Meta
  pagesAnalyzed?: number;

  // Status
  status: AuditStatus;
  errorMessage?: string;
  processingTimeMs?: number;

  createdAt: string;
  completedAt?: string;
}

/**
 * ROI projection periods
 */
export interface RoiPeriodProjection {
  traffic: number;
  trafficGrowth: number;
  leads: number;
  leadGrowth: number;
  estimatedRevenue: number;
  revenueGrowth: number;
}

/**
 * Cost comparison
 */
export interface CostComparison {
  agencies?: {
    webAgency?: { low: number; high: number };
    seoAgency?: { low: number; high: number };
    contentWriters?: { low: number; high: number };
    marketingCoordinator?: { low: number; high: number };
    totalMonthly?: { low: number; high: number };
  };
  growlyt?: {
    plan: string;
    monthlyPrice: number;
    annualPrice: number;
  };
  savings?: {
    monthlyLow: number;
    monthlyHigh: number;
    annualLow: number;
    annualHigh: number;
  };
}

/**
 * ROI metrics
 */
export interface RoiMetrics {
  estimatedRoiPercent: number;
  paybackPeriodMonths: number;
  breakEvenMonth: number;
  year1Value: number;
  year1Cost: number;
  netGain: number;
}

/**
 * Industry benchmark
 */
export interface IndustryBenchmark {
  avgConversionRate: number;
  avgTrafficGrowth: number;
  avgLeadGrowth: number;
  growlytAvgImprovement: number;
}

/**
 * ROI Projection model
 */
export interface RoiProjection {
  id: string;
  organizationId: string;
  businessProfileId?: string;

  // Current State Inputs
  inputs: {
    currentMonthlySpend?: number;
    currentMonthlyTraffic?: number;
    currentMonthlyLeads?: number;
    currentConversionRate?: number;
    averageCustomerValue?: number;
    customerLifetimeValue?: number;
  };

  // Industry Benchmarks Used
  industryBenchmarks?: IndustryBenchmark;

  // Projections
  projections: {
    month3?: RoiPeriodProjection;
    month6?: RoiPeriodProjection;
    month12?: RoiPeriodProjection;
  };

  // Cost Comparison
  costComparison?: CostComparison;

  // ROI Metrics
  roi?: RoiMetrics;

  createdAt: string;
  updatedAt?: string;
}

/**
 * Step status in onboarding progress
 */
export interface OnboardingStepStatus {
  step: OnboardingStepType;
  stepNumber: number;
  name: string;
  description: string;
  status: 'completed' | 'current' | 'skipped' | 'pending';
  optional: boolean;
  canNavigate: boolean;
}

/**
 * Onboarding Progress model
 */
export interface OnboardingProgress {
  id: string;
  organizationId: string;

  // Current state
  currentStep: OnboardingStepType;
  currentStepNumber: number;
  totalSteps: number;
  completionPercentage: number;

  // Steps
  steps: OnboardingStepStatus[];
  completedSteps: OnboardingStepType[];
  skippedSteps: OnboardingStepType[];
  remainingSteps: OnboardingStepType[];

  // Step-specific data
  stepData: Record<string, unknown>;

  // Completion
  completed: boolean;
  completedAt?: string;
  lastActiveAt?: string;

  createdAt: string;
  updatedAt: string;
}

/**
 * AI Generation Task status
 */
export type GenerationTaskStatus = 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED';

/**
 * AI Generation Task
 */
export interface GenerationTask {
  taskId: string;
  status: GenerationTaskStatus;
  estimatedTimeSeconds?: number;
  message?: string;
  result?: {
    businessProfile?: BusinessProfile;
    personas?: TargetPersona[];
    competitors?: unknown[];
  };
  error?: string;
  progress?: number;
}

// Request/Response DTOs

/**
 * Create/Update Business Profile request
 */
export interface BusinessProfileRequest {
  businessName: string;
  businessDescription?: string;
  tagline?: string;
  foundingYear?: number;
  industryId?: string;
  niche?: string;
  businessModel?: BusinessModel;
  companyStage?: CompanyStage;
  headquartersCountry?: string;
  headquartersCity?: string;
  serviceAreas?: string[];
  isLocalBusiness?: boolean;
  websiteUrl?: string;
  email?: string;
  phone?: string;
  socialProfiles?: SocialProfiles;
  productsServices?: ProductService[];
  valueProposition?: string;
  uniqueSellingPoints?: string[];
  keyDifferentiators?: string[];
  brandVoice?: BrandVoice;
  brandColors?: BrandColors;
  annualRevenueRange?: string;
  employeeCountRange?: string;
  monthlyTrafficEstimate?: number;
  currentLeadVolume?: number;
  averageCustomerValue?: number;
}

/**
 * Generate Profile request
 */
export interface GenerateProfileRequest {
  inputType: 'DESCRIPTION' | 'URL';
  input: string;
  generatePersonas?: boolean;
  generateCompetitors?: boolean;
}

/**
 * Create/Update Target Persona request
 */
export interface TargetPersonaRequest {
  name: string;
  roleTitle?: string;
  ageRange?: string;
  gender?: string;
  incomeRange?: string;
  educationLevel?: string;
  locationType?: string;
  companySize?: string;
  industry?: string;
  decisionMakingRole?: string;
  goals?: string[];
  painPoints?: string[];
  motivations?: string[];
  objections?: string[];
  informationSources?: string[];
  preferredContentTypes?: string[];
  buyingJourneyStage?: string;
  purchaseTriggers?: string[];
  searchTerms?: string[];
  topicsOfInterest?: string[];
  priority?: number;
}

/**
 * Generate Personas request
 */
export interface GeneratePersonasRequest {
  count?: number;
  focusAreas?: string[];
  includeB2B?: boolean;
  includeB2C?: boolean;
}

/**
 * Start Audit request
 */
export interface StartAuditRequest {
  url: string;
  auditType?: AuditType;
  includeCompetitors?: boolean;
  competitorUrls?: string[];
}

/**
 * Calculate ROI request
 */
export interface CalculateRoiRequest {
  currentMonthlySpend?: number;
  currentMonthlyTraffic?: number;
  currentMonthlyLeads?: number;
  currentConversionRate?: number;
  averageCustomerValue?: number;
  customerLifetimeValue?: number;
  industryId?: string;
}

/**
 * Update Progress request action
 */
export type ProgressAction = 'COMPLETE_STEP' | 'SKIP_STEP' | 'GO_TO_STEP';

/**
 * Update Progress request
 */
export interface UpdateProgressRequest {
  action: ProgressAction;
  step: OnboardingStepType;
  stepData?: Record<string, unknown>;
}
